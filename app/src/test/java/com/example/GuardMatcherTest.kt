package com.example

import com.example.data.local.BlockReason
import com.example.data.local.BlockedRuleEntity
import com.example.data.local.RuleType
import com.example.data.local.ShieldConfigEntity
import com.example.service.GuardMatcher
import com.example.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class GuardMatcherTest {

    private val defaultConfig = ShieldConfigEntity(
        streakStartTimestamp = 1_000_000L,
        strictModeEnabled = true,
        blockIncognito = true,
        settingsLockEnabled = true
    )

    @Test
    fun `blocks adult domain in browser url bar`() {
        val match = GuardMatcher.evaluate(
            packageName = "com.android.chrome",
            urlBarTexts = listOf("https://www.pornhub.com/trending"),
            allTexts = listOf("Chrome"),
            config = defaultConfig,
            customRules = emptyList()
        )
        assertNotNull(match)
        assertEquals(BlockReason.ADULT_CONTENT, match?.reason)
    }

    @Test
    fun `blocks spanish adult keyword with accents normalized`() {
        val match = GuardMatcher.evaluate(
            packageName = "com.android.chrome",
            urlBarTexts = listOf("ver pornografía gratis"),
            allTexts = emptyList(),
            config = defaultConfig,
            customRules = emptyList()
        )
        assertNotNull(match)
        assertEquals(BlockReason.ADULT_CONTENT, match?.reason)
    }

    @Test
    fun `blocks incognito tab in chrome when enabled`() {
        val match = GuardMatcher.evaluate(
            packageName = "com.android.chrome",
            urlBarTexts = listOf("google.com"),
            allTexts = listOf("Estás en modo incógnito"),
            config = defaultConfig,
            customRules = emptyList()
        )
        assertNotNull(match)
        assertEquals(BlockReason.INCOGNITO_BLOCKED, match?.reason)
    }

    @Test
    fun `blocks disabling invicto in settings when settings lock enabled`() {
        val match = GuardMatcher.evaluate(
            packageName = "com.android.settings",
            urlBarTexts = emptyList(),
            allTexts = listOf("Escudo Invicto", "Accesibilidad", "Desactivar servicio"),
            config = defaultConfig,
            customRules = emptyList(),
            nowMillis = 5000L
        )
        assertNotNull(match)
        assertEquals(BlockReason.SETTINGS_GUARD, match?.reason)
    }

    @Test
    fun `allows normal educational browsing`() {
        val match = GuardMatcher.evaluate(
            packageName = "com.android.chrome",
            urlBarTexts = listOf("https://developer.android.com/jetpack/compose"),
            allTexts = listOf("Jetpack Compose documentation"),
            config = defaultConfig,
            customRules = emptyList()
        )
        assertNull(match)
    }

    @Test
    fun `blocks custom domain rule`() {
        val customRule = BlockedRuleEntity(
            id = 1L,
            pattern = "distractor.example",
            type = RuleType.DOMAIN.name,
            isEnabled = true
        )
        val match = GuardMatcher.evaluate(
            packageName = "com.android.chrome",
            urlBarTexts = listOf("https://distractor.example/feed"),
            allTexts = emptyList(),
            config = defaultConfig,
            customRules = listOf(customRule)
        )
        assertNotNull(match)
        assertEquals("distractor.example", match?.pattern)
    }

    @Test
    fun `date utils round trip epoch day`() {
        val epoch = DateUtils.ymdToEpochDay(2026, 12, 14)
        val ymd = DateUtils.epochDayToYmd(epoch)
        assertEquals(2026, ymd.year)
        assertEquals(12, ymd.month)
        assertEquals(14, ymd.day)
        assertEquals(31, DateUtils.daysInMonth(2026, 12))
    }
}
