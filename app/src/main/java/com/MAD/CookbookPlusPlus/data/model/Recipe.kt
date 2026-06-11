package com.MAD.CookbookPlusPlus.data.model

import android.graphics.Bitmap

data class Recipe(
    val id: String = "",
    val cookbookId: String= "",
    val title: String = "",
    val imageUrl: String="",
    val imageBit: Bitmap?=null,
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val favoritesNo: Int = 0
)

//data class Ingredient(
//    val name: String = "",
//    val amount: String = ""
//)