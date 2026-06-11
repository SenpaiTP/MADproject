package com.MAD.CookbookPlusPlus.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.MAD.CookbookPlusPlus.data.repository.UserRepository
import com.MAD.CookbookPlusPlus.data.repository.UserRepositoryImpl
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(userRepo: UserRepository = UserRepositoryImpl()) {
    var newPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("User Profile", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text("New Password") }
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                coroutineScope.launch {
                    val success = userRepo.updatePassword(newPassword)
                    message = if (success) "Password updated!" else "Failed to update password"
                }
            },
            enabled = newPassword.isNotBlank()
        ) {
            Text("Change password")
        }

        if (message.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(message)
        }
    }
}

