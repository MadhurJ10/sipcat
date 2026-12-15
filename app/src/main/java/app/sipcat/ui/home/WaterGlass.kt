package app.sipcat.ui.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp

@Composable
fun WaterGlass(
    count: Int,
    goal: Int,
    modifier: Modifier = Modifier
) {
    val targetFraction = if (goal > 0) (count.toFloat() / goal.toFloat()).coerceIn(0f, 1f) else 0f
    val fillFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "waterFill"
    )
    val waterColor = MaterialTheme.colorScheme.secondary
    val outlineColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f)
    val surfaceHighlight = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.45f)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(width = 110.dp, height = 132.dp)) {
            val strokePx = 4.dp.toPx()
            val inset = strokePx / 2f
            val corner = 20.dp.toPx()

            val glassRect = Rect(
                left = inset,
                top = inset,
                right = size.width - inset,
                bottom = size.height - inset
            )
            val glassPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = glassRect,
                        topLeft = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                        topRight = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                        bottomLeft = CornerRadius(corner, corner),
                        bottomRight = CornerRadius(corner, corner)
                    )
                )
            }

            if (fillFraction > 0f) {
                clipPath(glassPath) {
                    val fillHeight = size.height * fillFraction
                    val waterTop = size.height - fillHeight
                    drawRect(
                        color = waterColor,
                        topLeft = Offset(0f, waterTop),
                        size = androidx.compose.ui.geometry.Size(size.width, fillHeight)
                    )

                    // Static gentle wave line along the water surface
                    val wavePath = Path().apply {
                        moveTo(0f, waterTop)
                        quadraticTo(size.width * 0.25f, waterTop - 4.dp.toPx(), size.width * 0.5f, waterTop)
                        quadraticTo(size.width * 0.75f, waterTop + 4.dp.toPx(), size.width, waterTop)
                    }
                    drawPath(
                        path = wavePath,
                        color = surfaceHighlight,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            drawPath(
                path = glassPath,
                color = outlineColor,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "$count / $goal glasses",
            style = MaterialTheme.typography.titleMedium
        )
    }
}
