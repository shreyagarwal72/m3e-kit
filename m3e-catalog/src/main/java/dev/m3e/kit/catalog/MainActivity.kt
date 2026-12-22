package dev.m3e.kit.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.m3e.kit.components.*
import dev.m3e.kit.core.M3ESeedPalette
import dev.m3e.kit.core.M3EShapes
import dev.m3e.kit.core.M3ETheme
import dev.m3e.kit.icons.M3EIcons
import dev.m3e.kit.navigation.M3EExpressiveHeader
import dev.m3e.kit.navigation.M3EFloatingNavBar
import dev.m3e.kit.navigation.M3ENavItem

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            M3ECatalogApp()
        }
    }
}

@Composable
fun M3ECatalogApp() {
    var darkTheme by remember { mutableStateOf(false) }
    var dynamicColor by remember { mutableStateOf(false) }
    var solidIcons by remember { mutableStateOf(true) }
    var expressiveHeader by remember { mutableStateOf(true) }
    var seedPalette by remember { mutableStateOf(M3ESeedPalette.INDIGO) }
    var selectedTab by remember { mutableStateOf("all") }

    M3ETheme(
        darkTheme = darkTheme,
        dynamicColor = dynamicColor,
        seedPalette = seedPalette,
        solidIcons = solidIcons,
        expressiveHeader = expressiveHeader,
    ) {
        val navItems = listOf(
            M3ENavItem("all", "All", M3EIcons.Widgets),
            M3ENavItem("controls", "Controls", M3EIcons.Bolt),
            M3ENavItem("theme", "Theme", M3EIcons.Palette),
        )

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    M3EFloatingNavBar(
                        items = navItems,
                        selectedId = selectedTab,
                        onSelect = { selectedTab = it },
                    )
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                M3EExpressiveHeader(
                    title = when (selectedTab) {
                        "controls" -> "Controls"
                        "theme" -> "Theme Tuner"
                        else -> "M3E Kit"
                    },
                    subtitle = "Spectra · Petal · PixelMusic · Zenith",
                    trailing = {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(M3EShapes.Pill)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .clickable { darkTheme = !darkTheme },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (darkTheme) M3EIcons.LightMode else M3EIcons.DarkMode,
                                contentDescription = "Toggle Theme",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    },
                )

                when (selectedTab) {
                    "controls" -> ControlsTab()
                    "theme" -> ThemeTab(
                        darkTheme = darkTheme,
                        onDarkTheme = { darkTheme = it },
                        dynamicColor = dynamicColor,
                        onDynamicColor = { dynamicColor = it },
                        solidIcons = solidIcons,
                        onSolidIcons = { solidIcons = it },
                        expressiveHeader = expressiveHeader,
                        onExpressiveHeader = { expressiveHeader = it },
                        seedPalette = seedPalette,
                        onSeedPalette = { seedPalette = it },
                    )
                    else -> AllComponentsTab()
                }
            }
        }
    }
}

