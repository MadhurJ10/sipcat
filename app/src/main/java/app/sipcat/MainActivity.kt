package app.sipcat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.sipcat.data.Mood
import app.sipcat.data.Prefs
import app.sipcat.messages.MessageRepo
import app.sipcat.reminders.Notifier
import app.sipcat.ui.theme.Quicksand
import app.sipcat.ui.theme.SipCatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SipCatTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ThemeDebugPreview()
                }
            }
        }
    }
}

@Composable
private fun ThemeDebugPreview() {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SipCat Theme Preview",
            style = MaterialTheme.typography.headlineMedium
        )
        Button(
            onClick = {
                val prefs = Prefs(context)
                val settings = prefs.loadSettings()
                val msg = MessageRepo(context, prefs).pick("reminder", settings.name)
                Notifier.showReminder(context, msg, Mood.HAPPY, settings)
            }
        ) {
            Text("Send test reminder")
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Quicksand 400 Normal", fontFamily = Quicksand, fontWeight = FontWeight.Normal)
                Text("Quicksand 500 Medium", fontFamily = Quicksand, fontWeight = FontWeight.Medium)
                Text("Quicksand 600 SemiBold", fontFamily = Quicksand, fontWeight = FontWeight.SemiBold)
                Text("Quicksand 700 Bold", fontFamily = Quicksand, fontWeight = FontWeight.Bold)
            }
        }
        val cats = listOf(
            "Happy" to R.drawable.cat_happy,
            "Sleepy" to R.drawable.cat_sleepy,
            "Cheer" to R.drawable.cat_cheer,
            "Thirsty" to R.drawable.cat_thirsty
        )
        cats.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { (label, resId) ->
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(resId),
                                contentDescription = label,
                                modifier = Modifier.size(100.dp)
                            )
                            Text(label, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}
