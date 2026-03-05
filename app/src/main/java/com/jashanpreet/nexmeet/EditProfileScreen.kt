package com.jashanpreet.nexmeet

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EditProfileScreen(
    onBack: () -> Unit
) {

    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)

    ) {

        Text(
            "Edit Profile",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))


        OutlinedTextField(

            value = username,

            onValueChange = { username = it },

            label = { Text("Username") },

            modifier = Modifier.fillMaxWidth()

        )


        Spacer(modifier = Modifier.height(20.dp))


        OutlinedTextField(

            value = bio,

            onValueChange = { bio = it },

            label = { Text("Bio") },

            modifier = Modifier.fillMaxWidth()

        )


        Spacer(modifier = Modifier.height(30.dp))


        Button(

            onClick = {

                onBack()

            },

            modifier = Modifier.fillMaxWidth()

        ) {

            Text("Save Profile")

        }

    }

}