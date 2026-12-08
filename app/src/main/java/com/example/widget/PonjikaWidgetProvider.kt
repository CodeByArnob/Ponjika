package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import com.example.notifications.NotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PonjikaWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.Default).launch {
      try {
        val snap = PonjikaWidgetHelper.buildTodaySnapshot(context)
        PonjikaWidgetHelper.updateStandardWidgets(context, appWidgetManager, appWidgetIds, snap)
        NotificationScheduler.scheduleDailyWidgetMidnightRefresh(context, snap.zoneId)
      } finally {
        pendingResult.finish()
      }
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    if (intent.action == ACTION_MIDNIGHT_REFRESH ||
      intent.action == PonjikaWidgetHelper.ACTION_MANUAL_REFRESH ||
      intent.action == Intent.ACTION_DATE_CHANGED ||
      intent.action == Intent.ACTION_TIME_CHANGED ||
      intent.action == Intent.ACTION_TIMEZONE_CHANGED
    ) {
      val pendingResult = goAsync()
      CoroutineScope(Dispatchers.Default).launch {
        try {
          PonjikaWidgetHelper.refreshAllWidgets(context)
        } finally {
          pendingResult.finish()
        }
      }
    }
  }

  companion object {
    const val ACTION_MIDNIGHT_REFRESH = PonjikaWidgetHelper.ACTION_MIDNIGHT_REFRESH

    suspend fun refreshAllWidgets(context: Context) = PonjikaWidgetHelper.refreshAllWidgets(context)
  }
}
