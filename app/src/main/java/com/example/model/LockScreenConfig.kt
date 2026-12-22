package com.example.model

enum class LockThemeStyle(
  val titleTr: String,
  val subtitleTr: String,
  val isLightSurface: Boolean,
) {
  MOSQUE_TWILIGHT("Tarihi Camii", "Sultanahmet akşamı & gökyüzü", false),
  BURSA_ULU_CAMII("Bursa Ulu Camii", "Bursa Ulu Camii akşam ışıkları", false),
  MEDINA_EMERALD("Medine", "Mescid-i Nebevî & Kubbe-i Hadrâ", false),
  KAABA_OBSIDIAN("Mekke", "Kâbe-i Muazzama & Mescid-i Haram", false),
  FAJR_DAWN("Fecir Vakti", "Sabah mavisi renk geçişi", false),
  ANDALUS_PARCHMENT("Endülüs Parşömeni", "Fildişi kağıt & mürekkep", true),
  CUSTOM_PHOTO("Özel Fotoğraf", "Galeriden seçtiğin arka plan", false),
}

enum class EzanSourceOption(
  val shortLabelTr: String,
  val titleTr: String,
  val subtitleTr: String,
) {
  ISTANBUL_MAKAM(
    shortLabelTr = "Dahili .mp3",
    titleTr = "Dahili Ezan Sesi",
    subtitleTr = "Uygulamaya eklenen çevrimdışı ezan kaydı (.mp3)",
  ),
  LOCAL_MP3(
    shortLabelTr = "Dosya .mp3",
    titleTr = "Yerel Ses Dosyası",
    subtitleTr = "Cihazından seçtiğin kendi .mp3 dosyan",
  ),
  EXTERNAL_AUDIO_URL(
    shortLabelTr = "Bağlantı",
    titleTr = "Harici Ses Bağlantısı",
    subtitleTr = "Doğrudan .mp3 ses akışı bağlantısı",
  ),
}

enum class ClockFontStyle(val titleTr: String) {
  MODERN_SANS("Modern Kalın"),
  EDITORIAL_SERIF("Klasik Serif"),
  TABULAR_MONO("Dijital Mono"),
  CALLIGRAPHIC_AMIRI("Hat Estetiği"),
}

enum class VerseChangeMode(val titleTr: String, val subtitleTr: String) {
  EVERY_UNLOCK("Her Ekran Kapanışında", "Ekran her kapanıp açıldığında yeni bir ayet"),
  DAILY("Günde Bir Kez", "Tüm gün aynı ayet üzerinde tefekkür"),
  TAP_ONLY("Dokununca Değiştir", "Yalnızca ayet alanına dokununca değişir"),
}

enum class VerseTransitionStyle(val shortLabelTr: String, val titleTr: String) {
  AUTO_CYCLE("Karışık", "Her Geçişte Farklı"),
  SLIDE_UP("Süzülme", "Yukarı Süzülme"),
  CARD_FLIP("Çevirme", "3D Kart Çevirme"),
  SCALE_BLOOM("Açılma", "Yumuşak Açılma"),
  HORIZ_DRIFT("Akış", "Yatay Akış"),
}

enum class LockWidgetType(
  val titleTr: String,
  val descriptionTr: String,
  val defaultCompact: Boolean,
) {
  AYET_CARD("Ayet Alanı", "Sure numarası, meal ve isteğe bağlı Arapça metin", false),
  PRAYER_TIMES("Namaz Vakti", "Saatin altında ayetin yanında sıradaki iki vakit", true),
  ZIKIRMATIK("Hızlı Zikirmatik", "Kilit ekranından dokunarak tesbihat sayacı", true),
  HIJRI_DATE("Hicri & Miladi Tarih", "Günün hicri takvim ve miladi tarih bilgisi", true),
  ESMA_UL_HUSNA("Esma-ül Hüsna", "Allah'ın güzel isimlerinden biri ve anlamı", true),
  DAILY_NIYET("Günün Niyeti", "Kişisel dua veya niyet notun", false),
}

