package com.example.lockscreen

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.EzanPlayerManager
import com.example.data.PrayerTimeCalculator
import com.example.data.SettingsDataStore
import com.example.data.VerseRepository
import com.example.widget.TevhidAppWidgetProvider
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class LockScreenService : Service() {

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val advanceMutex = Mutex()
  private lateinit var settingsStore: SettingsDataStore

  @Volatile
  private var cachedSettings: com.example.model.LockScreenSettings? = null

  @Volatile
  private var lastVerseAdvanceElapsedMs: Long = 0L

  @Volatile
  private var hasFreshVerseForNextScreenOn: Boolean = false

  @Volatile
  private var lastTriggeredEzanKey: String? = null

  private val screenStateReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
      when (intent.action) {
        Intent.ACTION_SCREEN_OFF -> {
          val pendingResult = goAsync()
          val wakeLock = acquireShortWakeLock()
          serviceScope.launch {
            try {
              advanceMutex.withLock {
                val nowElapsed = SystemClock.elapsedRealtime()
                val shouldAdvance = nowElapsed - lastVerseAdvanceElapsedMs >= 180L
                val updated = if (shouldAdvance) {
                  lastVerseAdvanceElapsedMs = nowElapsed
                  hasFreshVerseForNextScreenOn = true
                  advanceAndApplyVerse()
                } else {
                  getFastSettings()
                }
                if (updated.isLockScreenEnabled) {
                  launchLockScreenOverlay(freshVerseId = updated.currentVerseId)
                }
              }
            } finally {
              runCatching {
                if (wakeLock?.isHeld == true) wakeLock.release()
              }
              pendingResult.finish()
            }
          }
        }

        Intent.ACTION_SCREEN_ON -> {
          val pendingResult = goAsync()
          val wakeLock = acquireShortWakeLock()
          serviceScope.launch {
            try {
              advanceMutex.withLock {
                val nowElapsed = SystemClock.elapsedRealtime()
                // If SCREEN_OFF didn't already prepare a fresh verse, switch RIGHT NOW
                val shouldAdvance = !hasFreshVerseForNextScreenOn &&
                  (nowElapsed - lastVerseAdvanceElapsedMs >= 180L)
                val updated = if (shouldAdvance) {
                  lastVerseAdvanceElapsedMs = nowElapsed
                  advanceAndApplyVerse()
                } else {
                  getFastSettings()
                }
                // Consume flag so the very next SCREEN_ON/OFF always delivers a new verse
                hasFreshVerseForNextScreenOn = false
                if (updated.isLockScreenEnabled) {
                  launchLockScreenOverlay(freshVerseId = updated.currentVerseId)
                }
              }
            } finally {
              runCatching {
                if (wakeLock?.isHeld == true) wakeLock.release()
              }
              pendingResult.finish()
            }
          }
        }

        Intent.ACTION_USER_PRESENT -> {
          val pendingResult = goAsync()
          val wakeLock = acquireShortWakeLock()
          serviceScope.launch {
            try {
              advanceMutex.withLock {
                val nowElapsed = SystemClock.elapsedRealtime()
                if (nowElapsed - lastVerseAdvanceElapsedMs >= 180L) {
                  lastVerseAdvanceElapsedMs = nowElapsed
                  hasFreshVerseForNextScreenOn = true
                  advanceAndApplyVerse()
                } else {
                  TevhidAppWidgetProvider.updateAllWidgets(this@LockScreenService)
                }
              }
            } finally {
              runCatching {
                if (wakeLock?.isHeld == true) wakeLock.release()
              }
              pendingResult.finish()
            }
          }
        }

        Intent.ACTION_TIME_TICK -> {
          val pendingResult = goAsync()
          serviceScope.launch {
            try {
              checkAndPlayPrayerEzanIfEntered()
            } finally {
              pendingResult.finish()
            }
          }
        }
      }
    }
  }

  private suspend fun getFastSettings(): com.example.model.LockScreenSettings {
    return cachedSettings ?: settingsStore.currentSettings().also { cachedSettings = it }
  }

  private suspend fun checkAndPlayPrayerEzanIfEntered() {
    val settings = settingsStore.currentSettings()
    if (!settings.autoPlayEzanAtPrayerTime) return

    val now = Calendar.getInstance()
    val schedule = PrayerTimeCalculator.calculate(settings.selectedCity, now)
    val nowHHMM = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now.time)
    val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now.time)

    val matchingPrayer = schedule.entries.firstOrNull { entry ->
      entry.nameTr != "Güneş" && entry.formattedTime == nowHHMM
    } ?: return

    val dedupeKey = "$dayKey-${matchingPrayer.nameTr}-$nowHHMM"
    if (lastTriggeredEzanKey == dedupeKey) return
    lastTriggeredEzanKey = dedupeKey

    showEzanNotification(matchingPrayer.nameTr)
    EzanPlayerManager.playEzan(
      context = applicationContext,
      settings = settings,
      prayerName = matchingPrayer.nameTr,
      onStopComplete = { dismissEzanNotification() },
    )
  }

  private suspend fun advanceAndApplyVerse(): com.example.model.LockScreenSettings {
    val current = getFastSettings()
    val today = System.currentTimeMillis() / 86_400_000L
    val nextId = when (current.verseChangeMode) {
      com.example.model.VerseChangeMode.EVERY_UNLOCK -> {
        VerseRepository.popNextFromQueue(
          currentId = current.currentVerseId,
          category = current.selectedCategory,
        ).id
      }
      com.example.model.VerseChangeMode.DAILY -> {
        if (current.lastDailyVerseEpochDay != today) {
          VerseRepository.popNextFromQueue(
            currentId = current.currentVerseId,
            category = current.selectedCategory,
          ).id
        } else {
          current.currentVerseId
        }
      }
      com.example.model.VerseChangeMode.TAP_ONLY -> current.currentVerseId
    }

    val updated = current.copy(currentVerseId = nextId, lastDailyVerseEpochDay = today)
    cachedSettings = updated

    // Fast path: render and push system lock screen wallpaper FIRST with zero disk I/O ahead of it
    if (updated.autoUpdateSystemLockWallpaper) {
      LockWallpaperRenderer.applyToSystemLockScreen(this@LockScreenService, updated)
    }

    // Persist and refresh secondary surfaces asynchronously so they never block the wallpaper swap
    serviceScope.launch {
      settingsStore.commitVerseId(nextId)
      val verse = VerseRepository.findById(updated.currentVerseId)
      if (updated.isLockScreenEnabled || updated.autoUpdateSystemLockWallpaper) {
        updateNotification("Sıradaki Ayet • ${verse.reference}", verse.turkish)
        TevhidAppWidgetProvider.updateAllWidgets(this@LockScreenService)
      }
    }
    return updated
  }

  private fun acquireShortWakeLock(): PowerManager.WakeLock? {
    return runCatching {
      val pm = getSystemService(PowerManager::class.java)
      pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "tevhid:LockWallpaperWakeLock").apply {
        setReferenceCounted(false)
        acquire(6_000L)
      }
    }.getOrNull()
  }

  override fun onCreate() {
    super.onCreate()
    settingsStore = SettingsDataStore(this)
    createNotificationChannels()

    // Keep settings mirrored in memory so screen toggles never stall on disk reads
    serviceScope.launch {
      settingsStore.settingsFlow.collect { latest ->
        cachedSettings = latest
      }
    }

    val filter = IntentFilter().apply {
      addAction(Intent.ACTION_SCREEN_OFF)
      addAction(Intent.ACTION_SCREEN_ON)
      addAction(Intent.ACTION_USER_PRESENT)
      addAction(Intent.ACTION_TIME_TICK)
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      registerReceiver(screenStateReceiver, filter, RECEIVER_NOT_EXPORTED)
    } else {
      @Suppress("UnspecifiedRegisterReceiverFlag")
      registerReceiver(screenStateReceiver, filter)
    }
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    when (intent?.action) {
      ACTION_STOP_EZAN -> {
        EzanPlayerManager.stop()
        dismissEzanNotification()
        return START_STICKY
      }
      ACTION_STOP -> {
        EzanPlayerManager.stop()
        dismissEzanNotification()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        return START_NOT_STICKY
      }
    }

    val initialNotification = buildPersistentNotification(
      title = getString(R.string.lock_service_notification_title),
      body = getString(R.string.lock_service_notification_text),
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      startForeground(
        NOTIFICATION_ID,
        initialNotification,
        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
      )
    } else {
      startForeground(NOTIFICATION_ID, initialNotification)
    }

    serviceScope.launch {
      val settings = settingsStore.currentSettings()
      if (!settings.isLockScreenEnabled && !settings.autoUpdateSystemLockWallpaper && !settings.autoPlayEzanAtPrayerTime) {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
      } else {
        // Warm cached background bitmap, typefaces, and 32-verse queue immediately
        cachedSettings = settings
        VerseRepository.preloadQueue(
          currentId = settings.currentVerseId,
          category = settings.selectedCategory,
          targetSize = 32,
        )
        LockWallpaperRenderer.preloadBackground(this@LockScreenService, settings)
        val verse = VerseRepository.findById(settings.currentVerseId)
        updateNotification("Kilit Ekranında • ${verse.reference}", verse.turkish)
      }
    }

    return START_STICKY
  }

  override fun onTaskRemoved(rootIntent: Intent?) {
    super.onTaskRemoved(rootIntent)
    serviceScope.launch {
      val settings = settingsStore.currentSettings()
      if (settings.isLockScreenEnabled || settings.autoUpdateSystemLockWallpaper || settings.autoPlayEzanAtPrayerTime) {
        scheduleServiceRestart()
      }
    }
  }

  private fun scheduleServiceRestart() {
    val restartIntent = Intent(applicationContext, LockScreenService::class.java)
    val pending = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      PendingIntent.getForegroundService(
        applicationContext,
        7010,
        restartIntent,
        PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE,
      )
    } else {
      PendingIntent.getService(
        applicationContext,
        7010,
        restartIntent,
        PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE,
      )
    }
    val alarmManager = getSystemService(AlarmManager::class.java)
    alarmManager.set(
      AlarmManager.ELAPSED_REALTIME_WAKEUP,
      SystemClock.elapsedRealtime() + 1_200L,
      pending,
    )
  }

  override fun onDestroy() {
    runCatching { unregisterReceiver(screenStateReceiver) }
    serviceScope.cancel()
    super.onDestroy()
  }

  override fun onBind(intent: Intent?): IBinder? = null

  private fun launchLockScreenOverlay(freshVerseId: Int = 0) {
    val lockIntent = Intent(this, LockScreenActivity::class.java).apply {
      addFlags(
        Intent.FLAG_ACTIVITY_NEW_TASK or
          Intent.FLAG_ACTIVITY_SINGLE_TOP or
          Intent.FLAG_ACTIVITY_CLEAR_TOP or
          Intent.FLAG_ACTIVITY_NO_USER_ACTION
      )
      if (freshVerseId > 0) {
        putExtra(EXTRA_VERSE_ID, freshVerseId)
      }
    }

    if (Settings.canDrawOverlays(this)) {
      runCatching { startActivity(lockIntent) }
    } else {
      runCatching { startActivity(lockIntent) }
    }

    val fullScreenPending = PendingIntent.getActivity(
      this,
      202,
      lockIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val fsNotification = NotificationCompat.Builder(this, CHANNEL_LOCK_WAKE)
      .setSmallIcon(R.drawable.ic_launcher_foreground)
      .setContentTitle(getString(R.string.app_name))
      .setContentText(getString(R.string.tagline))
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setFullScreenIntent(fullScreenPending, true)
      .setAutoCancel(true)
      .setSilent(true)
      .build()

    val manager = getSystemService(NotificationManager::class.java)
    runCatching { manager.notify(FULL_SCREEN_NOTIFICATION_ID, fsNotification) }
  }

  private fun updateNotification(title: String, body: String) {
    val manager = getSystemService(NotificationManager::class.java)
    manager.notify(NOTIFICATION_ID, buildPersistentNotification(title, body))
  }

  private fun showEzanNotification(prayerName: String) {
    val openAppPending = PendingIntent.getActivity(
      this,
      201,
      Intent(this, MainActivity::class.java),
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val stopEzanIntent = Intent(this, LockScreenService::class.java).apply {
      action = ACTION_STOP_EZAN
    }
    val stopPending = PendingIntent.getService(
      this,
      203,
      stopEzanIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val notification = NotificationCompat.Builder(this, CHANNEL_SERVICE)
      .setSmallIcon(R.drawable.ic_launcher_foreground)
      .setContentTitle("Ezan Okunuyor")
      .setContentText("$prayerName Vakti")
      .setContentIntent(openAppPending)
      .addAction(0, "Durdur / Sesi Kapat", stopPending)
      .setOngoing(true)
      .setSilent(true)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .build()

    val manager = getSystemService(NotificationManager::class.java)
    runCatching { manager.notify(EZAN_NOTIFICATION_ID, notification) }
  }

  private fun dismissEzanNotification() {
    val manager = getSystemService(NotificationManager::class.java)
    runCatching { manager.cancel(EZAN_NOTIFICATION_ID) }
  }

  private fun buildPersistentNotification(title: String, body: String): Notification {
    val openAppIntent = Intent(this, MainActivity::class.java)
    val openAppPending = PendingIntent.getActivity(
      this,
      200,
      openAppIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    return NotificationCompat.Builder(this, CHANNEL_SERVICE)
      .setSmallIcon(R.drawable.ic_launcher_foreground)
      .setContentTitle(title)
      .setContentText(body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(body))
      .setContentIntent(openAppPending)
      .setOngoing(true)
      .setSilent(true)
      .setPriority(NotificationCompat.PRIORITY_LOW)
      .build()
  }

  private fun createNotificationChannels() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = getSystemService(NotificationManager::class.java)
      val serviceChannel = NotificationChannel(
        CHANNEL_SERVICE,
        getString(R.string.lock_service_channel_name),
        NotificationManager.IMPORTANCE_LOW,
      ).apply {
        description = getString(R.string.lock_service_channel_desc)
        setShowBadge(false)
      }
      val wakeChannel = NotificationChannel(
        CHANNEL_LOCK_WAKE,
        "Kilit Ekranı Gösterimi",
        NotificationManager.IMPORTANCE_HIGH,
      ).apply {
        description = "Ekran kilitlendiğinde Tevhid kilit ekranını hazırlar."
        setSound(null, null)
        enableVibration(false)
      }
      manager.createNotificationChannel(serviceChannel)
      manager.createNotificationChannel(wakeChannel)
    }
  }

  companion object {
    private const val CHANNEL_SERVICE = "tevhid_lock_service"
    private const val CHANNEL_LOCK_WAKE = "tevhid_lock_wake"
    private const val NOTIFICATION_ID = 7001
    private const val FULL_SCREEN_NOTIFICATION_ID = 7002
    private const val EZAN_NOTIFICATION_ID = 7003
    const val EXTRA_VERSE_ID = "com.example.lockscreen.EXTRA_VERSE_ID"
    private const val ACTION_STOP = "com.example.lockscreen.STOP"
    private const val ACTION_STOP_EZAN = "com.example.lockscreen.STOP_EZAN"

    fun start(context: Context) {
      val intent = Intent(context, LockScreenService::class.java)
      ContextCompat.startForegroundService(context, intent)
    }

    fun stop(context: Context) {
      val intent = Intent(context, LockScreenService::class.java).apply {
        action = ACTION_STOP
      }
      runCatching { context.startService(intent) }
    }
  }
}
