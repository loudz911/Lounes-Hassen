package com.example.model

data class Employee(
  val id: String,
  val name: String,
  val baseSalary: Int = DEFAULT_BASE_SALARY,
) {
  fun rateFor(code: AttendanceCode): Int =
    when (code) {
      AttendanceCode.T -> baseSalary
      AttendanceCode.DM -> baseSalary / 2
      AttendanceCode.JD -> (baseSalary * 3) / 2
      AttendanceCode.NT -> 0
    }

  companion object {
    const val DEFAULT_BASE_SALARY = 2000
  }
}

val DEFAULT_EMPLOYEES = listOf(
  Employee(id = "abdesalam", name = "Abdesalam", baseSalary = Employee.DEFAULT_BASE_SALARY),
  Employee(id = "marwen", name = "Marwen", baseSalary = Employee.DEFAULT_BASE_SALARY),
)
