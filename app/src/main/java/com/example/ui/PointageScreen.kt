package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AiAssistantSheet
import com.example.ui.components.DayRowItem
import com.example.ui.components.HeaderSection
import com.example.ui.components.ManageEmployeesSheet
import com.example.ui.components.RecapSection
import com.example.ui.components.SummaryCard
import com.example.ui.theme.PointageTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PointageScreen(
  uiState: PointageUiState,
  viewModel: PointageViewModel,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val aiState by viewModel.aiState.collectAsStateWithLifecycle()
  var showAiSheet by rememberSaveable { mutableStateOf(false) }
  var showManageEmployeesSheet by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        is PointageEvent.ShowMessage -> {
          snackbarHostState.showSnackbar(context.getString(event.messageResId))
        }
      }
    }
  }

  val exportLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
      if (uri == null) return@rememberLauncherForActivityResult
      scope.launch {
        val success =
          runCatching {
            val json = viewModel.buildBackupJson()
            withContext(Dispatchers.IO) {
              context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
              } ?: error("Cannot open output stream")
            }
          }.isSuccess
        viewModel.notifyExportResult(success)
      }
    }

  val importLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
      if (uri == null) return@rememberLauncherForActivityResult
      scope.launch {
        val rawText =
          runCatching {
            withContext(Dispatchers.IO) {
              context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
              } ?: error("Cannot open input stream")
            }
          }.getOrNull()
        if (rawText != null) {
          viewModel.importBackupJson(rawText)
        } else {
          viewModel.importBackupJson("")
        }
      }
    }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding(),
      )
    },
  ) { innerPadding ->
    when (uiState) {
      PointageUiState.Loading -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      }

      is PointageUiState.Ready -> {
        val ext = PointageTheme.extendedColors
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .imePadding(),
        ) {
          HeaderSection(
            monthYear = uiState.monthYear,
            employees = uiState.employees,
            selectedEmployeeId = uiState.selectedEmployee.id,
            totalsByEmployee = uiState.totalsByEmployee,
            saveStatus = uiState.saveStatus,
            themeMode = uiState.themeMode,
            onPrevMonth = { viewModel.shiftMonth(-1) },
            onNextMonth = { viewModel.shiftMonth(1) },
            onSelectEmployee = { viewModel.selectEmployee(it) },
            onCycleTheme = { viewModel.cycleThemeMode() },
            onManageEmployees = { showManageEmployeesSheet = true },
          )

          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
          ) {
            LazyColumn(
              modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .navigationBarsPadding(),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 40.dp),
            ) {
              item(key = "summary") {
                SummaryCard(
                  employee = uiState.selectedEmployee,
                  totals = uiState.selectedTotals,
                  onOpenAiAssistant = { showAiSheet = true },
                )
              }

              item(key = "header_daily") {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                  text = stringResource(R.string.section_daily).uppercase(),
                  style = MaterialTheme.typography.titleSmall,
                  color = ext.muted,
                  modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp),
                )
              }

              items(
                items = uiState.dayRecords,
                key = { "${uiState.monthYear.key}_${uiState.selectedEmployee.id}_${it.day}" },
              ) { record ->
                val panelKind =
                  if (uiState.openDayPanel?.day == record.day) uiState.openDayPanel.kind else null
                DayRowItem(
                  record = record,
                  openPanelKind = panelKind,
                  onToggleCode = { code -> viewModel.toggleCode(record.day, code) },
                  onToggleAdvancePanel = { viewModel.toggleAdvancePanel(record.day) },
                  onSaveAdvance = { raw -> viewModel.saveAdvance(record.day, raw) },
                  onClearAdvance = { viewModel.clearAdvance(record.day) },
                  onToggleNotePanel = { viewModel.toggleNotePanel(record.day) },
                  onSaveNote = { raw -> viewModel.saveNote(record.day, raw) },
                  onClearNote = { viewModel.clearNote(record.day) },
                )
              }

              item(key = "header_recap") {
                Spacer(modifier = Modifier.height(24.dp))
                val recapTitle =
                  if (uiState.employees.size == 2) stringResource(R.string.section_recap)
                  else stringResource(R.string.section_recap_all)
                Text(
                  text = recapTitle.uppercase(),
                  style = MaterialTheme.typography.titleSmall,
                  color = ext.muted,
                  modifier = Modifier.padding(horizontal = 2.dp, vertical = 6.dp),
                )
              }

              item(key = "recap") {
                RecapSection(
                  employees = uiState.employees,
                  totalsByEmployee = uiState.totalsByEmployee,
                  onExportClick = {
                    exportLauncher.launch("pointage_backup_${uiState.monthYear.key}.json")
                  },
                  onImportClick = {
                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                  },
                )
              }
            }
          }
        }

        if (showAiSheet) {
          AiAssistantSheet(
            aiState = aiState,
            selectedEmployeeName = uiState.selectedEmployee.name,
            onAskQuestion = { viewModel.askAi(it) },
            onCopied = { viewModel.notifyAiCopied() },
            onDismiss = { showAiSheet = false },
          )
        }

        if (showManageEmployeesSheet) {
          ManageEmployeesSheet(
            employees = uiState.employees,
            onAddEmployee = { name, salary -> viewModel.addEmployee(name, salary) },
            onUpdateEmployee = { id, name, salary -> viewModel.updateEmployee(id, name, salary) },
            onDeleteEmployee = { id -> viewModel.deleteEmployee(id) },
            onDismiss = { showManageEmployeesSheet = false },
          )
        }
      }
    }
  }
}
