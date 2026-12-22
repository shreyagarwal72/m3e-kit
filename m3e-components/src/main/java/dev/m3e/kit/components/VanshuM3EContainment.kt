// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.components
import dev.m3e.kit.core.ExpressiveButtonShape
import dev.m3e.kit.core.LocalBloomEnabled
import dev.m3e.kit.core.LocalIconStyleSolid
import dev.m3e.kit.core.VanshuM3EGroupPosition
import dev.m3e.kit.core.VanshuM3EMaterialShapes
import dev.m3e.kit.core.VanshuM3EMotion
import dev.m3e.kit.core.VanshuM3ESpring
import dev.m3e.kit.core.VanshuM3EText
import dev.m3e.kit.core.VanshuM3EHapticEngine
import dev.m3e.kit.core.VanshuM3ESfx
import dev.m3e.kit.core.VanshuM3ESounds
import dev.m3e.kit.core.container
import dev.m3e.kit.core.expressiveBadgeShapeForKey
import dev.m3e.kit.core.outlineVariant
import dev.m3e.kit.core.vanshuM3EAppear
import dev.m3e.kit.core.vanshuM3EGroupPositionFor
import dev.m3e.kit.core.rememberVanshuM3EGroupShape
import dev.m3e.kit.core.toShape
import dev.m3e.kit.icons.VanshuM3EIcons
import androidx.compose.foundation.basicMarquee

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ChipColors
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class VanshuM3EBadgeVariant {
    PRIMARY,
    SECONDARY,
    TERTIARY,
    SURFACE_TONAL,
    OUTLINE,
    ERROR;

    @Composable
    fun colors(): Pair<Color, Color> {
        val solid = LocalIconStyleSolid.current
        return if (solid) {
            when (this) {
                PRIMARY -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
                SECONDARY -> MaterialTheme.colorScheme.secondary to MaterialTheme.colorScheme.onSecondary
                TERTIARY -> MaterialTheme.colorScheme.tertiary to MaterialTheme.colorScheme.onTertiary
                SURFACE_TONAL, OUTLINE -> MaterialTheme.colorScheme.inverseSurface to MaterialTheme.colorScheme.inverseOnSurface
                ERROR -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.onError
            }
        } else {
            when (this) {
                PRIMARY -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                SECONDARY -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                TERTIARY -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                SURFACE_TONAL, OUTLINE -> MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurface
                ERROR -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
            }
        }
    }
}

@Composable
fun vanshuM3EGroupSurfaceColor(): Color {
    val bloom = LocalBloomEnabled.current
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    return if (bloom) base.copy(alpha = 0.88f) else base
}

@Composable
fun VanshuM3ESectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth().padding(start = 4.dp, bottom = 8.dp),
        style = VanshuM3EText.sectionHeader,
    )
}

@Composable
fun VanshuM3ESettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    collapsible: Boolean = false,
    expanded: Boolean = true,
    onToggleExpand: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = VanshuM3ESpring.quick(),
        label = "section_expand_chevron",
    )
    Column(modifier.fillMaxWidth().vanshuM3EAppear()) {
        val headerModifier = if (collapsible && onToggleExpand != null) {
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onToggleExpand)
        } else {
            Modifier.fillMaxWidth()
        }
        Row(
            modifier = headerModifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            VanshuM3ESectionLabel(title, modifier = Modifier.weight(1f))
            if (collapsible) {
                Icon(
                    imageVector = VanshuM3EIcons.ExpandMore,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 4.dp).size(20.dp).rotate(chevronRotation),
                )
            }
        }
        AnimatedVisibility(
            visible = !collapsible || expanded,
            enter = VanshuM3EMotion.expandEnter(),
            exit = VanshuM3EMotion.collapseExit(),
        ) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp), content = content)
        }
    }
}

@Composable
fun VanshuM3EGroup(
    rowCount: Int,
    modifier: Modifier = Modifier,
    content: @Composable (Int, VanshuM3EGroupPosition) -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(rowCount) { index ->
            content(index, vanshuM3EGroupPositionFor(index, rowCount))
        }
    }
}

@Composable
fun rememberVanshuM3EGroupPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f,
): Float {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = VanshuM3ESpring.quick(),
        label = "vanshuM3EGroupPressScale",
    )
    return scale
}

