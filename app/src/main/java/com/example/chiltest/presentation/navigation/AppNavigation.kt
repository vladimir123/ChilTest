package com.example.chiltest.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.chiltest.presentation.detail.DetailScreen
import com.example.chiltest.presentation.search.SearchScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Search.createRoute()) {

        composable(
            route = Screen.Search.route,
            arguments = listOf(
                navArgument("query") {
                    type = NavType.StringType
                    defaultValue = ""
                    nullable = false
                }
            )
        ) { backStackEntry ->
            val initialQuery = backStackEntry.arguments?.getString("query") ?: ""
            SearchScreen(
                initialQuery = initialQuery,
                onGifClick = { gif ->
                    navController.navigate(Screen.Detail.createRoute(gifId = gif.id))
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("gifId") { type = NavType.StringType },
            )
        ) {
            DetailScreen(
                onBack = { navController.popBackStack() },
                onTagClick = { query ->
                    navController.navigate(Screen.Search.createRoute(query)) {
                        popUpTo(Screen.Search.route) { inclusive = true }
                    }
                },
            )
        }
    }
}
