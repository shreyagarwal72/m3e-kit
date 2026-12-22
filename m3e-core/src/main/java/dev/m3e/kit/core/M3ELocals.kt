package dev.m3e.kit.core

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

val LocalIconStyleSolid = compositionLocalOf { true }
val LocalHeaderExpressive = compositionLocalOf { true }
val LocalHapticsEnabled = compositionLocalOf { true }
val LocalBloomEnabled = compositionLocalOf { true }

object M3EMotion {
    val FastSpatial = spring<Float>(
        dampingRatio = 0.72f,
        stiffness = 650f,
    )
    val DefaultSpatial = spring<Float>(
        dampingRatio = 0.78f,
        stiffness = 420f,
    )
    val ExpressiveBounce = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
    val OffsetSpring = spring<IntOffset>(
        dampingRatio = 0.78f,
        stiffness = 460f,
    )
    val SizeSpring = spring<IntSize>(
        dampingRatio = 0.80f,
        stiffness = 420f,
    )
}
