package com.MAD.CookbookPlusPlus.data.model

import android.graphics.Bitmap

data class Cookbook(
    val id: String = "",
    val title: String = "",
    val imageUrl: String = "",
    val imageBit: Bitmap? = null,
    var favoritesNo: Int = 0     // already ok – default exists
)

