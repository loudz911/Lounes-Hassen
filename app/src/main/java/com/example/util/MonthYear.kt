package com.example.util

import java.util.Calendar
import java.util.GregorianCalendar

data class MonthYear(
  val year: Int,
  val month: Int, // 1..12
) {
  val key: String
    get() = "%04d-%02d".format(year, month)

  fun daysInMonth(): Int {
    val cal = GregorianCalendar(year, month - 1, 1)
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
  }

  fun dayOfWeekIndex(day: Int): Int {
    val cal = GregorianCalendar(year, month - 1, day)
    // Calendar.SUNDAY == 1 .. Calendar.SATURDAY == 7 -> 0..6
    return cal.get(Calendar.DAY_OF_WEEK) - 1
  }

  fun plusMonths(delta: Int): MonthYear {
    val cal = GregorianCalendar(year, month - 1, 1)
    cal.add(Calendar.MONTH, delta)
    return MonthYear(
      year = cal.get(Calendar.YEAR),
      month = cal.get(Calendar.MONTH) + 1,
    )
  }

  companion object {
    private val KEY_REGEX = Regex("^\\d{4}-(0[1-9]|1[0-2])$")

    fun current(): MonthYear {
      val cal = Calendar.getInstance()
      return MonthYear(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
      )
    }

    fun parseOrNull(raw: String?): MonthYear? {
      if (raw == null || !KEY_REGEX.matches(raw)) return null
      val parts = raw.split("-")
      return MonthYear(year = parts[0].toInt(), month = parts[1].toInt())
    }
  }
}
