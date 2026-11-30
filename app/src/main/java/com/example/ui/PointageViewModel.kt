package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ai.PointageAiService
import com.example.data.PointageEntryEntity
import com.example.data.PointageRepository
import com.example.model.AttendanceCode
import com.example.model.DEFAULT_EMPLOYEES
import com.example.model.DayRecord
import com.example.model.Employee
import com.example.model.EmployeeTotals
import com.example.model.SaveStatus
import com.example.model.ThemeMode
import com.example.util.Formatters
import com.example.util.MonthYear
import java.util.Calendar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "PointageViewModel"

enum class DayPanelKind {
  ADVANCE,
  NOTE,
}

data class DayPanelState(
  val day: Int,
  val kind: DayPanelKind,
)

sealed interface AiAssistantState {
  data object Idle : AiAssistantState
  data object Loading : AiAssistantState
  data class Streaming(val text: String) : AiAssistantState
  data class Success(val text: String) : AiAssistantState
  data class Error(val message: String) : AiAssistantState
}

sealed interface PointageUiState {
  data object Loading : PointageUiState

  data class Ready(
    val monthYear: MonthYear,
    val selectedEmployeeId: String,
    val employees: List<Employee>,
    val totalsByEmployee: Map<String, EmployeeTotals>,
    val dayRecords: List<DayRecord>,
    val openDayPanel: DayPanelState?,
    val saveStatus: SaveStatus,
    val themeMode: ThemeMode,
  ) : PointageUiState {
    val selectedEmployee: Employee
      get() = employees.firstOrNull { it.id == selectedEmployeeId } ?: employees.first()

    val selectedTotals: EmployeeTotals
      get() = totalsByEmployee[selectedEmployee.id] ?: EmployeeTotals()
  }
}

