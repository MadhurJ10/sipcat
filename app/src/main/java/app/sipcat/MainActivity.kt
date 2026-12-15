package app.sipcat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.sipcat.data.Mood
import app.sipcat.data.Prefs
import app.sipcat.messages.MessageRepo
import app.sipcat.reminders.Notifier
import app.sipcat.reminders.Scheduler
import app.sipcat.ui.onboarding.OnboardingScreen
import app.sipcat.ui.theme.SipCatTheme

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
                    val initialSettings = remember { prefs.loadSettings() }
                    var route by remember {
                        mutableStateOf(
                            if (initialSettings.onboarded) AppRoute.MAIN else AppRoute.ONBOARDING
                        )
                    }

                    when (route) {
                        AppRoute.ONBOARDING -> {
                            OnboardingScreen(
                                initialSettings = initialSettings,
                                onFinish = { finalSettings ->
                                    prefs.saveSettings(finalSettings)
                                    Scheduler.scheduleNext(this@MainActivity)
                                    route = AppRoute.PERMISSIONS
                                }
                            )
                        }
                        AppRoute.PERMISSIONS -> {
                            // Full PermissionsScreen coming in T09
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Permissions step (T09)", style = MaterialTheme.typography.headlineMedium)
                                Button(
                                    onClick = { route = AppRoute.MAIN },
                                    modifier = Modifier.padding(top = 16.dp)
                                ) {
                                    Text("Continue to Home")
                                }
                            }
                        }
                        AppRoute.MAIN -> {
                            PlaceholderHome(prefs)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceholderHome(prefs: Prefs) {
    val context = LocalContext.current
    val settings = remember { prefs.loadSettings() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Hi ${settings.name} 💗", style = MaterialTheme.typography.headlineMedium)
        Button(
            onClick = {
                val msg = MessageRepo(context, prefs).pick("reminder", settings.name)
                Notifier.showReminder(context, msg, Mood.HAPPY, settings)
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Send test reminder")
        }
    }
}
