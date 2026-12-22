package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.tevhidDataStore: DataStore<Preferences> by preferencesDataStore(name = "tevhid_prefs")

class SettingsDataStore(private val context: Context) {

  private object Keys {
    val LOCK_SCREEN_ENABLED = booleanPreferencesKey("lock_screen_enabled")
    val AUTO_UPDATE_LOCK_WALLPAPER = booleanPreferencesKey("auto_update_lock_wallpaper")
    val THEME_STYLE = stringPreferencesKey("theme_style")
    val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
    val WALLPAPER_DIM_ALPHA = floatPreferencesKey("wallpaper_dim_alpha")
    val CLOCK_FONT_STYLE = stringPreferencesKey("clock_font_style")
    val CLOCK_SIZE_SCALE = floatPreferencesKey("clock_size_scale")
    val SHOW_ARABIC = booleanPreferencesKey("show_arabic")
    val SHOW_TURKISH = booleanPreferencesKey("show_turkish")
    val SHOW_SURAH_BADGE = booleanPreferencesKey("show_surah_badge")
    val VERSE_CHANGE_MODE = stringPreferencesKey("verse_change_mode")
    val SELECTED_CATEGORY = stringPreferencesKey("selected_category")
    val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
    val CURRENT_VERSE_ID = intPreferencesKey("current_verse_id")
    val FAVORITE_VERSE_IDS = stringSetPreferencesKey("favorite_verse_ids")
    val ZIKIR_COUNT = intPreferencesKey("zikir_count")
    val ZIKIR_TARGET = intPreferencesKey("zikir_target")
    val ZIKIR_PHRASE_INDEX = intPreferencesKey("zikir_phrase_index")
    val DAILY_NIYET = stringPreferencesKey("daily_niyet")
    val WIDGETS_SERIALIZED = stringPreferencesKey("widgets_serialized")
    val WIDGET_SCHEMA_VERSION = intPreferencesKey("widget_schema_version")
    val RECENT_VERSE_IDS = stringPreferencesKey("recent_verse_ids")
    val UNLOCK_COUNT = intPreferencesKey("unlock_count")
    val LAST_DAILY_EPOCH_DAY = longPreferencesKey("last_daily_epoch_day")
    val AUTO_PLAY_EZAN = booleanPreferencesKey("auto_play_ezan")
    val EZAN_SOURCE_OPTION = stringPreferencesKey("ezan_source_option")
    val EZAN_VOLUME = floatPreferencesKey("ezan_volume")
    val CUSTOM_EZAN_MP3_PATH = stringPreferencesKey("custom_ezan_mp3_path")
    val CUSTOM_EZAN_FILE_NAME = stringPreferencesKey("custom_ezan_file_name")
    val EXTERNAL_EZAN_URL = stringPreferencesKey("external_ezan_url")
    val VERSE_TRANSITION_STYLE = stringPreferencesKey("verse_transition_style")
  }

  companion object {
    private const val CURRENT_WIDGET_SCHEMA = 4
    private const val MAX_RECENT_VERSES = 24
  }

  val settingsFlow: Flow<LockScreenSettings> = context.tevhidDataStore.data.map { prefs ->
    mapPrefs(prefs)
  }

  suspend fun currentSettings(): LockScreenSettings = settingsFlow.first()

