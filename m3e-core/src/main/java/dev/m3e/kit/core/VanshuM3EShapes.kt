// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.core

import android.graphics.Matrix
import android.graphics.RectF
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.scale
import androidx.compose.animation.core.animateFloatAsState
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath

// Standard M3E full-pill shape for badges and status chips.
val ExpressivePillShape: Shape = androidx.compose.foundation.shape.CircleShape

enum class ExpressiveButtonPreset(val id: String, val label: String) {
    PILL("pill", "Pill"),
    CIRCLE("circle", "Circle"),
    COOKIE("cookie", "Cookie"),
    FLOWER("flower", "Flower"),
    CLOVER("clover", "Clover"),
    SUNNY("sunny", "Sunny"),
    GEM("gem", "Gem"),
    // Fixed shape for the floating search button only (not in [variety], so it is never a user preset).
    GHOSTISH("ghostish", "Ghostish");

    companion object {
        val variety = listOf(COOKIE, FLOWER, CLOVER, GEM, SUNNY)
        fun fromId(id: String?): ExpressiveButtonPreset = entries.firstOrNull { it.id == id } ?: COOKIE
    }
}

object VanshuM3EShapeState {
    var preset by mutableStateOf(ExpressiveButtonPreset.COOKIE)
    var enabled by mutableStateOf(true)
}

fun RoundedPolygon.toShape(): Shape {
    val normalized = this.normalized()
    val unit = android.graphics.Path().also { normalized.toPath(it) }
    return GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@GenericShape
        val bounds = RectF()
        unit.computeBounds(bounds, true)
        val bw = bounds.width().coerceAtLeast(1e-4f)
        val bh = bounds.height().coerceAtLeast(1e-4f)
        val scale = minOf(w / bw, h / bh)
        val matrix = Matrix()
        matrix.postTranslate(-bounds.centerX(), -bounds.centerY())
        matrix.postScale(scale, scale)
        matrix.postTranslate(w / 2f, h / 2f)
        val out = android.graphics.Path()
        unit.transform(matrix, out)
        addPath(out.asComposePath())
    }
}

fun buildExpressivePath(
    preset: ExpressiveButtonPreset,
    cx: Float,
    cy: Float,
    radius: Float,
): Path {
    val poly = when (preset) {
        ExpressiveButtonPreset.CIRCLE -> MaterialShapes.Circle
        ExpressiveButtonPreset.PILL -> MaterialShapes.Pill
        ExpressiveButtonPreset.COOKIE -> MaterialShapes.Cookie7Sided
        ExpressiveButtonPreset.FLOWER -> MaterialShapes.Flower
        ExpressiveButtonPreset.CLOVER -> MaterialShapes.Clover4Leaf
        ExpressiveButtonPreset.SUNNY -> MaterialShapes.Sunny
        ExpressiveButtonPreset.GEM -> MaterialShapes.Gem
        ExpressiveButtonPreset.GHOSTISH -> MaterialShapes.Ghostish
    }
    val unit = android.graphics.Path().also { poly.normalized().toPath(it) }
    val bounds = RectF()
    unit.computeBounds(bounds, true)
    val maxDim = maxOf(bounds.width(), bounds.height()).coerceAtLeast(1e-4f)
    val scale = (radius * 2f) / maxDim
    val matrix = Matrix()
    matrix.postTranslate(-bounds.centerX(), -bounds.centerY())
    matrix.postScale(scale, scale)
    matrix.postTranslate(cx, cy)
    val out = android.graphics.Path()
    unit.transform(matrix, out)
    return out.asComposePath()
}

data class ExpressiveShapeHolder(
    val name: String,
    val polygon: RoundedPolygon,
) {
    val cachedShape: Shape by lazy { polygon.toShape() }
    fun toShape(): Shape = cachedShape
}

object VanshuM3EMaterialShapes {
    val Circle by lazy { ExpressiveShapeHolder("Circle", MaterialShapes.Circle) }
    val Square by lazy { ExpressiveShapeHolder("Square", MaterialShapes.Square) }
    val Pill by lazy { ExpressiveShapeHolder("Pill", MaterialShapes.Pill) }
    val Sunny by lazy { ExpressiveShapeHolder("Sunny", MaterialShapes.Sunny) }
    val Cookie4Sided by lazy { ExpressiveShapeHolder("Cookie 4-Sided", MaterialShapes.Cookie4Sided) }
    val Cookie7Sided by lazy { ExpressiveShapeHolder("Cookie 7-Sided", MaterialShapes.Cookie7Sided) }
    val Cookie9Sided by lazy { ExpressiveShapeHolder("Cookie 9-Sided", MaterialShapes.Cookie9Sided) }
    val Cookie12Sided by lazy { ExpressiveShapeHolder("Cookie 12-Sided", MaterialShapes.Cookie12Sided) }
    val Flower by lazy { ExpressiveShapeHolder("Flower", MaterialShapes.Flower) }
    val Clover4Leaf by lazy { ExpressiveShapeHolder("Clover 4-Leaf", MaterialShapes.Clover4Leaf) }
    val Clover8Leaf by lazy { ExpressiveShapeHolder("Clover 8-Leaf", MaterialShapes.Clover8Leaf) }
    val SoftBurst by lazy { ExpressiveShapeHolder("Soft Burst", MaterialShapes.SoftBurst) }
    val Puffy by lazy { ExpressiveShapeHolder("Puffy", MaterialShapes.Puffy) }
    val PuffyDiamond by lazy { ExpressiveShapeHolder("Puffy Diamond", MaterialShapes.PuffyDiamond) }
    val Burst by lazy { ExpressiveShapeHolder("Burst", MaterialShapes.Burst) }
    val Gem by lazy { ExpressiveShapeHolder("Gem", MaterialShapes.Gem) }
}

