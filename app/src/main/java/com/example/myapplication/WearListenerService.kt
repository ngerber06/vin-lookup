package com.example.myapplication

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService

class WearListenerService : WearableListenerService() {

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path != PATH_VIN_LOOKUP) return

        val vin = String(messageEvent.data).trim().uppercase()
        if (!MainActivity.isValidVin(vin)) return

        val prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE)
        val urlTemplate = prefs.getString(MainActivity.KEY_DEALER_URL, "") ?: ""
        if (urlTemplate.isBlank()) return

        val url = urlTemplate.replace("{vin}", vin)
        val resultIntent = Intent(this, ResultActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(ResultActivity.EXTRA_URL, url)
            putExtra(ResultActivity.EXTRA_VIN, vin)
        }

        // Use a notification to safely start the activity from a background service
        val channelId = "vin_lookup"
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "VIN Lookup", NotificationManager.IMPORTANCE_HIGH)
            )
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, resultIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_search)
            .setContentTitle("VIN Lookup from Watch")
            .setContentText("Tap to view results for $vin")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(1, notification)
    }

    companion object {
        const val PATH_VIN_LOOKUP = "/vin_lookup"
    }
}
