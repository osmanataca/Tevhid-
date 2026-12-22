package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DailyPrayerSchedule
import com.example.data.PrayerTimeCalculator
import com.example.data.VerseRepository
import com.example.model.ClockFontStyle
import com.example.model.LockScreenSettings
import com.example.model.LockThemeStyle
import com.example.model.LockWidgetConfig
import com.example.model.LockWidgetType
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class LockPalette(
  val gradientColors: List<Color>,
  val primaryText: Color,
  val secondaryText: Color,
  val accentColor: Color,
  val cardBg: Color,
  val cardBorder: Color,
  val ornamentColor: Color,
)

fun paletteForTheme(style: LockThemeStyle): LockPalette = when (style) {
  LockThemeStyle.MOSQUE_TWILIGHT -> LockPalette(
    gradientColors = listOf(Color(0xFF0A4798), Color(0xFF1D62AD), Color(0xFF163259)),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFFE9F1FB),
    accentColor = Color(0xFFFFFFFF),
    cardBg = Color(0x36061D42),
    cardBorder = Color(0x45FFFFFF),
    ornamentColor = Color(0x1EFFFFFF),
  )
  LockThemeStyle.BURSA_ULU_CAMII -> LockPalette(
    gradientColors = listOf(Color(0xFF0B3769), Color(0xFF164A84), Color(0xFF192638)),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFFEBF2FA),
    accentColor = Color(0xFFFFFFFF),
    cardBg = Color(0x36081D3B),
    cardBorder = Color(0x45FFFFFF),
    ornamentColor = Color(0x1EFFFFFF),
  )
  LockThemeStyle.MEDINA_EMERALD -> LockPalette(
    gradientColors = listOf(Color(0xFF0E396D), Color(0xFF0D2E42), Color(0xFF071B15)),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFFE9F4EE),
    accentColor = Color(0xFFFFFFFF),
    cardBg = Color(0x3314382C),
    cardBorder = Color(0x4DFFFFFF),
    ornamentColor = Color(0x1EE7C46D),
  )
  LockThemeStyle.KAABA_OBSIDIAN -> LockPalette(
    gradientColors = listOf(Color(0xFF091D3C), Color(0xFF121824), Color(0xFF050506)),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFFF3EFE6),
    accentColor = Color(0xFFFFFFFF),
    cardBg = Color(0x38201D24),
    cardBorder = Color(0x52FFFFFF),
    ornamentColor = Color(0x1CF0C665),
  )
  LockThemeStyle.FAJR_DAWN -> LockPalette(
    gradientColors = listOf(Color(0xFF10243C), Color(0xFF193C4D), Color(0xFF09131E)),
    primaryText = Color(0xFFF2F6FA),
    secondaryText = Color(0xFFB5CBD9),
    accentColor = Color(0xFF8BE0D2),
    cardBg = Color(0x33163042),
    cardBorder = Color(0x478BE0D2),
    ornamentColor = Color(0x1A8BE0D2),
  )
  LockThemeStyle.ANDALUS_PARCHMENT -> LockPalette(
    gradientColors = listOf(Color(0xFFF9F3E6), Color(0xFFEDE2CC), Color(0xFFE4D5B8)),
    primaryText = Color(0xFF1A251F),
    secondaryText = Color(0xFF4F5D55),
    accentColor = Color(0xFF1B644A),
    cardBg = Color(0xA6FFFBF2),
    cardBorder = Color(0x451B644A),
    ornamentColor = Color(0x141B644A),
  )
  LockThemeStyle.CUSTOM_PHOTO -> LockPalette(
    gradientColors = listOf(Color(0xFF0A1613), Color(0xFF080E0D)),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFFD9DFDC),
    accentColor = Color(0xFFF2CF77),
    cardBg = Color(0x52091210),
    cardBorder = Color(0x55F2CF77),
    ornamentColor = Color(0x18FFFFFF),
  )
}

