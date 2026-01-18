package com.example.currency_exchange.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPrivacyPreferencesClick: () -> Unit,
    onAppearanceClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // App settings section
            Text(text = "App Settings", modifier = Modifier.padding(vertical = 8.dp))
            Divider()
            SettingsItem(text = "Notifications", onClick = onNotificationsClick)
            SettingsItem(text = "Privacy Preferences", onClick = onPrivacyPreferencesClick)
            SettingsItem(text = "Appearance (Dark/Light Mode)", onClick = onAppearanceClick)
        }
    }
}

@Composable
fun SettingsItem(text: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(text = text)
    }
}

