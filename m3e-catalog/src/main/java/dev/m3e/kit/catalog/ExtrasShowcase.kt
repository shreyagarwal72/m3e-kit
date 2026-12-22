// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.m3e.kit.components.*
import dev.m3e.kit.icons.VanshuM3EIcons

@Composable
fun ExtrasShowcase() {
    var choice by remember { mutableStateOf("One") }
    var level by remember { mutableFloatStateOf(0.5f) }
    var order by remember { mutableStateOf(listOf("Home", "Search", "Library")) }
    var open by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        VanshuM3EExposedDropdown("Choice", listOf("One", "Two"), choice, { choice = it })
        VanshuM3EPasswordField("Password") {}
        VanshuM3EVerticalSlider(level, { level = it }, Modifier.height(160.dp))
        VanshuM3EWeekStepper(listOf(true, true, false, true))
        VanshuM3EScoreCard("Health", level, "Move the slider")
        VanshuM3EPermissionCollage(listOf(VanshuM3EIcons.Shield, VanshuM3EIcons.Star))
        VanshuM3ESelectionActions(listOf("Search" to { open = "search" }, "Top sheet" to { open = "top" }))
        VanshuM3ESelectionActions(listOf("Changes" to { open = "log" }, "Reorder" to { open = "order" }, "Crash" to { open = "crash" }))
    }
    val close = { open = "" }
    when (open) {
        "search" -> VanshuM3EFullScreenSearch(order, {}, close)
        "top" -> VanshuM3ETopSheet(close) { Text("Top sheet") }
        "log" -> VanshuM3EChangelogSheet("0.2.0", listOf("New components"), close)
        "order" -> VanshuM3EReorderSheet(order, { order = it }, close)
        "crash" -> VanshuM3ECrashDialog("Sample stack trace", {}, close)
    }
}
