package com.example.model

enum class AttendanceCode(
  val code: String,
  val rate: Int,
  val label: String,
) {
  T("T", 2000, "Journée"),
  DM("DM", 1000, "Demi-journée"),
  JD("JD", 3000, "Journée et demie"),
  NT("NT", 0, "Non travaillé");

  companion object {
    fun fromString(value: String?): AttendanceCode? =
      entries.firstOrNull { it.code == value }
  }
}