sealed interface PointageEvent {
  data class ShowMessage(val messageResId: Int) : PointageEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class PointageViewModel(
  application: Application,
  private val repository: PointageRepository,
  private val aiService: PointageAiService = PointageAiService(),
) : AndroidViewModel(application) {

  private val openDayPanel = MutableStateFlow<DayPanelState?>(null)
  private val saveStatus = MutableStateFlow(SaveStatus.IDLE)
  private val latestEntries = MutableStateFlow<List<PointageEntryEntity>>(emptyList())

  private val _aiState = MutableStateFlow<AiAssistantState>(AiAssistantState.Idle)
  val aiState: StateFlow<AiAssistantState> = _aiState.asStateFlow()

  private var aiJob: Job? = null

  private val _events = MutableSharedFlow<PointageEvent>()
  val events: SharedFlow<PointageEvent> = _events.asSharedFlow()

  init {
    viewModelScope.launch {
      repository.ensureDefaultEmployeesSeeded()
    }
  }

  private val monthEntriesFlow =
    repository.selectedMonthKey.flatMapLatest { monthKey ->
      repository.observeMonthEntries(monthKey)
    }

  val uiState: StateFlow<PointageUiState> =
    combine(
        repository.selectedMonthKey,
        repository.selectedEmployeeId,
        repository.themeMode,
        repository.employees,
        monthEntriesFlow,
        openDayPanel,
        saveStatus,
      ) { values ->
        val monthKey = values[0] as String
        val empId = values[1] as String
        val theme = values[2] as ThemeMode
        @Suppress("UNCHECKED_CAST")
        val employees = values[3] as List<Employee>
        @Suppress("UNCHECKED_CAST")
        val entries = values[4] as List<PointageEntryEntity>
        val panel = values[5] as DayPanelState?
        val status = values[6] as SaveStatus

        latestEntries.value = entries
        val monthYear = MonthYear.parseOrNull(monthKey) ?: MonthYear.current()
        buildReadyState(
          monthYear = monthYear,
          selectedEmployeeId = empId,
          employees = employees.ifEmpty { DEFAULT_EMPLOYEES },
          entries = entries,
          openDayPanel = panel,
          saveStatus = status,
          themeMode = theme,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PointageUiState.Loading,
      )

  fun shiftMonth(delta: Int) {
    val current = (uiState.value as? PointageUiState.Ready)?.monthYear ?: MonthYear.current()
    val next = current.plusMonths(delta)
    openDayPanel.value = null
    saveStatus.value = SaveStatus.IDLE
    aiJob?.cancel()
    _aiState.value = AiAssistantState.Idle
    viewModelScope.launch {
      repository.setSelectedMonth(next.key)
    }
  }

  fun selectEmployee(employeeId: String) {
    openDayPanel.value = null
    viewModelScope.launch {
      repository.setSelectedEmployee(employeeId)
    }
  }

  fun cycleThemeMode() {
    val current = (uiState.value as? PointageUiState.Ready)?.themeMode ?: ThemeMode.SYSTEM
    val next =
      when (current) {
        ThemeMode.SYSTEM -> ThemeMode.LIGHT
        ThemeMode.LIGHT -> ThemeMode.DARK
        ThemeMode.DARK -> ThemeMode.SYSTEM
      }
    viewModelScope.launch {
      repository.setThemeMode(next)
    }
  }

  fun toggleCode(day: Int, code: AttendanceCode) {
    val state = uiState.value as? PointageUiState.Ready ?: return
    val currentRecord = state.dayRecords.firstOrNull { it.day == day } ?: return
    val newCode = if (currentRecord.code == code) null else code

    viewModelScope.launch {
      runCatching {
        repository.saveEntry(
          monthKey = state.monthYear.key,
          employeeId = state.selectedEmployee.id,
          day = day,
          code = newCode,
          advance = currentRecord.advance,
          note = currentRecord.note,
        )
      }.onSuccess {
        saveStatus.value = SaveStatus.SAVED
      }.onFailure {
        saveStatus.value = SaveStatus.ERROR
      }
    }
  }

  fun toggleAdvancePanel(day: Int) {
    val current = openDayPanel.value
    openDayPanel.value =
      if (current?.day == day && current.kind == DayPanelKind.ADVANCE) null
      else DayPanelState(day = day, kind = DayPanelKind.ADVANCE)
  }

  fun toggleNotePanel(day: Int) {
    val current = openDayPanel.value
    openDayPanel.value =
      if (current?.day == day && current.kind == DayPanelKind.NOTE) null
      else DayPanelState(day = day, kind = DayPanelKind.NOTE)
  }

  fun saveAdvance(day: Int, rawInput: String) {
    val state = uiState.value as? PointageUiState.Ready ?: return
    val currentRecord = state.dayRecords.firstOrNull { it.day == day } ?: return
    val digits = rawInput.filter { it.isDigit() }
    val parsed = digits.toIntOrNull()?.takeIf { it > 0 }

    openDayPanel.value = null
    viewModelScope.launch {
      runCatching {
        repository.saveEntry(
          monthKey = state.monthYear.key,
          employeeId = state.selectedEmployee.id,
          day = day,
          code = currentRecord.code,
          advance = parsed,
          note = currentRecord.note,
        )
      }.onSuccess {
        saveStatus.value = SaveStatus.SAVED
      }.onFailure {
        saveStatus.value = SaveStatus.ERROR
      }
    }
  }

  fun clearAdvance(day: Int) {
    saveAdvance(day, "")
  }

  fun saveNote(day: Int, rawNote: String) {
    val state = uiState.value as? PointageUiState.Ready ?: return
    val currentRecord = state.dayRecords.firstOrNull { it.day == day } ?: return
    val cleanNote = rawNote.trim().takeIf { it.isNotEmpty() }

    openDayPanel.value = null
    viewModelScope.launch {
      runCatching {
        repository.saveEntry(
          monthKey = state.monthYear.key,
          employeeId = state.selectedEmployee.id,
          day = day,
          code = currentRecord.code,
          advance = currentRecord.advance,
          note = cleanNote,
        )
      }.onSuccess {
        saveStatus.value = SaveStatus.SAVED
      }.onFailure {
        saveStatus.value = SaveStatus.ERROR
      }
    }
  }

  fun clearNote(day: Int) {
    saveNote(day, "")
  }

  fun askAi(question: String) {
    val state = uiState.value as? PointageUiState.Ready ?: return
    val trimmed = question.trim()
    if (trimmed.isEmpty()) return

    val prompt =
      aiService.buildMonthPrompt(
        monthYear = state.monthYear,
        employees = state.employees,
        selectedEmployeeName = state.selectedEmployee.name,
        totalsByEmployee = state.totalsByEmployee,
        entries = latestEntries.value,
        question = trimmed,
      )

    aiJob?.cancel()
    aiJob =
      viewModelScope.launch {
        _aiState.value = AiAssistantState.Loading
        val accumulated = StringBuilder()
        try {
          withTimeout(60_000L) {
            aiService.streamAnswer(prompt).collect { chunk ->
              if (chunk.isNotEmpty()) {
                accumulated.append(chunk)
                _aiState.value = AiAssistantState.Streaming(accumulated.toString())
              }
            }
          }
          if (accumulated.isNotBlank()) {
            _aiState.value = AiAssistantState.Success(accumulated.toString())
          } else {
            _aiState.value =
              AiAssistantState.Error(getApplication<Application>().getString(R.string.ai_error_empty))
          }
        } catch (e: TimeoutCancellationException) {
          Log.e(TAG, "Firebase AI generation timed out", e)
          _aiState.value =
            AiAssistantState.Error(getApplication<Application>().getString(R.string.ai_error_timeout))
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.e(TAG, "Firebase AI generation failed", e)
          _aiState.value =
            AiAssistantState.Error(
              e.localizedMessage
                ?: getApplication<Application>().getString(R.string.ai_error_generic)
            )
        }
      }
  }

  fun addEmployee(name: String, rawBaseSalary: String) {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) return
    val baseSalary = rawBaseSalary.filter { it.isDigit() }.toIntOrNull() ?: Employee.DEFAULT_BASE_SALARY
    viewModelScope.launch {
      runCatching {
        repository.addEmployee(cleanName, baseSalary)
      }.onSuccess {
        saveStatus.value = SaveStatus.SAVED
        _events.emit(PointageEvent.ShowMessage(R.string.employee_added_msg))
      }.onFailure {
        saveStatus.value = SaveStatus.ERROR
      }
    }
  }

  fun updateEmployee(id: String, name: String, rawBaseSalary: String) {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) return
    val baseSalary = rawBaseSalary.filter { it.isDigit() }.toIntOrNull() ?: Employee.DEFAULT_BASE_SALARY
    viewModelScope.launch {
      runCatching {
        repository.updateEmployee(id, cleanName, baseSalary)
      }.onSuccess {
        saveStatus.value = SaveStatus.SAVED
        _events.emit(PointageEvent.ShowMessage(R.string.employee_updated_msg))
      }.onFailure {
        saveStatus.value = SaveStatus.ERROR
      }
    }
  }

