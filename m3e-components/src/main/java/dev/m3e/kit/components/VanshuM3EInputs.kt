// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun VanshuM3ECircularProgress(progress: () -> Float, modifier: Modifier = Modifier) =
    CircularWavyProgressIndicator(progress = progress, modifier = modifier)

@Composable
fun VanshuM3ESyncBar(label: String, progress: () -> Float, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        LinearWavyProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
    }
}

/** For empty, error and offline screens. */
@Composable
fun VanshuM3EStateView(icon: ImageVector, title: String, message: String, modifier: Modifier = Modifier, actionLabel: String? = null, onAction: () -> Unit = {}) {
    Column(modifier.fillMaxWidth().padding(24.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        Icon(icon, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(message, style = MaterialTheme.typography.bodyMedium)
        if (actionLabel != null) FilledTonalButton(onClick = onAction) { Text(actionLabel) }
    }
}

@Composable
fun VanshuM3EBadged(count: Int, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) =
    BadgedBox(badge = { if (count > 0) Badge { Text("$count") } }, modifier = modifier, content = content)

@Composable
fun VanshuM3EIconButton(icon: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) =
    FilledTonalIconButton(onClick = onClick, modifier = modifier) { Icon(icon, description) }

@Composable
fun VanshuM3EToggleButton(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) =
    ToggleButton(checked = checked, onCheckedChange = onCheckedChange, modifier = modifier) { Text(label) }

@Composable
fun VanshuM3EHoldButton(label: String, onConfirm: () -> Unit, modifier: Modifier = Modifier, holdMillis: Int = 1500) {
    val fill = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val confirm by rememberUpdatedState(onConfirm)
    Box(
        modifier.height(56.dp).fillMaxWidth().clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .pointerInput(holdMillis) {
                detectTapGestures(onPress = {
                    val job = scope.launch {
                        fill.animateTo(1f, tween(holdMillis, easing = LinearEasing))
                        confirm()
                    }
                    tryAwaitRelease()
                    job.cancel()
                    scope.launch { fill.snapTo(0f) }
                })
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.matchParentSize().graphicsLayer { alpha = fill.value }.background(MaterialTheme.colorScheme.primaryContainer))
        Text(label)
    }
}

@Composable
fun VanshuM3EFabMenu(items: List<Pair<String, ImageVector>>, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    FloatingActionButtonMenu(
        expanded = open,
        modifier = modifier,
        button = {
            ToggleFloatingActionButton(checked = open, onCheckedChange = { open = it }) {
                Icon(if (open) Icons.Rounded.Close else Icons.Rounded.Add, "Menu")
            }
        },
    ) {
        items.forEachIndexed { i, (label, icon) ->
            FloatingActionButtonMenuItem(onClick = { open = false; onSelect(i) }, text = { Text(label) }, icon = { Icon(icon, null) })
        }
    }
}

@Composable
fun VanshuM3ECheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) =
    Checkbox(checked, onCheckedChange, modifier)

@Composable
fun VanshuM3ERadioButton(selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) =
    RadioButton(selected, onClick, modifier)

@Composable
fun VanshuM3ETextField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, error: String? = null) =
    OutlinedTextField(
        value = value, onValueChange = onValueChange, modifier = modifier.fillMaxWidth(),
        label = { Text(label) }, isError = error != null,
        supportingText = error?.let { { Text(it) } },
        shape = MaterialTheme.shapes.large,
    )

@Composable
fun VanshuM3ESuggestionSearch(query: String, onQueryChange: (String) -> Unit, suggestions: List<String>, modifier: Modifier = Modifier) {
    Column(modifier) {
        VanshuM3ETextField(query, onQueryChange, "Search")
        if (query.isNotBlank()) suggestions.filter { it.contains(query, true) && it != query }.take(5).forEach {
            DropdownMenuItem(text = { Text(it) }, onClick = { onQueryChange(it) })
        }
    }
}

@Composable
fun VanshuM3EDatePickerDialog(onDismiss: () -> Unit, onPick: (Long?) -> Unit) {
    val state = rememberDatePickerState()
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onPick(state.selectedDateMillis); onDismiss() }) { Text("OK") } },
    ) { DatePicker(state) }
}

@Composable
fun VanshuM3ETimePickerDialog(onDismiss: () -> Unit, onPick: (Int, Int) -> Unit) {
    val state = rememberTimePickerState()
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onPick(state.hour, state.minute); onDismiss() }) { Text("OK") } },
        text = { TimePicker(state) },
    )
}
