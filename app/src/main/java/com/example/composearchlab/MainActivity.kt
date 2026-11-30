package com.example.composearchlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.composearchlab.camera.CameraScreen
import com.example.composearchlab.location.LocationScreen
import com.example.composearchlab.network.NetworkStatusCard
import com.example.composearchlab.notifications.NotificationScreen
import com.example.composearchlab.overlay.OverlayScreen
import com.example.composearchlab.ui.theme.PermissionsLabTheme

enum class Screen(val title: String) {
    HOME("Home"),
    CAMERA("Camera: runtime permission"),
    OVERLAY("Overlay: special permission"),
    LOCATION("Location: one-time permission"),
    NOTIFICATIONS("Notifications: API 33+"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PermissionsLabTheme {
                var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
                BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    when (screen) {
                        Screen.HOME -> HomeScreen(onOpen = { screen = it }, modifier = modifier)
                        Screen.CAMERA -> CameraScreen(modifier)
                        Screen.OVERLAY -> OverlayScreen(modifier)
                        Screen.LOCATION -> LocationScreen(modifier)
                        Screen.NOTIFICATIONS -> NotificationScreen(modifier)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onOpen: (Screen) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("PermissionsLab", style = MaterialTheme.typography.headlineMedium)
        NetworkStatusCard()
        Screen.entries.filter { it != Screen.HOME }.forEach { target ->
            OutlinedButton(onClick = { onOpen(target) }, modifier = Modifier.fillMaxWidth()) {
                Text(target.title)
            }
        }
    }
}
