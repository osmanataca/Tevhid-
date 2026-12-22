package com.example.lockscreen

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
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

  suspend fun applyToSystemLockScreen(
    context: Context,
    settings: LockScreenSettings,
  ): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val metrics = context.resources.displayMetrics
      val width = metrics.widthPixels.coerceIn(720, 1080)
      val height = metrics.heightPixels.coerceIn(1280, 2400)

      val bg = getOrCreateBackground(context, width, height, settings)
      val frame = bg.copy(Bitmap.Config.ARGB_8888, true)
      val canvas = Canvas(frame)

      drawReferenceStyleSkyWidgets(context, canvas, width, height, settings)

      val wm = WallpaperManager.getInstance(context)
      wm.setBitmap(frame, null, true, WallpaperManager.FLAG_LOCK)
      frame.recycle()
    }
  }

  private fun getOrCreateBackground(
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
    synchronized(cacheLock) {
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

        // Smooth top-sky readability scrim so clock and sky widgets stay crisp
        val skyScrim = Paint().apply {
          shader = LinearGradient(
            0f,
            0f,
            0f,
            height * 0.50f,
            intArrayOf("#66041838".toColorInt(), "#3807234B".toColorInt(), "#00000000".toColorInt()),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP,
          )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height * 0.50f, skyScrim)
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

  private fun drawReferenceStyleSkyWidgets(
    context: Context,
    canvas: Canvas,
    width: Int,
    height: Int,
    settings: LockScreenSettings,
  ) {
    val isLight = settings.themeStyle.isLightSurface
    val primaryColor = if (isLight) "#1A251F".toColorInt() else "#FFFFFF".toColorInt()
    val secondaryColor = if (isLight) "#44544C".toColorInt() else "#E9F1FB".toColorInt()
    val accentColor = when {
      isLight -> "#1B644A".toColorInt()
      settings.themeStyle == LockThemeStyle.MOSQUE_TWILIGHT ||
        settings.themeStyle == LockThemeStyle.BURSA_ULU_CAMII ||
        settings.themeStyle == LockThemeStyle.MEDINA_EMERALD ||
        settings.themeStyle == LockThemeStyle.KAABA_OBSIDIAN -> "#FFFFFF".toColorInt()
      settings.themeStyle == LockThemeStyle.FAJR_DAWN -> "#A8EAE0".toColorInt()
      else -> "#F7E3A3".toColorInt()
    }
    val shadowColor = if (isLight) "#00000000".toColorInt() else "#8A030B1A".toColorInt()

    val amiriTypeface = ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
    val jakartaTypeface = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF

    val verse = VerseRepository.findById(settings.currentVerseId)
    val now = Calendar.getInstance()
    val schedule = PrayerTimeCalculator.calculate(settings.selectedCity, now)
    val showAyetColumn = settings.widgets.any { it.type == LockWidgetType.AYET_CARD && it.enabled }
    val showPrayerColumn = settings.widgets.any { it.type == LockWidgetType.PRAYER_TIMES && it.enabled }

    // Positioned directly beneath the Android system lock screen clock, in the open sky zone
    val topY = height * 0.255f
    val marginH = width * 0.095f
    val contentW = width - marginH * 2f
    val columnGap = width * 0.055f

    val leftWidth = if (showPrayerColumn) {
      (contentW * 0.54f).toInt()
    } else {
      contentW.toInt()
    }

    val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = accentColor
      typeface = Typeface.create(jakartaTypeface, Typeface.BOLD)
      textSize = width * 0.041f
      setShadowLayer(6f, 0f, 2f, shadowColor)
    }

    val mealPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = primaryColor
      typeface = Typeface.create(jakartaTypeface, Typeface.BOLD)
      textSize = width * 0.032f
      setShadowLayer(6f, 0f, 2f, shadowColor)
    }

    val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = secondaryColor
      typeface = amiriTypeface
      textSize = width * 0.042f
      setShadowLayer(6f, 0f, 2f, shadowColor)
    }

    if (showAyetColumn) {
      var leftCursorY = topY
      if (settings.showSurahBadge) {
        val ref = "${verse.surahName} ${verse.surahNumber}:${verse.ayahNumber}"
        canvas.drawText(ref, marginH, leftCursorY + titlePaint.textSize, titlePaint)
        leftCursorY += titlePaint.textSize * 1.45f
      }

      if (settings.showTurkishMeal) {
        val mealLayout = StaticLayout.Builder.obtain(
          verse.turkish,
          0,
          verse.turkish.length,
          mealPaint,
          leftWidth.coerceAtLeast(180),
        )
          .setAlignment(Layout.Alignment.ALIGN_NORMAL)
          .setLineSpacing(0f, 1.15f)
          .setMaxLines(5)
          .build()

        canvas.save()
        canvas.translate(marginH, leftCursorY)
        mealLayout.draw(canvas)
        canvas.restore()
        leftCursorY += mealLayout.height + width * 0.018f
      }

      if (settings.showArabicText) {
        val arabicLayout = StaticLayout.Builder.obtain(
          verse.arabic,
          0,
          verse.arabic.length,
          arabicPaint,
          leftWidth.coerceAtLeast(180),
        )
          .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
          .setLineSpacing(0f, 1.25f)
          .setMaxLines(3)
          .build()

        canvas.save()
        canvas.translate(marginH, leftCursorY)
        arabicLayout.draw(canvas)
        canvas.restore()
      }
    }

    // Right Column: Upcoming 2 prayer times + bold countdown (matching reference layout)
    if (showPrayerColumn) {
      val rightX = marginH + leftWidth + columnGap
      var rightCursorY = topY

      val nextIdx = schedule.entries.indexOfFirst { it.nameTr == schedule.nextPrayer.nameTr }
        .takeIf { it >= 0 } ?: 0
      val firstPrayer = schedule.entries[nextIdx]
      val secondPrayer = schedule.entries[(nextIdx + 1) % schedule.entries.size]

      val prayerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = secondaryColor
        typeface = Typeface.create(jakartaTypeface, Typeface.BOLD)
        textSize = width * 0.033f
        setShadowLayer(6f, 0f, 2f, shadowColor)
      }

      val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = secondaryColor
        style = Paint.Style.STROKE
        strokeWidth = width * 0.0032f
        setShadowLayer(6f, 0f, 2f, shadowColor)
      }

      val iconSize = width * 0.032f
      val textStartX = rightX + iconSize + width * 0.018f

      // Row 1: Next prayer with sun/horizon symbol
      val row1CenterY = rightCursorY + prayerPaint.textSize * 0.68f
      drawSunHorizonGlyph(canvas, rightX + iconSize / 2f, row1CenterY, iconSize * 0.45f, iconPaint)
      canvas.drawText(
        "${firstPrayer.nameTr} ${firstPrayer.formattedTime}",
        textStartX,
        rightCursorY + prayerPaint.textSize,
        prayerPaint,
      )
      rightCursorY += prayerPaint.textSize * 1.55f

      // Row 2: Following prayer with crescent symbol
      val row2CenterY = rightCursorY + prayerPaint.textSize * 0.68f
      drawCrescentGlyph(canvas, rightX + iconSize / 2f, row2CenterY, iconSize * 0.42f, iconPaint)
      canvas.drawText(
        "${secondPrayer.nameTr} ${secondPrayer.formattedTime}",
        textStartX,
        rightCursorY + prayerPaint.textSize,
        prayerPaint,
      )
      rightCursorY += prayerPaint.textSize * 1.45f

      // Row 3: Bold remaining countdown (e.g. "01:42" or "51 dk")
      val countdownPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = primaryColor
        typeface = Typeface.create(jakartaTypeface, Typeface.BOLD)
        textSize = width * 0.056f
        setShadowLayer(8f, 0f, 3f, shadowColor)
      }
      val remH = schedule.remainingMinutes / 60
      val remM = schedule.remainingMinutes % 60
      val remText = String.format("%02d:%02d", remH, remM)
      canvas.drawText(remText, rightX, rightCursorY + countdownPaint.textSize, countdownPaint)
    }
  }

  private fun drawSunHorizonGlyph(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    paint: Paint,
  ) {
    canvas.drawCircle(cx, cy, r * 0.55f, paint)
    canvas.drawLine(cx - r, cy + r * 0.72f, cx + r, cy + r * 0.72f, paint)
    canvas.drawLine(cx, cy - r * 1.05f, cx, cy - r * 0.75f, paint)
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
