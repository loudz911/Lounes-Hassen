package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PointageDao {
  @Query("SELECT * FROM pointage_entries WHERE monthKey = :monthKey ORDER BY day ASC")
  fun observeMonthEntries(monthKey: String): Flow<List<PointageEntryEntity>>

  @Query("SELECT * FROM pointage_entries")
  suspend fun getAllEntries(): List<PointageEntryEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertEntry(entry: PointageEntryEntity)

  @Query(
    "DELETE FROM pointage_entries WHERE monthKey = :monthKey AND employeeId = :employeeId AND day = :day"
  )
  suspend fun deleteEntry(monthKey: String, employeeId: String, day: Int)

  @Query("DELETE FROM pointage_entries WHERE employeeId = :employeeId")
  suspend fun deleteEntriesForEmployee(employeeId: String)

  @Query("DELETE FROM pointage_entries")
  suspend fun deleteAllEntries()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(entries: List<PointageEntryEntity>)

  @Transaction
  suspend fun replaceAll(entries: List<PointageEntryEntity>) {
    deleteAllEntries()
    if (entries.isNotEmpty()) {
      insertAll(entries)
    }
  }
}
