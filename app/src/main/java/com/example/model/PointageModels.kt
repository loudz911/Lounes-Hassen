package com.example.model

data class DayRecord(
  val day: Int,
  val dayOfWeekLabel: String,
  val longDateLabel: String,
  val isToday: Boolean,
  val code: AttendanceCode? = null,
  val advance: Int? = null,
  val note: String? = null,
)

data class EmployeeTotals(
  val tCount: Int = 0,
  val dmCount: Int = 0,
  val jdCount: Int = 0,
  val ntCount: Int = 0,
  val noneCount: Int = 0,
  val salary: Int = 0,
  val advances: Int = 0,
  val remaining: Int = 0,
)

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

enum class SaveStatus {
  IDLE,
  SAVED,
  ERROR,
}
