package com.MAD.CookbookPlusPlus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.MAD.CookbookPlusPlus.data.model.Cookbook
import com.MAD.CookbookPlusPlus.data.repository.CookbookRepository
import com.MAD.CookbookPlusPlus.data.repository.CookbookRepositoryImpl
import com.MAD.CookbookPlusPlus.data.repository.UserRepository
import com.MAD.CookbookPlusPlus.data.repository.UserRepositoryImpl
import com.MAD.CookbookPlusPlus.data.model.HomeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
   private val cookbookRepo: CookbookRepository = CookbookRepositoryImpl(),
   private val userRepo: UserRepository = UserRepositoryImpl()
) : ViewModel() {

   private val _state = MutableStateFlow(HomeState())
   val state: StateFlow<HomeState> = _state

   init {
      refresh()
   }

   fun onQuery(newQuery: String) {
      _state.update { it.copy(query = newQuery) }
      applySearchFilter(newQuery)
   }

   fun toggleFavorite(cookbookId: String) = viewModelScope.launch {
      _state.update { it.copy(isLoading = true) }
      val isFavorite = userRepo.toggleCookbookFavorite(cookbookId)
      if (isFavorite) cookbookRepo.incrementLikes(cookbookId) else cookbookRepo.decrementLikes(cookbookId)
      refresh()
      _state.update { it.copy(isLoading = false) }
   }


   private fun applySearchFilter(query: String) {
      val allCookbooks = _state.value.cookbooks
      val filtered = if (query.isBlank()) {
         allCookbooks
      } else {
         allCookbooks.filter { cb ->
            cb.title.contains(query, ignoreCase = true)
         }
      }
      _state.update { it.copy(filteredCookbooks = filtered) }
   }

   private fun applyFilter(query: String, list: List<Cookbook>): List<Cookbook> {
      return if (query.isBlank()) list
      else list.filter { it.title.contains(query, ignoreCase = true) }
   }

   private fun refresh() = viewModelScope.launch {
      _state.update { it.copy(isLoading = true) } // start loading
      val cookbooks = cookbookRepo.getCookbooks()
      val favorites = userRepo.getFavoriteCookbookIds()
      _state.update {
         it.copy(
            cookbooks = cookbooks,
            filteredCookbooks = applyFilter(it.query, cookbooks),
            favorite = favorites,
            isLoading = false // done loading
         )
      }
   }

}
