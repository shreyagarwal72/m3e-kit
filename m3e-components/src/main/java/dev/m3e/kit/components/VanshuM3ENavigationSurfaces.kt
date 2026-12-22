// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun VanshuM3ECollapsingTopBar(title: String, scrollBehavior: TopAppBarScrollBehavior, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) =
    LargeTopAppBar(title = { Text(title) }, modifier = modifier, actions = actions, scrollBehavior = scrollBehavior)

@Composable
fun VanshuM3ENavigationRail(items: List<Pair<String, ImageVector>>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    NavigationRail(modifier) {
        items.forEachIndexed { i, (label, icon) ->
            NavigationRailItem(selected = i == selected, onClick = { onSelect(i) }, icon = { Icon(icon, null) }, label = { Text(label) })
        }
    }
}

@Composable
fun VanshuM3EDrawer(state: DrawerState, items: List<Pair<String, ImageVector>>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    ModalNavigationDrawer(
        drawerState = state,
        modifier = modifier,
        drawerContent = {
            ModalDrawerSheet {
                items.forEachIndexed { i, (label, icon) ->
                    NavigationDrawerItem(label = { Text(label) }, selected = i == selected, onClick = { onSelect(i) }, icon = { Icon(icon, null) })
                }
            }
        },
        content = content,
    )
}

@Composable
fun VanshuM3ETabs(titles: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    PrimaryTabRow(selectedTabIndex = selected, modifier = modifier) {
        titles.forEachIndexed { i, title -> Tab(selected = i == selected, onClick = { onSelect(i) }, text = { Text(title) }) }
    }
}

@Composable
fun VanshuM3EDropdownMenu(expanded: Boolean, onDismiss: () -> Unit, options: List<String>, onSelect: (Int) -> Unit) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, shape = MaterialTheme.shapes.large) {
        options.forEachIndexed { i, option -> DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(i); onDismiss() }) }
    }
}

/** Page dots for carousels and steps. */
@Composable
fun VanshuM3EPageIndicator(count: Int, current: Int, modifier: Modifier = Modifier) {
    Row(modifier, Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
        repeat(count) {
            val color = if (it == current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            Box(Modifier.size(if (it == current) 24.dp else 8.dp, 8.dp).clip(CircleShape).background(color))
        }
    }
}

@Composable
fun VanshuM3ESelectionHeader(count: Int, onClear: () -> Unit, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onClear) { Text("Clear") }
        Text("$count selected", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        actions()
    }
}

@Composable
fun VanshuM3EConfirmSheet(title: String, message: String, confirmLabel: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(24.dp), Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(message)
            Button(onClick = { onConfirm(); onDismiss() }, modifier = Modifier.fillMaxWidth()) { Text(confirmLabel) }
        }
    }
}
