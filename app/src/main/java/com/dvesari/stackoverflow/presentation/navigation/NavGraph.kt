package com.dvesari.stackoverflow.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dvesari.stackoverflow.presentation.detail.DetailScreen
import com.dvesari.stackoverflow.presentation.search.SearchScreen

@Composable
fun StackOverflowNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Search.route) {
        composable(Screen.Search.route) {
            SearchScreen(
                onQuestionClick = { question ->
                    navController.navigate(Screen.Detail.createRoute(question))
                }
            )
        }

        composable(Screen.Detail.route, arguments = Screen.Detail.arguments) {
            DetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