@Composable
fun VanshuM3EGroupIconBadge(
    icon: ImageVector,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    shape: Shape = expressiveBadgeShapeForKey(icon.name),
) {
    Box(
        modifier = modifier.size(size).clip(shape).background(container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

@Composable
fun VanshuM3EGroupIconBadge(
    icon: ImageVector,
    variant: VanshuM3EBadgeVariant,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
) {
    val (container, tint) = variant.colors()
    VanshuM3EGroupIconBadge(icon, container, tint, modifier, size, iconSize)
}

@Composable
fun VanshuM3EGroupIconBadge(
    painter: Painter,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
) {
    Box(
        modifier = modifier.size(size).clip(expressiveBadgeShapeForKey("painter")).background(container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painter, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

@Composable
fun VanshuM3EGroupIconBadge(
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    size: Dp = 44.dp,
    iconSize: Dp = 24.dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.size(size).clip(shape).background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Box(Modifier.size(iconSize), contentAlignment = Alignment.Center) { content() }
        }
    }
}

@Composable
fun VanshuM3EGroupRow(
    icon: ImageVector,
    title: String,
    position: VanshuM3EGroupPosition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    iconContainer: Color = MaterialTheme.colorScheme.primaryContainer,
    iconTint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    danger: Boolean = false,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    val scale = rememberVanshuM3EGroupPressScale(source)
    val shape = rememberVanshuM3EGroupShape(position)
    val activeSurfaceColor = vanshuM3EGroupSurfaceColor()
    Card(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = activeSurfaceColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        interactionSource = source,
        modifier = modifier.fillMaxWidth().scale(scale),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 70.dp).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VanshuM3EGroupIconBadge(icon, iconContainer, iconTint)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f).padding(end = 6.dp)) {
                Text(
                    title,
                    style = VanshuM3EText.rowTitle,
                    color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                )
                subtitle?.let { Text(it, style = VanshuM3EText.rowSubtitle) }
            }
            if (trailing != null) {
                trailing()
            } else {
                Icon(
                    VanshuM3EIcons.ChevronRight,
                    contentDescription = null,
                    tint = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun VanshuM3EGroupNavigationRow(
    title: String,
    subtitle: String,
    position: VanshuM3EGroupPosition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector,
    variant: VanshuM3EBadgeVariant = VanshuM3EBadgeVariant.PRIMARY,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val (container, tint) = variant.colors()
    VanshuM3EGroupRow(
        icon = icon,
        title = title,
        position = position,
        onClick = onClick,
        modifier = modifier.alpha(if (enabled) 1f else 0.45f),
        subtitle = subtitle.takeIf { it.isNotBlank() },
        iconContainer = container,
        iconTint = tint,
        enabled = enabled,
        trailing = trailing,
    )
}

@Composable
fun VanshuM3ESettingsToggleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    position: VanshuM3EGroupPosition = VanshuM3EGroupPosition.SINGLE,
    modifier: Modifier = Modifier,
    variant: VanshuM3EBadgeVariant? = null,
) {
    val resolvedVariant = variant ?: if (checked) VanshuM3EBadgeVariant.PRIMARY else VanshuM3EBadgeVariant.SECONDARY
    val (badgeContainer, badgeTint) = resolvedVariant.colors()

    VanshuM3EGroupRow(
        icon = icon,
        title = title,
        position = position,
        onClick = { if (enabled) { VanshuM3ESounds.play(if (checked) VanshuM3ESfx.TOGGLE_OFF else VanshuM3ESfx.TOGGLE_ON); onCheckedChange(!checked) } },
        modifier = modifier.alpha(if (enabled) 1f else 0.45f),
        subtitle = subtitle.takeIf { it.isNotBlank() },
        iconContainer = badgeContainer,
        iconTint = badgeTint,
        enabled = enabled,
        trailing = {
            VanshuM3EIconSwitch(
                checked = checked,
                icon = VanshuM3EIcons.Check,
                onCheckedChange = if (enabled) onCheckedChange else null,
                enabled = enabled,
            )
        },
    )
}

@Composable
fun VanshuM3EGroupToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    position: VanshuM3EGroupPosition = VanshuM3EGroupPosition.SINGLE,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    iconContainer: Color = MaterialTheme.colorScheme.primaryContainer,
    iconTint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    VanshuM3EGroupRow(
        icon = icon,
        title = title,
        position = position,
        onClick = { if (enabled) { VanshuM3ESounds.play(if (checked) VanshuM3ESfx.TOGGLE_OFF else VanshuM3ESfx.TOGGLE_ON); onCheckedChange(!checked) } },
        modifier = modifier.alpha(if (enabled) 1f else 0.45f),
        subtitle = subtitle,
        iconContainer = iconContainer,
        iconTint = iconTint,
        enabled = enabled,
        trailing = {
            VanshuM3EIconSwitch(
                checked = checked,
                icon = VanshuM3EIcons.Check,
                onCheckedChange = if (enabled) onCheckedChange else null,
                enabled = enabled,
            )
        },
    )
}

@Composable
fun VanshuM3EGroupListRow(
    position: VanshuM3EGroupPosition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    minHeight: Dp = 70.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    leading: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    val scale = rememberVanshuM3EGroupPressScale(source)
    val haptics = LocalHapticFeedback.current
    val shape = rememberVanshuM3EGroupShape(position)
    val rowContainerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        vanshuM3EGroupSurfaceColor()
    }
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = rowContainerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(shape)
            .combinedClickable(
                interactionSource = source,
                indication = ripple(),
                onClick = onClick,
                onLongClick = onLongClick?.let {
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        it()
                    }
                },
            ),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = minHeight).padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading()
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f).padding(end = 6.dp), content = content)
            trailing?.invoke()
        }
    }
}