@Composable
fun TevhidLockScreenSurface(
  settings: LockScreenSettings,
  isInteractiveLockMode: Boolean,
  onNextVerse: () -> Unit,
  onToggleFavorite: (Int) -> Unit,
  onIncrementZikir: () -> Unit,
  onResetZikir: () -> Unit,
  onUnlock: () -> Unit,
  verseChangeTick: Int = 0,
  onOpenCustomize: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()
  val density = LocalDensity.current

  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(5_000L)
    }
  }

  val palette = remember(settings.themeStyle) { paletteForTheme(settings.themeStyle) }
  val verse = remember(settings.currentVerseId) { VerseRepository.findById(settings.currentVerseId) }
  val calendar = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
  val prayerSchedule = remember(settings.selectedCity, nowMillis / 60_000L) {
    PrayerTimeCalculator.calculate(settings.selectedCity, calendar)
  }
  val timeFormatted = remember(nowMillis) {
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
  }
  val lockDateHeader = remember(nowMillis / 60_000L) {
    SimpleDateFormat("d MMMM EEEE", Locale("tr", "TR")).format(Date(nowMillis))
  }
  val hijriDate = remember(nowMillis / 86_400_000L) {
    PrayerTimeCalculator.hijriDateFormatted(calendar)
  }
  val gregorianDate = remember(nowMillis / 86_400_000L) {
    PrayerTimeCalculator.gregorianDateFormatted(calendar)
  }
  val esmaToday = remember(nowMillis / 86_400_000L) {
    VerseRepository.esmaForDay(nowMillis / 86_400_000L)
  }

  val textShadow = remember(settings.themeStyle) {
    if (settings.themeStyle.isLightSurface) {
      null
    } else {
      Shadow(
        color = Color(0x88030A18),
        offset = Offset(0f, 3f),
        blurRadius = 10f,
      )
    }
  }

  val dragOffsetY = remember { Animatable(0f) }
  val unlockThresholdPx = with(density) { 125.dp.toPx() }
  val fadeProgress = (1f - (-dragOffsetY.value / (unlockThresholdPx * 1.4f))).coerceIn(0.25f, 1f)

  val draggableState = rememberDraggableState { delta ->
    if (isInteractiveLockMode) {
      scope.launch {
        val next = (dragOffsetY.value + delta).coerceAtMost(24f)
        dragOffsetY.snapTo(next)
      }
    }
  }

  val baseModifier = modifier
    .fillMaxSize()
    .then(
      if (isInteractiveLockMode) {
        Modifier.draggable(
          state = draggableState,
          orientation = Orientation.Vertical,
          onDragStopped = {
            if (-dragOffsetY.value >= unlockThresholdPx) {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              dragOffsetY.animateTo(-unlockThresholdPx * 2.2f, tween(180))
              onUnlock()
            } else {
              dragOffsetY.animateTo(0f, spring())
            }
          },
        )
      } else {
        Modifier
      }
    )

  val enabledWidgets = remember(settings.widgets) {
    settings.widgets.filter { it.enabled }.sortedBy { it.order }
  }
  val showAyet = enabledWidgets.any { it.type == LockWidgetType.AYET_CARD }
  val showPrayer = enabledWidgets.any { it.type == LockWidgetType.PRAYER_TIMES }
  val extraWidgets = remember(enabledWidgets) {
    enabledWidgets.filter {
      it.type != LockWidgetType.AYET_CARD && it.type != LockWidgetType.PRAYER_TIMES
    }
  }

  Box(modifier = baseModifier) {
    LockBackgroundLayer(settings = settings, palette = palette)

    Column(
      modifier = Modifier
        .fillMaxSize()
        .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
        .alpha(fadeProgress)
        .then(
          if (isInteractiveLockMode) {
            Modifier
              .windowInsetsPadding(WindowInsets.statusBars)
              .windowInsetsPadding(WindowInsets.navigationBars)
          } else {
            Modifier
          }
        )
        .padding(horizontal = if (isInteractiveLockMode) 26.dp else 22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (isInteractiveLockMode && onOpenCustomize != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = palette.cardBg,
            shape = RoundedCornerShape(50),
            border = androidx.compose.foundation.BorderStroke(0.7.dp, palette.cardBorder),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = palette.accentColor,
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = "TEVHİD",
                color = palette.accentColor,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.4.sp,
              )
            }
          }

          IconButton(
            onClick = onOpenCustomize,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("lock_customize_shortcut"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Tune,
              contentDescription = "Widget ve Tema Özelleştir",
              tint = palette.secondaryText,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      } else {
        Spacer(modifier = Modifier.height(if (isInteractiveLockMode) 44.dp else 24.dp))
      }

      // System-style Date + Bold Clock Header
      Text(
        text = lockDateHeader,
        style = TextStyle(
          fontFamily = PlusJakartaFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = if (isInteractiveLockMode) 16.sp else 11.5.sp,
          color = palette.primaryText,
          shadow = textShadow,
        ),
        textAlign = TextAlign.Center,
      )

      LockClockHeader(
        timeFormatted = timeFormatted,
        clockFontStyle = settings.clockFontStyle,
        scale = settings.clockSizeScale * (if (isInteractiveLockMode) 1f else 0.70f),
        textColor = palette.primaryText,
        shadow = textShadow,
      )

      Spacer(modifier = Modifier.height(if (isInteractiveLockMode) 8.dp else 2.dp))

      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(if (isInteractiveLockMode) 12.dp else 8.dp),
      ) {
        if (showAyet || showPrayer) {
          SkyTwoColumnWidgetRow(
            showAyet = showAyet,
            showPrayer = showPrayer,
            settings = settings,
            palette = palette,
            verse = verse,
            prayerSchedule = prayerSchedule,
            textShadow = textShadow,
            isPreview = !isInteractiveLockMode,
            verseChangeTick = verseChangeTick,
            onNextVerse = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onNextVerse()
            },
          )
        }

        extraWidgets.forEach { widgetConfig ->
          LockScreenWidgetRenderer(
            config = widgetConfig,
            settings = settings,
            palette = palette,
            hijriDate = hijriDate,
            gregorianDate = gregorianDate,
            esmaName = esmaToday,
            isPreview = !isInteractiveLockMode,
            onIncrementZikir = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onIncrementZikir()
            },
            onResetZikir = onResetZikir,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
      }

      if (isInteractiveLockMode) {
        SwipeUpUnlockFooter(
          palette = palette,
          isInteractiveLockMode = true,
          onUnlockClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onUnlock()
          },
        )
      }
    }
  }
}

