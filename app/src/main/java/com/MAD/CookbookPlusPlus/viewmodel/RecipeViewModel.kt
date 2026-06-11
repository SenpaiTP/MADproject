package com.MAD.CookbookPlusPlus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.MAD.CookbookPlusPlus.data.model.Recipe
import com.MAD.CookbookPlusPlus.data.repository.RecipeRepository
import com.MAD.CookbookPlusPlus.data.repository.RecipeRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecipeViewModel(private val repo: RecipeRepository = RecipeRepositoryImpl()) : ViewModel() {
    data class UiState(val recipe: Recipe? = null)
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    fun load(id: String) = viewModelScope.launch {
        _state.value = UiState(recipe = repo.getRecipe(id))
    }
}
