package com.example.data

import com.example.model.TurkishCity
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PrayerTimeEntry(
  val nameTr: String,
  val hour: Int,
  val minute: Int,
) {
  val formattedTime: String
    get() = String.format("%02d:%02d", hour, minute)

  val totalMinutes: Int
    get() = hour * 60 + minute
}

data class DailyPrayerSchedule(
  val cityName: String,
  val entries: List<PrayerTimeEntry>,
  val nextPrayer: PrayerTimeEntry,
  val remainingMinutes: Int,
) {
  val remainingFormatted: String
    get() {
      val h = remainingMinutes / 60
      val m = remainingMinutes % 60
      return if (h > 0) "${h} sa ${m} dk" else "$m dk"
    }
}

object PrayerTimeCalculator {

  fun calculate(city: TurkishCity, now: Calendar = Calendar.getInstance()): DailyPrayerSchedule {
    val year = now.get(Calendar.YEAR)
    val month = now.get(Calendar.MONTH) + 1
    val day = now.get(Calendar.DAY_OF_MONTH)

    val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
    val d = jd - 2451545.0

    val g = fixAngle(357.529 + 0.98560028 * d)
    val q = fixAngle(280.459 + 0.98564736 * d)
    val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))

    val e = 23.439 - 0.00000036 * d
    val ra = atan2(cosDeg(e) * sinDeg(l), cosDeg(l)) * 180.0 / PI / 15.0
    val eqt = q / 15.0 - fixHour(ra)
    val decl = asin(sinDeg(e) * sinDeg(l)) * 180.0 / PI

    val dhuhrTime = fixHour(12.0 + city.timeZoneOffsetHours - city.longitude / 15.0 - eqt) + (5.0 / 60.0)
    val sunriseTime = dhuhrTime - hourAngle(city.latitude, decl, -0.833) - (6.0 / 60.0)
    val sunsetTime = dhuhrTime + hourAngle(city.latitude, decl, -0.833) + (6.0 / 60.0)
    val fajrTime = dhuhrTime - hourAngle(city.latitude, decl, -18.0)
    val ishaTime = dhuhrTime + hourAngle(city.latitude, decl, -17.0)
    val asrTime = dhuhrTime + asrHourAngle(city.latitude, decl, 1.0)

    val entries = listOf(
      toEntry("İmsak", fajrTime),
      toEntry("Güneş", sunriseTime),
      toEntry("Öğle", dhuhrTime),
      toEntry("İkindi", asrTime),
      toEntry("Akşam", sunsetTime),
      toEntry("Yatsı", ishaTime),
    )

    val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    val upcoming = entries.firstOrNull { it.totalMinutes > currentMinutes }
    val nextEntry: PrayerTimeEntry
    val remaining: Int
    if (upcoming != null) {
      nextEntry = upcoming
      remaining = upcoming.totalMinutes - currentMinutes
    } else {
      nextEntry = entries.first()
      remaining = (24 * 60 - currentMinutes) + nextEntry.totalMinutes
    }

    return DailyPrayerSchedule(
      cityName = city.name,
      entries = entries,
      nextPrayer = nextEntry,
      remainingMinutes = remaining,
    )
  }

  fun hijriDateFormatted(now: Calendar = Calendar.getInstance()): String {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
      val hijri = java.time.chrono.HijrahDate.now()
      val day = hijri.get(java.time.temporal.ChronoField.DAY_OF_MONTH)
      val monthIndex = hijri.get(java.time.temporal.ChronoField.MONTH_OF_YEAR) - 1
      val year = hijri.get(java.time.temporal.ChronoField.YEAR)
      val months = listOf(
        "Muharrem",
        "Safer",
        "Rebiülevvel",
        "Rebiülahir",
        "Cemaziyelevvel",
        "Cemaziyelahir",
        "Recep",
        "Şaban",
        "Ramazan",
        "Şevval",
        "Zilkade",
        "Zilhicce",
      )
      val monthName = months.getOrElse(monthIndex) { "" }
      return "$day $monthName $year"
    }
    return "Hicri Takvim"
  }

  fun gregorianDateFormatted(now: Calendar = Calendar.getInstance()): String {
    val dayOfMonth = now.get(Calendar.DAY_OF_MONTH)
    val monthNames = listOf(
      "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
      "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık",
    )
    val dayNames = listOf(
      "Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi",
    )
    val month = monthNames.getOrElse(now.get(Calendar.MONTH)) { "" }
    val weekday = dayNames.getOrElse(now.get(Calendar.DAY_OF_WEEK) - 1) { "" }
    return "$dayOfMonth $month, $weekday"
  }

  private fun toEntry(name: String, decimalHour: Double): PrayerTimeEntry {
    val normalized = fixHour(decimalHour + 0.5 / 60.0)
    val hour = floor(normalized).toInt().coerceIn(0, 23)
    val minute = floor((normalized - hour) * 60.0).toInt().coerceIn(0, 59)
    return PrayerTimeEntry(name, hour, minute)
  }

  private fun julianDate(year: Int, month: Int, day: Int): Double {
    var y = year
    var m = month
    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = floor(y / 100.0)
    val b = 2 - a + floor(a / 4.0)
    return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
  }

  private fun hourAngle(lat: Double, decl: Double, angle: Double): Double {
    val num = sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
    val den = cosDeg(lat) * cosDeg(decl)
    val cosH = (num / den).coerceIn(-1.0, 1.0)
    return (acos(cosH) * 180.0 / PI) / 15.0
  }

  private fun asrHourAngle(lat: Double, decl: Double, shadowFactor: Double): Double {
    val angleRad = atan(1.0 / (shadowFactor + tan(kotlin.math.abs(lat - decl) * PI / 180.0)))
    val angleDeg = angleRad * 180.0 / PI
    return hourAngle(lat, decl, angleDeg)
  }

  private fun sinDeg(deg: Double): Double = sin(deg * PI / 180.0)
  private fun cosDeg(deg: Double): Double = cos(deg * PI / 180.0)
  private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
  private fun fixHour(h: Double): Double = h - 24.0 * floor(h / 24.0)
}
