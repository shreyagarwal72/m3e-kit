// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.m3e.kit.components.*
import dev.m3e.kit.icons.VanshuM3EIcons

@Composable
fun MoreShowcase() {
    var text by remember { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) }
    var on by remember { mutableStateOf(false) }
    var picker by remember { mutableIntStateOf(0) }
    var refreshing by remember { mutableStateOf(false) }

    LaunchedEffect(refreshing) {
        if (refreshing) {
            kotlinx.coroutines.delay(1500)
            refreshing = false
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        VanshuM3EPullToRefreshBox(refreshing, { refreshing = true }, Modifier.height(160.dp)) {
            LazyColumn(Modifier.fillMaxSize()) { items(8) { Text("Pull to refresh, row $it", Modifier.padding(12.dp)) } }
        }
        VanshuM3EContainedLoadingIndicator()
        VanshuM3ECircularProgress({ 0.6f })
        VanshuM3ESyncBar("Syncing", { 0.4f })
        VanshuM3ETabs(listOf("One", "Two", "Three"), tab, { tab = it })
        VanshuM3EPageIndicator(3, tab)
        VanshuM3EBadged(3) { VanshuM3EIconButton(VanshuM3EIcons.Star, "Star", {}) }
        VanshuM3EToggleButton("Toggle", on, { on = it })
        Row {
            VanshuM3ECheckbox(on, { on = it })
            VanshuM3ERadioButton(on, { on = !on })
        }
        VanshuM3EHoldButton("Hold to confirm", { on = true })
        VanshuM3ESuggestionSearch(text, { text = it }, listOf("Audio", "Display", "Security"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VanshuM3ETonalButton(onClick = { picker = 1 }) { Text("Date") }
            VanshuM3ETonalButton(onClick = { picker = 2 }) { Text("Time") }
        }
        VanshuM3EStateView(VanshuM3EIcons.Check, "Nothing here", "New items will show up here.")
        VanshuM3EFabMenu(listOf("Favorite" to VanshuM3EIcons.Star), {})
    }
    if (picker == 1) VanshuM3EDatePickerDialog({ picker = 0 }, {})
    if (picker == 2) VanshuM3ETimePickerDialog({ picker = 0 }, { _, _ -> })
}
