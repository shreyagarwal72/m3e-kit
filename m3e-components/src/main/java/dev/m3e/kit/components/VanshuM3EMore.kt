// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.components

import android.graphics.Bitmap
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Sort orders, timer lengths, apps: any single pick from a list. */
@Composable
fun VanshuM3EPickerSheet(title: String, options: List<String>, selected: String?, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(title, Modifier.padding(horizontal = 24.dp), style = MaterialTheme.typography.titleLarge)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            options.forEach {
                ListItem(
                    headlineContent = { Text(it) },
                    trailingContent = { RadioButton(it == selected, null) },
                    modifier = Modifier.clickable { onSelect(it); onDismiss() },
                )
            }
        }
    }
}

@Composable
fun VanshuM3EDurationGrid(minutes: List<Int>, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, Arrangement.spacedBy(8.dp)) {
        minutes.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { FilledTonalButton(onClick = { onSelect(it) }, modifier = Modifier.weight(1f)) { Text("$it min") } }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun VanshuM3EGradientTopBar(title: String, modifier: Modifier = Modifier) {
    TopAppBar(
        title = { Text(title) },
        modifier = modifier.background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primaryContainer, Color.Transparent))),
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
    )
}

/** Handles # headings, - bullets and plain lines. */
@Composable
fun VanshuM3EMarkdownCard(markdown: String, modifier: Modifier = Modifier) {
    ElevatedCard(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge) {
        Column(Modifier.padding(20.dp), Arrangement.spacedBy(6.dp)) {
            markdown.lines().forEach {
                when {
                    it.startsWith("#") -> Text(it.trimStart('#', ' '), style = MaterialTheme.typography.titleMedium)
                    it.startsWith("- ") -> Text("• " + it.drop(2))
                    else -> Text(it)
                }
            }
        }
    }
}

@Composable
fun VanshuM3EOnboarding(pages: List<Pair<String, String>>, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(pager, Modifier.weight(1f)) {
            Column(Modifier.fillMaxSize().padding(24.dp), Arrangement.Center, Alignment.CenterHorizontally) {
                Text(pages[it].first, style = MaterialTheme.typography.headlineMedium)
                Text(pages[it].second)
            }
        }
        VanshuM3EPageIndicator(pages.size, pager.currentPage)
        Button(onClick = {
            if (pager.currentPage == pages.lastIndex) onDone()
            else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
        }) { Text(if (pager.currentPage == pages.lastIndex) "Done" else "Next") }
    }
}

@Composable
fun VanshuM3EParallaxCarousel(count: Int, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) {
    val pager = rememberPagerState { count }
    HorizontalPager(pager, modifier.height(200.dp), pageSpacing = 12.dp) { page ->
        Box(Modifier.fillMaxSize().clip(MaterialTheme.shapes.extraLarge).background(MaterialTheme.colorScheme.secondaryContainer), Alignment.Center) {
            Box(Modifier.graphicsLayer {
                translationX = ((pager.currentPage - page) + pager.currentPageOffsetFraction) * size.width * 0.5f
            }) { content(page) }
        }
    }
}

@Composable
fun VanshuM3EExpressiveListItem(title: String, subtitle: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick, modifier = modifier.fillMaxWidth(),
        shape = if (active) MaterialTheme.shapes.extraLarge else MaterialTheme.shapes.medium,
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun VanshuM3ESeekBar(positionSec: Int, durationSec: Int, onSeek: (Int) -> Unit, modifier: Modifier = Modifier) {
    fun time(s: Int) = "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
    Column(modifier) {
        Slider(positionSec.toFloat(), { onSeek(it.toInt()) }, valueRange = 0f..durationSec.coerceAtLeast(1).toFloat())
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(time(positionSec))
            Text(time(durationSec))
        }
    }
}

@Composable
fun VanshuM3EVariableSlider(label: String, value: Int, range: IntRange, onValueChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text("$label: $value", style = MaterialTheme.typography.titleMedium)
        Slider(value.toFloat(), { onValueChange(it.toInt()) }, valueRange = range.first.toFloat()..range.last.toFloat())
    }
}

@Composable
fun VanshuM3EStreakCard(days: Int, modifier: Modifier = Modifier) =
    VanshuM3EScoreCard("$days day streak", (days % 7) / 7f, "Progress through this week", modifier)

