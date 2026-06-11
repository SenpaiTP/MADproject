package com.MAD.CookbookPlusPlus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.MAD.CookbookPlusPlus.ui.components.CookbookCard
import com.MAD.CookbookPlusPlus.ui.components.RecipeCard
import com.MAD.CookbookPlusPlus.viewmodel.FavoritesViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.MAD.CookbookPlusPlus.ui.components.LoadingIndiComp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun FavoritesScreen(
    onOpenCookbook: (String) -> Unit,
    onOpenRecipe: (String) -> Unit,
    vm: FavoritesViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Cookbooks", "Recipes")
    val user = FirebaseAuth.getInstance().currentUser

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(title) })
            }
        }
        Spacer(Modifier.height(12.dp))
        when (selectedTab) {
            0 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.favoriteCookbooks, key = { it.id }) { cb ->
                        CookbookCard(
                            cb.title,
                            cb.imageBit,
                            cb.favoritesNo,
                            true,
                            user,
                            onClick = { onOpenCookbook(cb.id) },
                            onToggleFavorite = { vm.toggleCookbook(cb.id) })
                    }
                }
            }
            1 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.favoriteRecipes, key = { it.id }) { r ->
                        RecipeCard(
                            r.title,
                            r.imageBit,
                            r.favoritesNo,
                            isFavorite = true,
                            user = user,
                            onClick = { onOpenRecipe(r.id) },
                            onToggleFavorite = { vm.toggleRecipe(r.id) })
                    }
                }
            }
        }

        if (state.isLoading) {
            LoadingIndiComp()
        }

    }
}