  suspend fun update(transform: (LockScreenSettings) -> LockScreenSettings) {
    context.tevhidDataStore.edit { prefs ->
      val current = mapPrefs(prefs)
      val next = transform(current)
      prefs[Keys.LOCK_SCREEN_ENABLED] = next.isLockScreenEnabled
      prefs[Keys.AUTO_UPDATE_LOCK_WALLPAPER] = next.autoUpdateSystemLockWallpaper
      prefs[Keys.THEME_STYLE] = next.themeStyle.name
      if (next.customWallpaperUri != null) {
        prefs[Keys.CUSTOM_WALLPAPER_URI] = next.customWallpaperUri
      } else {
        prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
      }
      prefs[Keys.WALLPAPER_DIM_ALPHA] = next.wallpaperDimAlpha
      prefs[Keys.CLOCK_FONT_STYLE] = next.clockFontStyle.name
      prefs[Keys.CLOCK_SIZE_SCALE] = next.clockSizeScale
      prefs[Keys.SHOW_ARABIC] = next.showArabicText
      prefs[Keys.SHOW_TURKISH] = next.showTurkishMeal
      prefs[Keys.SHOW_SURAH_BADGE] = next.showSurahBadge
      prefs[Keys.VERSE_CHANGE_MODE] = next.verseChangeMode.name
      if (next.selectedCategory != null) {
        prefs[Keys.SELECTED_CATEGORY] = next.selectedCategory.name
      } else {
        prefs.remove(Keys.SELECTED_CATEGORY)
      }
      prefs[Keys.SELECTED_CITY_ID] = next.selectedCity.id
      prefs[Keys.CURRENT_VERSE_ID] = next.currentVerseId
      prefs[Keys.FAVORITE_VERSE_IDS] = next.favoriteVerseIds.map { it.toString() }.toSet()
      prefs[Keys.ZIKIR_COUNT] = next.zikirCount
      prefs[Keys.ZIKIR_TARGET] = next.zikirTarget
      prefs[Keys.ZIKIR_PHRASE_INDEX] = next.zikirPhraseIndex
      prefs[Keys.DAILY_NIYET] = next.dailyNiyetText
      prefs[Keys.WIDGETS_SERIALIZED] = encodeWidgets(next.widgets)
      prefs[Keys.WIDGET_SCHEMA_VERSION] = CURRENT_WIDGET_SCHEMA
      prefs[Keys.UNLOCK_COUNT] = next.unlockCount
      prefs[Keys.LAST_DAILY_EPOCH_DAY] = next.lastDailyVerseEpochDay
      prefs[Keys.AUTO_PLAY_EZAN] = next.autoPlayEzanAtPrayerTime
      prefs[Keys.EZAN_SOURCE_OPTION] = next.ezanSourceOption.name
      prefs[Keys.EZAN_VOLUME] = next.ezanVolume
      if (next.customEzanMp3Path != null) {
        prefs[Keys.CUSTOM_EZAN_MP3_PATH] = next.customEzanMp3Path
      } else {
        prefs.remove(Keys.CUSTOM_EZAN_MP3_PATH)
      }
      if (next.customEzanFileName != null) {
        prefs[Keys.CUSTOM_EZAN_FILE_NAME] = next.customEzanFileName
      } else {
        prefs.remove(Keys.CUSTOM_EZAN_FILE_NAME)
      }
      prefs[Keys.EXTERNAL_EZAN_URL] = next.externalEzanUrl
      prefs[Keys.VERSE_TRANSITION_STYLE] = next.verseTransitionStyle.name
    }
  }

  suspend fun commitVerseId(verseId: Int) {
    val today = System.currentTimeMillis() / 86_400_000L
    context.tevhidDataStore.edit { prefs ->
      val recentList = (prefs[Keys.RECENT_VERSE_IDS] ?: "")
        .split(",")
        .mapNotNull { it.toIntOrNull() }
        .toMutableList()
      recentList.add(verseId)
      while (recentList.size > MAX_RECENT_VERSES) {
        recentList.removeAt(0)
      }
      prefs[Keys.CURRENT_VERSE_ID] = verseId
      prefs[Keys.LAST_DAILY_EPOCH_DAY] = today
      prefs[Keys.RECENT_VERSE_IDS] = recentList.joinToString(",")
    }
  }

