package com.MAD.CookbookPlusPlus.data.model

data class HomeState(
   val cookbooks: List<Cookbook> = emptyList(),
   val filteredCookbooks: List<Cookbook> = emptyList(),
   val favorite: List<String>? = null,
   val query: String = "",
   val isLoading: Boolean = false
)