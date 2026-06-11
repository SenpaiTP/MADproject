package com.MAD.CookbookPlusPlus.ui.components

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LogOutButton(onLogOut: () -> Unit) {
   val auth = FirebaseAuth.getInstance()

   Button(
      onClick = {
         auth.signOut()
         onLogOut()
      }
   ) {
      Text(text = "Log Out (${auth.currentUser?.email ?: "Anonymous"})")
   }
}