  suspend fun advanceVerseOnLockEvent(): Int {
    val today = System.currentTimeMillis() / 86_400_000L
    var resultingId = 1
    context.tevhidDataStore.edit { prefs ->
      val current = mapPrefs(prefs)
      val recentList = (prefs[Keys.RECENT_VERSE_IDS] ?: "")
        .split(",")
        .mapNotNull { it.toIntOrNull() }
        .toMutableList()

      val nextState = when (current.verseChangeMode) {
        VerseChangeMode.EVERY_UNLOCK -> {
          val nextVerse = VerseRepository.popNextFromQueue(
            currentId = current.currentVerseId,
            category = current.selectedCategory,
          )
          recentList.add(current.currentVerseId)
          while (recentList.size > MAX_RECENT_VERSES) {
            recentList.removeAt(0)
          }
          current.copy(currentVerseId = nextVerse.id, lastDailyVerseEpochDay = today)
        }
        VerseChangeMode.DAILY -> {
          if (current.lastDailyVerseEpochDay != today) {
            val nextVerse = VerseRepository.popNextFromQueue(
              currentId = current.currentVerseId,
              category = current.selectedCategory,
            )
            recentList.add(current.currentVerseId)
            current.copy(currentVerseId = nextVerse.id, lastDailyVerseEpochDay = today)
          } else {
            current
          }
        }
        VerseChangeMode.TAP_ONLY -> current
      }

      resultingId = nextState.currentVerseId
      prefs[Keys.CURRENT_VERSE_ID] = nextState.currentVerseId
      prefs[Keys.LAST_DAILY_EPOCH_DAY] = nextState.lastDailyVerseEpochDay
      prefs[Keys.RECENT_VERSE_IDS] = recentList.joinToString(",")
    }
    return resultingId
  }

