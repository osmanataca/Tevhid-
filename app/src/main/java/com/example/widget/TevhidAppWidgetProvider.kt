package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.PrayerTimeCalculator
import com.example.data.SettingsDataStore
import com.example.data.VerseRepository
import com.example.lockscreen.LockWallpaperRenderer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TevhidAppWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        updateAllWidgets(context, appWidgetManager, appWidgetIds)
      } finally {
        pendingResult.finish()
      }
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    if (intent.action == ACTION_NEXT_VERSE) {
      val pendingResult = goAsync()
      CoroutineScope(Dispatchers.IO).launch {
        try {
          val store = SettingsDataStore(context)
          store.update { current ->
            val next = VerseRepository.popNextFromQueue(current.currentVerseId, current.selectedCategory)
            current.copy(currentVerseId = next.id)
          }
          updateAllWidgets(context)
          val updated = store.currentSettings()
          if (updated.autoUpdateSystemLockWallpaper) {
            LockWallpaperRenderer.applyToSystemLockScreen(context, updated)
          }
        } finally {
          pendingResult.finish()
        }
      }
    }
  }

  companion object {
    const val ACTION_NEXT_VERSE = "com.example.ACTION_NEXT_VERSE"

    suspend fun updateAllWidgets(
      context: Context,
      appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context),
      appWidgetIds: IntArray = appWidgetManager.getAppWidgetIds(
        ComponentName(context, TevhidAppWidgetProvider::class.java)
      ),
    ) {
      if (appWidgetIds.isEmpty()) return
      val store = SettingsDataStore(context)
      val settings = store.currentSettings()
      val verse = VerseRepository.findById(settings.currentVerseId)
      val schedule = PrayerTimeCalculator.calculate(settings.selectedCity)

      val openAppIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
      val openPending = PendingIntent.getActivity(
        context,
        101,
        openAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

      val nextVerseIntent = Intent(context, TevhidAppWidgetProvider::class.java).apply {
        action = ACTION_NEXT_VERSE
      }
      val nextPending = PendingIntent.getBroadcast(
        context,
        102,
        nextVerseIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

      for (widgetId in appWidgetIds) {
        val views = RemoteViews(context.packageName, R.layout.tevhid_app_widget).apply {
          setTextViewText(
            R.id.widget_surah_badge,
            if (settings.showSurahBadge) {
              "TEVHİD • ${verse.surahName.uppercase()} ${verse.surahNumber}:${verse.ayahNumber}"
            } else {
              "TEVHİD"
            },
          )
          setTextViewText(
            R.id.widget_next_prayer,
            "${schedule.nextPrayer.nameTr} ${schedule.nextPrayer.formattedTime}",
          )
          setViewVisibility(R.id.widget_arabic, if (settings.showArabicText) View.VISIBLE else View.GONE)
          setTextViewText(R.id.widget_arabic, verse.arabic)
          setViewVisibility(R.id.widget_turkish, if (settings.showTurkishMeal) View.VISIBLE else View.GONE)
          setTextViewText(R.id.widget_turkish, verse.turkish)
          setOnClickPendingIntent(R.id.widget_root, openPending)
          setOnClickPendingIntent(R.id.widget_refresh_btn, nextPending)
        }
        appWidgetManager.updateAppWidget(widgetId, views)
      }
    }

    fun requestUpdate(context: Context) {
      CoroutineScope(Dispatchers.IO).launch {
        updateAllWidgets(context)
      }
    }
  }
}
