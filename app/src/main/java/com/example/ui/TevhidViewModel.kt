package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.EzanPlaybackState
import com.example.audio.EzanPlayerManager
import com.example.data.PrayerTimeCalculator
import com.example.data.SettingsDataStore
import com.example.data.VerseRepository
import com.example.lockscreen.LockScreenService
import com.example.lockscreen.LockWallpaperRenderer
import com.example.model.ClockFontStyle
import com.example.model.EzanSourceOption
import com.example.model.LockScreenSettings
import com.example.model.LockThemeStyle
import com.example.model.LockWidgetConfig
import com.example.model.LockWidgetType
import com.example.model.TurkishCity
import com.example.model.VerseCategory
import com.example.model.VerseChangeMode
import com.example.widget.TevhidAppWidgetProvider
import java.io.File
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TevhidViewModel(application: Application) : AndroidViewModel(application) {

  private val store = SettingsDataStore(application)

  val settings: StateFlow<LockScreenSettings> = store.settingsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = LockScreenSettings(),
  )

  val ezanState: StateFlow<EzanPlaybackState> = EzanPlayerManager.state

  fun setLockScreenEnabled(enabled: Boolean) {
    viewModelScope.launch {
      store.update { it.copy(isLockScreenEnabled = enabled) }
      val current = store.currentSettings()
      syncServiceState(current)
    }
  }

  fun setAutoUpdateSystemLockWallpaper(enabled: Boolean) {
    viewModelScope.launch {
      store.update { it.copy(autoUpdateSystemLockWallpaper = enabled) }
      val current = store.currentSettings()
      if (enabled) {
        LockWallpaperRenderer.applyToSystemLockScreen(getApplication(), current)
      }
      syncServiceState(current)
    }
  }

  fun applyNowToSystemLockWallpaper(onResult: (Boolean) -> Unit) {
    viewModelScope.launch {
      val current = store.currentSettings()
      val result = LockWallpaperRenderer.applyToSystemLockScreen(getApplication(), current)
      onResult(result.isSuccess)
    }
  }

  /**
   * Rotates to a fresh verse whenever the app regains visibility/focus from background,
   * complementing screen-off broadcast updates.
   */
  fun onAppVisibilityRegained() {
    viewModelScope.launch {
      val current = store.currentSettings()
      if (current.verseChangeMode == VerseChangeMode.EVERY_UNLOCK) {
        store.advanceVerseOnLockEvent()
        val updated = store.currentSettings()
        if (updated.autoUpdateSystemLockWallpaper) {
          LockWallpaperRenderer.applyToSystemLockScreen(getApplication(), updated)
        }
        TevhidAppWidgetProvider.requestUpdate(getApplication())
      }
    }
  }

  private fun syncServiceState(current: LockScreenSettings) {
    val ctx = getApplication<Application>()
    if (current.isLockScreenEnabled || current.autoUpdateSystemLockWallpaper || current.autoPlayEzanAtPrayerTime) {
      LockScreenService.start(ctx)
    } else {
      LockScreenService.stop(ctx)
    }
  }

  fun setThemeStyle(style: LockThemeStyle) {
    updateAndSyncWidget { it.copy(themeStyle = style) }
  }

  fun setCustomWallpaper(uri: Uri) {
    viewModelScope.launch(Dispatchers.IO) {
      val ctx = getApplication<Application>()
      val copiedFile = copyUriToInternalFile(ctx, uri, "wallpapers", "custom_lock_bg.jpg")
      val finalUri = copiedFile?.let { Uri.fromFile(it).toString() } ?: uri.toString()
      store.update {
        it.copy(
          themeStyle = LockThemeStyle.CUSTOM_PHOTO,
          customWallpaperUri = finalUri,
        )
      }
      val updated = store.currentSettings()
      if (updated.autoUpdateSystemLockWallpaper) {
        LockWallpaperRenderer.applyToSystemLockScreen(ctx, updated)
      }
    }
  }

  fun setWallpaperDimAlpha(alpha: Float) {
    updateAndSyncWidget { it.copy(wallpaperDimAlpha = alpha.coerceIn(0.15f, 0.8f)) }
  }

  fun setClockFontStyle(style: ClockFontStyle) {
    updateAndSyncWidget { it.copy(clockFontStyle = style) }
  }

  fun setClockSizeScale(scale: Float) {
    updateAndSyncWidget { it.copy(clockSizeScale = scale.coerceIn(0.8f, 1.3f)) }
  }

  fun setVerseDisplayOptions(
    showArabic: Boolean? = null,
    showTurkish: Boolean? = null,
    showSurahBadge: Boolean? = null,
  ) {
    updateAndSyncWidget { current ->
      current.copy(
        showArabicText = showArabic ?: current.showArabicText,
        showTurkishMeal = showTurkish ?: current.showTurkishMeal,
        showSurahBadge = showSurahBadge ?: current.showSurahBadge,
      )
    }
  }

  fun setVerseChangeMode(mode: VerseChangeMode) {
    updateAndSyncWidget { it.copy(verseChangeMode = mode) }
  }

  fun setSelectedCategory(category: VerseCategory?) {
    updateAndSyncWidget { it.copy(selectedCategory = category) }
  }

  fun setSelectedCity(city: TurkishCity) {
    updateAndSyncWidget { it.copy(selectedCity = city) }
  }

  fun selectVerse(verseId: Int) {
    updateAndSyncWidget { it.copy(currentVerseId = verseId) }
  }

  fun nextVerse() {
    updateAndSyncWidget { current ->
      val next = VerseRepository.pickNextVerse(current.currentVerseId, current.selectedCategory)
      current.copy(currentVerseId = next.id)
    }
  }

  fun toggleFavoriteVerse(verseId: Int) {
    updateAndSyncWidget { current ->
      val updated = if (verseId in current.favoriteVerseIds) {
        current.favoriteVerseIds - verseId
      } else {
        current.favoriteVerseIds + verseId
      }
      current.copy(favoriteVerseIds = updated)
    }
  }

  fun incrementZikir() {
    updateAndSyncWidget { current ->
      val nextCount = if (current.zikirCount + 1 > current.zikirTarget) 1 else current.zikirCount + 1
      current.copy(zikirCount = nextCount)
    }
  }

  fun resetZikir() {
    updateAndSyncWidget { it.copy(zikirCount = 0) }
  }

  fun setZikirTarget(target: Int) {
    updateAndSyncWidget { it.copy(zikirTarget = target) }
  }

  fun setZikirPhraseIndex(index: Int) {
    updateAndSyncWidget {
      it.copy(
        zikirPhraseIndex = index.coerceIn(0, LockScreenSettings.zikirPhrases.lastIndex),
        zikirCount = 0,
      )
    }
  }

  fun setDailyNiyet(text: String) {
    updateAndSyncWidget { it.copy(dailyNiyetText = text) }
  }

  fun toggleWidgetEnabled(type: LockWidgetType, enabled: Boolean) {
    updateAndSyncWidget { current ->
      val updated = current.widgets.map { w ->
        if (w.type == type) w.copy(enabled = enabled) else w
      }
      current.copy(widgets = updated)
    }
  }

  fun toggleWidgetCompact(type: LockWidgetType) {
    updateAndSyncWidget { current ->
      val updated = current.widgets.map { w ->
        if (w.type == type) w.copy(compact = !w.compact) else w
      }
      current.copy(widgets = updated)
    }
  }

  fun moveWidget(type: LockWidgetType, direction: Int) {
    updateAndSyncWidget { current ->
      val sorted = current.widgets.sortedBy { it.order }.toMutableList()
      val idx = sorted.indexOfFirst { it.type == type }
      if (idx == -1) return@updateAndSyncWidget current
      val targetIdx = idx + direction
      if (targetIdx !in sorted.indices) return@updateAndSyncWidget current
      val item = sorted.removeAt(idx)
      sorted.add(targetIdx, item)
      val reindexed = sorted.mapIndexed { i, config -> config.copy(order = i) }
      current.copy(widgets = reindexed)
    }
  }

  fun resetWidgetsToDefault() {
    updateAndSyncWidget { it.copy(widgets = LockWidgetConfig.defaults()) }
  }

  fun setAutoPlayEzan(enabled: Boolean) {
    viewModelScope.launch {
      store.update { it.copy(autoPlayEzanAtPrayerTime = enabled) }
      syncServiceState(store.currentSettings())
    }
  }

  fun setEzanSourceOption(option: EzanSourceOption) {
    viewModelScope.launch {
      store.update { it.copy(ezanSourceOption = option) }
    }
  }

  fun setEzanVolume(volume: Float) {
    val clamped = volume.coerceIn(0f, 1f)
    EzanPlayerManager.setVolume(clamped)
    viewModelScope.launch {
      store.update { it.copy(ezanVolume = clamped) }
    }
  }

  fun setCustomEzanMp3(uri: Uri, displayName: String?) {
    viewModelScope.launch(Dispatchers.IO) {
      val ctx = getApplication<Application>()
      val copied = copyUriToInternalFile(ctx, uri, "ezan", "custom_ezan.mp3")
      if (copied != null) {
        store.update {
          it.copy(
            ezanSourceOption = EzanSourceOption.LOCAL_MP3,
            customEzanMp3Path = copied.absolutePath,
            customEzanFileName = displayName ?: "Seçili Ses (.mp3)",
          )
        }
      }
    }
  }

  fun setExternalEzanUrl(url: String) {
    viewModelScope.launch {
      store.update { it.copy(externalEzanUrl = url) }
    }
  }

  fun playTestEzan() {
    viewModelScope.launch {
      val current = store.currentSettings()
      val schedule = PrayerTimeCalculator.calculate(current.selectedCity, Calendar.getInstance())
      val prayerName = schedule.nextPrayer.nameTr.takeIf { it != "Güneş" } ?: "Öğle"
      EzanPlayerManager.playEzan(
        context = getApplication(),
        settings = current,
        prayerName = prayerName,
      )
    }
  }

  fun stopEzan() {
    EzanPlayerManager.stop()
  }

  private fun updateAndSyncWidget(transform: (LockScreenSettings) -> LockScreenSettings) {
    viewModelScope.launch {
      store.update(transform)
      val updated = store.currentSettings()
      if (updated.autoUpdateSystemLockWallpaper) {
        LockWallpaperRenderer.applyToSystemLockScreen(getApplication(), updated)
      }
      TevhidAppWidgetProvider.requestUpdate(getApplication())
    }
  }

  private fun copyUriToInternalFile(
    context: Context,
    uri: Uri,
    folderName: String,
    fileName: String,
  ): File? {
    return runCatching {
      val dir = File(context.filesDir, folderName).apply { mkdirs() }
      val dest = File(dir, fileName)
      context.contentResolver.openInputStream(uri)?.use { input ->
        dest.outputStream().use { output ->
          input.copyTo(output)
        }
      }
      if (dest.exists() && dest.length() > 0) dest else null
    }.getOrNull()
  }
}
