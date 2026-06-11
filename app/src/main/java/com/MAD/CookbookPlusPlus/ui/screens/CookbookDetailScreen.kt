package com.MAD.CookbookPlusPlus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.MAD.CookbookPlusPlus.ui.components.LazyGridScrollbar
import com.MAD.CookbookPlusPlus.ui.components.RecipeCard
import com.MAD.CookbookPlusPlus.viewmodel.CookbookViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun CookbookDetailScreen(
   cookbookId: String,
   onOpenRecipe: (String) -> Unit,
   vm: CookbookViewModel = viewModel()
) {
   // Load data when the screen opens or cookbookId changes
   LaunchedEffect(cookbookId) { vm.load(cookbookId) }

   val state by vm.state.collectAsState()
   val user = FirebaseAuth.getInstance().currentUser
   val gridState = rememberLazyGridState()

   Box(
      modifier = Modifier
         .fillMaxSize()
         .padding(12.dp)
   ) {
      Column(Modifier.fillMaxSize()) {
         OutlinedTextField(
            value = state.query,
            onValueChange = { vm.onQuery(it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search recipes") }
         )
         Spacer(Modifier.height(12.dp))

         LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Adaptive(180.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
         ) {
            items(state.filteredRecipes, key = { it.id }) { r ->
               RecipeCard(
                  title = r.title,
                  imageBit = r.imageBit,
                  favoritesNo = r.favoritesNo,
                  isFavorite = state.favorite?.any { it == r.id } ?: false,
                  user = user,
                  onClick = { onOpenRecipe(r.id) },
                  onToggleFavorite = { vm.toggleFavorite(r.id) }
               )
            }
         }
      }
      if (state.isLoading) {
         Box(
            modifier = Modifier
               .fillMaxSize()
               .background(Color(0x88000000)), // semi-transparent overlay
            contentAlignment = Alignment.Center
         ) {
            CircularProgressIndicator()
         }
      }

      if (state.filteredRecipes.isNotEmpty()) {
         LazyGridScrollbar(
            gridState = gridState,
            totalItems = state.filteredRecipes.size,
            modifier = Modifier
               .align(Alignment.CenterEnd)
               .padding(end = 4.dp)
         )
      }
   }
}
