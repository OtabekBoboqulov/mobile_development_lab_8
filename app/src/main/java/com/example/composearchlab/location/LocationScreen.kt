package com.example.composearchlab.location

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.composearchlab.util.isGranted
import com.example.composearchlab.util.openAppSettings

enum class LocationAccess(val label: String) {
    PRECISE("precise"),
    APPROXIMATE("approximate"),
    NONE("none"),
}

fun Context.locationAccess(): LocationAccess = when {
    isGranted(ACCESS_FINE_LOCATION) -> LocationAccess.PRECISE
    isGranted(ACCESS_COARSE_LOCATION) -> LocationAccess.APPROXIMATE
    else -> LocationAccess.NONE
}

@Composable
fun LocationScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var access by remember { mutableStateOf(context.locationAccess()) }
    var lastResult by remember { mutableStateOf<Map<String, Boolean>?>(null) }
    var resumes by remember { mutableIntStateOf(0) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result: Map<String, Boolean> ->
        lastResult = result
        val fine = result[ACCESS_FINE_LOCATION] == true
        val coarse = result[ACCESS_COARSE_LOCATION] == true
        // Android 12+: the user may grant approximate location only.
        access = when {
            fine -> LocationAccess.PRECISE
            coarse -> LocationAccess.APPROXIMATE
            else -> LocationAccess.NONE
        }
    }

    // "Only this time" is revoked shortly after the app leaves the foreground,
    // so never cache "granted": read the real state every time the screen resumes.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        access = context.locationAccess()
        resumes++
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Location (one-time permission)", style = MaterialTheme.typography.titleLarge)
        Text("Location access: ${access.label}", style = MaterialTheme.typography.headlineSmall)
        Text(
            when (access) {
                LocationAccess.PRECISE -> "Precise location is available."
                LocationAccess.APPROXIMATE -> "Only approximate location is available."
                LocationAccess.NONE -> "No location permission. The map would fall back to a manual city search."
            }
        )
        if (access != LocationAccess.PRECISE) {
            Button(onClick = { launcher.launch(arrayOf(ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION)) }) {
                Text("Request location")
            }
            OutlinedButton(onClick = { openAppSettings(context) }) { Text("Open Settings") }
        }
        lastResult?.let { result ->
            Text(
                "Last result map: " + result.entries.joinToString { (k, v) -> "${k.substringAfterLast('.')}=$v" },
                style = MaterialTheme.typography.bodySmall
            )
        }
        Text("Re-checked on resume $resumes time(s)", style = MaterialTheme.typography.bodySmall)
    }
}