@Composable
fun VanshuM3EGroupContainerCard(
    position: VanshuM3EGroupPosition = VanshuM3EGroupPosition.SINGLE,
    modifier: Modifier = Modifier,
    containerColor: Color = vanshuM3EGroupSurfaceColor(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = rememberVanshuM3EGroupShape(position),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content,
    )
}

@Composable
fun VanshuM3EHeroCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(30.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.contentColorFor(containerColor).takeOrElse {
                MaterialTheme.colorScheme.onSurface
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content,
    )
}

@Composable
fun VanshuM3EActionCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(24.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val scale = rememberVanshuM3EGroupPressScale(source)
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.scale(scale),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.contentColorFor(containerColor).takeOrElse {
                MaterialTheme.colorScheme.onSurface
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        interactionSource = source,
        content = content,
    )
}

@Composable
fun VanshuM3EStatusHeroCard(
    title: String,
    subtitle: String,
    statusText: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    statusActive: Boolean = true,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    busy: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val containerColor = if (statusActive) scheme.surfaceContainerHigh else scheme.errorContainer
    val contentColor = if (statusActive) scheme.onSurface else scheme.onErrorContainer
    val badgeContainer = if (statusActive) scheme.primaryContainer else scheme.error
    val badgeContent = if (statusActive) scheme.onPrimaryContainer else scheme.onError
    val showAction = actionLabel != null && onActionClick != null
    VanshuM3EHeroCard(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        containerColor = containerColor,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (busy) {
                    VanshuM3EGroupIconBadge(
                        shape = CircleShape,
                        containerColor = badgeContainer,
                        contentColor = badgeContent,
                        size = 48.dp,
                        iconSize = 24.dp,
                    ) {
                        VanshuM3ELoadingIndicator(Modifier.size(24.dp))
                    }
                } else {
                    VanshuM3EGroupIconBadge(
                        icon = icon,
                        container = badgeContainer,
                        tint = badgeContent,
                        size = 48.dp,
                        iconSize = 24.dp,
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = VanshuM3EText.cardTitle, color = contentColor)
                    Text(subtitle, style = VanshuM3EText.cardBody, color = contentColor.copy(alpha = 0.85f))
                    Spacer(Modifier.height(6.dp))
                    // Non-interactive AssistChip-style status label.
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (statusActive) scheme.secondaryContainer else contentColor.copy(alpha = 0.12f),
                        contentColor = if (statusActive) scheme.onSecondaryContainer else contentColor,
                    ) {
                        Text(
                            text = statusText,
                            style = VanshuM3EText.badge,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp).basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 1200),
                        )
                    }
                }
                if (statusActive && trailing != null) {
                    trailing()
                }
            }
            if (showAction) {
                if (statusActive) {
                    VanshuM3ETonalButton(onClick = onActionClick) {
                        Text(actionLabel, style = VanshuM3EText.button)
                    }
                } else {
                    VanshuM3EButton(
                        onClick = onActionClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.error,
                            contentColor = scheme.onError,
                        ),
                    ) {
                        Text(actionLabel, style = VanshuM3EText.button)
                    }
                }
            }
        }
    }
}

/** Dims and (together with `enabled = false` on the controls) visually disables content below a missing-permission banner. */
fun Modifier.vanshuM3EDimWhen(dimmed: Boolean): Modifier = if (dimmed) this.alpha(0.5f) else this

