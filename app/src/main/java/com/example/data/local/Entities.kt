package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DayRecordStatus {
    CLEAN,
    URGE_OVERCOME,
    RELAPSE
}

enum class RuleType {
    DOMAIN,
    KEYWORD,
    PACKAGE
}

enum class BlockReason {
    ADULT_CONTENT,
    INCOGNITO_BLOCKED,
    SETTINGS_GUARD,
    BLOCKED_APP
}

@Entity(tableName = "day_records")
data class DayRecordEntity(
    @PrimaryKey val epochDay: Long,
    val status: String,
    val note: String = "",
    val mood: Int = 4,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "blocked_rules")
data class BlockedRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pattern: String,
    val type: String,
    val isEnabled: Boolean = true,
    val isCustom: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "blocked_attempts")
data class BlockedAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val matchedPattern: String,
    val sourcePackage: String,
    val reason: String
)

@Entity(tableName = "shield_config")
data class ShieldConfigEntity(
    @PrimaryKey val id: Int = 1,
    val streakStartTimestamp: Long,
    val bestStreakDays: Int = 0,
    val totalUrgesOvercome: Int = 0,
    val strictModeEnabled: Boolean = true,
    val blockIncognito: Boolean = true,
    val settingsLockEnabled: Boolean = false,
    val personalWhy: String = "Recuperar mi enfoque, mi energía diaria y el respeto por mí mismo.",
    val unlockTempUntil: Long = 0L,
    val biometricLockEnabled: Boolean = false,
    val customPin: String = ""
)
