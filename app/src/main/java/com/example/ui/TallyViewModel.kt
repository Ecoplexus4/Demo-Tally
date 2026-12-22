package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgeBracket
import com.example.data.BracketTally
import com.example.data.DemographicSummary
import com.example.data.Gender
import com.example.data.LogEntry
import com.example.data.LogSource
import com.example.data.TallyDatabase
import com.example.data.TallyRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DashboardMode { BOTH, MALE, FEMALE }

enum class LogFilter { ALL, MALE, FEMALE, MANUAL }

enum class AdjustTab { ADD, REMOVE, SET }

data class AdjustTarget(
  val gender: Gender,
  val bracket: AgeBracket,
  val currentCount: Int,
  val initialTab: AdjustTab = AdjustTab.ADD,
)

data class TallyUiState(
  val isLoading: Boolean = true,
  val counts: List<BracketTally> = emptyList(),
  val maleCounts: List<BracketTally> = emptyList(),
  val femaleCounts: List<BracketTally> = emptyList(),
  val summary: DemographicSummary = DemographicSummary(),
  val logs: List<LogEntry> = emptyList(),
  val filteredLogs: List<LogEntry> = emptyList(),
  val dashboardMode: DashboardMode = DashboardMode.BOTH,
  val logFilter: LogFilter = LogFilter.ALL,
  val canUndoLast: Boolean = false,
  val adjustTarget: AdjustTarget? = null,
  val showResetAllDialog: Boolean = false,
  val showClearLogDialog: Boolean = false,
)

sealed interface TallyFeedback {
  data class Message(val text: String, val undoLogId: Long? = null) : TallyFeedback
}

private data class LocalUiControls(
  val dashboardMode: DashboardMode = DashboardMode.BOTH,
  val logFilter: LogFilter = LogFilter.ALL,
  val adjustTarget: AdjustTarget? = null,
  val showResetAllDialog: Boolean = false,
  val showClearLogDialog: Boolean = false,
)

