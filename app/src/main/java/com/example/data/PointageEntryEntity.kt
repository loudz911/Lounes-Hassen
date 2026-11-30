package com.example.data

import androidx.room.Entity

@Entity(
  tableName = "pointage_entries",
  primaryKeys = ["monthKey", "employeeId", "day"],
)
data class PointageEntryEntity(
  val monthKey: String,
  val employeeId: String,
  val day: Int,
  val code: String?,
  val advance: Int?,
  val note: String? = null,
)