@Composable
fun VanshuM3ESelectableOptionCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val cardShape = RoundedCornerShape(24.dp)
    val source = remember { MutableInteractionSource() }
    val scale = rememberVanshuM3EGroupPressScale(source)
    val container by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else vanshuM3EGroupSurfaceColor(),
        animationSpec = VanshuM3ESpring.quick(),
        label = "vanshuM3EOptionContainer",
    )
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().scale(scale),
        shape = cardShape,
        color = container,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        interactionSource = source,
        border = null,
    ) {
        Row(
            Modifier.heightIn(min = 70.dp).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading?.invoke()
            if (leading != null) Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f).padding(end = 6.dp)) {
                Text(title, style = VanshuM3EText.rowTitle)
                subtitle?.let { Text(it, style = VanshuM3EText.rowSubtitle) }
            }
            if (selected) {
                Box(
                    Modifier.size(28.dp).clip(ExpressiveButtonShape).background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(VanshuM3EIcons.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun VanshuM3EFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(14.dp),
    colors: SelectableChipColors? = null,
    border: BorderStroke? = null,
) {
    val context = LocalContext.current
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        FilterChip(
            selected = selected,
            onClick = {
                VanshuM3EHapticEngine.selectionChanged(context)
                onClick()
            },
            label = label,
            modifier = modifier,
            enabled = enabled,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            shape = shape,
            colors = colors ?: FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                labelColor = MaterialTheme.colorScheme.onSurface,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
            ),
            border = border,
        )
    }
}

@Composable
fun VanshuM3EAssistChip(
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(14.dp),
    colors: ChipColors? = null,
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        AssistChip(
            onClick = onClick,
            label = label,
            modifier = modifier,
            enabled = enabled,
            leadingIcon = leadingIcon,
            shape = shape,
            colors = colors ?: AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                labelColor = MaterialTheme.colorScheme.onSurface,
            ),
            border = null,
        )
    }
}

@Composable
fun VanshuM3EInfoCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val containerColor = if (isError) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    }
    val badgeBg = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val badgeFg = if (isError) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
    val contentColor = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer

    VanshuM3EHeroCard(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        containerColor = containerColor,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            VanshuM3EGroupIconBadge(
                icon = icon,
                container = badgeBg,
                tint = badgeFg,
                size = 42.dp,
                iconSize = 20.dp,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = VanshuM3EText.cardTitle, color = contentColor)
                Text(subtitle, style = VanshuM3EText.cardBody, color = contentColor.copy(alpha = 0.85f))
                if (actionLabel != null && onAction != null) {
                    TextButton(
                        onClick = onAction,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(actionLabel, style = VanshuM3EText.button, color = badgeBg)
                    }
                }
            }
        }
    }
}

@Composable
fun VanshuM3EDivider(modifier: Modifier = Modifier) {
    androidx.compose.material3.HorizontalDivider(
        modifier = modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
    )
}

@Composable
fun VanshuM3EToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    position: VanshuM3EGroupPosition = VanshuM3EGroupPosition.SINGLE,
) {
    VanshuM3EGroupToggleRow(
        icon = icon ?: VanshuM3EIcons.Tune,
        title = title,
        subtitle = subtitle.takeIf { it.isNotBlank() },
        checked = checked,
        onCheckedChange = onCheckedChange,
        position = position,
        modifier = modifier,
    )
}

@Composable
fun VanshuM3EFeatureSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    VanshuM3ESettingsSection(
        title = title,
        modifier = modifier,
        content = content,
    )
}

private val VanshuM3ERotatingBadgeVariants = listOf(
    VanshuM3EBadgeVariant.PRIMARY,
    VanshuM3EBadgeVariant.SECONDARY,
    VanshuM3EBadgeVariant.TERTIARY,
    VanshuM3EBadgeVariant.SURFACE_TONAL,
)

fun vanshuM3EBadgeVariantFor(index: Int): VanshuM3EBadgeVariant =
    VanshuM3ERotatingBadgeVariants[Math.floorMod(index, VanshuM3ERotatingBadgeVariants.size)]

@Composable
fun rememberBadgeVariant(index: Int): VanshuM3EBadgeVariant = remember(index) {
    vanshuM3EBadgeVariantFor(index)
}

