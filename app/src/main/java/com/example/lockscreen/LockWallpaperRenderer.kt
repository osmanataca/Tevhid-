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
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LockWallpaperRenderer {

  suspend fun applyToSystemLockScreen(
    context: Context,
    settings: LockScreenSettings,
  ): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val metrics = context.resources.displayMetrics
      val width = metrics.widthPixels.coerceIn(720, 1440)
      val height = metrics.heightPixels.coerceIn(1280, 3200)

      val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)

      drawBackground(context, canvas, width, height, settings)
      drawVerseCardAndWidgets(context, canvas, width, height, settings)

      val wm = WallpaperManager.getInstance(context)
      wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
      bitmap.recycle()
    }
  }

  private fun drawBackground(
    context: Context,
    canvas: Canvas,
    width: Int,
    height: Int,
    settings: LockScreenSettings,
  ) {
    if (settings.themeStyle == LockThemeStyle.CUSTOM_PHOTO && settings.customWallpaperUri != null) {
      val photo = loadBitmapFromUri(context, settings.customWallpaperUri)
      if (photo != null) {
        val scale = maxOf(width.toFloat() / photo.width, height.toFloat() / photo.height)
        val scaledW = (photo.width * scale).toInt()
        val scaledH = (photo.height * scale).toInt()
        val left = (width - scaledW) / 2
        val top = (height - scaledH) / 2
        canvas.drawBitmap(photo, null, Rect(left, top, left + scaledW, top + scaledH), null)
        photo.recycle()

        val dimPaint = Paint().apply {
          color = android.graphics.Color.argb((settings.wallpaperDimAlpha * 255).toInt(), 0, 0, 0)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), dimPaint)
        return
      }
    }

    val (topColor, midColor, bottomColor, ornamentHex) = when (settings.themeStyle) {
      LockThemeStyle.MEDINA_EMERALD -> Quad("#0E3227", "#071B15", "#040E0B", "#22E7C46D")
      LockThemeStyle.KAABA_OBSIDIAN -> Quad("#1A171C", "#0C0B0E", "#050506", "#22F0C665")
      LockThemeStyle.FAJR_DAWN -> Quad("#10243C", "#193C4D", "#09131E", "#228BE0D2")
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

    // Geometric Rub al-Hizb ornament centered in upper-middle area
    val ornamentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = ornamentHex.toColorInt()
      style = Paint.Style.STROKE
      strokeWidth = width * 0.003f
    }
    val cx = width / 2f
    val cy = height * 0.38f
    val r = width * 0.28f
    canvas.drawCircle(cx, cy, r * 0.9f, ornamentPaint)
    canvas.save()
    canvas.drawRect(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f, ornamentPaint)
    canvas.rotate(45f, cx, cy)
    canvas.drawRect(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f, ornamentPaint)
    canvas.restore()
  }

  private fun drawVerseCardAndWidgets(
    context: Context,
    canvas: Canvas,
    width: Int,
    height: Int,
    settings: LockScreenSettings,
  ) {
    val isLight = settings.themeStyle.isLightSurface
    val primaryColor = if (isLight) "#1A251F".toColorInt() else "#F6F2E9".toColorInt()
    val secondaryColor = if (isLight) "#4F5D55".toColorInt() else "#BDD0C7".toColorInt()
    val accentColor = when (settings.themeStyle) {
      LockThemeStyle.FAJR_DAWN -> "#8BE0D2".toColorInt()
      LockThemeStyle.ANDALUS_PARCHMENT -> "#1B644A".toColorInt()
      else -> "#E7C46D".toColorInt()
    }
    val cardBgColor = if (isLight) "#B8FFFBF2".toColorInt() else "#4D0E241C".toColorInt()
    val cardBorderColor = if (isLight) "#551B644A".toColorInt() else "#66E7C46D".toColorInt()

    val amiriTypeface = ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
    val jakartaTypeface = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF

    val verse = VerseRepository.findById(settings.currentVerseId)
    val hijri = PrayerTimeCalculator.hijriDateFormatted()
    val schedule = PrayerTimeCalculator.calculate(settings.selectedCity)

    val marginH = width * 0.08f
    val cardWidth = (width - marginH * 2).toInt()
    val innerPad = width * 0.055f
    val textWidth = (cardWidth - innerPad * 2).toInt().coerceAtLeast(200)

    val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = accentColor
      typeface = Typeface.create(jakartaTypeface, Typeface.BOLD)
      textSize = width * 0.030f
    }
    val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = accentColor
      typeface = amiriTypeface
      textSize = width * 0.054f
    }
    val turkishPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = primaryColor
      typeface = jakartaTypeface
      textSize = width * 0.038f
    }
    val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = secondaryColor
      typeface = jakartaTypeface
      textSize = width * 0.029f
    }

    val arabicLayout = if (settings.showArabicText) {
      StaticLayout.Builder.obtain(verse.arabic, 0, verse.arabic.length, arabicPaint, textWidth)
        .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
        .setLineSpacing(0f, 1.35f)
        .build()
    } else {
      null
    }

    val mealText = "“${verse.turkish}”"
    val turkishLayout = if (settings.showTurkishMeal) {
      StaticLayout.Builder.obtain(mealText, 0, mealText.length, turkishPaint, textWidth)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setLineSpacing(0f, 1.25f)
        .build()
    } else {
      null
    }

    val showHijri = settings.widgets.any { it.type == com.example.model.LockWidgetType.HIJRI_DATE && it.enabled }
    val showPrayer = settings.widgets.any { it.type == com.example.model.LockWidgetType.PRAYER_TIMES && it.enabled }
    val footerParts = buildList {
      if (showHijri) add(hijri)
      if (showPrayer) add("${schedule.nextPrayer.nameTr} ${schedule.nextPrayer.formattedTime}")
    }

    var contentHeight = innerPad * 2
    if (settings.showSurahBadge) contentHeight += badgePaint.textSize * 2.0f
    if (arabicLayout != null) contentHeight += arabicLayout.height + width * 0.03f
    if (turkishLayout != null) contentHeight += turkishLayout.height + width * 0.02f
    if (footerParts.isNotEmpty()) contentHeight += metaPaint.textSize * 2.2f

    // Position Ayet card directly beneath the phone's system clock & notification icons
    val cardTop = (height * 0.335f).coerceAtMost(height - contentHeight - height * 0.14f)
    val cardBottom = cardTop + contentHeight
    val cornerRadius = width * 0.045f

    val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBgColor }
    val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = cardBorderColor
      style = Paint.Style.STROKE
      strokeWidth = width * 0.0022f
    }
    canvas.drawRoundRect(marginH, cardTop, width - marginH, cardBottom, cornerRadius, cornerRadius, cardFill)
    canvas.drawRoundRect(marginH, cardTop, width - marginH, cardBottom, cornerRadius, cornerRadius, cardStroke)

    var cursorY = cardTop + innerPad
    val textLeft = marginH + innerPad

    if (settings.showSurahBadge) {
      val badge = verse.reference.uppercase()
      canvas.drawText(badge, textLeft, cursorY + badgePaint.textSize, badgePaint)
      cursorY += badgePaint.textSize * 2.0f
    }

    if (arabicLayout != null) {
      canvas.save()
      canvas.translate(textLeft, cursorY)
      arabicLayout.draw(canvas)
      canvas.restore()
      cursorY += arabicLayout.height + width * 0.03f
    }

    if (turkishLayout != null) {
      canvas.save()
      canvas.translate(textLeft, cursorY)
      turkishLayout.draw(canvas)
      canvas.restore()
      cursorY += turkishLayout.height + width * 0.02f
    }

    if (footerParts.isNotEmpty()) {
      canvas.drawText(footerParts.joinToString("  •  "), textLeft, cursorY + metaPaint.textSize, metaPaint)
    }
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
