package app.sipcat.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import app.sipcat.ui.theme.CutePink
import app.sipcat.ui.theme.PeachAccent
import app.sipcat.ui.theme.SkyBlue
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val startXFraction: Float,
    val startYFraction: Float,
    val vx: Float,
    val vy: Float,
    val sizeDp: Float,
    val color: Color,
    val isHeart: Boolean,
    val spinSpeed: Float
)

@Composable
fun ConfettiBurst(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val particles = remember {
        val colors = listOf(
            CutePink,
            SkyBlue,
            PeachAccent,
            Color(0xFFFFE066)
        )
        val rng = Random(System.currentTimeMillis())
        List(40) { idx ->
            val angle = rng.nextDouble(-Math.PI * 0.85, -Math.PI * 0.15)
            val speed = rng.nextFloat() * 0.55f + 0.35f
            ConfettiParticle(
                startXFraction = 0.5f + (rng.nextFloat() - 0.5f) * 0.2f,
                startYFraction = 0.45f,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed).toFloat(),
                sizeDp = rng.nextFloat() * 5f + 6f,
                color = colors[idx % colors.size],
                isHeart = idx % 4 == 0,
                spinSpeed = (rng.nextFloat() - 0.5f) * 360f
            )
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1500, easing = LinearEasing)
        )
        onFinished()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val alpha = (1f - (t - 0.7f).coerceAtLeast(0f) / 0.3f).coerceIn(0f, 1f)
        val gravity = 0.95f

        particles.forEach { p ->
            val x = (p.startXFraction + p.vx * t) * size.width
            val y = (p.startYFraction + p.vy * t + 0.5f * gravity * t * t) * size.height
            val pxSize = p.sizeDp * density
            val color = p.color.copy(alpha = alpha)

            if (p.isHeart) {
                rotate(degrees = p.spinSpeed * t, pivot = Offset(x, y)) {
                    val heart = Path().apply {
                        moveTo(x, y + pxSize * 0.35f)
                        cubicTo(
                            x - pxSize * 0.6f, y - pxSize * 0.25f,
                            x - pxSize * 0.4f, y - pxSize * 0.75f,
                            x, y - pxSize * 0.25f
                        )
                        cubicTo(
                            x + pxSize * 0.4f, y - pxSize * 0.75f,
                            x + pxSize * 0.6f, y - pxSize * 0.25f,
                            x, y + pxSize * 0.35f
                        )
                    }
                    drawPath(heart, color = color)
                }
            } else {
                drawCircle(
                    color = color,
                    radius = pxSize * 0.45f,
                    center = Offset(x, y)
                )
            }
        }
    }
}
