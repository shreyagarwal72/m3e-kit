// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.components
import dev.m3e.kit.core.ExpressiveShapeHolder
import dev.m3e.kit.core.vanshuM3EPressScale
import dev.m3e.kit.core.rememberReduceMotion
import dev.m3e.kit.core.vanshuM3EContainer
import dev.m3e.kit.core.toShape
import androidx.compose.foundation.basicMarquee

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** One tile of [VanshuM3EBentoGrid]. */
data class VanshuM3EBentoCategory(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val hue: Color,
    val shape: ExpressiveShapeHolder,
)

/** Pastel container + legible content tone for a fixed hue, in light and dark. */
@Composable
fun vanshuM3EBentoColors(hue: Color): Pair<Color, Color> {
    val hsl = FloatArray(3).also { androidx.core.graphics.ColorUtils.colorToHSL(hue.toArgb(), it) }
    val light = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val bg = Color.hsl(hsl[0], (hsl[1] * .7f).coerceAtMost(.75f), if (light) .88f else .26f)
    val fg = Color.hsl(hsl[0], hsl[1].coerceAtMost(.8f), if (light) .3f else .82f)
    return bg to fg
}

/** Slowly turning decorative shape used behind tiles and page heroes. */
@Composable
fun VanshuM3EBentoSpinner(
    shape: ExpressiveShapeHolder,
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    periodMs: Int = 24_000,
) {
    val still = rememberReduceMotion()
    val turn = if (still) {
        0f
    } else {
        rememberInfiniteTransition(label = "bento_spin").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(periodMs, easing = LinearEasing), RepeatMode.Restart),
            label = "bento_spin_angle",
        ).value
    }
    Box(
        modifier
            .size(size)
            .graphicsLayer { rotationZ = turn }
            .background(color, shape.toShape()),
    )
}

/**
 * Tile title that never shows an ellipsis. Full-size tiles may wrap multi-word titles onto a second line; if any single word is still wider than the tile, the text steps down in size until it fits.
 */
@Composable
private fun VanshuM3EBentoTitle(text: String, style: TextStyle, allowWrap: Boolean, modifier: Modifier = Modifier) {
    val wrap = allowWrap && text.contains(' ')
    var scale by remember(text, style) { mutableFloatStateOf(1f) }
    val base = style.fontSize
    Text(
        text,
        modifier = modifier,
        style = style.copy(
            fontSize = if (base.isSpecified) base * scale else base,
            lineHeight = if (style.lineHeight.isSpecified) style.lineHeight * scale else style.lineHeight,
        ),
        maxLines = if (wrap) 2 else 1,
        softWrap = wrap,
        overflow = TextOverflow.Clip,
        onTextLayout = { r ->
            // didOverflowWidth is true when a word (or the whole one-line title) is wider than the slot.
            if (r.didOverflowWidth && scale > 0.55f) scale *= 0.92f
        },
    )
}

@Composable
fun VanshuM3EBentoTile(
    category: VanshuM3EBentoCategory,
    count: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    countLabel: (Int) -> String = { if (it == 1) "1 item" else "$it items" },
    onClick: () -> Unit,
) {
    val (bg, fg) = vanshuM3EBentoColors(category.hue)
    val source = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier
            .vanshuM3EContainer("cat_${category.id}", isPage = false)
            .vanshuM3EPressScale(source, 0.96f)
            .clip(shape)
            .background(bg)
            .clickable(source, ripple(), onClick = onClick),
    ) {
        VanshuM3EBentoSpinner(
            category.shape,
            fg.copy(alpha = .1f),
            if (compact) 120.dp else 168.dp,
            Modifier.align(Alignment.BottomEnd).offset(36.dp, 36.dp),
        )
        CompositionLocalProvider(LocalContentColor provides fg) {
            Column(Modifier.fillMaxSize().padding(18.dp)) {
                Box(
                    Modifier.size(44.dp).background(fg.copy(alpha = .14f), category.shape.toShape()),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(category.icon, contentDescription = null, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.weight(1f))
                VanshuM3EBentoTitle(
                    category.title,
                    MaterialTheme.typography.titleLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                    allowWrap = !compact,
                )
                if (!compact) {
                    Text(
                        category.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = fg.copy(alpha = .8f),
                        maxLines = 2,
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 1200),
                    )
                }
                Text(
                    countLabel(count),
                    style = MaterialTheme.typography.labelLarge,
                    color = fg.copy(alpha = .8f),
                    modifier = Modifier.padding(top = if (compact) 2.dp else 6.dp),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Bento layout: wide strip, one tall tile beside two stacked ones, a pair, repeat.
 * Slot sizes are fixed, so the grid never breaks. At large font scales it falls back to a single
 * column of full-width tiles so text is never clipped.
 */
@Composable
fun VanshuM3EBentoGrid(
    tiles: List<Pair<VanshuM3EBentoCategory, Int>>,
    onOpen: (VanshuM3EBentoCategory) -> Unit,
    modifier: Modifier = Modifier,
    countLabel: (Int) -> String = { if (it == 1) "1 item" else "$it items" },
) {
    val fontScale = LocalDensity.current.fontScale
    val gap = 8.dp
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        if (fontScale > 1.3f) {
            tiles.forEach { (c, n) ->
                VanshuM3EBentoTile(c, n, Modifier.fillMaxWidth().height(148.dp), countLabel = countLabel) { onOpen(c) }
            }
            return@Column
        }
        var i = 0
        val pattern = listOf(1, 3, 2)
        var p = 0
        while (i < tiles.size) {
            val want = pattern[p % pattern.size]
            val left = tiles.size - i
            when {
                want == 1 -> {
                    val (c, n) = tiles[i]
                    VanshuM3EBentoTile(c, n, Modifier.fillMaxWidth().height(148.dp), countLabel = countLabel) { onOpen(c) }
                    i += 1
                }
                want == 3 && left >= 3 -> {
                    val (a, an) = tiles[i]
                    val (b, bn) = tiles[i + 1]
                    val (d, dn) = tiles[i + 2]
                    Row(Modifier.fillMaxWidth().height(268.dp), horizontalArrangement = Arrangement.spacedBy(gap)) {
                        VanshuM3EBentoTile(a, an, Modifier.weight(1f).fillMaxHeight(), countLabel = countLabel) { onOpen(a) }
                        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(gap)) {
                            VanshuM3EBentoTile(b, bn, Modifier.fillMaxWidth().weight(1f), compact = true, countLabel = countLabel) { onOpen(b) }
                            VanshuM3EBentoTile(d, dn, Modifier.fillMaxWidth().weight(1f), compact = true, countLabel = countLabel) { onOpen(d) }
                        }
                    }
                    i += 3
                }
                else -> {
                    // Pair, or the leftover tiles when fewer remain than the pattern wants.
                    val take = minOf(2, left)
                    Row(Modifier.fillMaxWidth().height(132.dp), horizontalArrangement = Arrangement.spacedBy(gap)) {
                        for (k in 0 until take) {
                            val (c, n) = tiles[i + k]
                            VanshuM3EBentoTile(c, n, Modifier.weight(1f).fillMaxHeight(), compact = true, countLabel = countLabel) { onOpen(c) }
                        }
                        if (take == 1) Spacer(Modifier.weight(1f))
                    }
                    i += take
                }
            }
            p++
        }
    }
}
