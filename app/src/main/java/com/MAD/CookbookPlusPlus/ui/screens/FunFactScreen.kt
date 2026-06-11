package com.MAD.CookbookPlusPlus.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.MAD.CookbookPlusPlus.viewmodel.FunFactViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun FunFactScreen(vm: FunFactViewModel = viewModel()) {
   val state by vm.state.collectAsState()

   Column(
      modifier = Modifier
         .fillMaxSize()
         .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
   ) {
      // Top content (loading, error, or fact)
      Box(
         modifier = Modifier.weight(1f), // takes up remaining space
         contentAlignment = Alignment.Center
      ) {
         when {
            state.isLoading -> {
               CircularProgressIndicator()
            }
            state.error != null -> {
               Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text("Error: ${state.error}")
                  Spacer(modifier = Modifier.height(12.dp))
                  Button(onClick = { vm.loadFunFact() }) {
                     Text("Retry")
                  }
               }
            }
            else -> {
               Text(
                  text = state.fact,
                  style = MaterialTheme.typography.bodyLarge
               )
            }
         }
      }

      // Fixed button at the bottom
      Button(
         onClick = { vm.loadFunFact() },
         modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
      ) {
         Text("New Fact")
      }
   }
}

