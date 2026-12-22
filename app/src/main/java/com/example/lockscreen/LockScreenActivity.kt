package com.example.lockscreen

import android.app.KeyguardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.MainActivity
import com.example.data.SettingsDataStore
import com.example.data.VerseRepository
import com.example.ui.components.TevhidLockScreenSurface
import com.example.ui.theme.TevhidTheme
import com.example.widget.TevhidAppWidgetProvider
import kotlinx.coroutines.launch

class LockScreenActivity : ComponentActivity() {

  private lateinit var settingsStore: SettingsDataStore

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    configureShowOverLockScreen()

    settingsStore = SettingsDataStore(this)

    setContent {
      // Prevent back button from accidentally bypassing the lock screen
      BackHandler(enabled = true) { }

      val settings by settingsStore.settingsFlow.collectAsStateWithLifecycle(
        initialValue = com.example.model.LockScreenSettings()
      )
      var verseTick by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }

      TevhidTheme {
        TevhidLockScreenSurface(
          settings = settings,
          isInteractiveLockMode = true,
          verseChangeTick = verseTick,
          onNextVerse = {
            verseTick += 1
            lifecycleScope.launch {
              settingsStore.update { current ->
                val next = VerseRepository.popNextFromQueue(
                  currentId = current.currentVerseId,
                  category = current.selectedCategory,
                )
                current.copy(currentVerseId = next.id)
              }
              TevhidAppWidgetProvider.updateAllWidgets(this@LockScreenActivity)
            }
          },
          onToggleFavorite = { verseId ->
            lifecycleScope.launch {
              settingsStore.update { current ->
                val updated = if (verseId in current.favoriteVerseIds) {
                  current.favoriteVerseIds - verseId
                } else {
                  current.favoriteVerseIds + verseId
                }
                current.copy(favoriteVerseIds = updated)
              }
            }
          },
          onIncrementZikir = {
            lifecycleScope.launch {
              settingsStore.update { current ->
                val nextCount =
                  if (current.zikirCount + 1 > current.zikirTarget) 1 else current.zikirCount + 1
                current.copy(zikirCount = nextCount)
              }
            }
          },
          onResetZikir = {
            lifecycleScope.launch {
              settingsStore.update { it.copy(zikirCount = 0) }
            }
          },
          onUnlock = { unlockAndFinish(openStudio = false) },
          onOpenCustomize = { unlockAndFinish(openStudio = true) },
        )
      }
    }
  }

  private fun configureShowOverLockScreen() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(true)
      setTurnScreenOn(true)
    } else {
      @Suppress("DEPRECATION")
      window.addFlags(
        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
          WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
      )
    }
  }

  private fun unlockAndFinish(openStudio: Boolean) {
    lifecycleScope.launch {
      settingsStore.update { it.copy(unlockCount = it.unlockCount + 1) }
    }

    val keyguardManager = getSystemService(KeyguardManager::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && keyguardManager.isKeyguardLocked) {
      keyguardManager.requestDismissKeyguard(
        this,
        object : KeyguardManager.KeyguardDismissCallback() {
          override fun onDismissSucceeded() {
            if (openStudio) launchMainStudio()
            finish()
          }

          override fun onDismissCancelled() {
            // Stay on lock screen if user cancelled system PIN/pattern
          }

          override fun onDismissError() {
            if (openStudio) launchMainStudio()
            finish()
          }
        },
      )
    } else {
      if (openStudio) launchMainStudio()
      finish()
    }
  }

  private fun launchMainStudio() {
    val intent = Intent(this, MainActivity::class.java).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
      putExtra("open_tab", "customize")
    }
    startActivity(intent)
  }
}
