package com.MAD.CookbookPlusPlus.ui.components

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.google.firebase.auth.FirebaseAuth

@Composable
fun UpgradeAccountBtn(
   onUpgrade: () -> Unit
) {
   val auth = FirebaseAuth.getInstance()
   val user = auth.currentUser

   Button(
      onClick = { onUpgrade() }
   ) {
      val label = if (user?.isAnonymous == true) {
         "Create Account"
      } else {
         "Upgrade Account"
      }
      Text(text = label)
   }
}
