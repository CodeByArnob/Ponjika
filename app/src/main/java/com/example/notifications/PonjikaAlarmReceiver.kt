package com.example.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class PonjikaAlarmReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    NotificationScheduler.ensureChannels(context)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) return
    }

    val notifId = intent.getIntExtra(NotificationScheduler.EXTRA_NOTIF_ID, 1001)
    val title = intent.getStringExtra(NotificationScheduler.EXTRA_TITLE) ?: "পঞ্জিকা অনুস্মারক"
    val body = intent.getStringExtra(NotificationScheduler.EXTRA_BODY) ?: ""
    val channelId = intent.getStringExtra(NotificationScheduler.EXTRA_CHANNEL)
      ?: NotificationScheduler.CHANNEL_PANCHANG

    val openIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val contentPi = PendingIntent.getActivity(
      context,
      notifId,
      openIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val notification = NotificationCompat.Builder(context, channelId)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle(title)
      .setContentText(body)
      .setSubText("বাংলাদেশ সময় (BST)")
      .setStyle(NotificationCompat.BigTextStyle().bigText(body))
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setShowWhen(true)
      .setAutoCancel(true)
      .setContentIntent(contentPi)
      .build()

    NotificationManagerCompat.from(context).notify(notifId, notification)
  }
}
