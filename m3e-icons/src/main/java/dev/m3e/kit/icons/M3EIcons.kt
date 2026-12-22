package dev.m3e.kit.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import dev.m3e.kit.core.LocalIconStyleSolid

object M3EIcons {
    val Home: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Home else Icons.Outlined.Home
    val Explore: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Explore else Icons.Outlined.Explore
    val Widgets: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Widgets else Icons.Outlined.Widgets
    val Palette: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Palette else Icons.Outlined.Palette
    val Settings: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Settings else Icons.Outlined.Settings
    val Search: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Search else Icons.Outlined.Search
    val Back: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.ArrowBack else Icons.Outlined.ArrowBack
    val Check: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Check else Icons.Outlined.Check
    val Close: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Close else Icons.Outlined.Close
    val Add: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Add else Icons.Outlined.Add
    val Send: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Send else Icons.Outlined.Send
    val Star: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Star else Icons.Outlined.StarOutline
    val Bolt: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Bolt else Icons.Outlined.Bolt
    val Shield: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Shield else Icons.Outlined.Shield
    val Music: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.MusicNote else Icons.Outlined.MusicNote
    val DarkMode: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.DarkMode else Icons.Outlined.DarkMode
    val LightMode: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.LightMode else Icons.Outlined.LightMode
    val Notifications: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Notifications else Icons.Outlined.Notifications
    val Bookmark: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder
    val Layers: ImageVector @Composable get() = if (LocalIconStyleSolid.current) Icons.Rounded.Layers else Icons.Outlined.Layers
}
