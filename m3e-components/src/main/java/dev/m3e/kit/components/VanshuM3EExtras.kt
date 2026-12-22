// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun VanshuM3EExposedDropdown(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(open, { open = it }, modifier) {
        OutlinedTextField(
            value = selected, onValueChange = {}, readOnly = true, label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(open) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
        )
        ExposedDropdownMenu(open, { open = false }) {
            options.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { onSelect(it); open = false }) }
        }
    }
}

@Composable
fun VanshuM3EPasswordField(label: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    val state = rememberTextFieldState()
    LaunchedEffect(state) { snapshotFlow { state.text.toString() }.collect(onChange) }
    OutlinedSecureTextField(state = state, label = { Text(label) }, modifier = modifier.fillMaxWidth())
}

@Composable
fun VanshuM3EVerticalSlider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier) {
    Slider(
        value = value, onValueChange = onValueChange,
        modifier = modifier
            .graphicsLayer { rotationZ = -90f }
            .layout { measurable, c ->
                val p = measurable.measure(Constraints(c.minHeight, c.maxHeight, c.minWidth, c.maxWidth))
                layout(p.height, p.width) { p.place(-(p.width - p.height) / 2, (p.width - p.height) / 2) }
            },
    )
}

@Composable
fun VanshuM3EFlexibleTopBar(title: String, subtitle: String, modifier: Modifier = Modifier) =
    MediumFlexibleTopAppBar(title = { Text(title) }, subtitle = { Text(subtitle) }, modifier = modifier)

@Composable
fun VanshuM3EBottomBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) =
    FlexibleBottomAppBar(modifier = modifier, content = content)

@Composable
fun VanshuM3EWideRail(items: List<Pair<String, ImageVector>>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    WideNavigationRail(modifier) {
        items.forEachIndexed { i, (label, icon) ->
            WideNavigationRailItem(selected = i == selected, onClick = { onSelect(i) }, icon = { Icon(icon, null) }, label = { Text(label) }, railExpanded = false)
        }
    }
}

/** Two panes on wide screens, one on phones. */
@Composable
fun VanshuM3EListDetail(showDetail: Boolean, list: @Composable () -> Unit, detail: @Composable () -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        if (maxWidth >= 600.dp) {
            Row {
                Box(Modifier.weight(1f)) { list() }
                Box(Modifier.weight(2f)) { detail() }
            }
        } else if (showDetail) detail() else list()
    }
}

/** Also serves as settings search. */
@Composable
fun VanshuM3EFullScreenSearch(items: List<String>, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    Dialog(onDismiss, DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().padding(16.dp).verticalScroll(rememberScrollState())) {
                TextButton(onClick = onDismiss) { Text("Close") }
                VanshuM3ETextField(query, { query = it }, "Search")
                items.filter { it.contains(query, true) }.forEach {
                    ListItem(headlineContent = { Text(it) }, trailingContent = { TextButton(onClick = { onPick(it); onDismiss() }) { Text("Open") } })
                }
            }
        }
    }
}

@Composable
fun VanshuM3ETopSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismiss, DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize(), Alignment.TopCenter) {
            Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Column(Modifier.padding(24.dp)) {
                    content()
                    TextButton(onClick = onDismiss) { Text("Close") }
                }
            }
        }
    }
}

@Composable
fun VanshuM3EChangelogSheet(version: String, changes: List<String>, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(24.dp).verticalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
            Text("What's new in $version", style = MaterialTheme.typography.headlineSmall)
            changes.forEach { Text("• $it") }
        }
    }
}

@Composable
fun VanshuM3EReorderSheet(items: List<String>, onReorder: (List<String>) -> Unit, onDismiss: () -> Unit) {
    fun swap(a: Int, b: Int) = onReorder(items.toMutableList().also { it[a] = items[b]; it[b] = items[a] })
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            items.forEachIndexed { i, item ->
                ListItem(headlineContent = { Text(item) }, trailingContent = {
                    Row {
                        IconButton({ swap(i, i - 1) }, enabled = i > 0) { Icon(Icons.Rounded.KeyboardArrowUp, "Move up") }
                        IconButton({ swap(i, i + 1) }, enabled = i < items.lastIndex) { Icon(Icons.Rounded.KeyboardArrowDown, "Move down") }
                    }
                })
            }
        }
    }
}

@Composable
fun VanshuM3ESelectionActions(actions: List<Pair<String, () -> Unit>>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
        actions.forEach { (label, run) -> FilledTonalButton(onClick = run, modifier = Modifier.weight(1f)) { Text(label) } }
    }
}

@Composable
fun VanshuM3EWeekStepper(done: List<Boolean>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        "MTWTFSS".forEachIndexed { i, day ->
            FilterChipDay(day.toString(), done.getOrElse(i) { false })
        }
    }
}

@Composable
private fun FilterChipDay(day: String, done: Boolean) {
    Surface(shape = MaterialTheme.shapes.extraLarge, color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest) {
        Box(Modifier.size(36.dp), Alignment.Center) { Text(day) }
    }
}

@Composable
fun VanshuM3EScoreCard(title: String, score: Float, caption: String, modifier: Modifier = Modifier) {
    ElevatedCard(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge) {
        Row(Modifier.padding(20.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                CircularWavyProgressIndicator(progress = { score }, modifier = Modifier.size(72.dp))
                Text("${(score * 100).toInt()}")
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(caption)
            }
        }
    }
}

@Composable
fun VanshuM3ECrashDialog(report: String, onCopy: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("The app crashed") },
        text = { Text(report, Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState())) },
        confirmButton = { TextButton(onClick = { onCopy(report) }) { Text("Copy report") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
fun VanshuM3EPermissionCollage(icons: List<ImageVector>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), Arrangement.spacedBy((-8).dp, Alignment.CenterHorizontally)) {
        icons.forEach {
            Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(it, null, Modifier.padding(16.dp).size(32.dp))
            }
        }
    }
}
