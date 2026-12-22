// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.catalog

import android.os.Bundle
import dev.m3e.kit.navigation.vanshuM3EPage
import dev.m3e.kit.navigation.VanshuM3ENavHost
import dev.m3e.kit.core.VanshuM3EMotion
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.animation.togetherWith
import androidx.compose.animation.AnimatedContent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.m3e.kit.components.VanshuM3EArcDial
import dev.m3e.kit.components.VanshuM3EBentoCategory
import dev.m3e.kit.components.VanshuM3EBentoGrid
import dev.m3e.kit.components.VanshuM3EBottomSheet
import dev.m3e.kit.components.VanshuM3EButton
import dev.m3e.kit.components.VanshuM3EChatInput
import dev.m3e.kit.components.VanshuM3EColorPickerRow
import dev.m3e.kit.components.VanshuM3EConnectedButtonGroup
import dev.m3e.kit.components.VanshuM3EConnectedButtonItem
import dev.m3e.kit.components.VanshuM3EDialog
import dev.m3e.kit.components.VanshuM3EFeaturedCard
import dev.m3e.kit.components.VanshuM3EFeaturedCarousel
import dev.m3e.kit.components.VanshuM3EGroup
import dev.m3e.kit.components.VanshuM3EGroupToggleRow
import dev.m3e.kit.components.VanshuM3EInfoCard
import dev.m3e.kit.components.VanshuM3ELinearProgress
import dev.m3e.kit.components.VanshuM3ELoadingIndicator
import dev.m3e.kit.components.VanshuM3EScaffold
import dev.m3e.kit.components.VanshuM3ESearchField
import dev.m3e.kit.components.VanshuM3ESectionLabel
import dev.m3e.kit.components.VanshuM3ESlider
import dev.m3e.kit.components.VanshuM3ESwitch
import dev.m3e.kit.components.VanshuM3ETag
import dev.m3e.kit.components.VanshuM3ETonalButton
import dev.m3e.kit.components.pixel.VanshuM3EScrollBar
import dev.m3e.kit.components.pixel.VanshuM3EWavyArcSlider
import dev.m3e.kit.core.VanshuM3EMaterialShapes
import dev.m3e.kit.core.VanshuM3ENavBarInset
import dev.m3e.kit.core.VanshuM3ESounds
import dev.m3e.kit.core.VanshuM3ETheme
import dev.m3e.kit.core.vanshuM3EBottomBlur
import dev.m3e.kit.core.vanshuM3ENavBarContentPadding
import dev.m3e.kit.icons.VanshuM3EIcons
import dev.m3e.kit.navigation.VanshuM3EFloatingNavBar
import dev.m3e.kit.navigation.VanshuM3ENavItem

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        VanshuM3ESounds.init(this)
        setContent { CatalogApp() }
    }
}

@Composable
private fun CatalogApp() {
    var dark by remember { mutableStateOf(false) }
    var dynamic by remember { mutableStateOf(true) }
    var bloom by remember { mutableStateOf(true) }
    var accent by remember { mutableStateOf("#4F6BF6") }
    var tab by remember { mutableStateOf("components") }

    VanshuM3ETheme(darkTheme = dark, dynamicColor = dynamic, bloomEnabled = bloom, customPrimaryHex = accent) {
        val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val navController = rememberNavController()
        val route = navController.currentBackStackEntryAsState().value?.destination?.route
        Box(Modifier.fillMaxSize()) {
        // Blur goes on the page, not the bar, so only what scrolls behind the bar is blurred.
        Box(Modifier.fillMaxSize().vanshuM3EBottomBlur(enabled = true, height = VanshuM3ENavBarInset + navInset + 40.dp)) {
        VanshuM3ENavHost(navController, startDestination = "home") {
        vanshuM3EPage(navController, "home") {
        VanshuM3EScaffold(
            title = if (tab == "theme") "Theme" else "VanshuM3E Kit",
            pageKey = tab,
            subtitle = "Material 3 Expressive",
            contentBehindNavBar = true,
        ) { padding ->
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    val order = listOf("components", "more", "theme")
                    val forward = order.indexOf(targetState) > order.indexOf(initialState)
                    VanshuM3EMotion.tabEnter(forward) togetherWith VanshuM3EMotion.tabExit(forward)
                },
                label = "tab",
            ) { current ->
            val listState = rememberLazyListState()
            Box(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = vanshuM3ENavBarContentPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (current == "theme") {
                    item {
                        VanshuM3EGroup(rowCount = 3) { index, position ->
                            when (index) {
                                0 -> VanshuM3EGroupToggleRow(VanshuM3EIcons.DarkMode, "Dark theme", checked = dark, onCheckedChange = { dark = it }, position = position)
                                1 -> VanshuM3EGroupToggleRow(VanshuM3EIcons.Palette, "Dynamic color", checked = dynamic, onCheckedChange = { dynamic = it }, position = position)
                                else -> VanshuM3EGroupToggleRow(VanshuM3EIcons.Star, "Page bloom", checked = bloom, onCheckedChange = { bloom = it }, position = position)
                            }
                        }
                    }
                    item { VanshuM3EColorPickerRow(label = "Accent (dynamic color off)", colorHex = accent, onColorChange = { accent = it }) }
                } else if (current == "more") {
                    item { MoreShowcase() }
                    item { ExtrasShowcase() }
                    item { LatestShowcase() }
                } else {
                    item { VanshuM3EButton(onClick = { navController.navigate("detail") }) { Text("Open detail page") } }
                    item { ComponentShowcase() }
                }
            }
            VanshuM3EScrollBar(listState = listState, modifier = Modifier.align(Alignment.CenterEnd).padding(top = vanshuM3ENavBarContentPadding().calculateTopPadding(), bottom = VanshuM3ENavBarInset + navInset))
            }
            }
        }
        }
        vanshuM3EPage(navController, "detail") {
            VanshuM3EScaffold(title = "Detail", onBack = { navController.popBackStack() }) { padding ->
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("Swipe from the edge to go back")
                }
            }
        }
        }
        }
                VanshuM3EFloatingNavBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    destinations = listOf(
                        VanshuM3ENavItem("components", "Components", VanshuM3EIcons.Widgets),
                        VanshuM3ENavItem("more", "More", VanshuM3EIcons.Layers),
                        VanshuM3ENavItem("theme", "Theme", VanshuM3EIcons.Palette),
                    ),
                    selectedId = tab,
                    detailTitle = if (route == "detail") "Detail" else null,
                    onBack = { navController.popBackStack() },
                    onSelect = { tab = it },
                    onSearch = { tab = "components" },
                )
        }
    }
}

