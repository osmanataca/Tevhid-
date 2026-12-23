package com.example

import com.example.data.PrayerTimeCalculator
import com.example.data.VerseRepository
import com.example.model.EzanSourceOption
import com.example.model.LockScreenSettings
import com.example.model.LockThemeStyle
import com.example.model.LockWidgetType
import com.example.model.TurkishCity
import com.example.model.VerseCategory
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun verseRepository_hasAtLeastThreeHundredFiftyUniqueVersesAndAvoidsRecentRepeats() {
    assertTrue(VerseRepository.verses.size >= 350)
    assertEquals(VerseRepository.verses.size, VerseRepository.verses.map { it.id }.toSet().size)
    val recent = (1..40).toSet()
    val picked = VerseRepository.pickNextVerse(currentId = 1, category = null, recentIds = recent)
    assertNotEquals(1, picked.id)
    assertFalse(picked.id in recent)
  }

  @Test
  fun defaultLockScreen_usesMosqueTwilightAyetAndPrayerWidgets() {
    val defaults = LockScreenSettings()
    assertFalse(defaults.isLockScreenEnabled)
    assertTrue(defaults.autoUpdateSystemLockWallpaper)
    assertFalse(defaults.showArabicText)
    assertEquals(LockThemeStyle.MOSQUE_TWILIGHT, defaults.themeStyle)
    val enabledTypes = defaults.widgets.filter { it.enabled }.map { it.type }.toSet()
    assertEquals(setOf(LockWidgetType.AYET_CARD, LockWidgetType.PRAYER_TIMES), enabledTypes)
  }

  @Test
  fun mosqueThemesAndEzanOptions_preserveAllRequestedSources() {
    val themeNames = LockThemeStyle.entries.map { it.titleTr }.toSet()
    assertTrue("Tarihi Camii" in themeNames)
    assertTrue("Bursa Ulu Camii" in themeNames)
    assertTrue("Medine" in themeNames)
    assertTrue("Mekke" in themeNames)

    assertTrue(EzanSourceOption.ISTANBUL_MAKAM in EzanSourceOption.entries)
    assertTrue(EzanSourceOption.LOCAL_MP3 in EzanSourceOption.entries)
    assertTrue(EzanSourceOption.EXTERNAL_AUDIO_URL in EzanSourceOption.entries)
    assertEquals(EzanSourceOption.ISTANBUL_MAKAM, LockScreenSettings().ezanSourceOption)
  }

  @Test
  fun verseRepository_filtersByCategory() {
    val picked = VerseRepository.pickNextVerse(currentId = -1, category = VerseCategory.SABIR)
    assertEquals(VerseCategory.SABIR, picked.category)
  }

  @Test
  fun prayerTimeCalculator_returnsSixDailyEntries() {
    val calendar = Calendar.getInstance().apply {
      set(2026, Calendar.DECEMBER, 5, 9, 41, 0)
    }
    val schedule = PrayerTimeCalculator.calculate(TurkishCity.presets.first(), calendar)
    assertEquals(6, schedule.entries.size)
    assertTrue(schedule.remainingMinutes >= 0)
  }

  @Test
  fun verseQueue_preloadsThirtyTwoVersesAndAvoidsImmediateRepeats() {
    VerseRepository.preloadQueue(currentId = 1, category = null, targetSize = 32)
    assertEquals(32, VerseRepository.preloadedQueueSize())

    val seen = mutableListOf<Int>()
    var current = 1
    repeat(24) {
      val next = VerseRepository.popNextFromQueue(currentId = current, category = null)
      assertNotEquals(current, next.id)
      assertFalse(next.id in seen)
      seen.add(next.id)
      current = next.id
    }
    assertTrue(VerseRepository.preloadedQueueSize() >= 28)
  }
}
