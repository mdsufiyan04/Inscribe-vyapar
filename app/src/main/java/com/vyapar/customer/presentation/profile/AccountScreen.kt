package com.vyapar.customer.presentation.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text("Profile", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            
            ListItem(
                headlineContent = { Text("Saved Addresses") },
                modifier = Modifier.fillMaxWidth()
            )
            Divider()
            ListItem(
                headlineContent = { Text("Settings") },
                modifier = Modifier.fillMaxWidth()
            )
            Divider()
            ListItem(
                headlineContent = { Text("Logout", color = MaterialTheme.colorScheme.error) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
