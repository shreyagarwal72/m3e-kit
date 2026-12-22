// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.m3e.kit.components.*

@Composable
fun LatestShowcase() {
    var value by remember { mutableIntStateOf(30) }
    var sheet by remember { mutableStateOf("") }
    val context = LocalContext.current
    val sample = remember {
        android.graphics.Bitmap.createBitmap(400, 300, android.graphics.Bitmap.Config.ARGB_8888).apply {
            val canvas = android.graphics.Canvas(this)
            canvas.drawColor(android.graphics.Color.DKGRAY)
            canvas.drawCircle(200f, 150f, 100f, android.graphics.Paint().apply { color = android.graphics.Color.YELLOW })
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        VanshuM3EGradientTopBar("Gradient bar")
        VanshuM3EMarkdownCard("# Help\n- First point")
        VanshuM3EOnboarding(listOf("Welcome" to "Page one", "Ready" to "Page two"), {}, Modifier.height(240.dp))
        VanshuM3EParallaxCarousel(3) { Text("Card ${it + 1}") }
        VanshuM3EExpressiveListItem("Song", "Artist", true, {})
        VanshuM3ESeekBar(value, 180, { value = it })
        VanshuM3EVariableSlider("Level", value, 0..180, { value = it })
        VanshuM3EDurationGrid(listOf(5, 10, 15, 30), { value = it })
        VanshuM3EStreakCard(4)
        VanshuM3ELevelRing(3, 0.6f)
        VanshuM3EAchievementBanner("First steps", 0.4f)
        VanshuM3ECallout("A short tip", {})
        VanshuM3EChatBubble("Hello", false)
        VanshuM3EChatBubble("Hi there", true)
        VanshuM3EImageCropper(sample, {})
        VanshuM3ESelectionActions(listOf("Picker" to { sheet = "pick" }, "Files" to { sheet = "files" }))
    }
    if (sheet == "pick") VanshuM3EPickerSheet("Sort by", listOf("Name", "Date"), "Name", {}, { sheet = "" })
    if (sheet == "files") VanshuM3EFileExplorerSheet(context.filesDir, {}, { sheet = "" })
}
