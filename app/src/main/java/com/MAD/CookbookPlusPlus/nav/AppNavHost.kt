package com.MAD.CookbookPlusPlus.nav

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.MAD.CookbookPlusPlus.App
import com.MAD.CookbookPlusPlus.ui.screens.LoginScreen
import com.MAD.CookbookPlusPlus.ui.screens.UpgradeAccountScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavHost() {
   val rootNavController = rememberNavController()
   val auth = FirebaseAuth.getInstance()
   val startDestination = if (auth.currentUser != null) "app" else "login"

   NavHost(navController = rootNavController, startDestination = startDestination) {

      // Login route
      composable("login") {
         LoginScreen(navController = rootNavController)
      }

      // Main app route
      composable("app") {
         App(rootNavController = rootNavController)
      }

      composable("upgrade") {
         UpgradeAccountScreen(navController = rootNavController)
      }
   }
}
