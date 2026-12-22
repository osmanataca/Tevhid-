package com.example.ui.screens

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.OpenableColumns
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AddToHomeScreen
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.EzanPlaybackState
import com.example.data.VerseRepository
import com.example.model.EzanSourceOption
import com.example.model.LockScreenSettings
import com.example.model.LockThemeStyle
import com.example.model.VerseTransitionStyle
import com.example.ui.TevhidViewModel
import com.example.ui.components.AnimatedVerseSwitcher
import com.example.ui.components.TevhidHairlineCard
import com.example.ui.components.TevhidLockScreenSurface
import com.example.ui.components.TevhidSegmentedControl
import com.example.ui.components.TevhidSwitch
import com.example.ui.components.TevhidThinSlider
import com.example.ui.components.resolveEffectiveTransition
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CopperAccent
import com.example.ui.theme.CopperSoftBg
import com.example.ui.theme.DeepSlateInk
import com.example.ui.theme.IznikMidnight
import com.example.ui.theme.IznikSkySoft
import com.example.ui.theme.IznikTeal
import com.example.ui.theme.MutedSlateInk
import com.example.ui.theme.PorcelainHairline
import com.example.ui.theme.RecessedSlate
import com.example.ui.theme.SoftCrimson
import com.example.ui.theme.TileWhite
import com.example.widget.TevhidAppWidgetProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class SystemLockReadiness(
  val hasNotificationPermission: Boolean,
  val ignoringBatteryOptimization: Boolean,
)

private fun readSystemReadiness(context: Context): SystemLockReadiness {
  val hasNotification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.POST_NOTIFICATIONS,
    ) == PackageManager.PERMISSION_GRANTED
  } else {
    true
  }
  val pm = context.getSystemService(PowerManager::class.java)
  return SystemLockReadiness(
    hasNotificationPermission = hasNotification,
    ignoringBatteryOptimization = pm.isIgnoringBatteryOptimizations(context.packageName),
  )
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
  return runCatching {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
      ?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
      }
  }.getOrNull()
}

