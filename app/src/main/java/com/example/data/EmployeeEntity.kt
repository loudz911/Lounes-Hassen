package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.Employee

@Entity(tableName = "employees")
data class EmployeeEntity(
  @PrimaryKey val id: String,
  val name: String,
  val baseSalary: Int = Employee.DEFAULT_BASE_SALARY,
  val sortOrder: Int = 0,
) {
  fun toDomain(): Employee =
    Employee(
      id = id,
      name = name,
      baseSalary = baseSalary,
    )

  companion object {
    fun fromDomain(employee: Employee, sortOrder: Int = 0): EmployeeEntity =
      EmployeeEntity(
        id = employee.id,
        name = employee.name,
        baseSalary = employee.baseSalary,
        sortOrder = sortOrder,
      )
  }
}
