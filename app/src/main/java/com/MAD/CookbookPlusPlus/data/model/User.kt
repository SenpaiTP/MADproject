package com.MAD.CookbookPlusPlus.data.model

data class User(
    val id:String = "",
    var favoriteRecipeIds: MutableList<String> = emptyList<String>().toMutableList(),
    var favoriteCookbookIds: MutableList<String> = emptyList<String>().toMutableList()
)
