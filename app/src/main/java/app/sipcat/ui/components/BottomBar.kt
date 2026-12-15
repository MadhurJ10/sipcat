package app.sipcat.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

enum class MainTab(val label: String, val emoji: String) {
    HOME("Home", "💧"),
    WEEK("Week", "📅"),
    SETTINGS("Settings", "⚙️")
}

@Composable
fun SipCatBottomBar(
    selectedTab: MainTab,
    onSelect: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        MainTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selectedTab,
                onClick = { onSelect(tab) },
                icon = { Text(tab.emoji, style = MaterialTheme.typography.titleLarge) },
                label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) }
            )
        }
    }
}