@Composable
fun VanshuM3EGroupSliderRow(
    icon: ImageVector,
    title: String,
    valueLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    position: VanshuM3EGroupPosition = VanshuM3EGroupPosition.SINGLE,
    variant: VanshuM3EBadgeVariant = VanshuM3EBadgeVariant.PRIMARY,
) {
    val (container, tint) = variant.colors()
    VanshuM3EGroupContainerCard(
        position = position,
        modifier = modifier.alpha(if (enabled) 1f else 0.45f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VanshuM3EGroupIconBadge(icon = icon, container = container, tint = tint)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(title, style = VanshuM3EText.rowTitle)
                    if (!subtitle.isNullOrBlank()) {
                        Text(subtitle, style = VanshuM3EText.rowSubtitle)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = valueLabel,
                        style = VanshuM3EText.value,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.size(8.dp))
            VanshuM3ESlider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps,
                enabled = enabled,
                onValueChangeFinished = onValueChangeFinished,
            )
        }
    }
}

@Composable
fun VanshuM3EGroupRadioRow(
    icon: ImageVector,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    position: VanshuM3EGroupPosition = VanshuM3EGroupPosition.SINGLE,
    variant: VanshuM3EBadgeVariant = VanshuM3EBadgeVariant.PRIMARY,
) {
    val (container, tint) = variant.colors()
    VanshuM3EGroupRow(
        icon = icon,
        title = title,
        position = position,
        onClick = onClick,
        modifier = modifier.alpha(if (enabled) 1f else 0.45f),
        subtitle = subtitle?.takeIf { it.isNotBlank() },
        iconContainer = if (selected) MaterialTheme.colorScheme.primary else container,
        iconTint = if (selected) MaterialTheme.colorScheme.onPrimary else tint,
        enabled = enabled,
        trailing = {
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                RadioButton(
                    selected = selected,
                    onClick = if (enabled) onClick else null,
                    enabled = enabled,
                )
            }
        },
    )
}

@Composable
fun VanshuM3EGroupCheckboxRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    position: VanshuM3EGroupPosition = VanshuM3EGroupPosition.SINGLE,
    variant: VanshuM3EBadgeVariant = VanshuM3EBadgeVariant.PRIMARY,
) {
    val (container, tint) = variant.colors()
    VanshuM3EGroupRow(
        icon = icon,
        title = title,
        position = position,
        onClick = { if (enabled) { VanshuM3ESounds.play(if (checked) VanshuM3ESfx.TOGGLE_OFF else VanshuM3ESfx.TOGGLE_ON); onCheckedChange(!checked) } },
        modifier = modifier.alpha(if (enabled) 1f else 0.45f),
        subtitle = subtitle?.takeIf { it.isNotBlank() },
        iconContainer = if (checked) MaterialTheme.colorScheme.primary else container,
        iconTint = if (checked) MaterialTheme.colorScheme.onPrimary else tint,
        enabled = enabled,
        trailing = {
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = if (enabled) onCheckedChange else null,
                    enabled = enabled,
                )
            }
        },
    )
}

