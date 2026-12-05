package com.example

import com.example.data.PrayerTimeCalculator
import com.example.data.VerseRepository
import com.example.model.TurkishCity
import com.example.model.VerseCategory
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun verseRepository_hasCuratedVersesAndPicksNext() {
    assertTrue(VerseRepository.verses.size >= 30)
    val first = VerseRepository.findById(1)
    val next = VerseRepository.pickNextVerse(first.id, null)
    assertNotEquals(first.id, next.id)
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
}