@Composable
private fun SkyTwoColumnWidgetRow(
  showAyet: Boolean,
  showPrayer: Boolean,
  settings: LockScreenSettings,
  palette: LockPalette,
  verse: com.example.model.Verse,
  prayerSchedule: DailyPrayerSchedule,
  textShadow: Shadow?,
  isPreview: Boolean,
  verseChangeTick: Int,
  onNextVerse: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = if (isPreview) 6.dp else 8.dp),
    horizontalArrangement = Arrangement.spacedBy(if (isPreview) 10.dp else 14.dp),
    verticalAlignment = Alignment.Top,
  ) {
    if (showAyet) {
      AnimatedVerseSwitcher(
        verse = verse,
        transitionStyle = settings.verseTransitionStyle,
        tick = verseChangeTick,
        modifier = Modifier
          .weight(1.18f)
          .clip(RoundedCornerShape(10.dp))
          .clickable { onNextVerse() }
          .padding(vertical = 2.dp)
          .testTag("lock_verse_sky_block"),
      ) { displayedVerse ->
        Column(modifier = Modifier.fillMaxWidth()) {
          if (settings.showSurahBadge) {
            Text(
              text = "${displayedVerse.surahName} ${displayedVerse.surahNumber}:${displayedVerse.ayahNumber}",
              style = TextStyle(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isPreview) 10.5.sp else 13.5.sp,
                color = palette.accentColor,
                shadow = textShadow,
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(if (isPreview) 1.dp else 3.dp))
          }

          if (settings.showTurkishMeal) {
            Text(
              text = displayedVerse.turkish,
              style = TextStyle(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (isPreview) 8.5.sp else 12.sp,
                lineHeight = if (isPreview) 11.5.sp else 16.sp,
                color = palette.primaryText,
                shadow = textShadow,
              ),
              maxLines = 5,
              overflow = TextOverflow.Ellipsis,
            )
          }

          if (settings.showArabicText) {
            Spacer(modifier = Modifier.height(if (isPreview) 3.dp else 5.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
              Text(
                text = displayedVerse.arabic,
                style = TextStyle(
                  fontFamily = AmiriFontFamily,
                  fontSize = if (isPreview) 12.sp else 16.sp,
                  lineHeight = if (isPreview) 18.sp else 24.sp,
                  color = palette.secondaryText,
                  shadow = textShadow,
                ),
                textAlign = TextAlign.Right,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }
      }
    }

    if (showPrayer) {
      val nextIdx = remember(prayerSchedule) {
        prayerSchedule.entries.indexOfFirst { it.nameTr == prayerSchedule.nextPrayer.nameTr }
          .takeIf { it >= 0 } ?: 0
      }
      val firstPrayer = prayerSchedule.entries[nextIdx]
      val secondPrayer = prayerSchedule.entries[(nextIdx + 1) % prayerSchedule.entries.size]
      val remH = prayerSchedule.remainingMinutes / 60
      val remM = prayerSchedule.remainingMinutes % 60
      val countdown = remember(remH, remM) {
        String.format(Locale.getDefault(), "%02d:%02d", remH, remM)
      }

      Column(
        modifier = Modifier.weight(0.92f),
        horizontalAlignment = Alignment.Start,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.WbTwilight,
            contentDescription = null,
            tint = palette.secondaryText,
            modifier = Modifier.size(if (isPreview) 12.dp else 15.dp),
          )
          Spacer(modifier = Modifier.width(if (isPreview) 4.dp else 6.dp))
          Text(
            text = "${firstPrayer.nameTr} ${firstPrayer.formattedTime}",
            style = TextStyle(
              fontFamily = PlusJakartaFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = if (isPreview) 9.5.sp else 12.5.sp,
              color = palette.secondaryText,
              shadow = textShadow,
            ),
            maxLines = 1,
          )
        }

        Spacer(modifier = Modifier.height(if (isPreview) 3.dp else 5.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.NightsStay,
            contentDescription = null,
            tint = palette.secondaryText,
            modifier = Modifier.size(if (isPreview) 12.dp else 15.dp),
          )
          Spacer(modifier = Modifier.width(if (isPreview) 4.dp else 6.dp))
          Text(
            text = "${secondPrayer.nameTr} ${secondPrayer.formattedTime}",
            style = TextStyle(
              fontFamily = PlusJakartaFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = if (isPreview) 9.5.sp else 12.5.sp,
              color = palette.secondaryText,
              shadow = textShadow,
            ),
            maxLines = 1,
          )
        }

        Spacer(modifier = Modifier.height(if (isPreview) 3.dp else 5.dp))

        Text(
          text = countdown,
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (isPreview) 15.sp else 20.sp,
            color = palette.primaryText,
            shadow = textShadow,
          ),
        )
      }
    }
  }
}