@Composable
fun VanshuM3EGroupTextFieldRow(
    icon: ImageVector,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    position: VanshuM3EGroupPosition = VanshuM3EGroupPosition.SINGLE,
    variant: VanshuM3EBadgeVariant = VanshuM3EBadgeVariant.PRIMARY,
) {
    val (container, tint) = variant.colors()
    VanshuM3EGroupContainerCard(position = position, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VanshuM3EGroupIconBadge(icon = icon, container = container, tint = tint)
            Spacer(Modifier.width(16.dp))
            TextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(label) },
                placeholder = placeholder?.let { { Text(it, style = VanshuM3EText.rowSubtitle) } },
                supportingText = supportingText?.let { { Text(it) } },
                singleLine = singleLine,
                enabled = enabled,
                keyboardOptions = keyboardOptions,
                visualTransformation = visualTransformation,
                trailingIcon = trailingIcon,
                shape = RoundedCornerShape(16.dp),
                colors = androidx.compose.material3.TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                ),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun VanshuM3EGroupProgressRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    progress: Float? = null,
    valueLabel: String? = null,
    position: VanshuM3EGroupPosition = VanshuM3EGroupPosition.SINGLE,
    variant: VanshuM3EBadgeVariant = VanshuM3EBadgeVariant.PRIMARY,
) {
    val (container, tint) = variant.colors()
    VanshuM3EGroupContainerCard(position = position, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VanshuM3EGroupIconBadge(icon = icon, container = container, tint = tint)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(title, style = VanshuM3EText.rowTitle)
                    if (!subtitle.isNullOrBlank()) {
                        Text(subtitle, style = VanshuM3EText.rowSubtitle)
                    }
                }
                if (!valueLabel.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = valueLabel,
                            style = VanshuM3EText.value,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.size(10.dp))
            if (progress != null) {
                VanshuM3ELinearProgress(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                VanshuM3ELinearProgress(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun VanshuM3EGroupActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    danger: Boolean = false,
    enabled: Boolean = true,
    position: VanshuM3EGroupPosition = VanshuM3EGroupPosition.SINGLE,
    variant: VanshuM3EBadgeVariant = VanshuM3EBadgeVariant.PRIMARY,
) {
    val (container, tint) = if (danger) {
        VanshuM3EBadgeVariant.ERROR.colors()
    } else {
        variant.colors()
    }
    VanshuM3EGroupRow(
        icon = icon,
        title = title,
        position = position,
        onClick = onClick,
        modifier = modifier,
        subtitle = subtitle?.takeIf { it.isNotBlank() },
        iconContainer = container,
        iconTint = tint,
        danger = danger,
        enabled = enabled,
        trailing = actionLabel?.let { label ->
            {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (danger) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = label,
                        style = VanshuM3EText.button,
                        color = if (danger) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        },
    )
}

@Composable
fun VanshuM3EGroupStatRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    valueColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
    position: VanshuM3EGroupPosition = VanshuM3EGroupPosition.SINGLE,
    variant: VanshuM3EBadgeVariant = VanshuM3EBadgeVariant.PRIMARY,
) {
    val (container, tint) = variant.colors()
    val trailingBadge: @Composable () -> Unit = {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier.widthIn(max = 180.dp),
        ) {
            Text(
                text = value,
                style = VanshuM3EText.value.copy(
                    color = if (valueColor != Color.Unspecified) valueColor else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp).basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 1200),
            )
        }
    }
    if (onClick != null) {
        VanshuM3EGroupRow(
            icon = icon,
            title = label,
            position = position,
            onClick = onClick,
            modifier = modifier,
            subtitle = subtitle?.takeIf { it.isNotBlank() },
            iconContainer = container,
            iconTint = tint,
            trailing = trailingBadge,
        )
    } else {
        VanshuM3EGroupContainerCard(position = position, modifier = modifier) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 66.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VanshuM3EGroupIconBadge(icon = icon, container = container, tint = tint)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(label, style = VanshuM3EText.rowTitle)
                    if (!subtitle.isNullOrBlank()) {
                        Text(subtitle, style = VanshuM3EText.rowSubtitle)
                    }
                }
                trailingBadge()
            }
        }
    }
}

/**
 * DSL scope that auto-assigns [VanshuM3EGroupPosition] and rotating [VanshuM3EBadgeVariant]
 * to every row in a section so screens never compute positions by hand.
 */
class VanshuM3ERowsScope {
    internal val items = mutableListOf<@Composable (VanshuM3EGroupPosition, VanshuM3EBadgeVariant) -> Unit>()

    fun row(content: @Composable (VanshuM3EGroupPosition, VanshuM3EBadgeVariant) -> Unit) {
        items.add(content)
    }

    fun nav(
        icon: ImageVector,
        title: String,
        subtitle: String = "",
        enabled: Boolean = true,
        trailing: (@Composable () -> Unit)? = null,
        onClick: () -> Unit,
    ) = row { pos, variant ->
        VanshuM3EGroupNavigationRow(
            title = title,
            subtitle = subtitle,
            position = pos,
            onClick = onClick,
            icon = icon,
            variant = variant,
            enabled = enabled,
            trailing = trailing,
        )
    }

    fun toggle(
        icon: ImageVector,
        title: String,
        subtitle: String = "",
        checked: Boolean,
        enabled: Boolean = true,
        onCheckedChange: (Boolean) -> Unit,
    ) = row { pos, variant ->
        VanshuM3ESettingsToggleRow(
            title = title,
            subtitle = subtitle,
            icon = icon,
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            position = pos,
            variant = variant,
        )
    }

    fun radio(
        icon: ImageVector,
        title: String,
        subtitle: String? = null,
        selected: Boolean,
        enabled: Boolean = true,
        onClick: () -> Unit,
    ) = row { pos, variant ->
        VanshuM3EGroupRadioRow(
            icon = icon,
            title = title,
            subtitle = subtitle,
            selected = selected,
            onClick = onClick,
            enabled = enabled,
            position = pos,
            variant = variant,
        )
    }

