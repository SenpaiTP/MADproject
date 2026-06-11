package com.MAD.CookbookPlusPlus.ui.screens

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpgradeAccountScreen(navController: NavHostController) {
   val context = LocalContext.current
   val activity = context as? Activity ?: return
   val auth = FirebaseAuth.getInstance()

   // Sign out anonymous guest to prevent merge conflicts
   LaunchedEffect(Unit) {
      auth.currentUser?.let { user ->
         if (user.isAnonymous) {
            auth.signOut() // just sign out; don’t delete to avoid Firebase errors
         }
      }
   }

   val upgradeLauncher = rememberLauncherForActivityResult(
      contract = FirebaseAuthUIActivityResultContract()
   ) { result ->
      handleUpgradeResult(result, navController)
   }

   LaunchedEffect(Unit) {
      val providers = listOf(
         AuthUI.IdpConfig.GoogleBuilder().build(),
         AuthUI.IdpConfig.EmailBuilder().build()
      )

      val signInIntent: Intent = AuthUI.getInstance()
         .createSignInIntentBuilder()
         .setAvailableProviders(providers)// disables CredentialManager / SmartLock
         .build()

      upgradeLauncher.launch(signInIntent)
   }

   Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center
   ) {
      CircularProgressIndicator()
   }
}

// ==================== Handle Result ====================

private fun handleUpgradeResult(
   result: FirebaseAuthUIAuthenticationResult,
   navController: NavHostController
) {
   val response = result.idpResponse
   val auth = FirebaseAuth.getInstance()

   if (result.resultCode == Activity.RESULT_OK && response != null) {
      Log.d("UpgradeAccount", "Login successful: ${auth.currentUser?.uid}")

      // Ensure Firestore user document exists
      auth.currentUser?.let { newUser ->
         createUserDocumentIfNotExists(newUser)
      }

      // Navigate to main app screen
      navController.navigate("app") {
         popUpTo("upgrade") { inclusive = true }
      }

   } else {
      Log.w("UpgradeAccount", "Sign in canceled or failed: ${response?.error?.errorCode}")
   }
}

// ==================== Create User Document ====================

private fun createUserDocumentIfNotExists(user: FirebaseUser) {
   val db = FirebaseFirestore.getInstance()
   val userRef = db.collection("Users").document(user.uid)

   CoroutineScope(Dispatchers.IO).launch {
      try {
         val snapshot = userRef.get().await()
         if (!snapshot.exists()) {
            userRef.set(
               mapOf(
                  "favoriteCookbookIds" to emptyList<String>(),
                  "favoriteRecipeIds" to emptyList<String>()
               )
            ).await()
            Log.d("UpgradeAccount", "Created new user document for ${user.uid}")
         } else {
            Log.d("UpgradeAccount", "User document already exists for ${user.uid}")
         }
      } catch (e: Exception) {
         Log.e("UpgradeAccount", "Failed to create user document", e)
      }
   }
}
