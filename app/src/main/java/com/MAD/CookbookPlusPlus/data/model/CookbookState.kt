package com.MAD.CookbookPlusPlus.data.model

data class CookbookState(
   val query: String = "",
   val recipes: List<Recipe> = emptyList(),
   val filteredRecipes: List<Recipe> = emptyList(),
   val cookbookId: String = "",
   val favorite: List<String>? = emptyList(),
   val isLoading: Boolean = false
)