    fun checkbox(
        icon: ImageVector,
        title: String,
        subtitle: String? = null,
        checked: Boolean,
        enabled: Boolean = true,
        onCheckedChange: (Boolean) -> Unit,
    ) = row { pos, variant ->
        VanshuM3EGroupCheckboxRow(
            icon = icon,
            title = title,
            subtitle = subtitle,
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            position = pos,
            variant = variant,
        )
    }

    fun slider(
        icon: ImageVector,
        title: String,
        valueLabel: String,
        value: Float,
        onValueChange: (Float) -> Unit,
        subtitle: String? = null,
        valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
        steps: Int = 0,
        enabled: Boolean = true,
        onValueChangeFinished: (() -> Unit)? = null,
    ) = row { pos, variant ->
        VanshuM3EGroupSliderRow(
            icon = icon,
            title = title,
            subtitle = subtitle,
            valueLabel = valueLabel,
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            onValueChangeFinished = onValueChangeFinished,
            position = pos,
            variant = variant,
        )
    }

    fun stat(
        icon: ImageVector,
        label: String,
        value: String,
        subtitle: String? = null,
        valueColor: Color = Color.Unspecified,
        onClick: (() -> Unit)? = null,
    ) = row { pos, variant ->
        VanshuM3EGroupStatRow(
            icon = icon,
            label = label,
            value = value,
            subtitle = subtitle,
            valueColor = valueColor,
            onClick = onClick,
            position = pos,
            variant = variant,
        )
    }

    fun action(
        icon: ImageVector,
        title: String,
        subtitle: String? = null,
        actionLabel: String? = null,
        danger: Boolean = false,
        enabled: Boolean = true,
        onClick: () -> Unit,
    ) = row { pos, variant ->
        VanshuM3EGroupActionRow(
            icon = icon,
            title = title,
            subtitle = subtitle,
            actionLabel = actionLabel,
            danger = danger,
            enabled = enabled,
            onClick = onClick,
            position = pos,
            variant = variant,
        )
    }

    fun progress(
        icon: ImageVector,
        title: String,
        subtitle: String? = null,
        progress: Float? = null,
        valueLabel: String? = null,
    ) = row { pos, variant ->
        VanshuM3EGroupProgressRow(
            icon = icon,
            title = title,
            subtitle = subtitle,
            progress = progress,
            valueLabel = valueLabel,
            position = pos,
            variant = variant,
        )
    }

    fun textField(
        icon: ImageVector,
        label: String,
        value: String,
        onValueChange: (String) -> Unit,
        placeholder: String? = null,
        supportingText: String? = null,
        singleLine: Boolean = true,
        enabled: Boolean = true,
        keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
        trailingIcon: (@Composable () -> Unit)? = null,
    ) = row { pos, variant ->
        VanshuM3EGroupTextFieldRow(
            icon = icon,
            label = label,
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            supportingText = supportingText,
            singleLine = singleLine,
            enabled = enabled,
            keyboardOptions = keyboardOptions,
            trailingIcon = trailingIcon,
            position = pos,
            variant = variant,
        )
    }
}

@Composable
fun VanshuM3ERowGroup(
    modifier: Modifier = Modifier,
    content: VanshuM3ERowsScope.() -> Unit,
) {
    val scope = VanshuM3ERowsScope().apply(content)
    val count = scope.items.size
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        scope.items.forEachIndexed { index, rowContent ->
            rowContent(vanshuM3EGroupPositionFor(index, count), vanshuM3EBadgeVariantFor(index))
        }
    }
}

// Signature M3E attribution footer placed at the end of Home and Settings.
@Composable
fun VanshuM3ESignatureFooter(
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    VanshuM3EGroupContainerCard(
        modifier = modifier.fillMaxWidth(),
        position = VanshuM3EGroupPosition.SINGLE,
        containerColor = colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    Modifier
                        .width(24.dp)
                        .height(1.dp)
                        .background(colorScheme.primary.copy(alpha = 0.30f)),
                )
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(VanshuM3EMaterialShapes.Flower.toShape())
                        .background(colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = VanshuM3EIcons.AutoAwesome,
                        contentDescription = null,
                        tint = colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Box(
                    Modifier
                        .width(24.dp)
                        .height(1.dp)
                        .background(colorScheme.primary.copy(alpha = 0.30f)),
                )
            }

            Text(
                text = "Crafted with Material 3 Expressive",
                style = VanshuM3EText.caption,
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
            )
        }
    }
}

