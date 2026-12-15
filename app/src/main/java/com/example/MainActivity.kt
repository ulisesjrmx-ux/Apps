package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.service.AccessibilityHelper
import com.example.service.BiometricLockHelper
import com.example.ui.InvictoViewModel
import com.example.ui.components.LockScreenOverlay
import com.example.ui.components.SosPanicDialog
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ControlScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ShieldScreen
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.InvictoTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.util.DateUtils

const val ROUTE_HOME = "home"
const val ROUTE_CALENDAR = "calendar"
const val ROUTE_SHIELD = "shield"
const val ROUTE_CONTROL = "control"

data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavDestinationItem(
        route = ROUTE_HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.LocalFireDepartment,
        unselectedIcon = Icons.Outlined.LocalFireDepartment,
        testTag = "nav_home"
    ),
    NavDestinationItem(
        route = ROUTE_CALENDAR,
        labelRes = R.string.nav_calendar,
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_calendar"
    ),
    NavDestinationItem(
        route = ROUTE_SHIELD,
        labelRes = R.string.nav_shield,
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield,
        testTag = "nav_shield"
    ),
    NavDestinationItem(
        route = ROUTE_CONTROL,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_control"
    )
)

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InvictoTheme {
                InvictoApp()
            }
        }
    }
}

@Composable
fun InvictoApp(viewModel: InvictoViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    var sessionUnlocked by remember { mutableStateOf(false) }
    var lockError by remember { mutableStateOf<String?>(null) }
    var showSosFromLock by remember { mutableStateOf(false) }

    val hasSystemBiometrics = remember(context) {
        BiometricLockHelper.canUseSystemBiometrics(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.refreshSystemStatus()
                Lifecycle.Event.ON_STOP -> {
                    if (uiState.config.biometricLockEnabled) {
                        sessionUnlocked = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val shouldLockApp = uiState.config.biometricLockEnabled &&
        !sessionUnlocked &&
        (hasSystemBiometrics || uiState.config.customPin.length >= 4)

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (shouldLockApp) {
            LockScreenOverlay(
                streakDays = uiState.streakBreakdown.days,
                hasBiometrics = hasSystemBiometrics,
                hasCustomPin = uiState.config.customPin.length >= 4,
                errorMessage = lockError,
                onRequestBiometric = {
                    if (activity != null) {
                        lockError = null
                        BiometricLockHelper.authenticate(
                            activity = activity,
                            onSuccess = { sessionUnlocked = true },
                            onError = { msg -> lockError = msg }
                        )
                    }
                },
                onSubmitPin = { enteredPin ->
                    if (enteredPin == uiState.config.customPin) {
                        sessionUnlocked = true
                        lockError = null
                        true
                    } else {
                        false
                    }
                },
                onOpenSos = { showSosFromLock = true }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = ObsidianBg,
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = ObsidianSurface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                navItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(item.labelRes)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = EmeraldAccent,
                                            selectedTextColor = EmeraldAccent,
                                            indicatorColor = EmeraldDeep.copy(alpha = 0.6f),
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(containerColor = ObsidianSurface) {
                                navItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateToTab(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(item.labelRes)) },
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    onOpenAccessibilitySettings = {
                                        AccessibilityHelper.openAccessibilitySettings(context)
                                    },
                                    onOpenShieldTab = { navigateToTab(ROUTE_SHIELD) },
                                    onOpenControlTab = { navigateToTab(ROUTE_CONTROL) },
                                    onMarkToday = { status, note ->
                                        val today = DateUtils.todayEpochDay()
                                        viewModel.markDay(today, status, note, mood = 4)
                                    },
                                    onUrgeOvercomeFromSos = { viewModel.recordUrgeOvercomeFromSos() }
                                )
                            }

                            composable(ROUTE_CALENDAR) {
                                CalendarScreen(
                                    uiState = uiState,
                                    onMonthDelta = { viewModel.selectMonthDelta(it) },
                                    onSelectDay = { viewModel.selectDay(it) },
                                    onSaveDay = { epochDay, status, note ->
                                        viewModel.markDay(epochDay, status, note, mood = 4)
                                    }
                                )
                            }

                            composable(ROUTE_SHIELD) {
                                ShieldScreen(
                                    uiState = uiState,
                                    onOpenAccessibilitySettings = {
                                        AccessibilityHelper.openAccessibilitySettings(context)
                                    },
                                    onOpenBatterySettings = {
                                        AccessibilityHelper.openBatteryOptimizationSettings(context)
                                    },
                                    onToggleStrictMode = { viewModel.setStrictMode(it) },
                                    onToggleBlockIncognito = { viewModel.setBlockIncognito(it) },
                                    onToggleSettingsLock = { viewModel.setSettingsLock(it) },
                                    onAddCustomRule = { pattern, type ->
                                        viewModel.addCustomRule(pattern, type)
                                    },
                                    onToggleRule = { id, enabled ->
                                        viewModel.toggleRule(id, enabled)
                                    },
                                    onDeleteRule = { id -> viewModel.deleteRule(id) },
                                    onClearAttempts = { viewModel.clearAttemptsHistory() }
                                )
                            }

                            composable(ROUTE_CONTROL) {
                                ControlScreen(
                                    uiState = uiState,
                                    onSavePersonalWhy = { viewModel.updatePersonalWhy(it) },
                                    onToggleBiometricLock = { enabled ->
                                        if (enabled) sessionUnlocked = true
                                        viewModel.setBiometricLock(enabled)
                                    },
                                    onSaveCustomPin = { pin -> viewModel.setCustomPin(pin) },
                                    onGrantTempUnlock = { viewModel.grantTemporarySettingsUnlock(5) },
                                    onRevokeTempUnlock = { viewModel.revokeTemporarySettingsUnlock() },
                                    onResetStreak = { note -> viewModel.resetStreakRelapse(note) },
                                    onOpenAccessibilitySettings = {
                                        AccessibilityHelper.openAccessibilitySettings(context)
                                    },
                                    onOpenAppDetailsSettings = {
                                        AccessibilityHelper.openAppDetailsSettings(context)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSosFromLock) {
        SosPanicDialog(
            personalWhy = uiState.config.personalWhy,
            streakDays = uiState.streakBreakdown.days,
            onOvercameUrge = {
                viewModel.recordUrgeOvercomeFromSos()
                showSosFromLock = false
            },
            onDismiss = { showSosFromLock = false }
        )
    }
}
