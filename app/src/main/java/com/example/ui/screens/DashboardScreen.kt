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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AddToHomeScreen
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.components.TevhidFilterPill
import com.example.ui.components.TevhidHairlineCard
import com.example.ui.components.TevhidLockScreenSurface
import com.example.ui.components.TevhidSegmentedControl
import com.example.ui.components.TevhidSwitch
import com.example.ui.components.TevhidThinSlider
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EucalyptusElevated
import com.example.ui.theme.EucalyptusInset
import com.example.ui.theme.EucalyptusSurface
import com.example.ui.theme.MossBackground
import com.example.ui.theme.MutedTerracotta
import com.example.ui.theme.OffWhiteText
import com.example.ui.theme.SageHairline
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.SandCream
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
          "Ayet kilit ekranına uygulandı."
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
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp),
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
            .widthIn(max = 620.dp),
        )
      }
    }

    // Minimalist Hero Header + Lock Preview + Theme Pills + Apply
    item {
      TevhidHairlineCard(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineMedium,
              color = OffWhiteText,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = if (settings.autoUpdateSystemLockWallpaper) {
                "Ekran açılışında otomatik ayet"
              } else {
                "Otomatik güncelleme kapalı"
              },
              style = MaterialTheme.typography.bodyMedium,
              color = SageMutedText,
            )
          }

          TevhidSwitch(
            checked = settings.autoUpdateSystemLockWallpaper,
            onCheckedChange = { enabled -> viewModel.setAutoUpdateSystemLockWallpaper(enabled) },
            modifier = Modifier.testTag("switch_system_lock_wallpaper"),
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Box(
          modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .fillMaxWidth()
            .widthIn(max = 286.dp)
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(22.dp))
            .border(
              width = 1.dp,
              color = SageHairline,
              shape = RoundedCornerShape(22.dp),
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

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Mosque Background Switcher
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          mosqueThemes.forEach { style ->
            TevhidFilterPill(
              label = style.titleTr,
              selected = settings.themeStyle == style,
              onClick = { viewModel.setThemeStyle(style) },
              modifier = Modifier.testTag("quick_theme_${style.name.lowercase()}"),
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = applyNow,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("btn_apply_system_wallpaper"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = SandCream,
              contentColor = MossBackground,
            ),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Wallpaper,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Kilit Ekranına Uygula",
              style = MaterialTheme.typography.labelLarge,
            )
          }

          OutlinedButton(
            onClick = { viewModel.nextVerse() },
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("preview_next_verse_btn"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SageHairline),
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = OffWhiteText,
            ),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 14.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = "Ayet testi",
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Yeni Ayet", style = MaterialTheme.typography.labelLarge)
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
          onClick = onNavigateToCustomize,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("open_widgets_studio_button"),
          shape = RoundedCornerShape(14.dp),
          color = EucalyptusInset,
          border = BorderStroke(1.dp, SageHairline),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Outlined.Widgets,
              contentDescription = null,
              tint = ChampagneGold,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Tema, Saat ve Widget Ayarları",
              style = MaterialTheme.typography.labelLarge,
              color = OffWhiteText,
            )
          }
        }
      }
    }

    // Archive, Favorites & Home Widget Row
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatMiniCard(
          title = "Ayet Arşivi",
          value = "${VerseRepository.verses.size}",
          modifier = Modifier.weight(1f),
        )
        StatMiniCard(
          title = "Favoriler",
          value = "${settings.favoriteVerseIds.size}",
          modifier = Modifier.weight(1f),
        )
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
            .weight(1.2f)
            .heightIn(min = 72.dp)
            .testTag("pin_home_widget_card"),
          shape = RoundedCornerShape(16.dp),
          color = EucalyptusSurface,
          border = BorderStroke(1.dp, SageHairline),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.Center,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.AddToHomeScreen,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Ana Ekran",
                style = MaterialTheme.typography.bodyMedium,
                color = SageMutedText,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Widget Ekle",
              style = MaterialTheme.typography.titleMedium,
              color = SandCream,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    // Calm Offline Ezan & Volume Card (no YouTube link)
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

    // Minimal System Readiness Card
    item {
      TevhidHairlineCard(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
      ) {
        Text(
          text = "Sistem Hazırlığı",
          style = MaterialTheme.typography.titleMedium,
          color = OffWhiteText,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Arka plan ayet değişimi ve vakit ezanı için",
          style = MaterialTheme.typography.bodyMedium,
          color = SageMutedText,
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          SystemSettingRow(
            icon = Icons.Outlined.NotificationsActive,
            title = "Bildirim İzni",
            subtitle = "Servis sürekliliği için gerekli",
            isReady = readiness.hasNotificationPermission,
            actionLabel = "İzin Ver",
            testTag = "grant_notification_btn",
            onAction = {
              notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            },
          )
          HorizontalDivider(
            modifier = Modifier.padding(vertical = 10.dp),
            thickness = 1.dp,
            color = SageHairline,
          )
        }

        SystemSettingRow(
          icon = Icons.Outlined.BatteryChargingFull,
          title = "Pil Optimizasyonu",
          subtitle = "Uyku modunda kesintisiz çalışma",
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
          modifier = Modifier.padding(vertical = 10.dp),
          thickness = 1.dp,
          color = SageHairline,
        )

        SystemSettingRow(
          icon = Icons.Outlined.Settings,
          title = "Otomatik Başlatma",
          subtitle = "Arka plan kısıtlamalarını kaldır",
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
    containerColor = EucalyptusElevated,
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
          tint = ChampagneGold,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          // Strictly generic title — no location/reciter name in active status
          Text(
            text = "Ezan Okunuyor",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = OffWhiteText,
          )
          if (ezanState.activePrayerName.isNotBlank()) {
            Text(
              text = "${ezanState.activePrayerName} Vakti",
              style = MaterialTheme.typography.bodyMedium,
              color = ChampagneGold,
            )
          }
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      Button(
        onClick = onStop,
        colors = ButtonDefaults.buttonColors(
          containerColor = MutedTerracotta,
          contentColor = MossBackground,
        ),
        shape = RoundedCornerShape(12.dp),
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

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
        contentDescription = "Ses seviyesi",
        tint = ChampagneGold,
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
        color = SandCream,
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
          color = OffWhiteText,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = settings.ezanSourceOption.subtitleTr,
          style = MaterialTheme.typography.bodyMedium,
          color = SageMutedText,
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
          color = EucalyptusInset,
          border = BorderStroke(1.dp, SageHairline),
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
              color = OffWhiteText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
              onClick = onPickLocalMp3,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, SageHairline),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_pick_local_mp3"),
            ) {
              Icon(
                imageVector = Icons.Outlined.AudioFile,
                contentDescription = null,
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
            focusedBorderColor = ChampagneGold,
            unfocusedBorderColor = SageHairline,
            focusedContainerColor = EucalyptusInset,
            unfocusedContainerColor = EucalyptusInset,
            focusedTextColor = OffWhiteText,
            unfocusedTextColor = OffWhiteText,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_external_ezan_url"),
        )
      }

      EzanSourceOption.ISTANBUL_MAKAM -> Unit
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
        contentDescription = "Ses seviyesi",
        tint = ChampagneGold,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Ses",
        style = MaterialTheme.typography.bodyMedium,
        color = SageMutedText,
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
        color = ChampagneGold,
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    if (ezanState.isPlaying) {
      Button(
        onClick = onStopEzan,
        colors = ButtonDefaults.buttonColors(
          containerColor = MutedTerracotta,
          contentColor = MossBackground,
        ),
        shape = RoundedCornerShape(14.dp),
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
        shape = RoundedCornerShape(14.dp),
        color = EucalyptusElevated,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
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
            tint = SandCream,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Ezan Testi Başlat",
            style = MaterialTheme.typography.labelLarge,
            color = SandCream,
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
        tint = if (isReady) ChampagneGold else SageMutedText,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyLarge,
          color = OffWhiteText,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = SageMutedText,
        )
      }
    }
    Spacer(modifier = Modifier.width(8.dp))
    if (isReady) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = "Hazır",
          tint = ChampagneGold,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Hazır",
          style = MaterialTheme.typography.labelLarge,
          color = ChampagneGold,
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
          color = SandCream,
          style = MaterialTheme.typography.labelLarge,
        )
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
  Surface(
    modifier = modifier.heightIn(min = 72.dp),
    shape = RoundedCornerShape(16.dp),
    color = EucalyptusSurface,
    border = BorderStroke(1.dp, SageHairline),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.Center,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        color = SageMutedText,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = SandCream,
      )
    }
  }
}
