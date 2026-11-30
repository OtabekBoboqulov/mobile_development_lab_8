package com.example.composearchlab.network

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

// INTERNET and ACCESS_NETWORK_STATE are normal (install-time) permissions: the system grants them
// when the app is installed, so there is no runtime dialog and no checkSelfPermission call here.

fun ConnectivityManager.isOnline(): Boolean {
    val caps = getNetworkCapabilities(activeNetwork) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@Composable
fun NetworkStatusCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val cm = remember { context.getSystemService(ConnectivityManager::class.java) }
    var online by remember { mutableStateOf(cm.isOnline()) }
    var lastCall by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    // Follow the default network, so toggling airplane mode updates the label.
    DisposableEffect(cm) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                online = cm.isOnline()
            }

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                online = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            }

            override fun onLost(network: Network) {
                online = false
            }
        }
        cm.registerDefaultNetworkCallback(callback)
        onDispose { cm.unregisterNetworkCallback(callback) }
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Normal permissions", style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (online) "Online" else "Offline",
                style = MaterialTheme.typography.headlineSmall,
                color = if (online) Color(0xFF2E7D32) else Color(0xFFC62828)
            )
            Button(onClick = {
                scope.launch { lastCall = testNetworkCall() }
            }) {
                Text("Test network call")
            }
            lastCall?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

// Without <uses-permission android:name="android.permission.INTERNET"/> this call
// fails with SecurityException: "Permission denied (missing INTERNET permission?)".
private suspend fun testNetworkCall(): String = withContext(Dispatchers.IO) {
    try {
        val conn = URL("https://clients3.google.com/generate_204").openConnection() as HttpURLConnection
        conn.connectTimeout = 5000
        conn.readTimeout = 5000
        try {
            "Network call OK: HTTP ${conn.responseCode}"
        } finally {
            conn.disconnect()
        }
    } catch (e: Exception) {
        "Network call failed: ${e.javaClass.simpleName}: ${e.message}"
    }
}
