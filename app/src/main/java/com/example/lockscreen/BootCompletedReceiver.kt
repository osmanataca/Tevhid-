package com.example.lockscreen

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.SettingsDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (
      intent.action == Intent.ACTION_BOOT_COMPLETED ||
      intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
    ) {
      val pendingResult = goAsync()
      CoroutineScope(Dispatchers.IO).launch {
        try {
          val settings = SettingsDataStore(context).currentSettings()
          if (settings.isLockScreenEnabled || settings.autoUpdateSystemLockWallpaper) {
            LockScreenService.start(context)
          }
        } finally {
          pendingResult.finish()
        }
      }
    }
  }
}
