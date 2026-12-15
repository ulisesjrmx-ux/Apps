package com.example.service

import com.example.data.BlocklistDefaults
import com.example.data.local.BlockReason
import com.example.data.local.BlockedRuleEntity
import com.example.data.local.RuleType
import com.example.data.local.ShieldConfigEntity

data class BlockMatch(
    val pattern: String,
    val reason: BlockReason
)

object GuardMatcher {

    private val xxxRegex = Regex("\\bxxx\\b")
    private val settingsPackages = setOf(
        "com.android.settings",
        "com.miui.securitycenter",
        "com.samsung.android.settings.biometrics",
        "com.google.android.packageinstaller",
        "com.android.packageinstaller"
    )

    private val settingsDangerKeywords = listOf(
        "accesibilidad",
        "accessibility",
        "detener",
        "forzar detencion",
        "force stop",
        "desinstalar",
        "uninstall",
        "desactivar",
        "turn off",
        "usar servicio",
        "use service"
    )

    fun evaluate(
        packageName: String,
        urlBarTexts: List<String>,
        allTexts: List<String>,
        config: ShieldConfigEntity,
        customRules: List<BlockedRuleEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): BlockMatch? {
        val enabledCustomRules = customRules.filter { it.isEnabled }

        // 1. Custom blocked packages
        val blockedPkg = enabledCustomRules.firstOrNull {
            it.type == RuleType.PACKAGE.name && packageName.equals(it.pattern, ignoreCase = true)
        }
        if (blockedPkg != null) {
            return BlockMatch(blockedPkg.pattern, BlockReason.BLOCKED_APP)
        }

        val normalizedAll = allTexts.map { BlocklistDefaults.normalize(it) }.filter { it.isNotEmpty() }
        val normalizedUrls = urlBarTexts.map { BlocklistDefaults.normalize(it) }.filter { it.isNotEmpty() }

        // 2. Anti-disable Settings Guard
        if (config.settingsLockEnabled && nowMillis > config.unlockTempUntil && packageName in settingsPackages) {
            val mentionsInvicto = normalizedAll.any { it.contains("invicto") || it.contains("escudo invicto") }
            val mentionsDangerAction = normalizedAll.any { text ->
                settingsDangerKeywords.any { kw -> text.contains(kw) }
            }
            if (mentionsInvicto && mentionsDangerAction) {
                return BlockMatch("Protección de Ajustes", BlockReason.SETTINGS_GUARD)
            }
        }

        // 3. Incognito / Private Browsing Blocker
        if (config.blockIncognito && packageName in BlocklistDefaults.browserPackages) {
            for (text in normalizedAll) {
                val indicator = BlocklistDefaults.incognitoIndicators.firstOrNull { text.contains(it) }
                if (indicator != null) {
                    return BlockMatch("Navegación privada", BlockReason.INCOGNITO_BLOCKED)
                }
            }
        }

        // 4. Custom Domains & Built-in Adult Domains (checked on URL bars and window text)
        val combinedTexts = normalizedUrls + normalizedAll
        val customDomains = enabledCustomRules.filter { it.type == RuleType.DOMAIN.name }
        for (text in combinedTexts) {
            for (rule in customDomains) {
                if (text.contains(rule.pattern)) {
                    return BlockMatch(rule.pattern, BlockReason.ADULT_CONTENT)
                }
            }
            for (domain in BlocklistDefaults.adultDomains) {
                if (text.contains(domain)) {
                    return BlockMatch(domain, BlockReason.ADULT_CONTENT)
                }
            }
        }

        // 5. Keywords in URL/search bars or strict content inspection
        val textsToInspect = if (config.strictModeEnabled) {
            combinedTexts
        } else {
            normalizedUrls
        }

        val customKeywords = enabledCustomRules.filter { it.type == RuleType.KEYWORD.name }
        for (text in textsToInspect) {
            for (rule in customKeywords) {
                if (text.contains(rule.pattern)) {
                    return BlockMatch(rule.pattern, BlockReason.ADULT_CONTENT)
                }
            }
            for (keyword in BlocklistDefaults.adultKeywords) {
                if (keyword == "xxx") {
                    if (xxxRegex.containsMatchIn(text)) {
                        return BlockMatch("xxx", BlockReason.ADULT_CONTENT)
                    }
                } else if (text.contains(keyword)) {
                    return BlockMatch(keyword, BlockReason.ADULT_CONTENT)
                }
            }
        }

        return null
    }
}
