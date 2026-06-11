package com.MAD.CookbookPlusPlus.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.lifecycle.viewmodel.compose.viewModel
import com.MAD.CookbookPlusPlus.ui.components.LazyListScrollbar
import com.MAD.CookbookPlusPlus.viewmodel.RecipeViewModel

@Composable
fun RecipeDetailScreen(
    recipeId: String,
    vm: RecipeViewModel = viewModel()
) {
    LaunchedEffect(recipeId) { vm.load(recipeId) }
    val state by vm.state.collectAsState()

    val listState = rememberLazyListState()

    Box(Modifier.fillMaxSize()) {
        state.recipe?.let { recipe ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header item: title + image + "Ingredients"
                item {
                    Text(
                        recipe.title,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(start = 25.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    AsyncImage(
                        model = recipe.imageBit,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Ingredients", style = MaterialTheme.typography.titleMedium)
                }

                // Ingredients list
                itemsIndexed(recipe.ingredients) { _, ingredient ->
                    Text("• $ingredient", style = MaterialTheme.typography.bodyMedium)
                }

                // Steps header
                item {
                    Spacer(Modifier.height(12.dp))
                    Text("Steps", style = MaterialTheme.typography.titleMedium)
                }

                // Steps list
                itemsIndexed(recipe.steps) { index, step ->
                    Text("${index + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Visual scrollbar overlay
            val totalItems =
                2 /*header + steps header*/ + recipe.ingredients.size + recipe.steps.size

            LazyListScrollbar(
                listState = listState,
                totalItems = totalItems,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 4.dp)
            )
        } ?: Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}
