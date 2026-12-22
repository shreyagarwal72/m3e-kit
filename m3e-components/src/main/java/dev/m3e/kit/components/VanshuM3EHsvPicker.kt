// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/** Saturation and brightness square with a hue bar underneath. */
@Composable
internal fun VanshuM3EHsvPicker(
    initialColor: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    val start = remember(initialColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialColor.toArgb(), it) }
    }
    var hue by remember(initialColor) { mutableFloatStateOf(start[0]) }
    var saturation by remember(initialColor) { mutableFloatStateOf(start[1]) }
    var value by remember(initialColor) { mutableFloatStateOf(start[2]) }
    val latest by rememberUpdatedState(onColorChange)
    fun emit() = latest(Color.hsv(hue, saturation, value))

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(
            Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(16.dp))
                .trackPosition(initialColor) { x, y ->
                    saturation = x
                    value = 1f - y
                    emit()
                },
        ) {
            drawRect(Brush.horizontalGradient(listOf(Color.White, Color.hsv(hue, 1f, 1f))))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
            val thumb = Offset(saturation * size.width, (1f - value) * size.height)
            drawCircle(Color.White, 10.dp.toPx(), thumb, style = Stroke(3.dp.toPx()))
        }
        Canvas(
            Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(14.dp))
                .trackPosition(initialColor) { x, _ ->
                    hue = x * 360f
                    emit()
                },
        ) {
            drawRect(Brush.horizontalGradient(List(7) { Color.hsv(it * 60f, 1f, 1f) }))
            val radius = size.height / 2f
            val thumbX = (hue / 360f * size.width).coerceIn(radius, size.width - radius)
            drawCircle(Color.White, radius - 3.dp.toPx(), Offset(thumbX, radius), style = Stroke(3.dp.toPx()))
        }
    }
}

/** Reports the touch position as 0..1 fractions, on press and while dragging. */
private fun Modifier.trackPosition(key: Any, onPosition: (Float, Float) -> Unit): Modifier =
    pointerInput(key) {
        fun report(p: Offset) = onPosition(
            (p.x / size.width).coerceIn(0f, 1f),
            (p.y / size.height).coerceIn(0f, 1f),
        )
        awaitEachGesture {
            val down = awaitFirstDown()
            down.consume()
            report(down.position)
            drag(down.id) {
                it.consume()
                report(it.position)
            }
        }
    }
