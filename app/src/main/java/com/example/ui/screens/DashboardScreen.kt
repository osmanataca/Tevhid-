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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import com.example.ui.TevhidViewModel
import com.example.ui.components.TevhidLockScreenSurface
import com.example.widget.TevhidAppWidgetProvider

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
  val batteryIgnored = pm.isIgnoringBatteryOptimizations(context.packageName)

  return SystemLockReadiness(
    hasNotificationPermission = hasNotification,
    ignoringBatteryOptimization = batteryIgnored,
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
  val lifecycleOwner = LocalLifecycleOwner.current
  val ezanState by viewModel.ezanState.collectAsStateWithLifecycle()

  var readiness by remember { mutableStateOf(readSystemReadiness(context)) }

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
        if (success) {
          "Ayet telefonun kilit ekranına uygulandı."
        } else {
          "Kilit ekranı güncellenemedi."
        },
        Toast.LENGTH_SHORT,
      ).show()
    }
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
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Active Ezan Status Banner (strictly generic title: "Ezan Okunuyor" + prayer time + stop/mute + volume)
    if (ezanState.isPlaying) {
      item {
        EzanPlayingBanner(
          ezanState = ezanState,
          onVolumeChange = { viewModel.setEzanVolume(it) },
          onStop = { viewModel.stopEzan() },
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        )
      }
    }

    // Top Status & Auto-Rotate Switch + Live Lock Screen Hero Preview
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
          1.dp,
          MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
        ),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.linearGradient(
                      listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                      )
                    )
                  ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Outlined.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = if (settings.autoUpdateSystemLockWallpaper) {
                    "Her ekran açılıp kapandığında yeni ayet"
                  } else {
                    "Otomatik değişim duraklatıldı"
                  },
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Switch(
              checked = settings.autoUpdateSystemLockWallpaper,
              onCheckedChange = { enabled -> viewModel.setAutoUpdateSystemLockWallpaper(enabled) },
              modifier = Modifier.testTag("switch_system_lock_wallpaper"),
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .widthIn(max = 310.dp)
              .aspectRatio(9f / 16.2f)
              .clip(RoundedCornerShape(30.dp))
              .border(
                width = 3.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(30.dp),
              ),
          ) {
            TevhidLockScreenSurface(
              settings = settings,
              isInteractiveLockMode = false,
              onNextVerse = { viewModel.nextVerse() },
              onToggleFavorite = { id -> viewModel.toggleFavoriteVerse(id) },
              onIncrementZikir = { viewModel.incrementZikir() },
              onResetZikir = { viewModel.resetZikir() },
              onUnlock = applyNow,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Quick Mosque Background Switcher (Tarihi Camii, Bursa Ulu Camii, Medine, Mekke)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            mosqueThemes.forEach { style ->
              FilterChip(
                selected = settings.themeStyle == style,
                onClick = { viewModel.setThemeStyle(style) },
                label = { Text(style.titleTr) },
                modifier = Modifier.testTag("quick_theme_${style.name.lowercase()}"),
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = applyNow,
              modifier = Modifier
                .weight(1f)
                .testTag("btn_apply_system_wallpaper"),
              shape = RoundedCornerShape(14.dp),
              contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Wallpaper,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Kilit Ekranına Uygula",
                fontWeight = FontWeight.SemiBold,
              )
            }

            OutlinedButton(
              onClick = { viewModel.nextVerse() },
              modifier = Modifier.testTag("preview_next_verse_btn"),
              shape = RoundedCornerShape(14.dp),
              contentPadding = PaddingValues(vertical = 12.dp, horizontal = 14.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "Ayet testi",
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Yeni Ayet")
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          FilledTonalButton(
            onClick = onNavigateToCustomize,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("open_widgets_studio_button"),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(vertical = 11.dp, horizontal = 12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Widgets,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Arka Plan, Şehir ve Widget Ayarları")
          }
        }
      }
    }

    // Ezan ve Ses Ayarları Card
    item {
      EzanSettingsCard(
        settings = settings,
        ezanState = ezanState,
        onToggleAutoPlay = { viewModel.setAutoPlayEzan(it) },
        onSelectSource = { viewModel.setEzanSourceOption(it) },
        onPickLocalMp3 = { mp3PickerLauncher.launch(arrayOf("audio/*")) },
        onExternalUrlChange = { viewModel.setExternalEzanUrl(it) },
        onVolumeChange = { viewModel.setEzanVolume(it) },
        onOpenYoutubeReference = { url ->
          runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
          }.onFailure {
            Toast.makeText(context, "Bağlantı açılamadı.", Toast.LENGTH_SHORT).show()
          }
        },
        onPlayTestEzan = { viewModel.playTestEzan() },
        onStopEzan = { viewModel.stopEzan() },
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp),
      )
    }

    // Quick stats & Home Widget Pinning row
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        StatMiniCard(
          title = "Ayet Arşivi",
          value = "${VerseRepository.verses.size} Ayet",
          modifier = Modifier.weight(1f),
        )
        StatMiniCard(
          title = "Favoriler",
          value = "${settings.favoriteVerseIds.size}",
          modifier = Modifier.weight(1f),
        )
        Card(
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
            .weight(1.25f)
            .testTag("pin_home_widget_card"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.Center,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.AddToHomeScreen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Ana Ekran",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Widget Sabitle",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    // Background Continuity & Android / System Configuration Notes
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Text(
            text = "Kesintisiz Çalışma ve Android Ayarları",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Ekran kapanışında kilit duvar kağıdı güncellemesi, odak dönüşü ayet değişimi ve vakit ezanı için:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(12.dp))

          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            SystemSettingRow(
              icon = Icons.Outlined.NotificationsActive,
              title = "Arka Plan Servis Bildirimi",
              subtitle = "Kilit dinleme ve vakit ezanı servisinin sistem tarafından kapatılmaması için",
              isReady = readiness.hasNotificationPermission,
              actionLabel = "İzin Ver",
              testTag = "grant_notification_btn",
              onAction = {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              },
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
          }

          SystemSettingRow(
            icon = Icons.Outlined.BatteryChargingFull,
            title = "Pil Kısıtlamasından Muaf Tut",
            subtitle = "Uyku modunda bile her kilit açılışında yeni ayet ve ezan hazırlar",
            isReady = readiness.ignoringBatteryOptimization,
            actionLabel = "Pil Ayarları",
            testTag = "btn_battery_settings",
            onAction = {
              runCatching {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
              }
            },
          )

          HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

          SystemSettingRow(
            icon = Icons.Outlined.Settings,
            title = "Otomatik Başlatma (Xiaomi / Samsung)",
            subtitle = "Uygulama arka planda kapatılsa bile ayet değişimi ve ezanın sürmesi için açın",
            isReady = false,
            actionLabel = "Uygulama Ayarı",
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

          HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(14.dp),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = "Android / Capacitor Yapılandırma Notu",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Android 13+ sürümlerinde kilit duvar kağıdı WallpaperManager (FLAG_LOCK) ile uygulanır; yerel .mp3 ve harici ses akışı MediaPlayer ile arka plan servisi üzerinden kesintisiz oynatılır. Capacitor köprüsü kullanıldığında medya ve pil muafiyet izinleri yerel eklenti üzerinden korunmalıdır.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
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
  Card(
    modifier = modifier.testTag("ezan_playing_banner"),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.primaryContainer,
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.Mosque,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            // Strictly generic title — no location/reciter name in active status
            Text(
              text = "Ezan Okunuyor",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            if (ezanState.activePrayerName.isNotBlank()) {
              Text(
                text = "${ezanState.activePrayerName} Vakti",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
              )
            }
          }
        }

        Button(
          onClick = onStop,
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.testTag("btn_stop_ezan_banner"),
        ) {
          Icon(
            imageVector = Icons.Filled.Stop,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Durdur / Sesi Kapat")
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
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Slider(
          value = ezanState.volume,
          onValueChange = onVolumeChange,
          valueRange = 0f..1f,
          modifier = Modifier
            .weight(1f)
            .testTag("slider_ezan_banner_volume"),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "%${(ezanState.volume * 100).toInt()}",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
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
  onOpenYoutubeReference: (String) -> Unit,
  onPlayTestEzan: () -> Unit,
  onStopEzan: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var draftUrl by remember(settings.externalEzanUrl) {
    mutableStateOf(settings.externalEzanUrl)
  }

  Card(
    modifier = modifier,
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Namaz Vaktinde Ezan",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Vakit girdiğinde seçili kaynaktan otomatik ezan okur",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = settings.autoPlayEzanAtPrayerTime,
          onCheckedChange = onToggleAutoPlay,
          modifier = Modifier.testTag("switch_auto_ezan"),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        EzanSourceOption.entries.forEach { option ->
          FilterChip(
            selected = settings.ezanSourceOption == option,
            onClick = { onSelectSource(option) },
            label = { Text(option.titleTr) },
            modifier = Modifier.testTag("ezan_option_${option.name.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = settings.ezanSourceOption.subtitleTr,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      when (settings.ezanSourceOption) {
        EzanSourceOption.FATIH_KOCA_AYASOFYA -> {
          val youtubeUrl = settings.ezanSourceOption.youtubeUrl
          if (youtubeUrl != null) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
              onClick = { onOpenYoutubeReference(youtubeUrl) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("btn_open_youtube_ayasofya"),
            ) {
              Icon(
                imageVector = Icons.Outlined.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("YouTube Kaynağını Aç (Fatih Koca)")
            }
          }
        }

        EzanSourceOption.LOCAL_MP3 -> {
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = settings.customEzanFileName ?: "Henüz .mp3 seçilmedi",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
              onClick = onPickLocalMp3,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.testTag("btn_pick_local_mp3"),
            ) {
              Icon(
                imageVector = Icons.Outlined.AudioFile,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("MP3 Seç")
            }
          }
        }

        EzanSourceOption.EXTERNAL_AUDIO_URL -> {
          Spacer(modifier = Modifier.height(8.dp))
          OutlinedTextField(
            value = draftUrl,
            onValueChange = {
              draftUrl = it
              onExternalUrlChange(it)
            },
            label = { Text("Harici Ses Bağlantısı (.mp3 URL)") },
            placeholder = { Text("https://.../ezan.mp3") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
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
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Ses Seviyesi",
          style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Slider(
          value = settings.ezanVolume,
          onValueChange = onVolumeChange,
          valueRange = 0f..1f,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "%${(settings.ezanVolume * 100).toInt()}",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      if (ezanState.isPlaying) {
        Button(
          onClick = onStopEzan,
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("btn_stop_ezan_card"),
        ) {
          Icon(
            imageVector = Icons.Filled.Stop,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Durdur / Sesi Kapat")
        }
      } else {
        FilledTonalButton(
          onClick = onPlayTestEzan,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("btn_test_ezan"),
        ) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Ezan Testi Başlat")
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
        tint = if (isReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    Spacer(modifier = Modifier.width(8.dp))
    if (isReady) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = "Etkin",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Hazır",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    } else {
      TextButton(
        onClick = onAction,
        modifier = Modifier.testTag(testTag),
      ) {
        Text(actionLabel)
      }
    }
  }
}

@Composable
private fun StatMiniCard(
  title: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}