@Composable
private fun AllComponentsTab() {
    val listState = rememberLazyListState()
    var query by remember { mutableStateOf("") }
    var chatText by remember { mutableStateOf("") }
    var sliderValue by remember { mutableFloatStateOf(0.64f) }
    var segIndex by remember { mutableIntStateOf(0) }
    var toggleA by remember { mutableStateOf(true) }
    var toggleB by remember { mutableStateOf(false) }
    var switchOn by remember { mutableStateOf(true) }

    val sectionLabels = listOf(
        "Search", "Carousel", "Bento", "Grouped", "Buttons",
        "Toggles", "Sliders", "Progress", "Chat", "Empty",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 24.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                M3ESearchBar(query = query, onQueryChange = { query = it })
            }
            item {
                M3ESectionHeader("Featured Carousel", "Spectra + Petal expressive cards")
                M3EFeaturedCarousel(
                    items = listOf(
                        M3EFeaturedCardData("Spectra", "Containment & bento", "Core", M3EIcons.Bolt, Color(0xFF4F6BF6)),
                        M3EFeaturedCardData("Petal", "Fluid pills & blur", "UI", M3EIcons.Explore, Color(0xFFD84B78)),
                        M3EFeaturedCardData("PixelMusic", "Expressive scrollbar", "Motion", M3EIcons.Music, Color(0xFF7C4DFF)),
                        M3EFeaturedCardData("Zenith", "Gauges & grouped rows", "Data", M3EIcons.Shield, Color(0xFF1B8A6B)),
                    ),
                )
            }
            item {
                M3ESectionHeader("Bento Tiles", "Borderless tonal metrics")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    M3EBentoTile("Components", "24", M3EIcons.Widgets, modifier = Modifier.weight(1f))
                    M3EBentoTile("Sources", "4", M3EIcons.Layers, modifier = Modifier.weight(1f))
                }
            }
            item {
                M3ESectionHeader("Grouped List Card", "Adaptive outer/inner radii")
                M3EGroupedCard(itemCount = 3) { index ->
                    when (index) {
                        0 -> M3EListRow("Notifications", "Instant haptic feedback", M3EIcons.Notifications, trailing = {
                            M3ESwitch(checked = switchOn, onCheckedChange = { switchOn = it })
                        })
                        1 -> M3EListRow("Bookmarks", "Saved M3E presets", M3EIcons.Bookmark, trailing = {
                            M3EBadge("12")
                        })
                        else -> M3EListRow("Adaptive Icons", "Switches Rounded / Outlined", M3EIcons.Star)
                    }
                }
            }
            item {
                M3ESectionHeader("Buttons & Badges")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    M3EPrimaryButton("Primary", onClick = {}, icon = M3EIcons.Add)
                    M3ETonalButton("Tonal", onClick = {}, icon = M3EIcons.Check)
                }
            }
            item {
                M3ESectionHeader("Toggles & Segmented Row")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    M3ETogglePill("Active", toggleA, { toggleA = !toggleA }, M3EIcons.Check)
                    M3ETogglePill("Outline", toggleB, { toggleB = !toggleB }, M3EIcons.Star)
                }
                Spacer(Modifier.height(10.dp))
                M3ESegmentedRow(
                    options = listOf("Day", "Week", "Month"),
                    selectedIndex = segIndex,
                    onSelect = { segIndex = it },
                )
            }
            item {
                M3ESectionHeader("Sliders & Wavy Arc", "Spectra + PixelMusic")
                M3EFancySlider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    label = "Corner Expressiveness",
                )
                Spacer(Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    M3EWavyArcSlider(progress = sliderValue, label = "Arc Preview")
                }
            }
            item {
                M3ESectionHeader("Progress & Gauge", "Loading & Zenith StreakGauge")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    M3EContainedLoadingIndicator()
                    M3EStreakGauge(progress = sliderValue, label = "Streak", valueText = "${(sliderValue * 30).toInt()}d")
                }
                Spacer(Modifier.height(12.dp))
                M3EWavyProgressBar(progress = sliderValue)
            }
            item {
                M3ESectionHeader("Chat Input")
                M3EChatInput(text = chatText, onTextChange = { chatText = it }, onSend = { chatText = "" })
            }
            item {
                M3ESectionHeader("Empty State Blob")
                M3EEmptyStateBlob(
                    title = "All caught up",
                    subtitle = "Drag the expressive scrollbar on the right to jump between sections.",
                    icon = M3EIcons.SparkleFallback(),
                )
            }
        }

        // PixelMusic-inspired interactive expressive scrollbar
        M3EExpressiveScrollBar(
            listState = listState,
            totalItems = sectionLabels.size,
            labelProvider = { idx -> sectionLabels.getOrElse(idx) { "Item ${idx + 1}" } },
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
private fun M3EIcons.SparkleFallback() = M3EIcons.Star

@Composable
private fun ControlsTab() {
    var seg by remember { mutableIntStateOf(1) }
    var slider by remember { mutableFloatStateOf(0.5f) }
    var checked by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            M3ESectionHeader("Interactive Controls")
            M3ESegmentedRow(listOf("Compact", "Expressive", "Spacious"), seg, { seg = it })
        }
        item {
            M3EFancySlider(slider, { slider = it }, "Intensity")
            Spacer(Modifier.height(8.dp))
            M3EWavyProgressBar(progress = slider)
        }
        item {
            M3EGroupedCard(itemCount = 2) { idx ->
                if (idx == 0) {
                    M3EListRow("Haptics", "Tactile click feedback", M3EIcons.Bolt, trailing = {
                        M3ESwitch(checked, { checked = it })
                    })
                } else {
                    M3EListRow("Live Preview", "Drag sliders above to animate", M3EIcons.Star, trailing = {
                        M3EBadge("${(slider * 100).toInt()}%")
                    })
                }
            }
        }
    }
}

@Composable
private fun ThemeTab(
    darkTheme: Boolean,
    onDarkTheme: (Boolean) -> Unit,
    dynamicColor: Boolean,
    onDynamicColor: (Boolean) -> Unit,
    solidIcons: Boolean,
    onSolidIcons: (Boolean) -> Unit,
    expressiveHeader: Boolean,
    onExpressiveHeader: (Boolean) -> Unit,
    seedPalette: M3ESeedPalette,
    onSeedPalette: (M3ESeedPalette) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            M3ESectionHeader("Seed Palette", "Switch live across all components")
            M3EGroupedCard(itemCount = M3ESeedPalette.entries.size) { index ->
                val palette = M3ESeedPalette.entries[index]
                M3EListRow(
                    title = palette.label,
                    subtitle = if (palette == seedPalette) "Active" else "Tap to apply",
                    icon = M3EIcons.Palette,
                    onClick = { onSeedPalette(palette) },
                    trailing = {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(M3EShapes.Pill)
                                .background(palette.seed),
                        )
                    },
                )
            }
        }
        item {
            M3ESectionHeader("Appearance Flags")
            M3EGroupedCard(itemCount = 4) { index ->
                when (index) {
                    0 -> M3EListRow("Dark Theme", "Toggle light/dark tokens", M3EIcons.DarkMode, trailing = {
                        M3ESwitch(darkTheme, onDarkTheme)
                    })
                    1 -> M3EListRow("Dynamic Color", "Material You (Android 12+)", M3EIcons.Palette, trailing = {
                        M3ESwitch(dynamicColor, onDynamicColor)
                    })
                    2 -> M3EListRow("Solid Icons", "Rounded vs Outlined registry", M3EIcons.Star, trailing = {
                        M3ESwitch(solidIcons, onSolidIcons)
                    })
                    else -> M3EListRow("Expressive Header", "Large display header scale", M3EIcons.Layers, trailing = {
                        M3ESwitch(expressiveHeader, onExpressiveHeader)
                    })
                }
            }
        }
    }
}
