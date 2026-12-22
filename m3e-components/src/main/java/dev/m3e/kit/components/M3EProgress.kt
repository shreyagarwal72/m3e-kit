package dev.m3e.kit.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.m3e.kit.core.M3EShapes
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun M3EContainedLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(M3EShapes.Pill)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(size * 0.56f),
            strokeWidth = 3.5.dp,
            strokeCap = StrokeCap.Round,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
fun M3EWavyProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wavePhase",
    )
    val activeColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp),
    ) {
        val midY = size.height / 2f
        val activeWidth = size.width * progress.coerceIn(0f, 1f)
        // Inactive track
        drawLine(
            color = trackColor,
            start = Offset(activeWidth, midY),
            end = Offset(size.width, midY),
            strokeWidth = 6.dp.toPx(),
            cap = StrokeCap.Round,
        )
        // Wavy active segment
        val step = 4f
        var prev = Offset(0f, midY + sin(phase) * 5.dp.toPx())
        var x = step
        while (x <= activeWidth) {
            val y = midY + sin((x / 24.dp.toPx()) * 2f * PI.toFloat() + phase) * 5.dp.toPx()
            val cur = Offset(x, y)
            drawLine(
                color = activeColor,
                start = prev,
                end = cur,
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round,
            )
            prev = cur
            x += step
        }
    }
}

@Composable
fun M3EStreakGauge(
    progress: Float,
    label: String,
    valueText: String,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
) {
    val primary = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = track,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = primary,
                startAngle = 140f,
                sweepAngle = 260f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(valueText, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
        }
    }
}
