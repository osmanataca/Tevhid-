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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.MainActivity
import com.example.data.SettingsDataStore
import com.example.data.VerseRepository
import com.example.model.LockScreenSettings
import com.example.model.VerseChangeMode
import com.example.ui.components.TevhidLockScreenSurface
import com.example.ui.theme.TevhidTheme
import com.example.widget.TevhidAppWidgetProvider
import kotlinx.coroutines.launch

class LockScreenActivity : ComponentActivity() {

  private lateinit var settingsStore: SettingsDataStore
  private var localVerseIdState by mutableIntStateOf(0)
  private var verseTickState by mutableIntStateOf(0)
  private var pendingWakeAdvance = false

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    configureShowOverLockScreen()

    settingsStore = SettingsDataStore(this)
    val initialExtraVerseId = intent?.getIntExtra(LockScreenService.EXTRA_VERSE_ID, 0) ?: 0
    if (initialExtraVerseId > 0) {
      localVerseIdState = initialExtraVerseId
      verseTickState = 1
    } else {
      pendingWakeAdvance = true
    }

    setContent {
      // Prevent back button from accidentally bypassing the lock screen
      BackHandler(enabled = true) { }

      val storeSettings by settingsStore.settingsFlow.collectAsStateWithLifecycle(
        initialValue = LockScreenSettings()
      )

      LaunchedEffect(Unit) {
        if (pendingWakeAdvance) {
          pendingWakeAdvance = false
          val current = settingsStore.currentSettings()
          if (current.verseChangeMode == VerseChangeMode.EVERY_UNLOCK) {
            val next = VerseRepository.popNextFromQueue(
              currentId = current.currentVerseId,
              category = current.selectedCategory,
            )
            localVerseIdState = next.id
            verseTickState += 1
            settingsStore.commitVerseId(next.id)
            TevhidAppWidgetProvider.updateAllWidgets(this@LockScreenActivity)
          } else {
            localVerseIdState = current.currentVerseId
            verseTickState += 1
          }
        }
      }

      val effectiveSettings = if (localVerseIdState > 0) {
        storeSettings.copy(currentVerseId = localVerseIdState)
      } else {
        storeSettings
      }

      TevhidTheme {
        TevhidLockScreenSurface(
          settings = effectiveSettings,
          isInteractiveLockMode = true,
          verseChangeTick = verseTickState,
          onNextVerse = {
            val next = VerseRepository.popNextFromQueue(
              currentId = effectiveSettings.currentVerseId,
              category = effectiveSettings.selectedCategory,
            )
            // Update UI immediately with zero delay and animate
            localVerseIdState = next.id
            verseTickState += 1
            lifecycleScope.launch {
              settingsStore.commitVerseId(next.id)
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

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    val freshVerseId = intent.getIntExtra(LockScreenService.EXTRA_VERSE_ID, 0)
    if (freshVerseId > 0 && freshVerseId != localVerseIdState) {
      localVerseIdState = freshVerseId
      verseTickState += 1
    } else {
      lifecycleScope.launch {
        val current = settingsStore.currentSettings()
        if (current.verseChangeMode == VerseChangeMode.EVERY_UNLOCK) {
          val next = VerseRepository.popNextFromQueue(
            currentId = if (localVerseIdState > 0) localVerseIdState else current.currentVerseId,
            category = current.selectedCategory,
          )
          localVerseIdState = next.id
          verseTickState += 1
          settingsStore.commitVerseId(next.id)
        }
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