@Composable
fun DashboardScreen(
  settings: LockScreenSettings,
  viewModel: TevhidViewModel,
  onNavigateToCustomize: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val ezanState by viewModel.ezanState.collectAsStateWithLifecycle()
  val verseTick by viewModel.verseChangeTick.collectAsStateWithLifecycle()

  var readiness by remember { mutableStateOf(readSystemReadiness(context)) }
  val activeVerse = remember(settings.currentVerseId) {
    VerseRepository.findById(settings.currentVerseId)
  }
  val todayLabel = remember {
    SimpleDateFormat("d MMM EEEE", Locale("tr", "TR")).format(Date())
  }
  val activeAnimLabel = remember(settings.verseTransitionStyle, verseTick) {
    resolveEffectiveTransition(settings.verseTransitionStyle, verseTick).shortLabelTr
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        readiness = readSystemReadiness(context)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val notificationLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) {
    readiness = readSystemReadiness(context)
  }

  val mp3PickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      val fileName = queryDisplayName(context, uri)
      viewModel.setCustomEzanMp3(uri, fileName)
      Toast.makeText(context, "Ezan ses dosyası kaydedildi.", Toast.LENGTH_SHORT).show()
    }
  }

  val applyNow = {
    viewModel.applyNowToSystemLockWallpaper { success ->
      Toast.makeText(
        context,
        if (success) "Ayet kilit ekranına uygulandı." else "Kilit ekranı güncellenemedi.",
        Toast.LENGTH_SHORT,
      ).show()
    }
  }

  val triggerNextVerse = {
    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    viewModel.nextVerse()
  }

  val mosqueThemes = remember {
    listOf(
      LockThemeStyle.MOSQUE_TWILIGHT,
      LockThemeStyle.BURSA_ULU_CAMII,
      LockThemeStyle.MEDINA_EMERALD,
      LockThemeStyle.KAABA_OBSIDIAN,
    )
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // 1. Asymmetric Editorial Header
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = IznikMidnight,
          )
          Text(
            text = todayLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSlateInk,
          )
        }

        Surface(
          shape = RoundedCornerShape(50),
          color = TileWhite,
          border = BorderStroke(1.dp, PorcelainHairline),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (settings.autoUpdateSystemLockWallpaper) CopperAccent else MutedSlateInk),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "${VerseRepository.verses.size} Ayet",
              style = MaterialTheme.typography.labelLarge,
              color = IznikMidnight,
            )
          }
        }
      }
    }

    // Active Ezan Status Banner (strictly generic title: "Ezan Okunuyor")
    if (ezanState.isPlaying) {
      item {
        EzanPlayingBanner(
          ezanState = ezanState,
          onVolumeChange = { viewModel.setEzanVolume(it) },
          onStop = { viewModel.stopEzan() },
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp),
        )
      }
    }

    // 2. Editorial Live Ayet Spotlight Card (Huge readable text + Dynamic multi-style animation!)
    item {
      val isFav = activeVerse.id in settings.favoriteVerseIds
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        shape = RoundedCornerShape(24.dp),
        color = IznikMidnight,
        shadowElevation = 2.dp,
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = Color.White.copy(alpha = 0.12f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Filled.AutoAwesome,
                  contentDescription = null,
                  tint = CopperAccent,
                  modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = "CANLI AYET • $activeAnimLabel",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.9f),
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = { viewModel.toggleFavoriteVerse(activeVerse.id) }) {
                Icon(
                  imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                  contentDescription = "Favorile",
                  tint = if (isFav) CopperAccent else Color.White.copy(alpha = 0.72f),
                )
              }
              IconButton(
                onClick = {
                  val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                      Intent.EXTRA_TEXT,
                      "${activeVerse.arabic}\n\n“${activeVerse.turkish}”\n(${activeVerse.reference} — Tevhid)",
                    )
                  }
                  context.startActivity(Intent.createChooser(shareIntent, "Ayeti Paylaş"))
                },
              ) {
                Icon(
                  imageVector = Icons.Outlined.Share,
                  contentDescription = "Ayeti paylaş",
                  tint = Color.White.copy(alpha = 0.72f),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Smooth GPU-accelerated animated verse display
          AnimatedVerseSwitcher(
            verse = activeVerse,
            transitionStyle = settings.verseTransitionStyle,
            tick = verseTick,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 128.dp),
          ) { v ->
            Column(modifier = Modifier.fillMaxWidth()) {
              Text(
                text = v.reference,
                style = MaterialTheme.typography.labelLarge,
                color = CopperAccent,
              )
              Spacer(modifier = Modifier.height(8.dp))
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                  text = v.arabic,
                  fontFamily = AmiriFontFamily,
                  fontSize = 22.sp,
                  lineHeight = 36.sp,
                  color = Color.White,
                  textAlign = TextAlign.Right,
                  maxLines = 3,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.fillMaxWidth(),
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "“${v.turkish}”",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Instant Next Verse Pill Button
          Button(
            onClick = triggerNextVerse,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 50.dp)
              .testTag("preview_next_verse_btn"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = CopperAccent,
              contentColor = Color.White,
            ),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = null,
              modifier = Modifier.size(19.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Anlık Yeni Ayet",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Transition Animation Style Switcher
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            VerseTransitionStyle.entries.forEach { style ->
              val selected = settings.verseTransitionStyle == style
              Surface(
                onClick = {
                  viewModel.setVerseTransitionStyle(style)
                  triggerNextVerse()
                },
                shape = RoundedCornerShape(50),
                color = if (selected) Color.White else Color.White.copy(alpha = 0.10f),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("anim_style_${style.name.lowercase()}"),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                  Text(
                    text = style.shortLabelTr,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) IznikMidnight else Color.White.copy(alpha = 0.85f),
                  )
                }
              }
            }
          }
        }
      }
    }

    // 3. Asymmetric Split Bento Row: Live Lock Preview (left) + Vertical Quick Rail (right)
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
      ) {
        // Left: Frameless tall 9:16 lock preview
        Box(
          modifier = Modifier
            .weight(1.12f)
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(22.dp)),
        ) {
          TevhidLockScreenSurface(
            settings = settings,
            isInteractiveLockMode = false,
            verseChangeTick = verseTick,
            onNextVerse = triggerNextVerse,
            onToggleFavorite = { id -> viewModel.toggleFavoriteVerse(id) },
            onIncrementZikir = { viewModel.incrementZikir() },
            onResetZikir = { viewModel.resetZikir() },
            onUnlock = applyNow,
          )
        }

        // Right: Stacked Vertical Control Tiles
        Column(
          modifier = Modifier.weight(0.88f),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Auto-update lock wallpaper tile
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = TileWhite,
            border = BorderStroke(1.dp, PorcelainHairline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Oto Ayet",
                  style = MaterialTheme.typography.titleMedium,
                  color = IznikMidnight,
                )
                TevhidSwitch(
                  checked = settings.autoUpdateSystemLockWallpaper,
                  onCheckedChange = { viewModel.setAutoUpdateSystemLockWallpaper(it) },
                  modifier = Modifier.testTag("switch_system_lock_wallpaper"),
                )
              }
              Text(
                text = if (settings.autoUpdateSystemLockWallpaper) "Her açılışta yeni" else "Duraklatıldı",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSlateInk,
              )
            }
          }

          // Dual Compact Stats Tile
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(18.dp),
              color = IznikSkySoft,
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = "${VerseRepository.verses.size}",
                  style = MaterialTheme.typography.titleLarge,
                  color = IznikMidnight,
                )
                Text(
                  text = "Arşiv",
                  style = MaterialTheme.typography.bodyMedium,
                  color = IznikTeal,
                )
              }
            }
            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(18.dp),
              color = CopperSoftBg,
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = "${settings.favoriteVerseIds.size}",
                  style = MaterialTheme.typography.titleLarge,
                  color = DeepSlateInk,
                )
                Text(
                  text = "Favori",
                  style = MaterialTheme.typography.bodyMedium,
                  color = CopperAccent,
                )
              }
            }
          }

          // Primary Apply Tile
          Button(
            onClick = applyNow,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .testTag("btn_apply_system_wallpaper"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = IznikTeal,
              contentColor = Color.White,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Wallpaper,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Uygula",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
            )
          }

          // Open Studio Tile
          Surface(
            onClick = onNavigateToCustomize,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("open_widgets_studio_button"),
            shape = RoundedCornerShape(18.dp),
            color = TileWhite,
            border = BorderStroke(1.dp, PorcelainHairline),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.Widgets,
                contentDescription = null,
                tint = IznikTeal,
                modifier = Modifier.size(17.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Stüdyo",
                style = MaterialTheme.typography.labelLarge,
                color = IznikMidnight,
              )
            }
          }

          // Pin Home Widget Tile
          Surface(
            onClick = {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val awm = AppWidgetManager.getInstance(context)
                val provider = ComponentName(context, TevhidAppWidgetProvider::class.java)
                if (awm.isRequestPinAppWidgetSupported) {
                  awm.requestPinAppWidget(provider, null, null)
                } else {
                  Toast.makeText(
                    context,
                    "Ana ekrana uzun basıp Widgetlar menüsünden Tevhid'i ekleyebilirsiniz.",
                    Toast.LENGTH_LONG,
                  ).show()
                }
              } else {
                Toast.makeText(
                  context,
                  "Ana ekrana uzun basıp Widgetlar menüsünden Tevhid'i ekleyebilirsiniz.",
                  Toast.LENGTH_LONG,
                ).show()
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("pin_home_widget_card"),
            shape = RoundedCornerShape(18.dp),
            color = TileWhite,
            border = BorderStroke(1.dp, PorcelainHairline),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.AddToHomeScreen,
                contentDescription = null,
                tint = CopperAccent,
                modifier = Modifier.size(17.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Widget Ekle",
                style = MaterialTheme.typography.labelLarge,
                color = IznikMidnight,
                maxLines = 1,
              )
            }
          }
        }
      }
    }

    // 4. Visual Mosque Poster Gallery
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
      ) {
        Text(
          text = "Cami Atmosferi",
          style = MaterialTheme.typography.titleMedium,
          color = IznikMidnight,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          mosqueThemes.forEach { style ->
            val selected = settings.themeStyle == style
            val posterRes = when (style) {
              LockThemeStyle.MOSQUE_TWILIGHT -> R.drawable.lock_mosque_dusk
              LockThemeStyle.BURSA_ULU_CAMII -> R.drawable.img_bursa_ulu_camii
              LockThemeStyle.MEDINA_EMERALD -> R.drawable.img_medine_mescid
              else -> R.drawable.img_mekke_kabe
            }
            Surface(
              onClick = { viewModel.setThemeStyle(style) },
              modifier = Modifier
                .width(126.dp)
                .height(162.dp)
                .testTag("quick_theme_${style.name.lowercase()}"),
              shape = RoundedCornerShape(18.dp),
              border = if (selected) BorderStroke(2.5.dp, CopperAccent) else null,
            ) {
              Box(modifier = Modifier.fillMaxSize()) {
                Image(
                  painter = painterResource(id = posterRes),
                  contentDescription = style.titleTr,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .background(
                      Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xB80F2433)),
                        startY = 120f,
                      )
                    ),
                )
                if (selected) {
                  Box(
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .padding(8.dp)
                      .size(24.dp)
                      .clip(CircleShape)
                      .background(CopperAccent),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Check,
                      contentDescription = "Seçili",
                      tint = Color.White,
                      modifier = Modifier.size(14.dp),
                    )
                  }
                }
                Text(
                  text = style.titleTr,
                  style = MaterialTheme.typography.labelLarge,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                )
              }
            }
          }
        }
      }
    }

    // 5. Ezan & Ses Module
    item {
      EzanSettingsCard(
        settings = settings,
        ezanState = ezanState,
        onToggleAutoPlay = { viewModel.setAutoPlayEzan(it) },
        onSelectSource = { viewModel.setEzanSourceOption(it) },
        onPickLocalMp3 = { mp3PickerLauncher.launch(arrayOf("audio/*")) },
        onExternalUrlChange = { viewModel.setExternalEzanUrl(it) },
        onVolumeChange = { viewModel.setEzanVolume(it) },
        onPlayTestEzan = { viewModel.playTestEzan() },
        onStopEzan = { viewModel.stopEzan() },
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
      )
    }

    // 6. Compact System Status Card
    item {
      TevhidHairlineCard(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
      ) {
        Text(
          text = "Sistem Hazırlığı",
          style = MaterialTheme.typography.titleMedium,
          color = IznikMidnight,
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          SystemSettingRow(
            icon = Icons.Outlined.NotificationsActive,
            title = "Bildirim İzni",
            subtitle = "Arka plan sürekliliği",
            isReady = readiness.hasNotificationPermission,
            actionLabel = "İzin Ver",
            testTag = "grant_notification_btn",
            onAction = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
          )
          HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = PorcelainHairline,
          )
        }

        SystemSettingRow(
          icon = Icons.Outlined.BatteryChargingFull,
          title = "Pil Optimizasyonu",
          subtitle = "Uyku modunda kesintisiz değişim",
          isReady = readiness.ignoringBatteryOptimization,
          actionLabel = "Ayarla",
          testTag = "btn_battery_settings",
          onAction = {
            runCatching {
              context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
          },
        )
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 8.dp),
          thickness = 1.dp,
          color = PorcelainHairline,
        )
        SystemSettingRow(
          icon = Icons.Outlined.Settings,
          title = "Otomatik Başlatma",
          subtitle = "Arka plan kısıtlamaları",
          isReady = false,
          actionLabel = "Aç",
          testTag = "btn_app_details_settings",
          onAction = {
            runCatching {
              context.startActivity(
                Intent(
                  Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                  Uri.parse("package:${context.packageName}"),
                )
              )
            }
          },
        )
      }
    }
  }
}

