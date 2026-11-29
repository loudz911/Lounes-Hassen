package com.example

import com.example.data.EmployeeEntity
import com.example.model.AttendanceCode
import com.example.model.Employee
import com.example.util.Formatters
import com.example.util.MonthYear
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PointageUnitTest {
  @Test
  fun formatAdvanceBadge_matchesExpectedFormatting() {
    assertEquals("+", Formatters.formatAdvanceBadge(null))
    assertEquals("+", Formatters.formatAdvanceBadge(0))
    assertEquals("1500", Formatters.formatAdvanceBadge(1500))
    assertEquals("9999", Formatters.formatAdvanceBadge(9999))
    assertEquals("10k", Formatters.formatAdvanceBadge(10000))
    assertEquals("12,5k", Formatters.formatAdvanceBadge(12500))
  }

  @Test
  fun monthYear_handlesLeapYearsAndBoundaries() {
    assertEquals(29, MonthYear(2024, 2).daysInMonth())
    assertEquals(28, MonthYear(2026, 2).daysInMonth())
    assertEquals(31, MonthYear(2026, 12).daysInMonth())
    assertEquals(MonthYear(2027, 1), MonthYear(2026, 12).plusMonths(1))
    assertEquals(MonthYear(2026, 12), MonthYear(2027, 1).plusMonths(-1))
    assertNotNull(MonthYear.parseOrNull("2026-12"))
    assertNull(MonthYear.parseOrNull("2026-13"))
  }

  @Test
  fun employee_computesRatesFromBaseSalaryAndMapsEntity() {
    val defaultEmp = Employee(id = "abdesalam", name = "Abdesalam", baseSalary = 2000)
    assertEquals(2000, defaultEmp.rateFor(AttendanceCode.T))
    assertEquals(1000, defaultEmp.rateFor(AttendanceCode.DM))
    assertEquals(3000, defaultEmp.rateFor(AttendanceCode.JD))
    assertEquals(0, defaultEmp.rateFor(AttendanceCode.NT))

    val customEmp = Employee(id = "karim", name = "Karim", baseSalary = 3000)
    assertEquals(3000, customEmp.rateFor(AttendanceCode.T))
    assertEquals(1500, customEmp.rateFor(AttendanceCode.DM))
    assertEquals(4500, customEmp.rateFor(AttendanceCode.JD))
    assertEquals(0, customEmp.rateFor(AttendanceCode.NT))

    val entity = EmployeeEntity.fromDomain(customEmp, sortOrder = 2)
    assertEquals(customEmp, entity.toDomain())
    assertEquals(2, entity.sortOrder)
  }
}
