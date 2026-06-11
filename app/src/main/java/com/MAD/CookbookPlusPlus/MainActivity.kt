package com.MAD.CookbookPlusPlus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.MAD.CookbookPlusPlus.nav.AppNavHost
import com.MAD.CookbookPlusPlus.ui.theme.MADGruppeAfleveringTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {

   override fun onCreate(savedInstanceState: Bundle?) {
      super.onCreate(savedInstanceState)

      setContent {
         MADGruppeAfleveringTheme {
            AppNavHost() // root NavHost controls login vs app
         }
      }
   }
}