data class LockWidgetConfig(
  val type: LockWidgetType,
  val enabled: Boolean,
  val compact: Boolean,
  val order: Int,
) {
  companion object {
    fun defaults(): List<LockWidgetConfig> = listOf(
      LockWidgetConfig(LockWidgetType.AYET_CARD, enabled = true, compact = false, order = 0),
      LockWidgetConfig(LockWidgetType.PRAYER_TIMES, enabled = true, compact = true, order = 1),
      LockWidgetConfig(LockWidgetType.HIJRI_DATE, enabled = false, compact = true, order = 2),
      LockWidgetConfig(LockWidgetType.ZIKIRMATIK, enabled = false, compact = true, order = 3),
      LockWidgetConfig(LockWidgetType.ESMA_UL_HUSNA, enabled = false, compact = true, order = 4),
      LockWidgetConfig(LockWidgetType.DAILY_NIYET, enabled = false, compact = false, order = 5),
    )
  }
}

data class TurkishCity(
  val id: String,
  val name: String,
  val latitude: Double,
  val longitude: Double,
  val timeZoneOffsetHours: Double,
) {
  companion object {
    val presets: List<TurkishCity> = listOf(
      TurkishCity("istanbul", "İstanbul", 41.0082, 28.9784, 3.0),
      TurkishCity("bursa", "Bursa", 40.1885, 29.0610, 3.0),
      TurkishCity("ankara", "Ankara", 39.9334, 32.8597, 3.0),
      TurkishCity("izmir", "İzmir", 38.4237, 27.1428, 3.0),
      TurkishCity("konya", "Konya", 37.8746, 32.4932, 3.0),
      TurkishCity("antalya", "Antalya", 36.8969, 30.7133, 3.0),
      TurkishCity("trabzon", "Trabzon", 41.0027, 39.7168, 3.0),
      TurkishCity("gaziantep", "Gaziantep", 37.0662, 37.3833, 3.0),
      TurkishCity("mekke", "Mekke", 21.3891, 39.8579, 3.0),
      TurkishCity("medine", "Medine", 24.5247, 39.5692, 3.0),
    )

    fun fromId(id: String?): TurkishCity =
      presets.firstOrNull { it.id == id } ?: presets.first()
  }
}

data class LockScreenSettings(
  val isLockScreenEnabled: Boolean = false,
  val autoUpdateSystemLockWallpaper: Boolean = true,
  val themeStyle: LockThemeStyle = LockThemeStyle.MOSQUE_TWILIGHT,
  val customWallpaperUri: String? = null,
  val wallpaperDimAlpha: Float = 0.35f,
  val clockFontStyle: ClockFontStyle = ClockFontStyle.MODERN_SANS,
  val clockSizeScale: Float = 1.0f,
  val showArabicText: Boolean = false,
  val showTurkishMeal: Boolean = true,
  val showSurahBadge: Boolean = true,
  val verseChangeMode: VerseChangeMode = VerseChangeMode.EVERY_UNLOCK,
  val selectedCategory: VerseCategory? = null,
  val selectedCity: TurkishCity = TurkishCity.presets.first(),
  val currentVerseId: Int = 1,
  val favoriteVerseIds: Set<Int> = setOf(1, 3),
  val zikirCount: Int = 0,
  val zikirTarget: Int = 33,
  val zikirPhraseIndex: Int = 0,
  val dailyNiyetText: String = "Bugün kalbimi şükür ve tefekkürle diri tutmaya niyet ediyorum.",
  val widgets: List<LockWidgetConfig> = LockWidgetConfig.defaults(),
  val unlockCount: Int = 0,
  val lastDailyVerseEpochDay: Long = 0L,
  val autoPlayEzanAtPrayerTime: Boolean = true,
  val ezanSourceOption: EzanSourceOption = EzanSourceOption.ISTANBUL_MAKAM,
  val ezanVolume: Float = 0.85f,
  val customEzanMp3Path: String? = null,
  val customEzanFileName: String? = null,
  val externalEzanUrl: String = "",
  val verseTransitionStyle: VerseTransitionStyle = VerseTransitionStyle.AUTO_CYCLE,
) {
  companion object {
    val zikirPhrases: List<String> = listOf(
      "Sübhanallah",
      "Elhamdülillah",
      "Allahu Ekber",
      "Lâ ilâhe illallah",
      "Estağfirullah",
    )
  }
}
