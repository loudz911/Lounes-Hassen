package com.example.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

object Formatters {
  val MONTHS_FR = listOf(
    "Janvier",
    "Février",
    "Mars",
    "Avril",
    "Mai",
    "Juin",
    "Juillet",
    "Août",
    "Septembre",
    "Octobre",
    "Novembre",
    "Décembre",
  )

  val DAYS_FR = listOf("Dim", "Lun", "Mar", "Mer", "Jeu", "Ven", "Sam")

  private val frenchIntFormat: NumberFormat
    get() = NumberFormat.getIntegerInstance(Locale.FRANCE)

  fun formatInt(value: Int): String = frenchIntFormat.format(value)

  fun formatDinar(value: Int): String = "${formatInt(value)}\u00A0DA"

  fun formatAdvanceBadge(value: Int?): String {
    if (value == null || value <= 0) return "+"
    if (value < 10_000) return value.toString()
    val tenths = (value / 100.0).roundToInt() / 10.0
    val formatted = if (tenths % 1.0 == 0.0) {
      tenths.toInt().toString()
    } else {
      tenths.toString().replace('.', ',')
    }
    return "${formatted}k"
  }

  fun monthTitle(monthYear: MonthYear): String {
    val name = MONTHS_FR.getOrElse(monthYear.month - 1) { "" }
    return "$name ${monthYear.year}"
  }

  fun longDayLabel(day: Int, monthYear: MonthYear): String {
    val monthName = MONTHS_FR.getOrElse(monthYear.month - 1) { "" }.lowercase(Locale.FRANCE)
    return "$day $monthName"
  }
}