  fun deleteEmployee(id: String) {
    viewModelScope.launch {
      runCatching {
        repository.deleteEmployee(id)
      }.onSuccess { deleted ->
        if (deleted) {
          saveStatus.value = SaveStatus.SAVED
          _events.emit(PointageEvent.ShowMessage(R.string.employee_deleted_msg))
        } else {
          _events.emit(PointageEvent.ShowMessage(R.string.employee_min_one_msg))
        }
      }.onFailure {
        saveStatus.value = SaveStatus.ERROR
      }
    }
  }

  fun notifyAiCopied() {
    viewModelScope.launch {
      _events.emit(PointageEvent.ShowMessage(R.string.ai_copied_message))
    }
  }

  suspend fun buildBackupJson(): String = repository.exportBackupJson()

  fun notifyExportResult(success: Boolean) {
    viewModelScope.launch {
      _events.emit(
        PointageEvent.ShowMessage(
          if (success) R.string.export_success else R.string.export_error
        )
      )
    }
  }

  fun importBackupJson(rawJson: String) {
    viewModelScope.launch {
      runCatching {
        repository.importBackupJson(rawJson)
      }.onSuccess {
        openDayPanel.value = null
        saveStatus.value = SaveStatus.SAVED
        aiJob?.cancel()
        _aiState.value = AiAssistantState.Idle
        _events.emit(PointageEvent.ShowMessage(R.string.import_success))
      }.onFailure {
        _events.emit(PointageEvent.ShowMessage(R.string.import_error))
      }
    }
  }

