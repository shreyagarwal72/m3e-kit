// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.core

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.MotionScheme
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.core.snap

/**
 * VanshuM3E's motion tokens, backed by the official Material 3 Expressive [MotionScheme].
 *
 *  - Spatial specs move things (position, size, scale, shape) and may overshoot a little.
 *  - Effects specs change colour / alpha and never overshoot.
 *
 * When the system animator scale is 0 every spec collapses to [snap].
 */
object VanshuM3ESpring {
    val EmphasizedEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

    @Volatile
    var reduceMotion: Boolean = false

    /**
     * User animation speed (0.5 = twice as fast, 1 = default, 2 = twice as slow), ported from Zenith's
     * duration scale. Springs keep their damping ratio and scale stiffness by 1 / scale^2.
     */
    @Volatile
    var durationScale: Float = 1f
        set(value) { field = value.coerceIn(MIN_DURATION_SCALE, MAX_DURATION_SCALE) }

    const val MIN_DURATION_SCALE = 0.5f
    const val MAX_DURATION_SCALE = 2f

    fun scaledStiffness(base: Float): Float {
        val s = durationScale
        return (base / (s * s)).coerceIn(25f, 15_200f)
    }

    fun scaledMillis(base: Int): Int = (base * durationScale).toInt().coerceAtLeast(16)

    private val scheme: MotionScheme by lazy { MotionScheme.expressive() }

    // Official M3 Expressive tokens (same values MotionScheme.expressive() uses).
    private inline fun <T> pick(
        damping: Float,
        stiffness: Float,
        official: () -> FiniteAnimationSpec<T>,
    ): FiniteAnimationSpec<T> = when {
        reduceMotion -> snap()
        durationScale == 1f -> official()
        else -> spring(dampingRatio = damping, stiffness = scaledStiffness(stiffness))
    }

    fun <T> defaultSpatial(): FiniteAnimationSpec<T> = pick(0.8f, 380f) { scheme.defaultSpatialSpec() }
    fun <T> fastSpatial(): FiniteAnimationSpec<T> = pick(0.6f, 800f) { scheme.fastSpatialSpec() }
    fun <T> slowSpatial(): FiniteAnimationSpec<T> = pick(0.8f, 200f) { scheme.slowSpatialSpec() }
    fun <T> defaultEffects(): FiniteAnimationSpec<T> = pick(1f, 1600f) { scheme.defaultEffectsSpec() }
    fun <T> fastEffects(): FiniteAnimationSpec<T> = pick(1f, 3800f) { scheme.fastEffectsSpec() }
    fun <T> slowEffects(): FiniteAnimationSpec<T> = pick(1f, 800f) { scheme.slowEffectsSpec() }

    // Legacy names kept so existing call sites pick up the official tokens automatically.
    fun <T> spatial(): FiniteAnimationSpec<T> = defaultSpatial()
    fun <T> calm(): FiniteAnimationSpec<T> = defaultSpatial()
    fun <T> quick(): FiniteAnimationSpec<T> = fastSpatial()
    fun <T> bouncy(): FiniteAnimationSpec<T> = fastSpatial()
    fun <T> enter(): FiniteAnimationSpec<T> = defaultSpatial()
    fun <T> exit(): FiniteAnimationSpec<T> = fastEffects()
}

object VanshuM3EMotion {
    fun <T> spatialFast(): FiniteAnimationSpec<T> = VanshuM3ESpring.fastSpatial()
    fun <T> spatialDefault(): FiniteAnimationSpec<T> = VanshuM3ESpring.defaultSpatial()
    fun <T> effectsFast(): FiniteAnimationSpec<T> = VanshuM3ESpring.fastEffects()
    fun <T> effectsDefault(): FiniteAnimationSpec<T> = VanshuM3ESpring.defaultEffects()

    // Shared-axis style page transitions: position/scale use spatial specs, fades use effects specs.
    fun forwardEnter(): EnterTransition =
        fadeIn(effectsDefault()) +
            slideInHorizontally(spatialDefault()) { it / 10 } +
            scaleIn(spatialDefault(), initialScale = 0.96f)

