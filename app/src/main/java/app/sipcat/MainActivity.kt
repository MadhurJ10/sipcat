package app.sipcat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.sipcat.data.Prefs
import app.sipcat.reminders.Scheduler
import app.sipcat.ui.components.MainTab
import app.sipcat.ui.components.SipCatBottomBar
import app.sipcat.ui.home.HomeScreen
import app.sipcat.ui.onboarding.OnboardingScreen
import app.sipcat.ui.permissions.PermissionsScreen
import app.sipcat.ui.settings.SettingsScreen
import app.sipcat.ui.theme.SipCatTheme
import app.sipcat.ui.week.WeekScreen

private enum class AppRoute {
    ONBOARDING,
    PERMISSIONS,
    MAIN
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        setContent {
            SipCatTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var settings by remember { mutableStateOf(prefs.loadSettings()) }
                    var count by remember { mutableIntStateOf(prefs.getCount()) }
                    var route by remember {
                        mutableStateOf(
                            if (settings.onboarded) AppRoute.MAIN else AppRoute.ONBOARDING
                        )
                    }
                    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
                    var fromSettingsPermissions by remember { mutableStateOf(false) }

                    val lifecycleOwner = LocalLifecycleOwner.current
                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_RESUME) {
                                settings = prefs.loadSettings()
                                count = prefs.getCount()
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }

                    when (route) {
                        AppRoute.ONBOARDING -> {
                            OnboardingScreen(
                                initialSettings = settings,
                                onFinish = { finalSettings ->
                                    prefs.saveSettings(finalSettings)
                                    settings = finalSettings
                                    Scheduler.scheduleNext(this@MainActivity)
                                    route = AppRoute.PERMISSIONS
                                }
                            )
                        }
                        AppRoute.PERMISSIONS -> {
                            BackHandler(enabled = fromSettingsPermissions) {
                                fromSettingsPermissions = false
                                route = AppRoute.MAIN
                            }
                            PermissionsScreen(
                                doneButtonLabel = if (fromSettingsPermissions) "Back to Settings" else "Continue to Home",
                                onDone = {
                                    fromSettingsPermissions = false
                                    route = AppRoute.MAIN
                                }
                            )
                        }
                        AppRoute.MAIN -> {
                            BackHandler(enabled = selectedTab != MainTab.HOME) {
                                selectedTab = MainTab.HOME
                            }
                            Scaffold(
                                containerColor = MaterialTheme.colorScheme.background,
                                bottomBar = {
                                    SipCatBottomBar(
                                        selectedTab = selectedTab,
                                        onSelect = { selectedTab = it }
                                    )
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    when (selectedTab) {
                                        MainTab.HOME -> {
                                            HomeScreen(
                                                settings = settings,
                                                count = count,
                                                onCountChanged = { count = it }
                                            )
                                        }
                                        MainTab.WEEK -> {
                                            WeekScreen(
                                                settings = settings,
                                                todayCount = count
                                            )
                                        }
                                        MainTab.SETTINGS -> {
                                            SettingsScreen(
                                                settings = settings,
                                                onSettingsChanged = { settings = it },
                                                onResetTodayCount = { count = 0 },
                                                onOpenPermissions = {
                                                    fromSettingsPermissions = true
                                                    route = AppRoute.PERMISSIONS
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
