package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.PointageDatabase
import com.example.data.PointagePreferences
import com.example.data.PointageRepository
import com.example.model.ThemeMode
import com.example.ui.PointageScreen
import com.example.ui.PointageUiState
import com.example.ui.PointageViewModel
import com.example.ui.theme.PointageTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase operations.
    configureAppCheck(this, intent)

    enableEdgeToEdge()

    val database = PointageDatabase.getInstance(applicationContext)
    val preferences = PointagePreferences(applicationContext)
    val repository = PointageRepository(database.pointageDao(), database.employeeDao(), preferences)
    val factory = PointageViewModel.Factory(application, repository)

    setContent {
      val viewModel: PointageViewModel = viewModel(factory = factory)
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      val darkTheme =
        when ((uiState as? PointageUiState.Ready)?.themeMode ?: ThemeMode.SYSTEM) {
          ThemeMode.SYSTEM -> isSystemInDarkTheme()
          ThemeMode.LIGHT -> false
          ThemeMode.DARK -> true
        }

      PointageTheme(darkTheme = darkTheme) {
        PointageScreen(uiState = uiState, viewModel = viewModel)
      }
    }
  }
}