@Composable
fun VanshuM3ELevelRing(level: Int, progress: Float, modifier: Modifier = Modifier) {
    Box(modifier.size(96.dp), Alignment.Center) {
        CircularWavyProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxSize())
        Text("Lv $level", style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun VanshuM3EAchievementBanner(title: String, progress: Float, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.tertiaryContainer) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
            Text(title)
            LinearWavyProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun VanshuM3ECallout(message: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier, shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.inverseSurface) {
        Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(message, Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text("Got it", color = MaterialTheme.colorScheme.inversePrimary) }
        }
    }
}

@Composable
fun VanshuM3EChatBubble(text: String, fromUser: Boolean, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(), if (fromUser) Alignment.CenterEnd else Alignment.CenterStart) {
        Surface(
            modifier = Modifier.widthIn(max = 280.dp), shape = MaterialTheme.shapes.extraLarge,
            color = if (fromUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        ) { Text(text, Modifier.padding(14.dp)) }
    }
}

/** The host app must already hold access to [root]; the picker stays inside it. */
@Composable
fun VanshuM3EFileExplorerSheet(root: File, onPick: (File) -> Unit, onDismiss: () -> Unit) {
    var dir by remember(root) { mutableStateOf(root) }
    val files = remember(dir) { dir.listFiles().orEmpty().sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() })) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(dir.name, Modifier.padding(horizontal = 24.dp), style = MaterialTheme.typography.titleLarge)
        if (dir != root) TextButton(onClick = { dir = dir.parentFile ?: root }) { Text("Up") }
        Column(Modifier.verticalScroll(rememberScrollState())) {
            if (files.isEmpty()) Text("No files here", Modifier.padding(24.dp))
            files.forEach {
                ListItem(
                    headlineContent = { Text(if (it.isDirectory) it.name + "/" else it.name) },
                    modifier = Modifier.clickable { if (it.isDirectory) dir = it else { onPick(it); onDismiss() } },
                )
            }
        }
    }
}

/** Square crop with pinch to zoom and drag to move. */
@Composable
fun VanshuM3EImageCropper(bitmap: Bitmap, onCrop: (Bitmap) -> Unit, modifier: Modifier = Modifier) {
    var box by remember { mutableFloatStateOf(1f) }
    var zoom by remember(bitmap) { mutableFloatStateOf(1f) }
    var center by remember(bitmap) { mutableStateOf(Offset(bitmap.width / 2f, bitmap.height / 2f)) }
    val shortSide = minOf(bitmap.width, bitmap.height)
    fun side() = (shortSide / zoom).toInt().coerceAtLeast(1)
    fun origin(): IntOffset {
        val s = side()
        return IntOffset(
            (center.x - s / 2f).toInt().coerceIn(0, bitmap.width - s),
            (center.y - s / 2f).toInt().coerceIn(0, bitmap.height - s),
        )
    }
    val image = remember(bitmap) { bitmap.asImageBitmap() }
    Column(modifier, Arrangement.spacedBy(12.dp)) {
        Canvas(
            Modifier.fillMaxWidth().aspectRatio(1f).onSizeChanged { box = it.width.toFloat() }
                .pointerInput(bitmap) {
                    detectTransformGestures { _, pan, scale, _ ->
                        zoom = (zoom * scale).coerceIn(1f, 8f)
                        val half = side() / 2f
                        val moved = center - pan * (side() / box)
                        center = Offset(
                            moved.x.coerceIn(half, maxOf(half, bitmap.width - half)),
                            moved.y.coerceIn(half, maxOf(half, bitmap.height - half)),
                        )
                    }
                },
        ) {
            drawImage(image, srcOffset = origin(), srcSize = IntSize(side(), side()), dstSize = IntSize(size.width.toInt(), size.height.toInt()))
        }
        Button(onClick = {
            val o = origin()
            onCrop(Bitmap.createBitmap(bitmap, o.x, o.y, side(), side()))
        }) { Text("Crop") }
    }
}

@Composable
fun VanshuM3ESplash(title: String, onFinished: () -> Unit, modifier: Modifier = Modifier, millis: Long = 1500) {
    val done by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        delay(millis)
        done()
    }
    Column(modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
        ContainedLoadingIndicator(Modifier.size(96.dp))
        Spacer(Modifier.height(24.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium)
    }
}
