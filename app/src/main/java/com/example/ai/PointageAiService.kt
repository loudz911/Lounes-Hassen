package com.example.ai

import com.example.data.PointageEntryEntity
import com.example.model.AttendanceCode
import com.example.model.Employee
import com.example.model.EmployeeTotals
import com.example.util.Formatters
import com.example.util.MonthYear
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PointageAiService {
  private val model by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      systemInstruction =
        content {
          text(
            """
            Tu es un assistant de gestion de paie et de pointage en français pour une petite équipe en Algérie (monnaie : dinar algérien, DA).
            Barème par défaut (basé sur le salaire journalier de base de chaque employé) :
            - T (Journée complète) = 100 % du salaire journalier de base (par défaut 2 000 DA)
            - DM (Demi-journée) = 50 % du salaire journalier de base (par défaut 1 000 DA)
            - JD (Journée et demie) = 150 % du salaire journalier de base (par défaut 3 000 DA)
            - NT (Non travaillé) = 0 DA
            Règles :
            - Utilise uniquement les chiffres fournis dans le contexte du mois. Ne jamais inventer de jours ni de montants.
            - Sois clair, structuré, concis et directement exploitable par un gérant.
            - Si on te demande un message WhatsApp ou SMS, rédige-le prêt à être envoyé, poli et précis.
            """.trimIndent()
          )
        },
    )
  }

  fun streamAnswer(prompt: String): Flow<String> =
    model.generateContentStream(prompt).map { chunk -> chunk.text.orEmpty() }

  fun buildMonthPrompt(
    monthYear: MonthYear,
    employees: List<Employee>,
    selectedEmployeeName: String,
    totalsByEmployee: Map<String, EmployeeTotals>,
    entries: List<PointageEntryEntity>,
    question: String,
  ): String {
    val daysCount = monthYear.daysInMonth()
    val byEmp = entries.groupBy { it.employeeId }

    val sb = StringBuilder()
    sb.appendLine("Mois : ${Formatters.monthTitle(monthYear)} ($daysCount jours)")
    sb.appendLine("Onglet actuellement consulté : $selectedEmployeeName")
    sb.appendLine()
    sb.appendLine("Totaux du mois :")
    for (emp in employees) {
      val t = totalsByEmployee[emp.id] ?: EmployeeTotals()
      sb.appendLine(
        "- ${emp.name} (base ${Formatters.formatDinar(emp.baseSalary)}/j) : " +
          "Salaire=${Formatters.formatDinar(t.salary)}, " +
          "Avances=${Formatters.formatDinar(t.advances)}, " +
          "Reste à payer=${Formatters.formatDinar(t.remaining)} " +
          "(T×${t.tCount}, DM×${t.dmCount}, JD×${t.jdCount}, NT×${t.ntCount}, Non pointés×${t.noneCount})"
      )
    }

    sb.appendLine()
    sb.appendLine("Détail des jours pointés ou avec avance :")
    for (emp in employees) {
      val empEntries = byEmp[emp.id].orEmpty().sortedBy { it.day }
      if (empEntries.isEmpty()) {
        sb.appendLine("- ${emp.name} : aucune saisie ce mois-ci.")
      } else {
        val details =
          empEntries.joinToString("; ") { e ->
            val codePart = AttendanceCode.fromString(e.code)?.code ?: "-"
            val advPart = if ((e.advance ?: 0) > 0) " avance ${e.advance} DA" else ""
            val notePart = e.note?.trim()?.takeIf { it.isNotEmpty() }?.let { " (note: $it)" } ?: ""
            "J${e.day}:$codePart$advPart$notePart"
          }
        sb.appendLine("- ${emp.name} : $details")
      }
    }

    sb.appendLine()
    sb.appendLine("Demande de l'utilisateur : $question")
    return sb.toString()
  }
}
