package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {
  @Query("SELECT * FROM employees ORDER BY sortOrder ASC, name ASC")
  fun observeAllEmployees(): Flow<List<EmployeeEntity>>

  @Query("SELECT * FROM employees ORDER BY sortOrder ASC, name ASC")
  suspend fun getAllEmployees(): List<EmployeeEntity>

  @Query("SELECT * FROM employees WHERE id = :id LIMIT 1")
  suspend fun getEmployeeById(id: String): EmployeeEntity?

  @Query("SELECT MAX(sortOrder) FROM employees")
  suspend fun getMaxSortOrder(): Int?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertEmployee(employee: EmployeeEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAllIfAbsent(employees: List<EmployeeEntity>)

  @Query("DELETE FROM employees WHERE id = :id")
  suspend fun deleteEmployeeById(id: String)

  @Query("DELETE FROM employees")
  suspend fun deleteAllEmployees()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(employees: List<EmployeeEntity>)

  @Transaction
  suspend fun replaceAll(employees: List<EmployeeEntity>) {
    deleteAllEmployees()
    if (employees.isNotEmpty()) {
      insertAll(employees)
    }
  }
}
