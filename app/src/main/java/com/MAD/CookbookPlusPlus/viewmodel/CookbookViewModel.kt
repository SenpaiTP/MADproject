package com.MAD.CookbookPlusPlus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.MAD.CookbookPlusPlus.data.model.Recipe
import com.MAD.CookbookPlusPlus.data.repository.RecipeRepository
import com.MAD.CookbookPlusPlus.data.repository.RecipeRepositoryImpl
import com.MAD.CookbookPlusPlus.data.repository.UserRepository
import com.MAD.CookbookPlusPlus.data.repository.UserRepositoryImpl
import com.MAD.CookbookPlusPlus.data.model.CookbookState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CookbookViewModel(
    private val recipeRepo: RecipeRepository = RecipeRepositoryImpl(),
    private val userRepo: UserRepository = UserRepositoryImpl()
) : ViewModel() {

    private val _state = MutableStateFlow(CookbookState())
    val state: StateFlow<CookbookState> = _state

    fun load(cookbookId: String) {
        // Prevent reloading if already loaded
        if (cookbookId == _state.value.cookbookId && _state.value.recipes.isNotEmpty()) return
        _state.update { it.copy(cookbookId = cookbookId) }
        refresh()
    }

    fun onQuery(newQuery: String) {
        _state.update { it.copy(query = newQuery) }
        applySearchFilter(newQuery)
    }

    fun toggleFavorite(recipeId: String) = viewModelScope.launch {
        val isFavorite = userRepo.toggleRecipeFavorite(recipeId)
        if (isFavorite) {
            recipeRepo.incrementLikes(recipeId)
        } else {
            recipeRepo.decrementLikes(recipeId)
        }
        refresh()
        _state.update { it.copy(isLoading = false) }
    }

    private fun applySearchFilter(query: String) {
        val allRecipes = _state.value.recipes
        val filtered = if (query.isBlank()) {
            allRecipes
        } else {
            allRecipes.filter { recipe ->
                recipe.title.contains(query, ignoreCase = true)
            }
        }
        _state.update { it.copy(filteredRecipes = filtered) }
    }

    private fun refresh() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true) } // sta
        val cookbookId = _state.value.cookbookId
        if (cookbookId.isBlank()) return@launch

        val recipes = recipeRepo.getRecipesForCookbook(cookbookId)
        val favorites = userRepo.getFavoriteRecipeIds()

        _state.update {
            it.copy(
                recipes = recipes,
                filteredRecipes = applyFilter(it.query, recipes),
                favorite = favorites,
                isLoading = false
            )
        }
    }

    private fun applyFilter(query: String, list: List<Recipe>): List<Recipe> {
        return if (query.isBlank()) list
        else list.filter { it.title.contains(query, ignoreCase = true) }
    }
}
