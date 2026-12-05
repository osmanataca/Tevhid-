package com.example.ui.screens

import android.Manifest
import android.app.NotificationManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AddToHomeScreen
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.R
import com.example.lockscreen.LockScreenActivity
import com.example.model.LockScreenSettings
import com.example.ui.TevhidViewModel
import com.example.ui.components.TevhidLockScreenSurface
import com.example.widget.TevhidAppWidgetProvider

private data class SystemLockReadiness(
  val canDrawOverlays: Boolean,
  val canUseFullScreenIntent: Boolean,
  val hasNotificationPermission: Boolean,
  val ignoringBatteryOptimization: Boolean,
)

private fun readSystemReadiness(context: Context): SystemLockReadiness {
  val canOverlay = Settings.canDrawOverlays(context)
  val canFullScreen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
    context.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()
  } else {
    true
  }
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
    canDrawOverlays = canOverlay,
    canUseFullScreenIntent = canFullScreen,
    hasNotificationPermission = hasNotification,
    ignoringBatteryOptimization = batteryIgnored,
  )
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

  val launchLockPreview = {
    val intent = Intent(context, LockScreenActivity::class.java).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
    context.startActivity(intent)
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Brand Header & Active Status Card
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
        Column(modifier = Modifier.padding(20.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(44.dp)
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
                  text = stringResource(R.string.tagline),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Switch(
              checked = settings.isLockScreenEnabled,
              onCheckedChange = { enabled -> viewModel.setLockScreenEnabled(enabled) },
              modifier = Modifier.testTag("lock_screen_enable_switch"),
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            shape = RoundedCornerShape(16.dp),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(9.dp)
                  .clip(CircleShape)
                  .background(
                    if (settings.isLockScreenEnabled) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.outline
                    }
                  )
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = if (settings.isLockScreenEnabled) {
                  stringResource(R.string.unlocked_status_message)
                } else {
                  "Kilit ekranı servisi duraklatıldı. Tekrar açmak için anahtarı etkinleştir."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = launchLockPreview,
              modifier = Modifier
                .weight(1f)
                .testTag("test_lock_screen_button"),
              shape = RoundedCornerShape(14.dp),
              contentPadding = PaddingValues(vertical = 13.dp, horizontal = 12.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Kilit Ekranını Aç",
                fontWeight = FontWeight.SemiBold,
              )
            }

            FilledTonalButton(
              onClick = onNavigateToCustomize,
              modifier = Modifier
                .weight(1f)
                .testTag("open_widgets_studio_button"),
              shape = RoundedCornerShape(14.dp),
              contentPadding = PaddingValues(vertical = 13.dp, horizontal = 12.dp),
              colors = ButtonDefaults.filledTonalButtonColors(),
            ) {
              Icon(
                imageVector = Icons.Outlined.Widgets,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = "Widget Ekle")
            }
          }
        }
      }
    }

    // Real Android System Lock Screen & Settings Integration Card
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
            text = "Gerçek Android Kilit Ekranı Kurulumu",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Telefonunun kendi kilit ekranı ayarlarıyla tam uyum için gerekli izinler:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(12.dp))

          // 1. Overlay Permission (required on Android 10+ for reliable lock screen launch)
          SystemSettingRow(
            icon = Icons.Outlined.Layers,
            title = "Kilit Ekranı Üzerinde Göster",
            subtitle = "Ekran kapandığında Tevhid kilit ekranını otomatik açar",
            isReady = readiness.canDrawOverlays,
            actionLabel = "Ayarlarda Aç",
            testTag = "btn_overlay_permission",
            onAction = {
              val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}"),
              )
              runCatching { context.startActivity(intent) }.onFailure {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
              }
            },
          )

          // 2. Full-screen intent permission (Android 14+)
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            SystemSettingRow(
              icon = Icons.Outlined.OpenInFull,
              title = "Tam Ekran Kilit Bildirimi",
              subtitle = "Android 14+ cihazlarda kilitliyken tam ekran açılış izni",
              isReady = readiness.canUseFullScreenIntent,
              actionLabel = "Ayarları Aç",
              testTag = "btn_fullscreen_permission",
              onAction = {
                val intent = Intent(
                  Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                  Uri.parse("package:${context.packageName}"),
                )
                runCatching { context.startActivity(intent) }
              },
            )
          }

          // 3. Notifications (Android 13+)
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            SystemSettingRow(
              icon = Icons.Outlined.NotificationsActive,
              title = "Arka Plan Servis Bildirimi",
              subtitle = "Kilit dinleme servisinin kesintisiz çalışması için gereklidir",
              isReady = readiness.hasNotificationPermission,
              actionLabel = "İzin Ver",
              testTag = "grant_notification_btn",
              onAction = {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              },
            )
          }

          // 4. Battery Optimization
          HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
          SystemSettingRow(
            icon = Icons.Outlined.BatteryChargingFull,
            title = "Pil Kısıtlamasından Muaf Tut",
            subtitle = "Sistemin uyku modunda kilit servisini kapatmasını önler",
            isReady = readiness.ignoringBatteryOptimization,
            actionLabel = "Pil Ayarları",
            testTag = "btn_battery_settings",
            onAction = {
              runCatching {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
              }
            },
          )

          HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

          // 5. Native Android System Lock Wallpaper integration (WallpaperManager.FLAG_LOCK)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Outlined.Wallpaper,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Sistem Kilit Duvar Kağıdını Yenile",
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = "Her kilit açılışında telefonun kendi kilit duvar kağıdına yeni ayeti yazar",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
              checked = settings.autoUpdateSystemLockWallpaper,
              onCheckedChange = { enabled ->
                viewModel.setAutoUpdateSystemLockWallpaper(enabled)
              },
              modifier = Modifier.testTag("switch_system_lock_wallpaper"),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilledTonalButton(
              onClick = {
                viewModel.applyNowToSystemLockWallpaper { success ->
                  Toast.makeText(
                    context,
                    if (success) {
                      "Ayet telefonun sistem kilit ekranı duvar kağıdına uygulandı."
                    } else {
                      "Duvar kağıdı güncellenemedi."
                    },
                    Toast.LENGTH_SHORT,
                  ).show()
                }
              },
              modifier = Modifier
                .weight(1f)
                .testTag("btn_apply_system_wallpaper"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text("Kilit Duvar Kağıdına Uygula")
            }

            OutlinedButton(
              onClick = {
                runCatching {
                  context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                }
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.testTag("btn_system_security_settings"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Security,
                contentDescription = "Telefon Kilit Ayarları",
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Kilit Ayarı")
            }
          }
        }
      }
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
          title = "Aktif Widget",
          value = "${settings.widgets.count { it.enabled }} / ${settings.widgets.size}",
          modifier = Modifier.weight(1f),
        )
        StatMiniCard(
          title = "Kilit Açılışı",
          value = "${settings.unlockCount}",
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

    // Interactive Live Lock Screen Preview Frame
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Canlı Kilit Ekranı Önizlemesi",
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "${settings.themeStyle.titleTr} • ${settings.verseChangeMode.titleTr}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          OutlinedButton(
            onClick = { viewModel.nextVerse() },
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier.testTag("preview_next_verse_btn"),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = "Yeni ayet önizle",
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Yeni Ayet", style = MaterialTheme.typography.labelLarge)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp)
            .align(Alignment.CenterHorizontally)
            .aspectRatio(9f / 16.5f)
            .clip(RoundedCornerShape(34.dp))
            .border(
              width = 4.dp,
              color = MaterialTheme.colorScheme.outline,
              shape = RoundedCornerShape(34.dp),
            ),
        ) {
          TevhidLockScreenSurface(
            settings = settings,
            isInteractiveLockMode = false,
            onNextVerse = { viewModel.nextVerse() },
            onToggleFavorite = { id -> viewModel.toggleFavoriteVerse(id) },
            onIncrementZikir = { viewModel.incrementZikir() },
            onResetZikir = { viewModel.resetZikir() },
            onUnlock = launchLockPreview,
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = launchLockPreview,
            modifier = Modifier
              .weight(1f)
              .testTag("fullscreen_preview_btn"),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.OpenInFull,
              contentDescription = null,
              modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Tam Ekran Önizle")
          }
          OutlinedButton(
            onClick = onNavigateToCustomize,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Tune,
              contentDescription = null,
              modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Düzenle")
          }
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
