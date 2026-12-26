package com.prietomartinez.techchallenge.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.prietomartinez.techchallenge.ui.home.HomeRoute
import com.prietomartinez.techchallenge.ui.home.HomeScreen
import com.prietomartinez.techchallenge.ui.trackdetails.TrackDetailsRoute
import com.prietomartinez.techchallenge.ui.trackdetails.TrackDetailsScreen
import com.prietomartinez.techchallenge.ui.trackdetails.toDetailsRoute

/** The app's navigation: the iOS `NavigationStack`, from the home screen to a track's details. */
@Composable
fun SingAlongNavHost(modifier: Modifier = Modifier, navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = HomeRoute, modifier = modifier) {
        composable<HomeRoute> { entry ->
            HomeScreen(
                onTrackClick = { track ->
                    // Ignores a second tap while the details screen is already opening.
                    if (entry.lifecycle.currentState == Lifecycle.State.RESUMED) {
                        navController.navigate(track.toDetailsRoute())
                    }
                },
            )
        }
        composable<TrackDetailsRoute> { entry ->
            TrackDetailsScreen(
                route = entry.toRoute(),
                onBack = dropUnlessResumed { navController.popBackStack() },
            )
        }
    }
}
