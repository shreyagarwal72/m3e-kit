// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.m3e.kit.core.VanshuM3ECornerShapes
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Interactive Material 3 Expressive scrollbar inspired by PixelMusic's ExpressiveScrollBar.
 * Displays a draggable pill thumb with a floating label bubble while dragging or scrolling.
 */
@Composable
fun VanshuM3EExpressiveScrollBar(
    listState: LazyListState,
    totalItems: Int,
    labelProvider: (Int) -> String = { "Item ${it + 1}" },
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var trackHeightPx by remember { mutableStateOf(0) }
    var isDragging by remember { mutableStateOf(false) }
    val thumbHeightDp = 52.dp
    val thumbHeightPx = with(density) { thumbHeightDp.toPx() }

    val fraction by remember(totalItems) {
        derivedStateOf {
            if (totalItems <= 1) 0f
            else (listState.firstVisibleItemIndex.toFloat() / (totalItems - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
        }
    }

    val maxOffset = (trackHeightPx - thumbHeightPx).coerceAtLeast(0f)
    val thumbOffsetY = (fraction * maxOffset).roundToInt()

    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(120.dp)
            .padding(vertical = 12.dp, horizontal = 6.dp)
            .onSizeChanged { trackHeightPx = it.height },
        contentAlignment = Alignment.TopEnd,
    ) {
        // Track pill
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(6.dp)
                .clip(VanshuM3ECornerShapes.Pill)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f))
                .align(Alignment.CenterEnd),
        )

        // Draggable thumb + floating bubble
        Row(
            modifier = Modifier
                .offset { IntOffset(0, thumbOffsetY) }
                .pointerInput(totalItems, maxOffset) {
                    detectVerticalDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onVerticalDrag = { _, dragAmount ->
                            if (maxOffset > 0f && totalItems > 1) {
                                val nextFraction = ((thumbOffsetY + dragAmount) / maxOffset).coerceIn(0f, 1f)
                                val targetIndex = (nextFraction * (totalItems - 1)).roundToInt()
                                scope.launch {
                                    listState.scrollToItem(targetIndex)
                                }
                            }
                        },
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnimatedVisibility(
                visible = isDragging || listState.isScrollInProgress,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Surface(
                    shape = VanshuM3ECornerShapes.Pill,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 4.dp,
                ) {
                    Text(
                        text = labelProvider(listState.firstVisibleItemIndex),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(if (isDragging) 14.dp else 10.dp)
                    .height(thumbHeightDp)
                    .clip(VanshuM3ECornerShapes.Pill)
                    .background(
                        if (isDragging) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    ),
            )
        }
    }
}
