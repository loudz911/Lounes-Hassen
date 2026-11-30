package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.DEFAULT_EMPLOYEES

@Database(
  entities = [PointageEntryEntity::class, EmployeeEntity::class],
  version = 3,
  exportSchema = false,
)
abstract class PointageDatabase : RoomDatabase() {
  abstract fun pointageDao(): PointageDao
  abstract fun employeeDao(): EmployeeDao

  companion object {
    @Volatile private var INSTANCE: PointageDatabase? = null

    private val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `employees` (
              `id` TEXT NOT NULL,
              `name` TEXT NOT NULL,
              `baseSalary` INTEGER NOT NULL,
              `sortOrder` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """.trimIndent()
          )
          seedDefaultEmployees(db)
        }
      }

    private val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE `pointage_entries` ADD COLUMN `note` TEXT")
        }
      }

    private fun seedDefaultEmployees(db: SupportSQLiteDatabase) {
      DEFAULT_EMPLOYEES.forEachIndexed { index, emp ->
        db.execSQL(
          "INSERT OR IGNORE INTO employees (id, name, baseSalary, sortOrder) VALUES (?, ?, ?, ?)",
          arrayOf<Any>(emp.id, emp.name, emp.baseSalary, index),
        )
      }
    }

    fun getInstance(context: Context): PointageDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          PointageDatabase::class.java,
          "pointage.db",
        )
          .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
          .addCallback(
            object : Callback() {
              override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                seedDefaultEmployees(db)
              }
            }
          )
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
