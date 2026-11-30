package com.example.data

import com.example.model.AttendanceCode
import com.example.model.DEFAULT_EMPLOYEES
import com.example.model.Employee
import com.example.util.MonthYear
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
  val selectedMonthKey: String?,
  val selectedEmployeeId: String?,
  val employees: List<EmployeeEntity>,
  val entries: List<PointageEntryEntity>,
)

object PointageBackupCodec {
  private const val PREFIX_DATA = "pt:data:"
  private const val KEY_MONTH = "pt:month"
  private const val KEY_EMP = "pt:emp"
  private const val KEY_EMPLOYEES = "pt:employees"

  fun encode(
    selectedMonthKey: String,
    selectedEmployeeId: String,
    employees: List<EmployeeEntity>,
    entries: List<PointageEntryEntity>,
  ): String {
    val root = JSONObject()
    root.put(KEY_MONTH, selectedMonthKey)
    root.put(KEY_EMP, selectedEmployeeId)

    val empArray = JSONArray()
    employees.forEach { emp ->
      val obj = JSONObject()
      obj.put("id", emp.id)
      obj.put("name", emp.name)
      obj.put("baseSalary", emp.baseSalary)
      obj.put("sortOrder", emp.sortOrder)
      empArray.put(obj)
    }
    root.put(KEY_EMPLOYEES, empArray)

    val byMonth = entries.groupBy { it.monthKey }
    for ((monthKey, monthEntries) in byMonth.toSortedMap()) {
      val monthObj = JSONObject()
      val empIdsForMonth =
        (employees.map { it.id } + monthEntries.map { it.employeeId }).distinct()
      for (empId in empIdsForMonth) {
        val empObj = JSONObject()
        monthEntries
          .filter {
            it.employeeId == empId &&
              (it.code != null || (it.advance ?: 0) > 0 || !it.note.isNullOrBlank())
          }
          .sortedBy { it.day }
          .forEach { entry ->
            val dayObj = JSONObject()
            if (entry.code != null) {
              dayObj.put("c", entry.code)
            }
            val adv = entry.advance
            if (adv != null && adv > 0) {
              dayObj.put("v", adv)
            }
            val cleanNote = entry.note?.trim()
            if (!cleanNote.isNullOrEmpty()) {
              dayObj.put("n", cleanNote)
            }
            if (dayObj.length() > 0) {
              empObj.put(entry.day.toString(), dayObj)
            }
          }
        monthObj.put(empId, empObj)
      }
      root.put("$PREFIX_DATA$monthKey", monthObj.toString())
    }
    return root.toString(2)
  }

  fun decode(rawJson: String): BackupPayload {
    val trimmed = rawJson.trim()
    if (trimmed.isEmpty()) throw IllegalArgumentException("Empty backup file")
    val root = JSONObject(trimmed)

    var hasRecognizedKey = false

    val parsedEmployees = mutableListOf<EmployeeEntity>()
    if (root.has(KEY_EMPLOYEES)) {
      hasRecognizedKey = true
      val empArray = root.optJSONArray(KEY_EMPLOYEES)
      if (empArray != null) {
        for (i in 0 until empArray.length()) {
          val obj = empArray.optJSONObject(i) ?: continue
          val id = obj.optString("id", "").trim()
          val name = obj.optString("name", "").trim()
          if (id.isNotEmpty() && name.isNotEmpty()) {
            val baseSalary =
              obj.optInt("baseSalary", Employee.DEFAULT_BASE_SALARY)
                .takeIf { it >= 0 } ?: Employee.DEFAULT_BASE_SALARY
            val sortOrder = obj.optInt("sortOrder", i)
            parsedEmployees +=
              EmployeeEntity(
                id = id,
                name = name,
                baseSalary = baseSalary,
                sortOrder = sortOrder,
              )
          }
        }
      }
    }

    val monthKey = root.optString(KEY_MONTH, "").takeIf { MonthYear.parseOrNull(it) != null }
    if (root.has(KEY_MONTH)) hasRecognizedKey = true

    val rawEmpId = root.optString(KEY_EMP, "").takeIf { it.isNotBlank() }
    if (root.has(KEY_EMP)) hasRecognizedKey = true

    val discoveredEmpIds = LinkedHashSet<String>()
    val parsedEntries = mutableListOf<PointageEntryEntity>()
    val keys = root.keys()
    while (keys.hasNext()) {
      val key = keys.next()
      if (!key.startsWith(PREFIX_DATA)) continue
      val mKey = key.removePrefix(PREFIX_DATA)
      val monthYear = MonthYear.parseOrNull(mKey) ?: continue
      hasRecognizedKey = true

      val rawMonthValue = root.opt(key) ?: continue
      val monthObj =
        when (rawMonthValue) {
          is JSONObject -> rawMonthValue
          is String -> runCatching { JSONObject(rawMonthValue) }.getOrNull()
          else -> null
        } ?: continue

      val maxDays = monthYear.daysInMonth()
      val empKeys = monthObj.keys()
      while (empKeys.hasNext()) {
        val empId = empKeys.next().trim()
        if (empId.isEmpty()) continue
        discoveredEmpIds += empId
        val empObj = monthObj.optJSONObject(empId) ?: continue
        val dayKeys = empObj.keys()
        while (dayKeys.hasNext()) {
          val dayStr = dayKeys.next()
          val day = dayStr.toIntOrNull() ?: continue
          if (day !in 1..maxDays) continue

          val entryObj = empObj.optJSONObject(dayStr) ?: continue
          val code = entryObj.optString("c", "").let { c -> AttendanceCode.fromString(c)?.code }
          val advance =
            if (entryObj.has("v") && !entryObj.isNull("v")) {
              val v = entryObj.optDouble("v", Double.NaN)
              if (!v.isNaN() && v.isFinite() && v > 0) Math.round(v).toInt() else null
            } else {
              null
            }
          val note =
            if (entryObj.has("n") && !entryObj.isNull("n")) {
              entryObj.optString("n", "").trim().takeIf { it.isNotEmpty() }
            } else {
              null
            }

          if (code != null || advance != null || note != null) {
            parsedEntries +=
              PointageEntryEntity(
                monthKey = mKey,
                employeeId = empId,
                day = day,
                code = code,
                advance = advance,
                note = note,
              )
          }
        }
      }
    }

    if (!hasRecognizedKey) {
      throw IllegalArgumentException("Unrecognized backup structure")
    }

    val finalEmployees =
      if (parsedEmployees.isNotEmpty()) {
        parsedEmployees
      } else {
        val defaultById = DEFAULT_EMPLOYEES.associateBy { it.id }
        val ids = (DEFAULT_EMPLOYEES.map { it.id } + discoveredEmpIds).distinct()
        ids.mapIndexed { index, id ->
          val def = defaultById[id]
          EmployeeEntity(
            id = id,
            name = def?.name ?: id.replaceFirstChar { it.uppercase() },
            baseSalary = def?.baseSalary ?: Employee.DEFAULT_BASE_SALARY,
            sortOrder = index,
          )
        }
      }

    val validEmpId =
      rawEmpId?.takeIf { id -> finalEmployees.any { it.id == id } } ?: finalEmployees.firstOrNull()?.id

    return BackupPayload(
      selectedMonthKey = monthKey,
      selectedEmployeeId = validEmpId,
      employees = finalEmployees,
      entries = parsedEntries,
    )
  }
}
