// SPDX-License-Identifier: GPL-3.0-or-later
// From Spectra's Equalizer screen.
package dev.m3e.kit.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VanshuM3EArcDial(
    value: Float,
    label: String,
    modifier: Modifier = Modifier,
    valueText: String = "${(value.coerceIn(0f, 1f) * 100).toInt()}%",
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary,
    onValueChange: ((Float) -> Unit)? = null,
) {
    val strength = (value.coerceIn(0f, 1f) * 1000).toInt()
    val primaryColor = color
    val latestStrength by rememberUpdatedState(strength)
    val latestOnChange by rememberUpdatedState(onValueChange)
    val animSweep by animateFloatAsState(
        targetValue = if (enabled) (strength / 1000f) * 270f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "bassRingSweep"
    )
    val ringColor = if (enabled) primaryColor else primaryColor.copy(alpha = 0.25f)

    // Track cumulative vertical drag within a single gesture
    val gestureStart = remember { intArrayOf(0) }
    val gestureDelta = remember { floatArrayOf(0f) }

    Box(
        modifier = modifier
            .size(160.dp)
            .pointerInput(enabled, onValueChange != null) {
                if (!enabled || onValueChange == null) return@pointerInput
                detectDragGestures(
                    onDragStart = {
                        gestureStart[0] = latestStrength
                        gestureDelta[0] = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        // Drag up → increase, drag down → decrease
                        // 500px total vertical drag = full 0→1000 sweep
                        gestureDelta[0] -= dragAmount.y
                        val newStrength = (gestureStart[0] + (gestureDelta[0] / 500f * 1000f).toInt())
                            .coerceIn(0, 1000)
                        if (newStrength != latestStrength) latestOnChange?.invoke(newStrength / 1000f)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 18.dp.toPx()
            val inset       = strokeWidth / 2f
            val arcSize     = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft     = Offset(inset, inset)

            // Background track (full 270° arc)
            drawArc(
                color      = primaryColor.copy(alpha = 0.10f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter  = false,
                topLeft    = topLeft,
                size       = arcSize,
                style      = Stroke(strokeWidth, cap = StrokeCap.Round)
            )

            // Gradient progress ring
            if (animSweep > 0f) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawArc(
                    brush = Brush.sweepGradient(
                        0f   to ringColor.copy(alpha = 0.5f),
                        1f   to ringColor,
                        center = Offset(cx, cy)
                    ),
                    startAngle = 135f,
                    sweepAngle = animSweep,
                    useCenter  = false,
                    topLeft    = topLeft,
                    size       = arcSize,
                    style      = Stroke(strokeWidth, cap = StrokeCap.Round)
                )

                // Moving end-cap dot
                val angleRad = Math.toRadians((135.0 + animSweep))
                val r        = (size.width - strokeWidth) / 2f
                val dotX     = cx + r * cos(angleRad).toFloat()
                val dotY     = cy + r * sin(angleRad).toFloat()
                drawCircle(Color.White,   strokeWidth / 2.5f, Offset(dotX, dotY))
                drawCircle(ringColor,     strokeWidth / 4.0f, Offset(dotX, dotY))
            }

            // Tick marks at 0%, 25%, 50%, 75%, 100%
            val tickAngles = listOf(0f, 0.25f, 0.5f, 0.75f, 1.0f)
            val rOuter = (size.width - strokeWidth) / 2f
            val cx     = size.width / 2f
            val cy     = size.height / 2f
            tickAngles.forEach { frac ->
                val angle  = Math.toRadians((135.0 + frac * 270.0))
                val rInner = rOuter - 8.dp.toPx()
                val x1 = cx + rInner * cos(angle).toFloat()
                val y1 = cy + rInner * sin(angle).toFloat()
                val x2 = cx + (rOuter + strokeWidth / 2f - 2.dp.toPx()) * cos(angle).toFloat()
                val y2 = cy + (rOuter + strokeWidth / 2f - 2.dp.toPx()) * sin(angle).toFloat()
                drawLine(primaryColor.copy(alpha = 0.30f), Offset(x1, y1), Offset(x2, y2), 1.5f)
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(
                valueText,
                style     = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color      = if (enabled) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                label,
                style  = MaterialTheme.typography.labelSmall,
                color  = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
