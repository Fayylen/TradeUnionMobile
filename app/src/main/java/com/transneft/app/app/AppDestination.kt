package com.transneft.app.app

sealed class AppDestination(val route: String) {
    data object Splash : AppDestination(route = "splash")
    data object Home : AppDestination(route = "home")
    data object Login : AppDestination(route = "login")
    data object Register : AppDestination(route = "register")
    data object NewsDetails : AppDestination(route = "news/{newsId}") {
        const val ARG_NEWS_ID: String = "newsId"

        fun createRoute(newsId: String): String = "news/$newsId"
    }
    data object ActivityDetails : AppDestination(route = "activity/{activityId}") {
        const val ARG_ACTIVITY_ID: String = "activityId"

        fun createRoute(activityId: String): String = "activity/$activityId"
    }
}
