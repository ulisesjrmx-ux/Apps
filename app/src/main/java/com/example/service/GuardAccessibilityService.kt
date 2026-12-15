package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.data.ShieldRepository
import com.example.data.local.BlockReason
import com.example.data.local.BlockedRuleEntity
import com.example.data.local.InvictoDatabase
import com.example.data.local.ShieldConfigEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class GuardAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var repository: ShieldRepository

    @Volatile
    private var currentConfig: ShieldConfigEntity =
        ShieldConfigEntity(streakStartTimestamp = System.currentTimeMillis())

    @Volatile
    private var currentRules: List<BlockedRuleEntity> = emptyList()

    @Volatile
    private var lastInterventionMillis: Long = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        val dao = InvictoDatabase.getInstance(applicationContext).invictoDao()
        repository = ShieldRepository(dao)

        serviceScope.launch {
            repository.ensureInitialized()
        }
        serviceScope.launch {
            repository.config.collect { cfg ->
                currentConfig = cfg
            }
        }
        serviceScope.launch {
            repository.blockedRules.collect { rules ->
                currentRules = rules
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == applicationContext.packageName || pkg == "com.android.systemui") return

        val now = System.currentTimeMillis()
        if (now - lastInterventionMillis < 1600L) return

        val urlTexts = mutableListOf<String>()
        val allTexts = mutableListOf<String>()

        event.text?.forEach { cs ->
            val str = cs?.toString()?.trim()
            if (!str.isNullOrEmpty()) allTexts.add(str)
        }

        val root = rootInActiveWindow
        if (root != null) {
            collectNodeTexts(root, urlTexts, allTexts, depth = 0, counter = intArrayOf(0))
        }

        val match = GuardMatcher.evaluate(
            packageName = pkg,
            urlBarTexts = urlTexts,
            allTexts = allTexts,
            config = currentConfig,
            customRules = currentRules,
            nowMillis = now
        ) ?: return

        lastInterventionMillis = now

        serviceScope.launch {
            repository.logBlockedAttempt(
                matchedPattern = match.pattern,
                sourcePackage = pkg,
                reason = match.reason
            )
        }

        performGlobalAction(GLOBAL_ACTION_BACK)
        if (match.reason == BlockReason.SETTINGS_GUARD || match.reason == BlockReason.BLOCKED_APP) {
            performGlobalAction(GLOBAL_ACTION_HOME)
        }

        val intent = Intent(this, BlockedInterventionActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            putExtra(BlockedInterventionActivity.EXTRA_REASON, match.reason.name)
            putExtra(BlockedInterventionActivity.EXTRA_PATTERN, match.pattern)
            putExtra(BlockedInterventionActivity.EXTRA_PACKAGE, pkg)
        }
        startActivity(intent)
    }

    override fun onInterrupt() {
        // Nothing special required
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun collectNodeTexts(
        node: AccessibilityNodeInfo,
        urlTexts: MutableList<String>,
        allTexts: MutableList<String>,
        depth: Int,
        counter: IntArray
    ) {
        if (depth > 14 || counter[0] > 180) return
        counter[0]++

        val text = node.text?.toString()?.trim()
        val desc = node.contentDescription?.toString()?.trim()
        val viewId = node.viewIdResourceName?.lowercase().orEmpty()
        val className = node.className?.toString()?.lowercase().orEmpty()

        val isUrlOrSearchField = viewId.contains("url") ||
            viewId.contains("location") ||
            viewId.contains("address") ||
            viewId.contains("omnibox") ||
            viewId.contains("search") ||
            className.contains("edittext")

        if (!text.isNullOrEmpty()) {
            allTexts.add(text)
            if (isUrlOrSearchField) {
                urlTexts.add(text)
            }
        }
        if (!desc.isNullOrEmpty()) {
            allTexts.add(desc)
        }

        val childCount = node.childCount
        for (i in 0 until childCount) {
            if (counter[0] > 180) break
            val child = node.getChild(i) ?: continue
            collectNodeTexts(child, urlTexts, allTexts, depth + 1, counter)
        }
    }
}