@Composable
private fun LockBackgroundLayer(
  settings: LockScreenSettings,
  palette: LockPalette,
) {
  val mosqueDrawableRes = when (settings.themeStyle) {
    LockThemeStyle.MOSQUE_TWILIGHT -> R.drawable.lock_mosque_dusk
    LockThemeStyle.BURSA_ULU_CAMII -> R.drawable.img_bursa_ulu_camii
    LockThemeStyle.MEDINA_EMERALD -> R.drawable.img_medine_mescid
    LockThemeStyle.KAABA_OBSIDIAN -> R.drawable.img_mekke_kabe
    else -> null
  }

  Box(modifier = Modifier.fillMaxSize()) {
    if (mosqueDrawableRes != null) {
      Image(
        painter = painterResource(id = mosqueDrawableRes),
        contentDescription = settings.themeStyle.titleTr,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              0f to Color(0x66041838),
              0.38f to Color(0x2807234B),
              0.56f to Color.Transparent,
            )
          )
      )
    } else if (settings.themeStyle == LockThemeStyle.CUSTOM_PHOTO && settings.customWallpaperUri != null) {
      AsyncImage(
        model = settings.customWallpaperUri,
        contentDescription = "Özel kilit ekranı duvar kağıdı",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = settings.wallpaperDimAlpha))
      )
    } else {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Brush.verticalGradient(palette.gradientColors))
      )
      // Subtle Sacred Geometric Rub al-Hizb Watermark
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height * 0.28f
        val radius = size.minDimension * 0.44f

        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(palette.ornamentColor, Color.Transparent),
            center = Offset(cx, cy),
            radius = radius * 1.4f,
          ),
          radius = radius * 1.4f,
          center = Offset(cx, cy),
        )

        rotate(degrees = 0f, pivot = Offset(cx, cy)) {
          drawRect(
            color = palette.ornamentColor,
            topLeft = Offset(cx - radius * 0.55f, cy - radius * 0.55f),
            size = androidx.compose.ui.geometry.Size(radius * 1.1f, radius * 1.1f),
            style = Stroke(width = 1.5.dp.toPx()),
          )
        }
        rotate(degrees = 45f, pivot = Offset(cx, cy)) {
          drawRect(
            color = palette.ornamentColor,
            topLeft = Offset(cx - radius * 0.55f, cy - radius * 0.55f),
            size = androidx.compose.ui.geometry.Size(radius * 1.1f, radius * 1.1f),
            style = Stroke(width = 1.5.dp.toPx()),
          )
        }
        drawCircle(
          color = palette.ornamentColor,
          radius = radius * 0.85f,
          center = Offset(cx, cy),
          style = Stroke(width = 1.dp.toPx()),
        )
      }
    }
  }
}