@Composable
private fun ComponentShowcase() {
    var query by remember { mutableStateOf("") }
    var chat by remember { mutableStateOf("") }
    var slider by remember { mutableFloatStateOf(0.6f) }
    var segment by remember { mutableIntStateOf(0) }
    var on by remember { mutableStateOf(true) }
    var dialog by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        VanshuM3ESearchField(query = query, onQueryChange = { query = it })

        VanshuM3ESectionLabel("Carousel")
        VanshuM3EFeaturedCarousel(
            items = listOf(
                VanshuM3EFeaturedCard("one", "Expressive", "Shapes and motion", VanshuM3EIcons.Bolt, onClick = {}),
                VanshuM3EFeaturedCard("two", "Containment", "Grouped cards", VanshuM3EIcons.Layers, onClick = {}),
            ),
        )

        VanshuM3ESectionLabel("Bento")
        VanshuM3EBentoGrid(
            tiles = listOf(
                VanshuM3EBentoCategory("audio", "Audio", "Sound tools", VanshuM3EIcons.MusicNote, Color(0xFF4CAF50), VanshuM3EMaterialShapes.Pill) to 4,
                VanshuM3EBentoCategory("security", "Security", "Protection", VanshuM3EIcons.Shield, Color(0xFF43A047), VanshuM3EMaterialShapes.Flower) to 2,
            ),
            onOpen = {},
        )

        VanshuM3ESectionLabel("Controls")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            VanshuM3EButton(onClick = { dialog = true }) { Text("Dialog") }
            VanshuM3ETonalButton(onClick = { sheet = true }) { Text("Sheet") }
            VanshuM3ESwitch(checked = on, onCheckedChange = { on = it })
            VanshuM3ETag("New")
        }
        VanshuM3EConnectedButtonGroup(
            items = listOf("Day", "Week", "Month").mapIndexed { i, label -> VanshuM3EConnectedButtonItem(label, selected = i == segment) },
            selectedIndex = segment,
            onSelect = { segment = it },
        )
        VanshuM3ESlider(value = slider, onValueChange = { slider = it })
        VanshuM3EWavyArcSlider(value = slider, onValueChange = { slider = it }, modifier = Modifier.size(160.dp))
        VanshuM3ELinearProgress(modifier = Modifier.fillMaxWidth(), progress = { slider })

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            VanshuM3ELoadingIndicator()
            VanshuM3EArcDial(value = slider, label = "Level", onValueChange = { slider = it })
        }

        VanshuM3EChatInput(value = chat, onValueChange = { chat = it }, onSend = { chat = "" }, onStop = {}, busy = false)
        VanshuM3EInfoCard(icon = VanshuM3EIcons.Check, title = "All caught up", subtitle = "Nothing left to show.")
    }

    if (dialog) {
        VanshuM3EDialog(onDismissRequest = { dialog = false }, title = "Dialog", onConfirm = { dialog = false }) {
            Text("Expressive dialog with adaptive blur.")
        }
    }
    if (sheet) {
        VanshuM3EBottomSheet(onDismissRequest = { sheet = false }, title = "Bottom sheet") {
            Text("Sheet content", modifier = Modifier.padding(16.dp))
        }
    }
}
