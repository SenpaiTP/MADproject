package com.MAD.CookbookPlusPlus.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiIconTopAppBar(
   title: String,
   scope: CoroutineScope,
   onMenuClick: suspend () -> Unit = {},
   onBackClick: () -> Unit = {}
) {
   TopAppBar(
      title = { Text(title) },
      colors = TopAppBarDefaults.topAppBarColors(
         containerColor = Color.Gray,
         titleContentColor = Color.White,
         navigationIconContentColor = Color.White
      ),
      navigationIcon = {
         Row {
            // Menu Icon
            IconButton(onClick = {
               scope.launch { onMenuClick() }
            }) {
               Icon(
                  Icons.Default.Menu,
                  contentDescription = "Menu"
               )
            }

            // Back Icon
            IconButton(onClick = onBackClick) {
               Icon(
                  Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Back"
               )
            }
         }
      }
   )
}

