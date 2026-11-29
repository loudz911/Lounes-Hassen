package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DEFAULT_EMPLOYEES
import com.example.model.ThemeMode
import com.example.util.MonthYear
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pointageDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pointage_prefs"
)

class PointagePreferences(private val context: Context) {
  private object Keys {
    val SELECTED_MONTH = stringPreferencesKey("selected_month")
    val SELECTED_EMPLOYEE = stringPreferencesKey("selected_employee")
    val THEME_MODE = stringPreferencesKey("theme_mode")
  }

  val selectedMonthKey: Flow<String> =
    context.pointageDataStore.data.map { prefs ->
      val stored = prefs[Keys.SELECTED_MONTH]
      if (MonthYear.parseOrNull(stored) != null) stored!! else MonthYear.current().key
    }

  val selectedEmployeeId: Flow<String> =
    context.pointageDataStore.data.map { prefs ->
      prefs[Keys.SELECTED_EMPLOYEE]?.takeIf { it.isNotBlank() } ?: DEFAULT_EMPLOYEES.first().id
    }

  val themeMode: Flow<ThemeMode> =
    context.pointageDataStore.data.map { prefs ->
      runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name) }
        .getOrDefault(ThemeMode.SYSTEM)
    }

  suspend fun setSelectedMonth(monthKey: String) {
    if (MonthYear.parseOrNull(monthKey) == null) return
    context.pointageDataStore.edit { prefs -> prefs[Keys.SELECTED_MONTH] = monthKey }
  }

  suspend fun setSelectedEmployee(employeeId: String) {
    if (employeeId.isBlank()) return
    context.pointageDataStore.edit { prefs -> prefs[Keys.SELECTED_EMPLOYEE] = employeeId }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.pointageDataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.name }
  }
}
