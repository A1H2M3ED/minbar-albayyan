package com.a1h2m3ed.minbar.app.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun MinbarApp() {
    val nav = rememberNavController()
    val density = LocalDensity.current
    NavHost(
        navController = nav,
        startDestination = "home",
        enterTransition = { fadeIn(tween(680, easing = ElinEase)) },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(680, easing = ElinEase)) },
        popExitTransition = {
            fadeOut(tween(400)) + slideOutVertically(
                animationSpec = tween(400),
                targetOffsetY = { with(density) { 12.dp.roundToPx() } }
            )
        }
    ) {
        composable("home") {
            HomeScreen(
                onOpenSheikhs = { nav.navigate("sheikh/0") },
                onOpenSermons = { }
            )
        }
        composable(
            "sheikh/{idx}",
            arguments = listOf(navArgument("idx") { type = NavType.IntType })
        ) { entry ->
            SheikhScreen(
                index = entry.arguments?.getInt("idx") ?: 0,
                onBack = { nav.popBackStack() }
            )
        }
    }
}