@Composable
private fun EzanPlayingBanner(
  ezanState: EzanPlaybackState,
  onVolumeChange: (Float) -> Unit,
  onStop: () -> Unit,
  modifier: Modifier = Modifier,
) {
  TevhidHairlineCard(
    modifier = modifier.testTag("ezan_playing_banner"),
    highlighted = true,
    containerColor = CopperSoftBg,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Outlined.Mosque,
          contentDescription = null,
          tint = CopperAccent,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          // Strictly generic title — no location/reciter name in active status
          Text(
            text = "Ezan Okunuyor",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = IznikMidnight,
          )
          if (ezanState.activePrayerName.isNotBlank()) {
            Text(
              text = "${ezanState.activePrayerName} Vakti",
              style = MaterialTheme.typography.bodyMedium,
              color = CopperAccent,
            )
          }
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      Button(
        onClick = onStop,
        colors = ButtonDefaults.buttonColors(
          containerColor = SoftCrimson,
          contentColor = Color.White,
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("btn_stop_ezan_banner"),
      ) {
        Icon(
          imageVector = Icons.Filled.Stop,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Durdur / Sesi Kapat", style = MaterialTheme.typography.labelLarge)
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
        contentDescription = "Ses seviyesi",
        tint = IznikTeal,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      TevhidThinSlider(
        value = ezanState.volume,
        onValueChange = onVolumeChange,
        valueRange = 0f..1f,
        modifier = Modifier
          .weight(1f)
          .testTag("slider_ezan_banner_volume"),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = "%${(ezanState.volume * 100).toInt()}",
        style = MaterialTheme.typography.labelLarge,
        color = IznikMidnight,
      )
    }
  }
}

@Composable
private fun EzanSettingsCard(
  settings: LockScreenSettings,
  ezanState: EzanPlaybackState,
  onToggleAutoPlay: (Boolean) -> Unit,
  onSelectSource: (EzanSourceOption) -> Unit,
  onPickLocalMp3: () -> Unit,
  onExternalUrlChange: (String) -> Unit,
  onVolumeChange: (Float) -> Unit,
  onPlayTestEzan: () -> Unit,
  onStopEzan: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var draftUrl by remember(settings.externalEzanUrl) {
    mutableStateOf(settings.externalEzanUrl)
  }

  TevhidHairlineCard(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Namaz Vaktinde Ezan",
          style = MaterialTheme.typography.titleMedium,
          color = IznikMidnight,
        )
        Text(
          text = settings.ezanSourceOption.subtitleTr,
          style = MaterialTheme.typography.bodyMedium,
          color = MutedSlateInk,
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      TevhidSwitch(
        checked = settings.autoPlayEzanAtPrayerTime,
        onCheckedChange = onToggleAutoPlay,
        modifier = Modifier.testTag("switch_auto_ezan"),
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    TevhidSegmentedControl(
      items = EzanSourceOption.entries,
      selectedItem = settings.ezanSourceOption,
      labelFor = { it.shortLabelTr },
      onSelect = onSelectSource,
      tagPrefix = "ezan_option",
    )

    when (settings.ezanSourceOption) {
      EzanSourceOption.LOCAL_MP3 -> {
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = RecessedSlate,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = settings.customEzanFileName ?: "Henüz .mp3 seçilmedi",
              style = MaterialTheme.typography.bodyMedium,
              color = DeepSlateInk,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
              onClick = onPickLocalMp3,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, PorcelainHairline),
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = TileWhite,
                contentColor = IznikMidnight,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_pick_local_mp3"),
            ) {
              Icon(
                imageVector = Icons.Outlined.AudioFile,
                contentDescription = null,
                tint = IznikTeal,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Dosya Seç")
            }
          }
        }
      }

      EzanSourceOption.EXTERNAL_AUDIO_URL -> {
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
          value = draftUrl,
          onValueChange = {
            draftUrl = it
            onExternalUrlChange(it)
          },
          label = { Text("Ses Bağlantısı (.mp3 URL)") },
          placeholder = { Text("https://.../ezan.mp3") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = IznikTeal,
            unfocusedBorderColor = PorcelainHairline,
            focusedContainerColor = TileWhite,
            unfocusedContainerColor = RecessedSlate,
            focusedTextColor = DeepSlateInk,
            unfocusedTextColor = DeepSlateInk,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_external_ezan_url"),
        )
      }

      EzanSourceOption.ISTANBUL_MAKAM -> Unit
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
        contentDescription = "Ses seviyesi",
        tint = IznikTeal,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      TevhidThinSlider(
        value = settings.ezanVolume,
        onValueChange = onVolumeChange,
        valueRange = 0f..1f,
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "%${(settings.ezanVolume * 100).toInt()}",
        style = MaterialTheme.typography.labelLarge,
        color = CopperAccent,
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    if (ezanState.isPlaying) {
      Button(
        onClick = onStopEzan,
        colors = ButtonDefaults.buttonColors(
          containerColor = SoftCrimson,
          contentColor = Color.White,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("btn_stop_ezan_card"),
      ) {
        Icon(
          imageVector = Icons.Filled.Stop,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Durdur / Sesi Kapat", style = MaterialTheme.typography.labelLarge)
      }
    } else {
      Surface(
        onClick = onPlayTestEzan,
        shape = RoundedCornerShape(16.dp),
        color = IznikSkySoft,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("btn_test_ezan"),
      ) {
        Row(
          modifier = Modifier.padding(vertical = 12.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = IznikTeal,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Ezan Testi Başlat",
            style = MaterialTheme.typography.labelLarge,
            color = IznikMidnight,
          )
        }
      }
    }
  }
}

@Composable
private fun SystemSettingRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  isReady: Boolean,
  actionLabel: String,
  testTag: String,
  onAction: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (isReady) IznikTeal else MutedSlateInk,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyLarge,
          color = DeepSlateInk,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MutedSlateInk,
        )
      }
    }
    Spacer(modifier = Modifier.width(8.dp))
    if (isReady) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = "Hazır",
          tint = IznikTeal,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Hazır",
          style = MaterialTheme.typography.labelLarge,
          color = IznikTeal,
        )
      }
    } else {
      TextButton(
        onClick = onAction,
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag(testTag),
      ) {
        Text(
          text = actionLabel,
          color = CopperAccent,
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}
