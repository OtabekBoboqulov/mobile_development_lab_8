package com.example.composearchlab.camera

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.composearchlab.util.isGranted
import com.example.composearchlab.util.openAppSettings

private const val CAMERA = Manifest.permission.CAMERA
private const val PREFS = "permissions"
private const val KEY_DENIALS = "camera_denials"

/** The four states the screen can be in. */
enum class CameraState { GRANTED, RATIONALE, NOT_GRANTED, DENIED_TWICE }

@Composable
fun CameraScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }

    // Below API 23 runtime permissions do not exist: CAMERA is granted at install time.
    val needsRequest = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M

    var granted by remember { mutableStateOf(!needsRequest || context.isGranted(CAMERA)) }
    // Denials are stored, because after the second one Android 11+ never shows the dialog again.
    var denials by remember { mutableIntStateOf(prefs.getInt(KEY_DENIALS, 0)) }
    var rationale by remember {
        mutableStateOf(activity?.let { ActivityCompat.shouldShowRequestPermissionRationale(it, CAMERA) } == true)
    }

    fun refresh() {
        granted = !needsRequest || context.isGranted(CAMERA)
        rationale = activity?.let { ActivityCompat.shouldShowRequestPermissionRationale(it, CAMERA) } == true
        if (granted) {
            denials = 0
            prefs.edit { putInt(KEY_DENIALS, 0) }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            denials++
            prefs.edit { putInt(KEY_DENIALS, denials) }
        }
        refresh()
    }

    // The user may come back from Settings with the permission granted: re-check on resume.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh() }

    val state = when {
        granted -> CameraState.GRANTED
        rationale -> CameraState.RATIONALE
        denials >= 2 -> CameraState.DENIED_TWICE
        else -> CameraState.NOT_GRANTED
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Camera (runtime permission)", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        when (state) {
            CameraState.GRANTED -> {
                Text("Camera permission granted!")
            }

            CameraState.RATIONALE -> {
                Text("Camera access is needed to take photos.", textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { launcher.launch(CAMERA) }) { Text("Grant Permission") }
            }

            CameraState.NOT_GRANTED -> {
                Text("Camera permission not granted.")
                Spacer(Modifier.height(8.dp))
                Button(onClick = { launcher.launch(CAMERA) }) { Text("Request Permission") }
            }

            CameraState.DENIED_TWICE -> {
                Text(
                    "Camera permission was denied twice. The system dialog will not appear again, " +
                        "enable it in Settings.",
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = { openAppSettings(context) }) { Text("Open Settings") }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "denials = $denials, shouldShowRationale = $rationale",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
