package com.example.composearchlab.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.composearchlab.util.isGranted

private const val CHANNEL_ID = "lab_test"

// POST_NOTIFICATIONS exists only from Android 13 (API 33). Below it notifications are allowed
// by default, so there is nothing to request.
private val needsRuntimeRequest = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

fun Context.canPostNotifications(): Boolean =
    if (needsRuntimeRequest) isGranted(Manifest.permission.POST_NOTIFICATIONS)
    else NotificationManagerCompat.from(this).areNotificationsEnabled()

@SuppressLint("MissingPermission") // checked by canPostNotifications() before calling
fun sendTestNotification(context: Context) {
    if (!context.canPostNotifications()) return
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(
        NotificationChannel(CHANNEL_ID, "Lab test", NotificationManager.IMPORTANCE_DEFAULT)
    )
    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("PermissionsLab")
        .setContentText("Test notification: POST_NOTIFICATIONS works.")
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(context).notify(1, notification)
}

@Composable
fun NotificationScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(context.canPostNotifications()) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        allowed = isGranted
        if (isGranted) sendTestNotification(context)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        allowed = context.canPostNotifications()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Notifications (API 33+ runtime)", style = MaterialTheme.typography.titleLarge)
        Text("Device API level: ${Build.VERSION.SDK_INT}")
        Text(
            if (needsRuntimeRequest) "API 33+: POST_NOTIFICATIONS must be requested at runtime."
            else "Below API 33: no request needed, the request code is skipped."
        )
        Text("Notifications allowed: $allowed", style = MaterialTheme.typography.headlineSmall)
        Button(onClick = {
            when {
                allowed -> sendTestNotification(context)
                needsRuntimeRequest -> launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                // Below API 33 the user can only have turned notifications off in Settings.
                else -> Unit
            }
        }) {
            Text(if (allowed) "Send test notification" else "Request and send")
        }
    }
}