@Composable
private fun LockClockHeader(
  timeFormatted: String,
  clockFontStyle: ClockFontStyle,
  scale: Float,
  textColor: Color,
  shadow: Shadow?,
) {
  val fontFamily = when (clockFontStyle) {
    ClockFontStyle.EDITORIAL_SERIF -> PlayfairFontFamily
    ClockFontStyle.MODERN_SANS -> PlusJakartaFontFamily
    ClockFontStyle.TABULAR_MONO -> JetBrainsMonoFontFamily
    ClockFontStyle.CALLIGRAPHIC_AMIRI -> AmiriFontFamily
  }
  val fontWeight = when (clockFontStyle) {
    ClockFontStyle.MODERN_SANS -> FontWeight.Bold
    ClockFontStyle.TABULAR_MONO -> FontWeight.Medium
    else -> FontWeight.Normal
  }

  Text(
    text = timeFormatted,
    style = TextStyle(
      fontFamily = fontFamily,
      fontWeight = fontWeight,
      fontSize = (70f * scale).sp,
      letterSpacing = if (clockFontStyle == ClockFontStyle.TABULAR_MONO) 2.sp else (-1.5).sp,
      color = textColor,
      shadow = shadow,
    ),
    textAlign = TextAlign.Center,
  )
}

@Composable
private fun LockScreenWidgetRenderer(
  config: LockWidgetConfig,
  settings: LockScreenSettings,
  palette: LockPalette,
  hijriDate: String,
  gregorianDate: String,
  esmaName: com.example.model.EsmaName,
  isPreview: Boolean,
  onIncrementZikir: () -> Unit,
  onResetZikir: () -> Unit,
) {
  val cardModifier = Modifier
    .fillMaxWidth()
    .clip(RoundedCornerShape(if (isPreview) 14.dp else 20.dp))
    .background(palette.cardBg)
    .border(
      width = 0.8.dp,
      color = palette.cardBorder,
      shape = RoundedCornerShape(if (isPreview) 14.dp else 20.dp),
    )

  when (config.type) {
    LockWidgetType.AYET_CARD,
    LockWidgetType.PRAYER_TIMES -> Unit

    LockWidgetType.HIJRI_DATE -> {
      Row(
        modifier = cardModifier.padding(
          horizontal = if (isPreview) 10.dp else 14.dp,
          vertical = if (config.compact) 8.dp else 12.dp,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.CalendarMonth,
            contentDescription = null,
            tint = palette.accentColor,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = hijriDate,
            color = palette.primaryText,
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isPreview) 10.sp else 12.sp,
          )
        }
        if (!config.compact) {
          Text(
            text = gregorianDate,
            color = palette.secondaryText,
            fontFamily = PlusJakartaFontFamily,
            fontSize = if (isPreview) 9.sp else 11.sp,
          )
        }
      }
    }

    LockWidgetType.ZIKIRMATIK -> {
      val phrase = LockScreenSettings.zikirPhrases.getOrElse(settings.zikirPhraseIndex) { "Sübhanallah" }
      val progress = (settings.zikirCount.toFloat() / settings.zikirTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
      Column(
        modifier = cardModifier
          .clickable { onIncrementZikir() }
          .padding(if (isPreview) 10.dp else 14.dp)
          .testTag("lock_zikirmatik_widget"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.TouchApp,
              contentDescription = null,
              tint = palette.accentColor,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = phrase,
              color = palette.primaryText,
              fontFamily = PlusJakartaFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = if (isPreview) 10.sp else 13.sp,
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "${settings.zikirCount} / ${settings.zikirTarget}",
              color = palette.accentColor,
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = if (isPreview) 10.sp else 13.sp,
            )
            if (!config.compact) {
              Spacer(modifier = Modifier.width(6.dp))
              IconButton(
                onClick = onResetZikir,
                modifier = Modifier.size(28.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.RestartAlt,
                  contentDescription = "Zikri Sıfırla",
                  tint = palette.secondaryText,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(50)),
          color = palette.accentColor,
          trackColor = palette.primaryText.copy(alpha = 0.14f),
        )
      }
    }

    LockWidgetType.ESMA_UL_HUSNA -> {
      Row(
        modifier = cardModifier.padding(if (isPreview) 10.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = esmaName.turkish,
            color = palette.accentColor,
            fontFamily = PlayfairFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isPreview) 12.sp else 15.sp,
          )
          if (!config.compact) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = esmaName.meaning,
              color = palette.secondaryText,
              fontFamily = PlusJakartaFontFamily,
              fontSize = if (isPreview) 10.sp else 12.sp,
            )
          }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = esmaName.arabic,
          color = palette.primaryText,
          fontFamily = AmiriFontFamily,
          fontSize = if (isPreview) 18.sp else 22.sp,
        )
      }
    }

    LockWidgetType.DAILY_NIYET -> {
      Row(
        modifier = cardModifier.padding(if (isPreview) 10.dp else 14.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Icon(
          imageVector = Icons.Outlined.EditNote,
          contentDescription = null,
          tint = palette.accentColor,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "GÜNÜN NİYETİ",
            color = palette.accentColor,
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            letterSpacing = 1.sp,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = settings.dailyNiyetText.ifBlank { "Hayırlı ve bereketli bir gün niyetiyle." },
            color = palette.primaryText,
            fontFamily = PlusJakartaFontFamily,
            fontSize = if (isPreview) 10.sp else 12.sp,
            maxLines = if (config.compact) 2 else 4,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun SwipeUpUnlockFooter(
  palette: LockPalette,
  isInteractiveLockMode: Boolean,
  onUnlockClick: () -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "swipe_chevron")
  val chevronOffset by infinite.animateFloat(
    initialValue = 0f,
    targetValue = -8f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1200),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "chevron_y",
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 6.dp, bottom = if (isInteractiveLockMode) 18.dp else 10.dp)
      .clip(RoundedCornerShape(24.dp))
      .then(
        if (isInteractiveLockMode) {
          Modifier
            .clickable(onClick = onUnlockClick)
            .minimumInteractiveComponentSize()
            .testTag("swipe_unlock_area")
        } else {
          Modifier
        }
      )
      .padding(vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
      imageVector = Icons.Filled.KeyboardArrowUp,
      contentDescription = null,
      tint = palette.accentColor,
      modifier = Modifier
        .size(22.dp)
        .offset(y = chevronOffset.dp),
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = Icons.Outlined.LockOpen,
        contentDescription = null,
        tint = palette.secondaryText,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = stringResource(R.string.swipe_to_unlock),
        color = palette.secondaryText,
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = if (isInteractiveLockMode) 13.sp else 11.sp,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Box(
      modifier = Modifier
        .width(42.dp)
        .height(4.dp)
        .clip(CircleShape)
        .background(palette.primaryText.copy(alpha = 0.35f))
    )
  }
}