    // Only the TOP layer fades. The layer underneath stays opaque; cross-fading both layers dipped
    // through the transparent window background mid-transition (the "shutter").
    fun forwardExit(): ExitTransition =
        scaleOut(spatialDefault(), targetScale = 0.985f)

    // Same shape as the predictive back gesture: the top page shrinks and slides fully away while
    // the page below drifts in from a third of the width.
    fun backEnter(): EnterTransition =
        slideInHorizontally(spatialDefault()) { -it / 3 } +
            scaleIn(spatialDefault(), initialScale = 0.94f)

    fun backExit(): ExitTransition =
        slideOutHorizontally(spatialDefault()) { it } +
            scaleOut(spatialDefault(), targetScale = 0.85f)

    // Sibling tab switch (bottom bar): the page slides in the direction of the tab that was tapped,
    // in step with the liquid pill, instead of looking like a pushed page.
    fun tabEnter(forward: Boolean): EnterTransition =
        fadeIn(effectsDefault()) +
            slideInHorizontally(spatialDefault()) { if (forward) it / 5 else -it / 5 }

    fun tabExit(forward: Boolean): ExitTransition =
        fadeOut(effectsFast()) +
            slideOutHorizontally(spatialDefault()) { if (forward) -it / 5 else it / 5 }

    // Expand/collapse used for revealing content in place (sections, disclosure rows, banners).
    fun expandEnter(): EnterTransition =
        fadeIn(effectsDefault()) + expandVertically(spatialDefault())

    fun collapseExit(): ExitTransition =
        fadeOut(effectsFast()) + shrinkVertically(spatialDefault())
}

/**
 * One-shot entrance: content fades up into place the first time it is composed. Remembers across
 * scroll recycling, so list items don't replay when scrolled back into view.
 */
@Composable
fun Modifier.vanshuM3EAppear(distance: Dp = 20.dp): Modifier {
    var shown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = VanshuM3ESpring.defaultEffects(),
        label = "vanshuM3EAppearAlpha",
    )
    val offset by animateFloatAsState(
        targetValue = if (shown) 0f else 1f,
        animationSpec = VanshuM3ESpring.defaultSpatial(),
        label = "vanshuM3EAppearOffset",
    )
    return graphicsLayer {
        this.alpha = alpha.coerceIn(0f, 1f)
        translationY = offset * distance.toPx()
    }
}

@Composable
fun rememberVanshuM3EPressScale(
    interactionSource: MutableInteractionSource,
    targetScale: Float = 0.97f,
): Float {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) targetScale else 1f,
        animationSpec = VanshuM3ESpring.quick(),
        label = "vanshuM3EPressScale",
    )
    return scale
}

@Composable
fun Modifier.vanshuM3EPressScale(
    interactionSource: MutableInteractionSource,
    targetScale: Float = 0.97f,
): Modifier = scale(rememberVanshuM3EPressScale(interactionSource, targetScale))

@Composable
fun Modifier.vanshuM3EBounceClickable(
    enabled: Boolean = true,
    targetScale: Float = 0.97f,
    onClick: () -> Unit,
): Modifier {
    val source = remember { MutableInteractionSource() }
    return vanshuM3EPressScale(source, targetScale).clickable(source, ripple(), enabled, onClick = onClick)
}

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        try {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        } catch (_: Throwable) {
            false
        }
    }
}

object VanshuM3EHapticEngine {
    /** [sound] plays with the tick; pass null when the caller plays its own, more specific sound. */
    fun selectionChanged(context: Context, sound: VanshuM3ESfx? = VanshuM3ESfx.SELECT) {
        sound?.let { VanshuM3ESounds.play(it) }
        try {
            val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(12L)
            }
        } catch (e: Throwable) { android.util.Log.w("VanshuM3ESpring", "Handled Throwable", e) }
    }
}