  private fun buildReadyState(
    monthYear: MonthYear,
    selectedEmployeeId: String,
    employees: List<Employee>,
    entries: List<PointageEntryEntity>,
    openDayPanel: DayPanelState?,
    saveStatus: SaveStatus,
    themeMode: ThemeMode,
  ): PointageUiState.Ready {
    val daysCount = monthYear.daysInMonth()
    val byEmployeeAndDay =
      entries.groupBy { it.employeeId }.mapValues { (_, list) -> list.associateBy { it.day } }

    val totalsMap =
      employees.associate { emp ->
        val empDays = byEmployeeAndDay[emp.id].orEmpty()
        var tCount = 0
        var dmCount = 0
        var jdCount = 0
        var ntCount = 0
        var noneCount = 0
        var salary = 0
        var advances = 0

        for (d in 1..daysCount) {
          val entry = empDays[d]
          val code = AttendanceCode.fromString(entry?.code)
          when (code) {
            AttendanceCode.T -> {
              tCount++
              salary += emp.rateFor(code)
            }
            AttendanceCode.DM -> {
              dmCount++
              salary += emp.rateFor(code)
            }
            AttendanceCode.JD -> {
              jdCount++
              salary += emp.rateFor(code)
            }
            AttendanceCode.NT -> {
              ntCount++
            }
            null -> noneCount++
          }
          val adv = entry?.advance
          if (adv != null && adv > 0) {
            advances += adv
          }
        }
        emp.id to
          EmployeeTotals(
            tCount = tCount,
            dmCount = dmCount,
            jdCount = jdCount,
            ntCount = ntCount,
            noneCount = noneCount,
            salary = salary,
            advances = advances,
            remaining = salary - advances,
          )
      }

    val now = Calendar.getInstance()
    val todayDay =
      if (
        now.get(Calendar.YEAR) == monthYear.year &&
          (now.get(Calendar.MONTH) + 1) == monthYear.month
      ) {
        now.get(Calendar.DAY_OF_MONTH)
      } else {
        -1
      }

    val resolvedEmpId =
      if (employees.any { it.id == selectedEmployeeId }) selectedEmployeeId
      else employees.first().id
    val activeEmpDays = byEmployeeAndDay[resolvedEmpId].orEmpty()
    val dayRecords =
      (1..daysCount).map { day ->
        val entry = activeEmpDays[day]
        val dowIdx = monthYear.dayOfWeekIndex(day)
        DayRecord(
          day = day,
          dayOfWeekLabel = Formatters.DAYS_FR.getOrElse(dowIdx) { "" },
          longDateLabel = Formatters.longDayLabel(day, monthYear),
          isToday = day == todayDay,
          code = AttendanceCode.fromString(entry?.code),
          advance = entry?.advance?.takeIf { it > 0 },
          note = entry?.note?.trim()?.takeIf { it.isNotEmpty() },
        )
      }

    return PointageUiState.Ready(
      monthYear = monthYear,
      selectedEmployeeId = resolvedEmpId,
      employees = employees,
      totalsByEmployee = totalsMap,
      dayRecords = dayRecords,
      openDayPanel = openDayPanel,
      saveStatus = saveStatus,
      themeMode = themeMode,
    )
  }

  class Factory(
    private val application: Application,
    private val repository: PointageRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return PointageViewModel(application, repository) as T
    }
  }
}
