package com.MAD.CookbookPlusPlus.ui.screens

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.MAD.CookbookPlusPlus.data.repository.UserRepository
import com.MAD.CookbookPlusPlus.data.repository.UserRepositoryImpl
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavHostController, userRepo: UserRepository = UserRepositoryImpl()) {
   val context = LocalContext.current
   val activity = context as? Activity ?: return
   val auth = FirebaseAuth.getInstance()
   val scope = rememberCoroutineScope()
   // Launcher for FirebaseUI
   val signInLauncher = rememberLauncherForActivityResult(
      contract = FirebaseAuthUIActivityResultContract()
   ) { result ->
      if (result.resultCode == Activity.RESULT_OK) {
         val authResult = result.idpResponse
         val firebaseUser = FirebaseAuth.getInstance().currentUser

         if(authResult?.isNewUser == true && firebaseUser !=null) {
          scope.launch{
             userRepo.createUser(firebaseUser.uid)
          }
         }
         // Successfully logged in → navigate to main app
         navController.navigate("app") {
            popUpTo("login") { inclusive = true }
         }
      } else {
         // Login canceled or failed → exit app
         activity.finish()
      }
   }

   // Launch FirebaseUI when composable appears
   LaunchedEffect(Unit) {
      if (auth.currentUser == null) {
         val providers = listOf(
            AuthUI.IdpConfig.EmailBuilder().build(),
            AuthUI.IdpConfig.GoogleBuilder().build(),
            AuthUI.IdpConfig.AnonymousBuilder().build()
         )

         val signInIntent: Intent = AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)
            .build()
         signInLauncher.launch(signInIntent)
      } else {
         // Already logged in → navigate to main app
         navController.navigate("app") {
            popUpTo("login") { inclusive = true }
         }
      }
   }

   // Optional loading indicator while FirebaseUI launches
   Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
   }
}
