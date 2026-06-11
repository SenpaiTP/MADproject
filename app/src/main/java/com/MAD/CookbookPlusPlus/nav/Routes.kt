package com.MAD.CookbookPlusPlus.nav

sealed class Route(val route: String) {
    object Home : Route("home")
    object Favorites : Route("favorites")
    object Profile : Route("profile")

    object FunFact : Route("funfact")
    object Cookbook : Route("cookbook/{cookbookId}") {
        fun detail(id: String) = "cookbook/$id"
    }
    object Recipe : Route("recipe/{recipeId}") {
        fun detail(id: String) = "recipe/$id"
    }
}