private val VanshuM3EBadgeMixedPool by lazy {
    listOf(
        VanshuM3EMaterialShapes.Cookie12Sided,
        VanshuM3EMaterialShapes.Sunny,
        VanshuM3EMaterialShapes.Flower,
        VanshuM3EMaterialShapes.Clover4Leaf,
        VanshuM3EMaterialShapes.Cookie9Sided,
        VanshuM3EMaterialShapes.SoftBurst,
        VanshuM3EMaterialShapes.Puffy,
        VanshuM3EMaterialShapes.Cookie7Sided,
    )
}

val ExpressiveButtonShape: Shape = RoundedCornerShape(50)

fun expressiveIconShape(preset: ExpressiveButtonPreset = VanshuM3EShapeState.preset): Shape = when (preset) {
    ExpressiveButtonPreset.PILL, ExpressiveButtonPreset.CIRCLE -> RoundedCornerShape(50)
    ExpressiveButtonPreset.COOKIE -> VanshuM3EMaterialShapes.Cookie12Sided.toShape()
    ExpressiveButtonPreset.FLOWER -> VanshuM3EMaterialShapes.Flower.toShape()
    ExpressiveButtonPreset.CLOVER -> VanshuM3EMaterialShapes.Clover4Leaf.toShape()
    ExpressiveButtonPreset.SUNNY -> VanshuM3EMaterialShapes.Sunny.toShape()
    ExpressiveButtonPreset.GEM -> VanshuM3EMaterialShapes.Gem.toShape()
    ExpressiveButtonPreset.GHOSTISH -> GhostishSearchShape
}

// Always the Ghostish shape, whatever shape preset the user picked (same idea as VanshuM3E's GhostishSearchShape).
val GhostishSearchShape: Shape by lazy { MaterialShapes.Ghostish.toShape() }

fun expressiveBadgeShapeForKey(key: Any?): Shape {
    if (!VanshuM3EShapeState.enabled) return RoundedCornerShape(14.dp)
    val idx = Math.floorMod(key?.hashCode() ?: 0, VanshuM3EBadgeMixedPool.size)
    return VanshuM3EBadgeMixedPool[idx].toShape()
}

// Smooth squircle-style rounded corner shape for headers & sheets.
fun SmoothRoundedShape(
    topStart: Dp = 0.dp,
    topEnd: Dp = 0.dp,
    bottomEnd: Dp = 0.dp,
    bottomStart: Dp = 0.dp,
): RoundedCornerShape = RoundedCornerShape(
    topStart = topStart,
    topEnd = topEnd,
    bottomEnd = bottomEnd,
    bottomStart = bottomStart,
)

@Composable
fun VanshuM3EIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    preset: ExpressiveButtonPreset? = null,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = VanshuM3ESpring.quick(),
        label = "expressiveIconScale",
    )
    val shape = expressiveIconShape(preset ?: VanshuM3EShapeState.preset)
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(shape),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        interactionSource = source,
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(iconSize))
        }
    }
}

enum class VanshuM3EGroupPosition { TOP, MIDDLE, BOTTOM, SINGLE }

fun vanshuM3EGroupPositionFor(index: Int, count: Int): VanshuM3EGroupPosition = when {
    count <= 1 -> VanshuM3EGroupPosition.SINGLE
    index == 0 -> VanshuM3EGroupPosition.TOP
    index == count - 1 -> VanshuM3EGroupPosition.BOTTOM
    else -> VanshuM3EGroupPosition.MIDDLE
}

fun vanshuM3EGroupShape(position: VanshuM3EGroupPosition): CornerBasedShape = when (position) {
    VanshuM3EGroupPosition.SINGLE -> RoundedCornerShape(24.dp)
    VanshuM3EGroupPosition.TOP -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
    VanshuM3EGroupPosition.BOTTOM -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    VanshuM3EGroupPosition.MIDDLE -> RoundedCornerShape(6.dp)
}

@Composable
fun rememberVanshuM3EGroupShape(position: VanshuM3EGroupPosition): CornerBasedShape = vanshuM3EGroupShape(position)

object VanshuM3EHeaderState {
    var enabled by mutableStateOf(true)
}