class TallyViewModel(
  application: Application,
) : AndroidViewModel(application) {

  private val repository: TallyRepository = TallyRepository(
    TallyDatabase.getInstance(application).tallyDao()
  )

  private val controls = MutableStateFlow(LocalUiControls())

  private val _feedback = MutableSharedFlow<TallyFeedback>()
  val feedback: SharedFlow<TallyFeedback> = _feedback.asSharedFlow()

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
  }

  val uiState: StateFlow<TallyUiState> = combine(
    repository.counts,
    repository.logs,
    controls,
  ) { counts, logs, ui ->
    val isLoading = counts.isEmpty()
    val summary = TallyRepository.buildSummary(counts)
    val maleList = counts.filter { it.gender == Gender.MALE }.sortedBy { it.bracket.sortOrder }
    val femaleList = counts.filter { it.gender == Gender.FEMALE }.sortedBy { it.bracket.sortOrder }
    val filtered = when (ui.logFilter) {
      LogFilter.ALL -> logs
      LogFilter.MALE -> logs.filter { it.gender == Gender.MALE }
      LogFilter.FEMALE -> logs.filter { it.gender == Gender.FEMALE }
      LogFilter.MANUAL -> logs.filter { it.source.isManual }
    }
    val refreshedTarget = ui.adjustTarget?.let { target ->
      val latestCount = counts.firstOrNull {
        it.gender == target.gender && it.bracket == target.bracket
      }?.count ?: target.currentCount
      target.copy(currentCount = latestCount)
    }

    TallyUiState(
      isLoading = isLoading,
      counts = counts,
      maleCounts = maleList,
      femaleCounts = femaleList,
      summary = summary,
      logs = logs,
      filteredLogs = filtered,
      dashboardMode = ui.dashboardMode,
      logFilter = ui.logFilter,
      canUndoLast = logs.firstOrNull()?.canUndo == true,
      adjustTarget = refreshedTarget,
      showResetAllDialog = ui.showResetAllDialog,
      showClearLogDialog = ui.showClearLogDialog,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = TallyUiState(),
  )

  fun setDashboardMode(mode: DashboardMode) {
    controls.update { it.copy(dashboardMode = mode) }
  }

  fun setLogFilter(filter: LogFilter) {
    controls.update { it.copy(logFilter = filter) }
  }

  fun increment(gender: Gender, bracket: AgeBracket) {
    viewModelScope.launch {
      repository.adjustByDelta(gender, bracket, delta = 1, source = LogSource.TAP)
    }
  }

  fun decrement(gender: Gender, bracket: AgeBracket) {
    viewModelScope.launch {
      repository.adjustByDelta(gender, bracket, delta = -1, source = LogSource.TAP)
    }
  }

  fun openAdjustSheet(gender: Gender, bracket: AgeBracket, currentCount: Int) {
    controls.update {
      it.copy(
        adjustTarget = AdjustTarget(
          gender = gender,
          bracket = bracket,
          currentCount = currentCount,
        )
      )
    }
  }

  fun dismissAdjustSheet() {
    controls.update { it.copy(adjustTarget = null) }
  }

  fun applyQuickDelta(gender: Gender, bracket: AgeBracket, delta: Int) {
    viewModelScope.launch {
      val source = if (delta >= 0) LogSource.MANUAL_ADD else LogSource.MANUAL_REMOVE
      val note = if (delta >= 0) "Quick +$delta" else "Quick $delta"
      val newCount = repository.adjustByDelta(gender, bracket, delta, source, note)
      if (newCount != null) {
        _feedback.emit(
          TallyFeedback.Message("${gender.label} ${bracket.label} updated to $newCount")
        )
      }
    }
  }

  fun applyManualAdjustment(
    gender: Gender,
    bracket: AgeBracket,
    tab: AdjustTab,
    value: Int,
    note: String,
  ) {
    viewModelScope.launch {
      val newCount = when (tab) {
        AdjustTab.ADD -> repository.adjustByDelta(
          gender = gender,
          bracket = bracket,
          delta = value,
          source = LogSource.MANUAL_ADD,
          note = note,
        )
        AdjustTab.REMOVE -> repository.adjustByDelta(
          gender = gender,
          bracket = bracket,
          delta = -value,
          source = LogSource.MANUAL_REMOVE,
          note = note,
        )
        AdjustTab.SET -> repository.setExact(
          gender = gender,
          bracket = bracket,
          exactCount = value,
          source = LogSource.SET_EXACT,
          note = note,
        )
      }
      controls.update { it.copy(adjustTarget = null) }
      if (newCount != null) {
        _feedback.emit(
          TallyFeedback.Message("${gender.label} ${bracket.label} updated to $newCount")
        )
      }
    }
  }

  fun resetBracket(gender: Gender, bracket: AgeBracket) {
    viewModelScope.launch {
      repository.resetBracket(gender, bracket)
      controls.update { it.copy(adjustTarget = null) }
      _feedback.emit(TallyFeedback.Message("${gender.label} ${bracket.label} reset to 0"))
    }
  }

  fun undoLast() {
    viewModelScope.launch {
      val undone = repository.undoLatest()
      if (undone != null && undone.gender != null && undone.bracket != null) {
        val sign = if (undone.delta >= 0) "+${undone.delta}" else "${undone.delta}"
        _feedback.emit(
          TallyFeedback.Message("Undid ${undone.gender.label} ${undone.bracket.label} ($sign)")
        )
      }
    }
  }

  fun undoLogEntry(logId: Long) {
    viewModelScope.launch {
      val undone = repository.undoLog(logId)
      if (undone != null && undone.gender != null && undone.bracket != null) {
        val sign = if (undone.delta >= 0) "+${undone.delta}" else "${undone.delta}"
        _feedback.emit(
          TallyFeedback.Message("Undid ${undone.gender.label} ${undone.bracket.label} ($sign)")
        )
      }
    }
  }

  fun requestResetAll() {
    controls.update { it.copy(showResetAllDialog = true) }
  }

  fun dismissResetAll() {
    controls.update { it.copy(showResetAllDialog = false) }
  }

  fun confirmResetAll() {
    viewModelScope.launch {
      val previousTotal = repository.resetAll()
      controls.update { it.copy(showResetAllDialog = false) }
      if (previousTotal > 0) {
        _feedback.emit(TallyFeedback.Message("All counts reset to 0 (was $previousTotal)"))
      }
    }
  }

  fun requestClearLog() {
    controls.update { it.copy(showClearLogDialog = true) }
  }

  fun dismissClearLog() {
    controls.update { it.copy(showClearLogDialog = false) }
  }

  fun confirmClearLog() {
    viewModelScope.launch {
      repository.clearLogs()
      controls.update { it.copy(showClearLogDialog = false) }
      _feedback.emit(TallyFeedback.Message("Adjustment log cleared"))
    }
  }

  fun buildShareText(): String = TallyRepository.formatShareText(uiState.value.summary)
}
