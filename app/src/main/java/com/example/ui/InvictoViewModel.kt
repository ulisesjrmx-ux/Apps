package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ShieldRepository
import com.example.data.local.BlockedAttemptEntity
import com.example.data.local.BlockedRuleEntity
import com.example.data.local.DayRecordEntity
import com.example.data.local.DayRecordStatus
import com.example.data.local.InvictoDatabase
import com.example.data.local.RuleType
import com.example.data.local.ShieldConfigEntity
import com.example.service.AccessibilityHelper
import com.example.util.DateUtils
import com.example.util.StreakBreakdown
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MilestoneSpec(
    val days: Int,
    val title: String
)

val INVICTO_MILESTONES = listOf(
    MilestoneSpec(1, "Primer Paso"),
    MilestoneSpec(3, "Mente Clara"),
    MilestoneSpec(7, "1 Semana"),
    MilestoneSpec(14, "2 Semanas"),
    MilestoneSpec(30, "1 Mes"),
    MilestoneSpec(60, "Disciplina"),
    MilestoneSpec(90, "Reinicio 90D"),
    MilestoneSpec(180, "Medio Año"),
    MilestoneSpec(365, "1 Año Invicto")
)

data class InvictoUiState(
    val config: ShieldConfigEntity = ShieldConfigEntity(streakStartTimestamp = System.currentTimeMillis()),
    val streakBreakdown: StreakBreakdown = StreakBreakdown(0, 0, 0, 0),
    val nextMilestone: MilestoneSpec = INVICTO_MILESTONES.first(),
    val milestoneProgress: Float = 0f,
    val dayRecordsMap: Map<Long, DayRecordEntity> = emptyMap(),
    val blockedRules: List<BlockedRuleEntity> = emptyList(),
    val recentAttempts: List<BlockedAttemptEntity> = emptyList(),
    val attemptsToday: Int = 0,
    val totalAttempts: Int = 0,
    val selectedYear: Int = DateUtils.epochDayToYmd(DateUtils.todayEpochDay()).year,
    val selectedMonth: Int = DateUtils.epochDayToYmd(DateUtils.todayEpochDay()).month,
    val selectedEpochDay: Long = DateUtils.todayEpochDay(),
    val isAccessibilityEnabled: Boolean = false,
    val isBatteryUnrestricted: Boolean = true,
    val nowMillis: Long = System.currentTimeMillis()
)

class InvictoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ShieldRepository

    private val initialToday = DateUtils.epochDayToYmd(DateUtils.todayEpochDay())
    private val _selectedYear = MutableStateFlow(initialToday.year)
    private val _selectedMonth = MutableStateFlow(initialToday.month)
    private val _selectedEpochDay = MutableStateFlow(DateUtils.todayEpochDay())
    private val _accessibilityEnabled = MutableStateFlow(false)
    private val _batteryUnrestricted = MutableStateFlow(true)

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }

    init {
        val dao = InvictoDatabase.getInstance(application).invictoDao()
        repository = ShieldRepository(dao)
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        refreshSystemStatus()
    }

    private val dataBundleFlow = combine(
        repository.config,
        repository.allDayRecords,
        repository.blockedRules,
        repository.recentAttempts,
        repository.attemptsTodayCount(),
        repository.totalAttemptsCount
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        DataBundle(
            config = values[0] as ShieldConfigEntity,
            records = values[1] as List<DayRecordEntity>,
            rules = values[2] as List<BlockedRuleEntity>,
            attempts = values[3] as List<BlockedAttemptEntity>,
            attemptsToday = values[4] as Int,
            totalAttempts = values[5] as Int
        )
    }

    private val selectionBundleFlow = combine(
        _selectedYear,
        _selectedMonth,
        _selectedEpochDay,
        _accessibilityEnabled,
        _batteryUnrestricted
    ) { year, month, epochDay, acc, bat ->
        SelectionBundle(year, month, epochDay, acc, bat)
    }

    val uiState: StateFlow<InvictoUiState> = combine(
        dataBundleFlow,
        selectionBundleFlow,
        tickerFlow
    ) { data, sel, now ->
        val breakdown = DateUtils.calculateStreakBreakdown(data.config.streakStartTimestamp, now)
        val days = breakdown.days
        val next = INVICTO_MILESTONES.firstOrNull { it.days > days } ?: INVICTO_MILESTONES.last()
        val prevDays = INVICTO_MILESTONES.lastOrNull { it.days <= days }?.days ?: 0
        val span = (next.days - prevDays).coerceAtLeast(1)
        val progress = if (days >= INVICTO_MILESTONES.last().days) {
            1f
        } else {
            ((days - prevDays).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }

        InvictoUiState(
            config = data.config,
            streakBreakdown = breakdown,
            nextMilestone = next,
            milestoneProgress = progress,
            dayRecordsMap = data.records.associateBy { it.epochDay },
            blockedRules = data.rules,
            recentAttempts = data.attempts,
            attemptsToday = data.attemptsToday,
            totalAttempts = data.totalAttempts,
            selectedYear = sel.year,
            selectedMonth = sel.month,
            selectedEpochDay = sel.epochDay,
            isAccessibilityEnabled = sel.accessibilityEnabled,
            isBatteryUnrestricted = sel.batteryUnrestricted,
            nowMillis = now
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = InvictoUiState()
    )

    fun refreshSystemStatus() {
        val ctx = getApplication<Application>()
        _accessibilityEnabled.value = AccessibilityHelper.isGuardServiceEnabled(ctx)
        _batteryUnrestricted.value = AccessibilityHelper.isIgnoringBatteryOptimizations(ctx)
    }

    fun selectMonthDelta(deltaMonths: Int) {
        var y = _selectedYear.value
        var m = _selectedMonth.value + deltaMonths
        while (m < 1) {
            m += 12
            y -= 1
        }
        while (m > 12) {
            m -= 12
            y += 1
        }
        _selectedYear.value = y
        _selectedMonth.value = m
    }

    fun selectDay(epochDay: Long) {
        _selectedEpochDay.value = epochDay
    }

    fun markDay(epochDay: Long, status: DayRecordStatus, note: String, mood: Int) {
        viewModelScope.launch {
            repository.markDay(epochDay, status, note, mood)
        }
    }

    fun recordUrgeOvercomeFromSos() {
        viewModelScope.launch {
            repository.recordUrgeOvercomeFromSos()
        }
    }

    fun resetStreakRelapse(note: String) {
        viewModelScope.launch {
            repository.resetStreakRelapse(note)
        }
    }

    fun updatePersonalWhy(why: String) {
        viewModelScope.launch {
            repository.updatePersonalWhy(why)
        }
    }

    fun setStrictMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateStrictOptions(strictModeEnabled = enabled)
        }
    }

    fun setBlockIncognito(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateStrictOptions(blockIncognito = enabled)
        }
    }

    fun setSettingsLock(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateStrictOptions(settingsLockEnabled = enabled)
        }
    }

    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateStrictOptions(biometricLockEnabled = enabled)
        }
    }

    fun setCustomPin(pin: String) {
        viewModelScope.launch {
            repository.updateStrictOptions(customPin = pin)
        }
    }

    fun grantTemporarySettingsUnlock(minutes: Int = 5) {
        viewModelScope.launch {
            repository.grantTemporarySettingsUnlock(minutes)
        }
    }

    fun revokeTemporarySettingsUnlock() {
        viewModelScope.launch {
            repository.revokeTemporarySettingsUnlock()
        }
    }

    fun addCustomRule(pattern: String, type: RuleType) {
        viewModelScope.launch {
            repository.addCustomRule(pattern, type)
        }
    }

    fun toggleRule(id: Long, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleRule(id, enabled)
        }
    }

    fun deleteRule(id: Long) {
        viewModelScope.launch {
            repository.deleteRule(id)
        }
    }

    fun clearAttemptsHistory() {
        viewModelScope.launch {
            repository.clearAttemptsHistory()
        }
    }

    private data class DataBundle(
        val config: ShieldConfigEntity,
        val records: List<DayRecordEntity>,
        val rules: List<BlockedRuleEntity>,
        val attempts: List<BlockedAttemptEntity>,
        val attemptsToday: Int,
        val totalAttempts: Int
    )

    private data class SelectionBundle(
        val year: Int,
        val month: Int,
        val epochDay: Long,
        val accessibilityEnabled: Boolean,
        val batteryUnrestricted: Boolean
    )
}