/**
 * VanshuM3E-styled Material 3 Expressive swipe row backed by [Animatable] + [draggable]:
 * - Swipe right reveals a tonal Favorite/Unfavorite pill, triggers on release past threshold,
 *   and springs smoothly back to rest without dismissing the card.
 * - Swipe left reveals a tonal Hide pill, animates out smoothly past threshold, and calls [onHide].
 * Uses tonal M3E container colors, [rememberVanshuM3EGroupShape] clipping, and zero borders.
 */
@Composable
fun VanshuM3ESwipeActionRow(
    position: VanshuM3EGroupPosition,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onHide: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = rememberVanshuM3EGroupShape(position)
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val currentIsFavorite by rememberUpdatedState(isFavorite)
    val currentOnToggleFavorite by rememberUpdatedState(onToggleFavorite)
    val currentOnHide by rememberUpdatedState(onHide)

    val thresholdPx = with(density) { 56.dp.toPx() }
    val maxRightPx = with(density) { 148.dp.toPx() }
    var cardWidthPx by remember { mutableFloatStateOf(with(density) { 360.dp.toPx() }) }

    val offsetX = remember { Animatable(0f) }
    var crossedThreshold by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }

    val spatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()

    androidx.compose.runtime.LaunchedEffect(isDragging) {
        if (!isDragging && offsetX.value != 0f && !offsetX.isRunning) {
            offsetX.animateTo(0f, spatialSpec)
        }
    }

    val dragState = rememberDraggableState { delta ->
        scope.launch {
            val next = (offsetX.value + delta).coerceIn(-cardWidthPx, maxRightPx)
            offsetX.snapTo(next)
            val nowCrossed = kotlin.math.abs(next) >= thresholdPx
            if (nowCrossed != crossedThreshold) {
                crossedThreshold = nowCrossed
                if (nowCrossed) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
        }
    }

    val cur = offsetX.value
    val isFavSwipe = cur > 0f
    val isHideSwipe = cur < 0f
    val targetReached = kotlin.math.abs(cur) >= thresholdPx

    val bgColor by animateColorAsState(
        targetValue = when {
            isFavSwipe -> if (currentIsFavorite) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
            isHideSwipe -> MaterialTheme.colorScheme.errorContainer
            else -> Color.Transparent
        },
        animationSpec = effectsSpec,
        label = "swipeBg",
    )
    val fgColor = when {
        isFavSwipe -> if (currentIsFavorite) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onErrorContainer
    }
    val iconScale by animateFloatAsState(
        targetValue = if (targetReached) 1.18f else 0.90f,
        animationSpec = spatialSpec,
        label = "swipeIconScale",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { if (it.width > 0) cardWidthPx = it.width.toFloat() }
            .clip(shape),
    ) {
        if (cur != 0f) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .background(bgColor)
                    .padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isFavSwipe) Arrangement.Start else Arrangement.End,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isFavSwipe) {
                        Icon(
                            imageVector = if (currentIsFavorite) VanshuM3EIcons.StarBorder else VanshuM3EIcons.Star,
                            contentDescription = null,
                            tint = fgColor,
                            modifier = Modifier.size(22.dp).scale(iconScale),
                        )
                        Text(
                            text = if (currentIsFavorite) "Unfavorite" else "Favorite",
                            style = VanshuM3EText.button,
                            color = fgColor,
                        )
                    } else {
                        Text(
                            text = "Hide",
                            style = VanshuM3EText.button,
                            color = fgColor,
                        )
                        Icon(
                            imageVector = VanshuM3EIcons.VisibilityOff,
                            contentDescription = null,
                            tint = fgColor,
                            modifier = Modifier.size(22.dp).scale(iconScale),
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .draggable(
                    state = dragState,
                    orientation = Orientation.Horizontal,
                    onDragStarted = {
                        isDragging = true
                    },
                    onDragStopped = {
                        isDragging = false
                        crossedThreshold = false
                        val v = offsetX.value
                        scope.launch {
                            when {
                                v >= thresholdPx -> {
                                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                                    currentOnToggleFavorite()
                                    offsetX.animateTo(0f, spatialSpec)
                                }
                                v <= -thresholdPx -> {
                                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                                    offsetX.animateTo(-cardWidthPx, spatialSpec)
                                    currentOnHide()
                                    offsetX.snapTo(0f)
                                }
                                else -> {
                                    offsetX.animateTo(0f, spatialSpec)
                                }
                            }
                        }
                    },
                ),
        ) {
            content()
        }
    }
}



