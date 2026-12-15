package com.example.data

import com.example.data.local.BlockReason
import com.example.data.local.BlockedAttemptEntity
import com.example.data.local.BlockedRuleEntity
import com.example.data.local.DayRecordEntity
import com.example.data.local.DayRecordStatus
import com.example.data.local.InvictoDao
import com.example.data.local.RuleType
import com.example.data.local.ShieldConfigEntity
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShieldRepository(private val dao: InvictoDao) {

    val config: Flow<ShieldConfigEntity> = dao.observeConfig().map { cfg ->
        cfg ?: ShieldConfigEntity(streakStartTimestamp = System.currentTimeMillis())
    }

    val allDayRecords: Flow<List<DayRecordEntity>> = dao.observeAllDayRecords()
    val blockedRules: Flow<List<BlockedRuleEntity>> = dao.observeBlockedRules()
    val recentAttempts: Flow<List<BlockedAttemptEntity>> = dao.observeRecentAttempts()
    val totalAttemptsCount: Flow<Int> = dao.observeTotalAttemptsCount()

    fun attemptsTodayCount(): Flow<Int> {
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return dao.observeAttemptsSince(cal.timeInMillis)
    }

    suspend fun ensureInitialized() {
        if (dao.getConfigOnce() == null) {
            val now = System.currentTimeMillis()
            dao.upsertConfig(
                ShieldConfigEntity(
                    id = 1,
                    streakStartTimestamp = now,
                    bestStreakDays = 0,
                    totalUrgesOvercome = 0
                )
            )
            dao.upsertDayRecord(
                DayRecordEntity(
                    epochDay = DateUtils.todayEpochDay(now),
                    status = DayRecordStatus.CLEAN.name,
                    note = "Día 1 — Inicio del escudo Invicto."
                )
            )
        }
    }

    suspend fun markDay(
        epochDay: Long,
        status: DayRecordStatus,
        note: String,
        mood: Int
    ) {
        ensureInitialized()
        val now = System.currentTimeMillis()
        val existing = dao.getDayRecord(epochDay)
        dao.upsertDayRecord(
            DayRecordEntity(
                epochDay = epochDay,
                status = status.name,
                note = note.trim(),
                mood = mood.coerceIn(1, 5),
                updatedAt = now
            )
        )

        val cfg = dao.getConfigOnce() ?: return
        val currentDays = DateUtils.calculateStreakBreakdown(cfg.streakStartTimestamp, now).days
        val updatedBest = maxOf(cfg.bestStreakDays, currentDays)

        val today = DateUtils.todayEpochDay(now)
        if (status == DayRecordStatus.RELAPSE && epochDay == today) {
            dao.upsertConfig(
                cfg.copy(
                    streakStartTimestamp = now,
                    bestStreakDays = updatedBest
                )
            )
        } else if (status == DayRecordStatus.URGE_OVERCOME && existing?.status != DayRecordStatus.URGE_OVERCOME.name) {
            dao.upsertConfig(
                cfg.copy(
                    bestStreakDays = updatedBest,
                    totalUrgesOvercome = cfg.totalUrgesOvercome + 1
                )
            )
        } else if (updatedBest != cfg.bestStreakDays) {
            dao.upsertConfig(cfg.copy(bestStreakDays = updatedBest))
        }
    }

    suspend fun recordUrgeOvercomeFromSos() {
        ensureInitialized()
        val now = System.currentTimeMillis()
        val today = DateUtils.todayEpochDay(now)
        val existing = dao.getDayRecord(today)
        if (existing == null || existing.status != DayRecordStatus.RELAPSE.name) {
            dao.upsertDayRecord(
                DayRecordEntity(
                    epochDay = today,
                    status = DayRecordStatus.URGE_OVERCOME.name,
                    note = existing?.note?.ifBlank { "Impulso superado con respiración SOS." }
                        ?: "Impulso superado con respiración SOS.",
                    mood = existing?.mood ?: 4,
                    updatedAt = now
                )
            )
        }
        val cfg = dao.getConfigOnce() ?: return
        val currentDays = DateUtils.calculateStreakBreakdown(cfg.streakStartTimestamp, now).days
        dao.upsertConfig(
            cfg.copy(
                bestStreakDays = maxOf(cfg.bestStreakDays, currentDays),
                totalUrgesOvercome = cfg.totalUrgesOvercome + 1
            )
        )
    }

    suspend fun resetStreakRelapse(note: String) {
        val now = System.currentTimeMillis()
        val today = DateUtils.todayEpochDay(now)
        markDay(
            epochDay = today,
            status = DayRecordStatus.RELAPSE,
            note = note.ifBlank { "Reinicio honesto. Hoy vuelvo a empezar más fuerte." },
            mood = 2
        )
    }

    suspend fun updatePersonalWhy(why: String) {
        ensureInitialized()
        val cfg = dao.getConfigOnce() ?: return
        dao.upsertConfig(cfg.copy(personalWhy = why.trim()))
    }

    suspend fun updateStrictOptions(
        strictModeEnabled: Boolean? = null,
        blockIncognito: Boolean? = null,
        settingsLockEnabled: Boolean? = null,
        biometricLockEnabled: Boolean? = null,
        customPin: String? = null
    ) {
        ensureInitialized()
        val cfg = dao.getConfigOnce() ?: return
        dao.upsertConfig(
            cfg.copy(
                strictModeEnabled = strictModeEnabled ?: cfg.strictModeEnabled,
                blockIncognito = blockIncognito ?: cfg.blockIncognito,
                settingsLockEnabled = settingsLockEnabled ?: cfg.settingsLockEnabled,
                biometricLockEnabled = biometricLockEnabled ?: cfg.biometricLockEnabled,
                customPin = customPin ?: cfg.customPin
            )
        )
    }

    suspend fun grantTemporarySettingsUnlock(minutes: Int = 5) {
        ensureInitialized()
        val cfg = dao.getConfigOnce() ?: return
        dao.upsertConfig(
            cfg.copy(unlockTempUntil = System.currentTimeMillis() + minutes * 60_000L)
        )
    }

    suspend fun revokeTemporarySettingsUnlock() {
        ensureInitialized()
        val cfg = dao.getConfigOnce() ?: return
        dao.upsertConfig(cfg.copy(unlockTempUntil = 0L))
    }

    suspend fun addCustomRule(pattern: String, type: RuleType) {
        val clean = BlocklistDefaults.normalize(pattern)
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .trimEnd('/')
        if (clean.length < 2) return
        dao.insertRule(
            BlockedRuleEntity(
                pattern = clean,
                type = type.name,
                isEnabled = true,
                isCustom = true
            )
        )
    }

    suspend fun toggleRule(id: Long, enabled: Boolean) {
        dao.setRuleEnabled(id, enabled)
    }

    suspend fun deleteRule(id: Long) {
        dao.deleteRuleById(id)
    }

    suspend fun logBlockedAttempt(matchedPattern: String, sourcePackage: String, reason: BlockReason) {
        dao.insertAttempt(
            BlockedAttemptEntity(
                timestamp = System.currentTimeMillis(),
                matchedPattern = matchedPattern,
                sourcePackage = sourcePackage,
                reason = reason.name
            )
        )
    }

    suspend fun clearAttemptsHistory() {
        dao.clearAttempts()
    }
}
