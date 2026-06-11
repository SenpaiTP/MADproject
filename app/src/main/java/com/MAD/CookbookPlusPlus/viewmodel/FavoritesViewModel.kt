package com.MAD.CookbookPlusPlus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.MAD.CookbookPlusPlus.data.model.Cookbook
import com.MAD.CookbookPlusPlus.data.model.Recipe
import com.MAD.CookbookPlusPlus.data.repository.CookbookRepository
import com.MAD.CookbookPlusPlus.data.repository.RecipeRepository
import com.MAD.CookbookPlusPlus.data.repository.CookbookRepositoryImpl
import com.MAD.CookbookPlusPlus.data.repository.RecipeRepositoryImpl
import com.MAD.CookbookPlusPlus.data.repository.UserRepository
import com.MAD.CookbookPlusPlus.data.repository.UserRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val cref: CookbookRepository = CookbookRepositoryImpl(),
    private val rref: RecipeRepository = RecipeRepositoryImpl(),
    private val uref: UserRepository = UserRepositoryImpl()
) : ViewModel() {

    data class UiState(
        val favoriteCookbooks: List<Cookbook> = emptyList(),
        val favoriteRecipes: List<Recipe> = emptyList(),
        val isLoading: Boolean = false
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    init {
        refresh()
    }

    fun refresh() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true) } // start loading
        val cookbooks = cref.getCookbooksByIds(uref.getFavoriteCookbookIds())
        val recipes = rref.getRecipesByIds(uref.getFavoriteRecipeIds())
        _state.update { it.copy(favoriteCookbooks = cookbooks, favoriteRecipes = recipes, isLoading = false) }
    }

    fun toggleCookbook(cookbookId: String) = viewModelScope.launch {
        _state.update { it.copy(isLoading = true) }
        val isFavorite = uref.toggleCookbookFavorite(cookbookId)
        if (isFavorite) cref.incrementLikes(cookbookId) else cref.decrementLikes(cookbookId)
        refresh()
        _state.update { it.copy(isLoading = false) }
    }

    fun toggleRecipe(recipeId: String) = viewModelScope.launch {
        _state.update { it.copy(isLoading = true) }
        val isFavorite = uref.toggleRecipeFavorite(recipeId)
        if (isFavorite) rref.incrementLikes(recipeId) else rref.decrementLikes(recipeId)
        refresh()
        _state.update { it.copy(isLoading = false) }
    }

}
