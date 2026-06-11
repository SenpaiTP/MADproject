package com.MAD.CookbookPlusPlus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.MAD.CookbookPlusPlus.network.FunFactApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class FunFactState(
   val fact: String = "",
   val isLoading: Boolean = false,
   val error: String? = null
)

class FunFactViewModel : ViewModel() {

   private val api = FunFactApi()

   private val _state = MutableStateFlow(FunFactState())
   val state: StateFlow<FunFactState> = _state

   init {
      loadFunFact()
   }

   fun loadFunFact() {
      viewModelScope.launch {
         _state.value = FunFactState(isLoading = true)
         try {
            val response = api.service.getRandomFact()
            _state.value = FunFactState(fact = response.text)
         } catch (e: Exception) {
            _state.value = FunFactState(error = e.message ?: "Unknown error")
         }
      }
   }
}