  private fun mapPrefs(prefs: Preferences): LockScreenSettings {
    val schemaVersion = prefs[Keys.WIDGET_SCHEMA_VERSION] ?: 1
    val theme = if (schemaVersion < CURRENT_WIDGET_SCHEMA) {
      LockThemeStyle.MOSQUE_TWILIGHT
    } else {
      prefs[Keys.THEME_STYLE]?.let { name ->
        LockThemeStyle.entries.firstOrNull { it.name == name }
      } ?: LockThemeStyle.MOSQUE_TWILIGHT
    }

    val clockFont = if (schemaVersion < CURRENT_WIDGET_SCHEMA) {
      ClockFontStyle.MODERN_SANS
    } else {
      prefs[Keys.CLOCK_FONT_STYLE]?.let { name ->
        ClockFontStyle.entries.firstOrNull { it.name == name }
      } ?: ClockFontStyle.MODERN_SANS
    }

    val changeMode = prefs[Keys.VERSE_CHANGE_MODE]?.let { name ->
      VerseChangeMode.entries.firstOrNull { it.name == name }
    } ?: VerseChangeMode.EVERY_UNLOCK

    val category = prefs[Keys.SELECTED_CATEGORY]?.let { name ->
      VerseCategory.entries.firstOrNull { it.name == name }
    }

    val city = TurkishCity.fromId(prefs[Keys.SELECTED_CITY_ID])
    val favIds = prefs[Keys.FAVORITE_VERSE_IDS]?.mapNotNull { it.toIntOrNull() }?.toSet()
      ?: setOf(1, 3)

    val widgets = if (schemaVersion < CURRENT_WIDGET_SCHEMA) {
      LockWidgetConfig.defaults()
    } else {
      prefs[Keys.WIDGETS_SERIALIZED]?.let { decodeWidgets(it) } ?: LockWidgetConfig.defaults()
    }
    val resolvedLockOverlay = if (schemaVersion < CURRENT_WIDGET_SCHEMA) {
      false
    } else {
      prefs[Keys.LOCK_SCREEN_ENABLED] ?: false
    }
    val resolvedAutoWallpaper = if (schemaVersion < CURRENT_WIDGET_SCHEMA) {
      true
    } else {
      prefs[Keys.AUTO_UPDATE_LOCK_WALLPAPER] ?: true
    }
    val resolvedShowArabic = if (schemaVersion < CURRENT_WIDGET_SCHEMA) {
      false
    } else {
      prefs[Keys.SHOW_ARABIC] ?: false
    }

    val ezanSource = prefs[Keys.EZAN_SOURCE_OPTION]?.let { name ->
      EzanSourceOption.entries.firstOrNull { it.name == name }
    } ?: EzanSourceOption.ISTANBUL_MAKAM

    return LockScreenSettings(
      isLockScreenEnabled = resolvedLockOverlay,
      autoUpdateSystemLockWallpaper = resolvedAutoWallpaper,
      themeStyle = theme,
      customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
      wallpaperDimAlpha = prefs[Keys.WALLPAPER_DIM_ALPHA] ?: 0.35f,
      clockFontStyle = clockFont,
      clockSizeScale = prefs[Keys.CLOCK_SIZE_SCALE] ?: 1.0f,
      showArabicText = resolvedShowArabic,
      showTurkishMeal = prefs[Keys.SHOW_TURKISH] ?: true,
      showSurahBadge = prefs[Keys.SHOW_SURAH_BADGE] ?: true,
      verseChangeMode = changeMode,
      selectedCategory = category,
      selectedCity = city,
      currentVerseId = prefs[Keys.CURRENT_VERSE_ID] ?: 1,
      favoriteVerseIds = favIds,
      zikirCount = prefs[Keys.ZIKIR_COUNT] ?: 0,
      zikirTarget = prefs[Keys.ZIKIR_TARGET] ?: 33,
      zikirPhraseIndex = prefs[Keys.ZIKIR_PHRASE_INDEX] ?: 0,
      dailyNiyetText = prefs[Keys.DAILY_NIYET]
        ?: "Bugün kalbimi şükür ve tefekkürle diri tutmaya niyet ediyorum.",
      widgets = widgets,
      unlockCount = prefs[Keys.UNLOCK_COUNT] ?: 0,
      lastDailyVerseEpochDay = prefs[Keys.LAST_DAILY_EPOCH_DAY] ?: 0L,
      autoPlayEzanAtPrayerTime = prefs[Keys.AUTO_PLAY_EZAN] ?: true,
      ezanSourceOption = ezanSource,
      ezanVolume = (prefs[Keys.EZAN_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
      customEzanMp3Path = prefs[Keys.CUSTOM_EZAN_MP3_PATH],
      customEzanFileName = prefs[Keys.CUSTOM_EZAN_FILE_NAME],
      externalEzanUrl = prefs[Keys.EXTERNAL_EZAN_URL] ?: "",
      verseTransitionStyle = prefs[Keys.VERSE_TRANSITION_STYLE]?.let { name ->
        VerseTransitionStyle.entries.firstOrNull { it.name == name }
      } ?: VerseTransitionStyle.AUTO_CYCLE,
    )
  }

  private fun encodeWidgets(widgets: List<LockWidgetConfig>): String {
    return widgets.sortedBy { it.order }.joinToString(";") { w ->
      "${w.type.name},${w.enabled},${w.compact},${w.order}"
    }
  }

  private fun decodeWidgets(raw: String): List<LockWidgetConfig> {
    val parsed = raw.split(";").mapNotNull { token ->
      val parts = token.split(",")
      if (parts.size < 4) return@mapNotNull null
      val type = LockWidgetType.entries.firstOrNull { it.name == parts[0] } ?: return@mapNotNull null
      val enabled = parts[1].toBooleanStrictOrNull() ?: true
      val compact = parts[2].toBooleanStrictOrNull() ?: type.defaultCompact
      val order = parts[3].toIntOrNull() ?: 0
      LockWidgetConfig(type, enabled, compact, order)
    }
    if (parsed.isEmpty()) return LockWidgetConfig.defaults()
    val existingTypes = parsed.map { it.type }.toSet()
    val missing = LockWidgetConfig.defaults().filter { it.type !in existingTypes }
    return (parsed + missing).sortedBy { it.order }.mapIndexed { idx, w -> w.copy(order = idx) }
  }
}
