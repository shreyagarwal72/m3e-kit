// SPDX-License-Identifier: GPL-3.0-or-later
@file:OptIn(androidx.compose.animation.ExperimentalSharedTransitionApi::class)

package dev.m3e.kit.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import dev.m3e.kit.core.*
import kotlinx.coroutines.delay

/** NavHost with Spectra's forward and back motion. Declare pages with [vanshuM3EPage]. */
@Composable
fun VanshuM3ENavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
    builder: NavGraphBuilder.() -> Unit,
) {
    // Snapshot the page being left, to draw it behind the card during a back gesture.
    val rootView = LocalView.current.rootView
    DisposableEffect(navController, rootView) {
        var last: String? = navController.currentDestination?.route
        val listener = NavController.OnDestinationChangedListener { controller, destination, _ ->
            val previous = last
            val forward = controller.previousBackStackEntry?.destination?.route == previous
            if (previous != null && previous != destination.route && forward && !VanshuM3EPredictiveJunction.gestureDismissed) {
                PredictiveSnapshotStore.capture(previous, rootView)
            }
            last = destination.route
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
    val entry by navController.currentBackStackEntryAsState()
    LaunchedEffect(entry) {
        if (VanshuM3EPredictiveJunction.gestureDismissed) {
            delay(VanshuM3EPredictiveJunction.holdMillis + 200L)
            VanshuM3EPredictiveJunction.clearGestureDismissed()
        }
    }
    SharedTransitionLayout(modifier) {
        CompositionLocalProvider(LocalVanshuM3ESharedScope provides this) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = { VanshuM3EMotion.forwardEnter() },
                exitTransition = { VanshuM3EMotion.forwardExit() },
                popEnterTransition = {
                    if (VanshuM3EPredictiveJunction.gestureDismissed) EnterTransition.None else VanshuM3EMotion.backEnter()
                },
                popExitTransition = {
                    // After a committed gesture, only hold the card while its release animation ends.
                    if (VanshuM3EPredictiveJunction.gestureDismissed) {
                        slideOutHorizontally(tween(VanshuM3EPredictiveJunction.holdMillis, easing = LinearEasing)) { 1 }
                    } else {
                        VanshuM3EMotion.backExit()
                    }
                },
                builder = builder,
            )
        }
    }
}

/** A destination with predictive back. */
fun NavGraphBuilder.vanshuM3EPage(
    navController: NavHostController,
    route: String,
    content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable(route) { entry ->
        val previous = remember(entry.id) { navController.previousBackStackEntry?.destination?.route }
        val staying = transition.targetState == EnterExitState.Visible
        val scope = this
        VanshuM3EPredictiveBackContainer(
            enabled = previous != null && staying,
            onBack = { navController.popBackStack() },
            behindRoute = previous,
            animatedVisibilityScope = scope,
        ) {
            CompositionLocalProvider(LocalVanshuM3EAnimatedScope provides scope) { content(entry) }
        }
    }
}
