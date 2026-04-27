package com.example.chiltest.presentation.navigation

import android.net.Uri

sealed class Screen(val route: String) {

    object Search : Screen("search?query={query}") {
        const val routeBase = "search"
        fun createRoute(query: String = ""): String =
            if (query.isBlank()) routeBase
            else "search?query=${Uri.encode(query)}"
    }

    object Detail : Screen("detail/{gifId}") {
        fun createRoute(gifId: String): String = "detail/$gifId"
    }
}
