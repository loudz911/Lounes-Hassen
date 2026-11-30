package com.example.data

import com.example.model.AttendanceCode
import com.example.model.DEFAULT_EMPLOYEES
import com.example.model.Employee
import com.example.model.ThemeMode
import java.text.Normalizer
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class PointageRepository(
  private val dao: PointageDao,
  private val employeeDao: EmployeeDao,
  private val preferences: PointagePreferences,
) {
  val selectedMonthKey: Flow<String> = preferences.selectedMonthKey
  val selectedEmployeeId: Flow<String> = preferences.selectedEmployeeId
  val themeMode: Flow<ThemeMode> = preferences.themeMode

  val employees: Flow<List<Employee>> =
    employeeDao.observeAllEmployees().map { list ->
      if (list.isEmpty()) DEFAULT_EMPLOYEES else list.map { it.toDomain() }
    }

  suspend fun ensureDefaultEmployeesSeeded() {
    if (employeeDao.getAllEmployees().isEmpty()) {
      employeeDao.insertAllIfAbsent(
        DEFAULT_EMPLOYEES.mapIndexed { index, emp ->
          EmployeeEntity.fromDomain(emp, sortOrder = index)
        }
      )
    }
  }

  suspend fun addEmployee(name: String, baseSalary: Int): Employee {
    val cleanName = name.trim()
    require(cleanName.isNotEmpty()) { "Employee name cannot be blank" }
    val cleanSalary = baseSalary.coerceAtLeast(0)
    val existing = employeeDao.getAllEmployees()
    val existingIds = existing.map { it.id }.toSet()

    val baseSlug =
      Normalizer.normalize(cleanName.lowercase(Locale.FRANCE), Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
        .ifEmpty { "emp" }

    var candidateId = baseSlug
    var suffix = 2
    while (candidateId in existingIds) {
      candidateId = "${baseSlug}_$suffix"
      suffix++
    }

    val nextOrder = (employeeDao.getMaxSortOrder() ?: -1) + 1
    val entity =
      EmployeeEntity(
        id = candidateId,
        name = cleanName,
        baseSalary = cleanSalary,
        sortOrder = nextOrder,
      )
    employeeDao.upsertEmployee(entity)
    preferences.setSelectedEmployee(entity.id)
    return entity.toDomain()
  }

  suspend fun updateEmployee(id: String, name: String, baseSalary: Int) {
    val cleanName = name.trim()
    require(cleanName.isNotEmpty()) { "Employee name cannot be blank" }
    val existing = employeeDao.getEmployeeById(id) ?: return
    employeeDao.upsertEmployee(
      existing.copy(
        name = cleanName,
        baseSalary = baseSalary.coerceAtLeast(0),
      )
    )
  }

  suspend fun deleteEmployee(id: String): Boolean {
    val current = employeeDao.getAllEmployees()
    if (current.size <= 1) return false

    dao.deleteEntriesForEmployee(id)
    employeeDao.deleteEmployeeById(id)

    val selectedId = preferences.selectedEmployeeId.first()
    if (selectedId == id) {
      val fallback = current.firstOrNull { it.id != id }
      if (fallback != null) {
        preferences.setSelectedEmployee(fallback.id)
      }
    }
    return true
  }

  fun observeMonthEntries(monthKey: String): Flow<List<PointageEntryEntity>> =
    dao.observeMonthEntries(monthKey)

  suspend fun setSelectedMonth(monthKey: String) {
    preferences.setSelectedMonth(monthKey)
  }

  suspend fun setSelectedEmployee(employeeId: String) {
    preferences.setSelectedEmployee(employeeId)
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    preferences.setThemeMode(mode)
  }

  suspend fun saveEntry(
    monthKey: String,
    employeeId: String,
    day: Int,
    code: AttendanceCode?,
    advance: Int?,
    note: String?,
  ) {
    val cleanAdvance = advance?.takeIf { it > 0 }
    val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }
    if (code == null && cleanAdvance == null && cleanNote == null) {
      dao.deleteEntry(monthKey, employeeId, day)
    } else {
      dao.upsertEntry(
        PointageEntryEntity(
          monthKey = monthKey,
          employeeId = employeeId,
          day = day,
          code = code?.code,
          advance = cleanAdvance,
          note = cleanNote,
        )
      )
    }
  }

  suspend fun exportBackupJson(): String {
    val monthKey = preferences.selectedMonthKey.first()
    val empId = preferences.selectedEmployeeId.first()
    val allEmployees = employeeDao.getAllEmployees()
    val allEntries = dao.getAllEntries()
    return PointageBackupCodec.encode(
      selectedMonthKey = monthKey,
      selectedEmployeeId = empId,
      employees = allEmployees,
      entries = allEntries,
    )
  }

  suspend fun importBackupJson(rawJson: String) {
    val payload = PointageBackupCodec.decode(rawJson)
    if (payload.employees.isNotEmpty()) {
      employeeDao.replaceAll(payload.employees)
    }
    dao.replaceAll(payload.entries)
    payload.selectedMonthKey?.let { preferences.setSelectedMonth(it) }
    payload.selectedEmployeeId?.let { preferences.setSelectedEmployee(it) }
  }
}
