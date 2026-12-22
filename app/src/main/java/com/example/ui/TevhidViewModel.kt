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
import com.example.model.VerseTransitionStyle
import com.example.widget.TevhidAppWidgetProvider
import java.io.File
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TevhidViewModel(application: Application) : AndroidViewModel(application) {

  private val store = SettingsDataStore(application)

  // Single authoritative in-memory state — updates synchronously with 0ms UI lag,
  // never overwritten by stale DataStore emissions during rapid tapping.
  private val _settings = MutableStateFlow(LockScreenSettings())
  val settings: StateFlow<LockScreenSettings> = _settings.asStateFlow()

  private val _verseChangeTick = MutableStateFlow(0)
  val verseChangeTick: StateFlow<Int> = _verseChangeTick.asStateFlow()

  val ezanState: StateFlow<EzanPlaybackState> = EzanPlayerManager.state

  private var persistJob: Job? = null
  private var wallpaperSyncJob: Job? = null

  init {
    viewModelScope.launch(Dispatchers.IO) {
      val initial = store.currentSettings()
      _settings.value = initial
      VerseRepository.preloadQueue(
        currentId = initial.currentVerseId,
        category = initial.selectedCategory,
      )
    }
  }

  private fun mutate(
    syncWallpaper: Boolean = true,
    transform: (LockScreenSettings) -> LockScreenSettings,
  ) {
    val next = transform(_settings.value)
    _settings.value = next
    persistAsync(next)
    if (syncWallpaper) {
      scheduleBackgroundSync(next)
    }
  }

  private fun persistAsync(snapshot: LockScreenSettings) {
    persistJob?.cancel()
    persistJob = viewModelScope.launch(Dispatchers.IO) {
      delay(60L)
      store.update { snapshot }
    }
  }

  private fun scheduleBackgroundSync(updated: LockScreenSettings) {
    wallpaperSyncJob?.cancel()
    wallpaperSyncJob = viewModelScope.launch(Dispatchers.IO) {
      // Generous debounce keeps rapid tapping silky 60fps without stalling the compositor
      delay(650L)
      TevhidAppWidgetProvider.updateAllWidgets(getApplication())
      if (updated.autoUpdateSystemLockWallpaper) {
        LockWallpaperRenderer.applyToSystemLockScreen(getApplication(), updated)
      }
    }
  }

  fun setLockScreenEnabled(enabled: Boolean) {
    mutate(syncWallpaper = false) { it.copy(isLockScreenEnabled = enabled) }
    syncServiceState(_settings.value)
  }

  fun setAutoUpdateSystemLockWallpaper(enabled: Boolean) {
    mutate(syncWallpaper = enabled) { it.copy(autoUpdateSystemLockWallpaper = enabled) }
    syncServiceState(_settings.value)
  }

  fun applyNowToSystemLockWallpaper(onResult: (Boolean) -> Unit) {
    viewModelScope.launch {
      val current = _settings.value
      val result = LockWallpaperRenderer.applyToSystemLockScreen(getApplication(), current)
      TevhidAppWidgetProvider.updateAllWidgets(getApplication())
      onResult(result.isSuccess)
    }
  }

  fun onAppVisibilityRegained() {
    if (_settings.value.verseChangeMode == VerseChangeMode.EVERY_UNLOCK) {
      nextVerse()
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
    mutate { it.copy(themeStyle = style) }
  }

  fun setCustomWallpaper(uri: Uri) {
    viewModelScope.launch(Dispatchers.IO) {
      val ctx = getApplication<Application>()
      val copiedFile = copyUriToInternalFile(ctx, uri, "wallpapers", "custom_lock_bg.jpg")
      val finalUri = copiedFile?.let { Uri.fromFile(it).toString() } ?: uri.toString()
      val updated = _settings.value.copy(
        themeStyle = LockThemeStyle.CUSTOM_PHOTO,
        customWallpaperUri = finalUri,
      )
      _settings.value = updated
      store.update { updated }
      if (updated.autoUpdateSystemLockWallpaper) {
        LockWallpaperRenderer.applyToSystemLockScreen(ctx, updated)
      }
    }
  }

  fun setWallpaperDimAlpha(alpha: Float) {
    mutate { it.copy(wallpaperDimAlpha = alpha.coerceIn(0.15f, 0.8f)) }
  }

  fun setClockFontStyle(style: ClockFontStyle) {
    mutate { it.copy(clockFontStyle = style) }
  }

  fun setClockSizeScale(scale: Float) {
    mutate { it.copy(clockSizeScale = scale.coerceIn(0.8f, 1.3f)) }
  }

  fun setVerseDisplayOptions(
    showArabic: Boolean? = null,
    showTurkish: Boolean? = null,
    showSurahBadge: Boolean? = null,
  ) {
    mutate { current ->
      current.copy(
        showArabicText = showArabic ?: current.showArabicText,
        showTurkishMeal = showTurkish ?: current.showTurkishMeal,
        showSurahBadge = showSurahBadge ?: current.showSurahBadge,
      )
    }
  }

  fun setVerseChangeMode(mode: VerseChangeMode) {
    mutate(syncWallpaper = false) { it.copy(verseChangeMode = mode) }
  }

  fun setVerseTransitionStyle(style: VerseTransitionStyle) {
    mutate(syncWallpaper = false) { it.copy(verseTransitionStyle = style) }
  }

  fun setSelectedCategory(category: VerseCategory?) {
    mutate { it.copy(selectedCategory = category) }
    viewModelScope.launch(Dispatchers.Default) {
      VerseRepository.preloadQueue(
        currentId = _settings.value.currentVerseId,
        category = category,
      )
    }
  }

  fun setSelectedCity(city: TurkishCity) {
    mutate { it.copy(selectedCity = city) }
  }

  fun selectVerse(verseId: Int) {
    if (_settings.value.currentVerseId != verseId) {
      _verseChangeTick.value += 1
    }
    mutate { it.copy(currentVerseId = verseId) }
  }

  /**
   * Instant 0ms verse switch backed by VerseRepository's 220-verse archive and
   * preloaded 16-verse queue. Updates UI state synchronously with zero flicker
   * or race condition while persisting and syncing wallpaper off the UI thread.
   */
  fun nextVerse() {
    val current = _settings.value
    val next = VerseRepository.popNextFromQueue(
      currentId = current.currentVerseId,
      category = current.selectedCategory,
    )
    _verseChangeTick.value += 1
    mutate { it.copy(currentVerseId = next.id) }
  }

  fun toggleFavoriteVerse(verseId: Int) {
    mutate(syncWallpaper = false) { current ->
      val updated = if (verseId in current.favoriteVerseIds) {
        current.favoriteVerseIds - verseId
      } else {
        current.favoriteVerseIds + verseId
      }
      current.copy(favoriteVerseIds = updated)
    }
  }

  fun incrementZikir() {
    mutate(syncWallpaper = false) { current ->
      val nextCount = if (current.zikirCount + 1 > current.zikirTarget) 1 else current.zikirCount + 1
      current.copy(zikirCount = nextCount)
    }
  }

  fun resetZikir() {
    mutate(syncWallpaper = false) { it.copy(zikirCount = 0) }
  }

  fun setZikirTarget(target: Int) {
    mutate(syncWallpaper = false) { it.copy(zikirTarget = target) }
  }

  fun setZikirPhraseIndex(index: Int) {
    mutate(syncWallpaper = false) {
      it.copy(
        zikirPhraseIndex = index.coerceIn(0, LockScreenSettings.zikirPhrases.lastIndex),
        zikirCount = 0,
      )
    }
  }

  fun setDailyNiyet(text: String) {
    mutate(syncWallpaper = false) { it.copy(dailyNiyetText = text) }
  }

  fun toggleWidgetEnabled(type: LockWidgetType, enabled: Boolean) {
    mutate { current ->
      val updated = current.widgets.map { w ->
        if (w.type == type) w.copy(enabled = enabled) else w
      }
      current.copy(widgets = updated)
    }
  }

  fun toggleWidgetCompact(type: LockWidgetType) {
    mutate { current ->
      val updated = current.widgets.map { w ->
        if (w.type == type) w.copy(compact = !w.compact) else w
      }
      current.copy(widgets = updated)
    }
  }

  fun moveWidget(type: LockWidgetType, direction: Int) {
    mutate { current ->
      val sorted = current.widgets.sortedBy { it.order }.toMutableList()
      val idx = sorted.indexOfFirst { it.type == type }
      if (idx == -1) return@mutate current
      val targetIdx = idx + direction
      if (targetIdx !in sorted.indices) return@mutate current
      val item = sorted.removeAt(idx)
      sorted.add(targetIdx, item)
      val reindexed = sorted.mapIndexed { i, config -> config.copy(order = i) }
      current.copy(widgets = reindexed)
    }
  }

  fun resetWidgetsToDefault() {
    mutate { it.copy(widgets = LockWidgetConfig.defaults()) }
  }

  fun setAutoPlayEzan(enabled: Boolean) {
    mutate(syncWallpaper = false) { it.copy(autoPlayEzanAtPrayerTime = enabled) }
    syncServiceState(_settings.value)
  }

  fun setEzanSourceOption(option: EzanSourceOption) {
    mutate(syncWallpaper = false) { it.copy(ezanSourceOption = option) }
  }

  fun setEzanVolume(volume: Float) {
    val clamped = volume.coerceIn(0f, 1f)
    EzanPlayerManager.setVolume(clamped)
    mutate(syncWallpaper = false) { it.copy(ezanVolume = clamped) }
  }

  fun setCustomEzanMp3(uri: Uri, displayName: String?) {
    viewModelScope.launch(Dispatchers.IO) {
      val ctx = getApplication<Application>()
      val copied = copyUriToInternalFile(ctx, uri, "ezan", "custom_ezan.mp3")
      if (copied != null) {
        val updated = _settings.value.copy(
          ezanSourceOption = EzanSourceOption.LOCAL_MP3,
          customEzanMp3Path = copied.absolutePath,
          customEzanFileName = displayName ?: "Seçili Ses (.mp3)",
        )
        _settings.value = updated
        store.update { updated }
      }
    }
  }

  fun setExternalEzanUrl(url: String) {
    mutate(syncWallpaper = false) { it.copy(externalEzanUrl = url) }
  }

  fun playTestEzan() {
    val current = _settings.value
    val schedule = PrayerTimeCalculator.calculate(current.selectedCity, Calendar.getInstance())
    val prayerName = schedule.nextPrayer.nameTr.takeIf { it != "Güneş" } ?: "Öğle"
    EzanPlayerManager.playEzan(
      context = getApplication(),
      settings = current,
      prayerName = prayerName,
    )
  }

  fun stopEzan() {
    EzanPlayerManager.stop()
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
