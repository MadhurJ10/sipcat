package app.sipcat.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import app.sipcat.R
import app.sipcat.data.Mood

@Composable
fun CatImage(
    mood: Mood,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val resId = when (mood) {
        Mood.HAPPY -> R.drawable.cat_happy
        Mood.SLEEPY -> R.drawable.cat_sleepy
        Mood.CHEER -> R.drawable.cat_cheer
        Mood.THIRSTY -> R.drawable.cat_thirsty
    }
    val defaultDesc = when (mood) {
        Mood.HAPPY -> "Happy cat mascot"
        Mood.SLEEPY -> "Sleepy cat mascot"
        Mood.CHEER -> "Cheering cat mascot"
        Mood.THIRSTY -> "Thirsty cat mascot"
    }
    Image(
        painter = painterResource(resId),
        contentDescription = contentDescription ?: defaultDesc,
        modifier = modifier
    )
}
