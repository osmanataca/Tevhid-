package com.example.lockscreen

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.toColorInt
import com.example.R
import com.example.data.PrayerTimeCalculator
import com.example.data.VerseRepository
import com.example.model.LockScreenSettings
import com.example.model.LockThemeStyle
import com.example.model.LockWidgetType
import java.io.File
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LockWallpaperRenderer {

  private data class BgCacheKey(
    val themeStyle: LockThemeStyle,
    val customUri: String?,
    val width: Int,
    val height: Int,
    val dimAlphaBucket: Int,
  )

  private val cacheLock = Any()
  private var cachedBgKey: BgCacheKey? = null
  private var cachedBgBitmap: Bitmap? = null
  private var workingFrameBitmap: Bitmap? = null
  private var cachedAmiri: Typeface? = null
  private var cachedJakarta: Typeface? = null
  private var cachedPlayfair: Typeface? = null

  private fun ensureTypefaces(context: Context) {
    if (cachedAmiri == null) {
      cachedAmiri = ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
    }
    if (cachedJakarta == null) {
      cachedJakarta = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF
    }
    if (cachedPlayfair == null) {
      cachedPlayfair = ResourcesCompat.getFont(context, R.font.playfair_display) ?: Typeface.SERIF
    }
  }

  suspend fun preloadBackground(
    context: Context,
    settings: LockScreenSettings,
  ) = withContext(Dispatchers.IO) {
    runCatching {
      val metrics = context.resources.displayMetrics
      val width = metrics.widthPixels.coerceIn(720, 1080)
      val height = metrics.heightPixels.coerceIn(1280, 2400)
      synchronized(cacheLock) {
        ensureTypefaces(context)
      }
      getOrCreateBackground(context, width, height, settings)
    }
  }

  suspend fun applyToSystemLockScreen(
    context: Context,
    settings: LockScreenSettings,
  ): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val metrics = context.resources.displayMetrics
      val width = metrics.widthPixels.coerceIn(720, 1080)
      val height = metrics.heightPixels.coerceIn(1280, 2400)

      val wm = WallpaperManager.getInstance(context)
      synchronized(cacheLock) {
        ensureTypefaces(context)
        val bg = getOrCreateBackgroundLocked(context, width, height, settings)
        val frame = getOrCreateWorkingFrameLocked(width, height)
        val canvas = Canvas(frame)
        // Fast blit of cached mosque background onto reused frame buffer
        canvas.drawBitmap(bg, 0f, 0f, null)
        drawEditorialLockCard(context, canvas, width, height, settings)
        wm.setBitmap(frame, null, true, WallpaperManager.FLAG_LOCK)
        Unit
      }
    }
  }

  private fun getOrCreateWorkingFrameLocked(width: Int, height: Int): Bitmap {
    val existing = workingFrameBitmap
    if (existing != null && !existing.isRecycled && existing.width == width && existing.height == height) {
      return existing
    }
    existing?.let { if (!it.isRecycled) it.recycle() }
    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
      workingFrameBitmap = it
    }
  }

  private fun getOrCreateBackground(
    context: Context,
    width: Int,
    height: Int,
    settings: LockScreenSettings,
  ): Bitmap = synchronized(cacheLock) {
    getOrCreateBackgroundLocked(context, width, height, settings)
  }

  private fun getOrCreateBackgroundLocked(
    context: Context,
    width: Int,
    height: Int,
    settings: LockScreenSettings,
  ): Bitmap {
    val key = BgCacheKey(
      themeStyle = settings.themeStyle,
      customUri = settings.customWallpaperUri,
      width = width,
      height = height,
      dimAlphaBucket = (settings.wallpaperDimAlpha * 100).toInt(),
    )
    val existing = cachedBgBitmap
    if (existing != null && !existing.isRecycled && cachedBgKey == key) {
      return existing
    }
    val fresh = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(fresh)
    drawBackground(context, canvas, width, height, settings)
    cachedBgBitmap?.let { old -> if (!old.isRecycled) old.recycle() }
    cachedBgBitmap = fresh
    cachedBgKey = key
    return fresh
  }

  private fun drawBackground(
    context: Context,
    canvas: Canvas,
    width: Int,
    height: Int,
    settings: LockScreenSettings,
  ) {
    val mosqueDrawableId = when (settings.themeStyle) {
      LockThemeStyle.MOSQUE_TWILIGHT -> R.drawable.lock_mosque_dusk
      LockThemeStyle.BURSA_ULU_CAMII -> R.drawable.img_bursa_ulu_camii
      LockThemeStyle.MEDINA_EMERALD -> R.drawable.img_medine_mescid
      LockThemeStyle.KAABA_OBSIDIAN -> R.drawable.img_mekke_kabe
      else -> null
    }

    if (mosqueDrawableId != null) {
      val mosqueBitmap = BitmapFactory.decodeResource(context.resources, mosqueDrawableId)
      if (mosqueBitmap != null) {
        drawCoverBitmap(canvas, mosqueBitmap, width, height)
        mosqueBitmap.recycle()

        // Gentle top sky scrim for system clock clarity + bottom depth scrim for card & swipe hint
        val topScrim = Paint().apply {
          shader = LinearGradient(
            0f,
            0f,
            0f,
            height * 0.34f,
            intArrayOf("#5904132B".toColorInt(), "#1F072044".toColorInt(), "#00000000".toColorInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
          )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height * 0.34f, topScrim)

        val bottomScrim = Paint().apply {
          shader = LinearGradient(
            0f,
            height * 0.58f,
            0f,
            height.toFloat(),
            intArrayOf("#00000000".toColorInt(), "#5C040E1A".toColorInt(), "#B0030912".toColorInt()),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP,
          )
        }
        canvas.drawRect(0f, height * 0.58f, width.toFloat(), height.toFloat(), bottomScrim)
        return
      }
    }

    if (settings.themeStyle == LockThemeStyle.CUSTOM_PHOTO && settings.customWallpaperUri != null) {
      val photo = loadBitmapFromUri(context, settings.customWallpaperUri)
      if (photo != null) {
        drawCoverBitmap(canvas, photo, width, height)
        photo.recycle()

        val dimPaint = Paint().apply {
          color = android.graphics.Color.argb((settings.wallpaperDimAlpha * 255).toInt(), 0, 0, 0)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), dimPaint)
        return
      }
    }

    val (topColor, midColor, bottomColor, ornamentHex) = when (settings.themeStyle) {
      LockThemeStyle.MOSQUE_TWILIGHT,
      LockThemeStyle.BURSA_ULU_CAMII,
      LockThemeStyle.FAJR_DAWN -> Quad("#0E3B75", "#19538D", "#09182E", "#1CFFFFFF")
      LockThemeStyle.MEDINA_EMERALD -> Quad("#0E3227", "#071B15", "#040E0B", "#22E7C46D")
      LockThemeStyle.KAABA_OBSIDIAN -> Quad("#1A171C", "#0C0B0E", "#050506", "#22F0C665")
      LockThemeStyle.ANDALUS_PARCHMENT -> Quad("#F9F3E6", "#EDE2CC", "#E4D5B8", "#181B644A")
      LockThemeStyle.CUSTOM_PHOTO -> Quad("#0E3227", "#071B15", "#040E0B", "#22E7C46D")
    }

    val bgPaint = Paint().apply {
      shader = LinearGradient(
        0f,
        0f,
        0f,
        height.toFloat(),
        intArrayOf(topColor.toColorInt(), midColor.toColorInt(), bottomColor.toColorInt()),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP,
      )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    val ornamentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = ornamentHex.toColorInt()
      style = Paint.Style.STROKE
      strokeWidth = width * 0.003f
    }
    val cx = width / 2f
    val cy = height * 0.42f
    val r = width * 0.28f
    canvas.drawCircle(cx, cy, r * 0.9f, ornamentPaint)
    canvas.save()
    canvas.drawRect(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f, ornamentPaint)
    canvas.rotate(45f, cx, cy)
    canvas.drawRect(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f, ornamentPaint)
    canvas.restore()
  }

  private fun drawCoverBitmap(canvas: Canvas, source: Bitmap, width: Int, height: Int) {
    val scale = maxOf(width.toFloat() / source.width, height.toFloat() / source.height)
    val scaledW = (source.width * scale).toInt()
    val scaledH = (source.height * scale).toInt()
    val left = (width - scaledW) / 2
    val top = (height - scaledH) / 2
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(source, null, Rect(left, top, left + scaledW, top + scaledH), paint)
  }

  /**
   * Draws a refined frosted-glass editorial card anchored cleanly in the lower safe band
   * (above bottom shortcuts/swipe hint and well below Android's native clock and notifications).
   * Intentionally excludes any countdown timer (e.g. "01:44") per user preference.
   */
  private fun drawEditorialLockCard(
    context: Context,
    canvas: Canvas,
    width: Int,
    height: Int,
    settings: LockScreenSettings,
  ) {
    val showAyet = settings.widgets.any { it.type == LockWidgetType.AYET_CARD && it.enabled }
    val showPrayer = settings.widgets.any { it.type == LockWidgetType.PRAYER_TIMES && it.enabled }
    if (!showAyet && !showPrayer) return

    val isLight = settings.themeStyle.isLightSurface
    val cardFillColor = if (isLight) "#DBFFFBF2".toColorInt() else "#B8071726".toColorInt()
    val cardBorderColor = if (isLight) "#4A1B644A".toColorInt() else "#4CE5C98E".toColorInt()
    val accentColor = if (isLight) "#1B644A".toColorInt() else "#EAD097".toColorInt()
    val primaryTextColor = if (isLight) "#14221B".toColorInt() else "#FAFBFD".toColorInt()
    val secondaryTextColor = if (isLight) "#415249".toColorInt() else "#D9E4EE".toColorInt()
    val dividerColor = if (isLight) "#261B644A".toColorInt() else "#33FFFFFF".toColorInt()
    val shadowColor = if (isLight) "#00000000".toColorInt() else "#66000812".toColorInt()

    val amiriTypeface = cachedAmiri ?: ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
    val jakartaTypeface = cachedJakarta ?: ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF
    val playfairTypeface = cachedPlayfair ?: ResourcesCompat.getFont(context, R.font.playfair_display) ?: Typeface.SERIF

    val verse = VerseRepository.findById(settings.currentVerseId)
    val now = Calendar.getInstance()
    val schedule = PrayerTimeCalculator.calculate(settings.selectedCity, now)

    val cardMarginH = width * 0.062f
    val cardPadH = width * 0.060f
    val cardPadTop = width * 0.052f
    val cardPadBottom = width * 0.048f
    val cornerRadius = width * 0.058f
    val cardLeft = cardMarginH
    val cardRight = width - cardMarginH
    val innerWidth = (cardRight - cardLeft - cardPadH * 2f).toInt().coerceAtLeast(240)

    val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = accentColor
      typeface = Typeface.create(jakartaTypeface, Typeface.BOLD)
      textSize = width * 0.032f
      letterSpacing = 0.08f
    }

    // Scale verse meal cleanly based on length, keeping it noticeably larger and airy
    val mealSizeFactor = when {
      verse.turkish.length > 155 -> 0.039f
      verse.turkish.length > 105 -> 0.043f
      else -> 0.048f
    }
    val mealPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = primaryTextColor
      typeface = Typeface.create(playfairTypeface, Typeface.BOLD)
      textSize = width * mealSizeFactor
      setShadowLayer(4f, 0f, 1.5f, shadowColor)
    }

    val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = accentColor
      typeface = amiriTypeface
      textSize = width * 0.053f
      setShadowLayer(4f, 0f, 1.5f, shadowColor)
    }

    val prayerLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = secondaryTextColor
      typeface = Typeface.create(jakartaTypeface, Typeface.BOLD)
      textSize = width * 0.034f
    }

    val prayerTimePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = primaryTextColor
      typeface = Typeface.create(jakartaTypeface, Typeface.BOLD)
      textSize = width * 0.036f
    }

    // Pre-measure vertical heights so the card anchors gracefully above bottom shortcuts
    var contentHeight = 0f
    val topAccentGap = width * 0.034f
    contentHeight += topAccentGap

    val showBadgeRow = showAyet && settings.showSurahBadge
    val badgeRowHeight = badgePaint.textSize * 1.45f
    if (showBadgeRow) {
      contentHeight += badgeRowHeight + width * 0.020f
    }

    val mealLayout = if (showAyet && settings.showTurkishMeal) {
      StaticLayout.Builder.obtain(
        verse.turkish,
        0,
        verse.turkish.length,
        mealPaint,
        innerWidth,
      )
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setLineSpacing(0f, 1.24f)
        .setMaxLines(6)
        .build()
    } else {
      null
    }
    if (mealLayout != null) {
      contentHeight += mealLayout.height + width * 0.022f
    }

    val arabicLayout = if (showAyet && settings.showArabicText) {
      StaticLayout.Builder.obtain(
        verse.arabic,
        0,
        verse.arabic.length,
        arabicPaint,
        innerWidth,
      )
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setLineSpacing(0f, 1.22f)
        .setMaxLines(3)
        .build()
    } else {
      null
    }
    if (arabicLayout != null) {
      contentHeight += arabicLayout.height + width * 0.022f
    }

    val dividerGap = width * 0.032f
    val prayerBarHeight = width * 0.056f
    if (showPrayer) {
      if (showAyet) contentHeight += dividerGap
      contentHeight += prayerBarHeight
    }

    val totalCardHeight = cardPadTop + contentHeight + cardPadBottom
    val maxCardBottom = height * 0.842f
    val minCardTop = height * 0.40f
    val cardTop = (maxCardBottom - totalCardHeight).coerceAtLeast(minCardTop)
    val cardBottom = cardTop + totalCardHeight

    val cardRect = RectF(cardLeft, cardTop, cardRight, cardBottom)

    // Subtle soft elevation halo behind the glass card
    val cardShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = "#00000000".toColorInt()
      if (!isLight) {
        setShadowLayer(width * 0.035f, 0f, width * 0.012f, "#7001060E".toColorInt())
      }
    }
    canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, cardShadowPaint)

    // Translucent frosted card fill
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = cardFillColor
      style = Paint.Style.FILL
    }
    canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, fillPaint)

    // Soft internal top sheen for refined glass feel
    if (!isLight) {
      val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
          0f,
          cardTop,
          0f,
          cardTop + totalCardHeight * 0.42f,
          intArrayOf("#1EFFFFFF".toColorInt(), "#00FFFFFF".toColorInt()),
          null,
          Shader.TileMode.CLAMP,
        )
      }
      canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, sheenPaint)
    }

    // Crisp 1px-inspired hairline border
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = cardBorderColor
      style = Paint.Style.STROKE
      strokeWidth = (width * 0.0020f).coerceAtLeast(1.5f)
    }
    canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, borderPaint)

    var cursorY = cardTop + cardPadTop
    val centerX = width / 2f

    // Delicate top ornamental gold rule + centered diamond
    val ruleHalfW = width * 0.14f
    val ornamentY = cursorY + width * 0.006f
    val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = accentColor
      alpha = if (isLight) 115 else 155
      strokeWidth = (width * 0.0020f).coerceAtLeast(1.5f)
    }
    val dRadius = width * 0.009f
    canvas.drawLine(centerX - ruleHalfW, ornamentY, centerX - dRadius * 2.2f, ornamentY, rulePaint)
    canvas.drawLine(centerX + dRadius * 2.2f, ornamentY, centerX + ruleHalfW, ornamentY, rulePaint)
    drawDiamondGlyph(canvas, centerX, ornamentY, dRadius, accentColor)
    cursorY += topAccentGap

    // Surah Reference Badge (centered uppercase editorial label)
    if (showBadgeRow) {
      val refText = "${verse.surahName.uppercase(java.util.Locale("tr", "TR"))}  •  ${verse.surahNumber}:${verse.ayahNumber}"
      val refW = badgePaint.measureText(refText)
      canvas.drawText(refText, centerX - refW / 2f, cursorY + badgePaint.textSize, badgePaint)
      cursorY += badgeRowHeight + width * 0.020f
    }

    // Optional Arabic Verse
    if (arabicLayout != null) {
      canvas.save()
      canvas.translate(cardLeft + cardPadH, cursorY)
      arabicLayout.draw(canvas)
      canvas.restore()
      cursorY += arabicLayout.height + width * 0.022f
    }

    // Large, centered Turkish Meal
    if (mealLayout != null) {
      canvas.save()
      canvas.translate(cardLeft + cardPadH, cursorY)
      mealLayout.draw(canvas)
      canvas.restore()
      cursorY += mealLayout.height + width * 0.022f
    }

    // Sleek single-row prayer times footer (NO countdown "01:44")
    if (showPrayer) {
      if (showAyet) {
        val divY = cursorY + dividerGap * 0.35f
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = dividerColor
          strokeWidth = (width * 0.0016f).coerceAtLeast(1f)
        }
        canvas.drawLine(cardLeft + cardPadH, divY, cardRight - cardPadH, divY, divPaint)
        cursorY += dividerGap
      }

      val nextIdx = schedule.entries.indexOfFirst { it.nameTr == schedule.nextPrayer.nameTr }
        .takeIf { it >= 0 } ?: 0
      val firstPrayer = schedule.entries[nextIdx]
      val secondPrayer = schedule.entries[(nextIdx + 1) % schedule.entries.size]

      val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
        style = Paint.Style.STROKE
        strokeWidth = (width * 0.0028f).coerceAtLeast(2f)
      }
      val rowCenterY = cursorY + prayerBarHeight * 0.52f
      val baselineY = rowCenterY + prayerLabelPaint.textSize * 0.35f
      val iconRadius = width * 0.014f

      // Left prayer item
      val p1Label = "${firstPrayer.nameTr} "
      val p1Time = firstPrayer.formattedTime
      val p1W = iconRadius * 2.8f + prayerLabelPaint.measureText(p1Label) + prayerTimePaint.measureText(p1Time)

      // Right prayer item
      val p2Label = "${secondPrayer.nameTr} "
      val p2Time = secondPrayer.formattedTime
      val p2W = iconRadius * 2.8f + prayerLabelPaint.measureText(p2Label) + prayerTimePaint.measureText(p2Time)

      val midSepW = width * 0.075f
      val totalRowW = p1W + midSepW + p2W
      var rx = centerX - totalRowW / 2f

      drawSunHorizonGlyph(canvas, rx + iconRadius, rowCenterY, iconRadius, iconPaint)
      rx += iconRadius * 2.8f
      canvas.drawText(p1Label, rx, baselineY, prayerLabelPaint)
      rx += prayerLabelPaint.measureText(p1Label)
      canvas.drawText(p1Time, rx, baselineY, prayerTimePaint)
      rx += prayerTimePaint.measureText(p1Time)

      // Subtle dot separator
      val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
        alpha = 150
      }
      canvas.drawCircle(rx + midSepW / 2f, rowCenterY, width * 0.0045f, dotPaint)
      rx += midSepW

      drawCrescentGlyph(canvas, rx + iconRadius, rowCenterY, iconRadius * 0.92f, iconPaint)
      rx += iconRadius * 2.8f
      canvas.drawText(p2Label, rx, baselineY, prayerLabelPaint)
      rx += prayerLabelPaint.measureText(p2Label)
      canvas.drawText(p2Time, rx, baselineY, prayerTimePaint)
    }
  }

  private fun drawDiamondGlyph(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    color: Int,
  ) {
    val path = Path().apply {
      moveTo(cx, cy - r)
      lineTo(cx + r, cy)
      lineTo(cx, cy + r)
      lineTo(cx - r, cy)
      close()
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      this.color = color
      style = Paint.Style.FILL
    }
    canvas.drawPath(path, paint)
  }

  private fun drawSunHorizonGlyph(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    paint: Paint,
  ) {
    canvas.drawCircle(cx, cy - r * 0.1f, r * 0.52f, paint)
    canvas.drawLine(cx - r, cy + r * 0.65f, cx + r, cy + r * 0.65f, paint)
    canvas.drawLine(cx, cy - r * 0.95f, cx, cy - r * 0.72f, paint)
  }

  private fun drawCrescentGlyph(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    paint: Paint,
  ) {
    canvas.drawArc(
      cx - r,
      cy - r,
      cx + r,
      cy + r,
      -55f,
      235f,
      false,
      paint,
    )
  }

  private fun loadBitmapFromUri(context: Context, uriString: String): Bitmap? {
    return runCatching {
      val uri = Uri.parse(uriString)
      if (uri.scheme == "file" && uri.path != null) {
        BitmapFactory.decodeFile(File(uri.path!!).absolutePath)
      } else {
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream)
        }
      }
    }.getOrNull()
  }

  private data class Quad(
    val top: String,
    val mid: String,
    val bottom: String,
    val ornament: String,
  )
}
