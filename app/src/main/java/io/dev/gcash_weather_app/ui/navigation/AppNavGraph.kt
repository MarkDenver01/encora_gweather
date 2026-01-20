package io.dev.gcash_weather_app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import io.dev.gcash_weather_app.ui.compose.auth.AuthTabScreen
import io.dev.gcash_weather_app.ui.compose.dashboard.DashBoardScreen
import io.dev.gcash_weather_app.ui.presentation.SessionState
import io.dev.gcash_weather_app.ui.presentation.SessionViewModel

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController, startDestination = Routes.SESSION_ROUTE) {
        composable(Routes.SESSION_ROUTE) {
            val sessionViewModel: SessionViewModel = hiltViewModel()
            val state by sessionViewModel.state.collectAsState()

            LaunchedEffect(Unit) { sessionViewModel.checkSession() }

            when (state) {
                SessionState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                SessionState.LoggedOut -> {
                    LaunchedEffect(Unit) {
                        navController.navigate(Routes.AUTH_ROUTE) {
                            popUpTo(Routes.SESSION_ROUTE) { inclusive = true }
                        }
                    }
                }

                SessionState.LoggedIn -> {
                    LaunchedEffect(Unit) {
                        navController.navigate(Routes.DASHBOARD_ROUTE) {
                            popUpTo(Routes.SESSION_ROUTE) { inclusive = true }
                        }
                    }
                }
            }
        }

        composable(Routes.AUTH_ROUTE) {
            AuthTabScreen(
                onAuthAccess = {
                    navController.navigate(Routes.DASHBOARD_ROUTE) {
                        popUpTo(Routes.AUTH_ROUTE) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.DASHBOARD_ROUTE) {
            DashBoardScreen(navController = navController)
        }
    }
}
