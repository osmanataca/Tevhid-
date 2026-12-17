package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ClockFontStyle
import com.example.model.LockScreenSettings
import com.example.model.LockThemeStyle
import com.example.model.LockWidgetConfig
import com.example.model.LockWidgetType
import com.example.model.TurkishCity
import com.example.model.VerseChangeMode
import com.example.ui.TevhidViewModel
import com.example.ui.components.paletteForTheme

@Composable
fun WidgetCustomizerScreen(
  settings: LockScreenSettings,
  viewModel: TevhidViewModel,
  modifier: Modifier = Modifier,
) {
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      viewModel.setCustomWallpaper(uri)
    }
  }

  val orderedWidgets = remember(settings.widgets) {
    settings.widgets.sortedBy { it.order }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Section 1: Theme & Background
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp),
      ) {
        Text(
          text = "Tema ve Duvar Kağıdı",
          style = MaterialTheme.typography.titleLarge,
        )
        Text(
          text = "Kilit ekranın için atmosfer seç veya galerinden bir fotoğraf ekle.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          LockThemeStyle.entries.forEach { style ->
            val selected = settings.themeStyle == style
            val palette = paletteForTheme(style)
            Card(
              onClick = {
                if (style == LockThemeStyle.CUSTOM_PHOTO) {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                } else {
                  viewModel.setThemeStyle(style)
                }
              },
              modifier = Modifier
                .width(132.dp)
                .testTag("theme_card_${style.name.lowercase()}"),
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
              ),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(palette.gradientColors)),
                  contentAlignment = Alignment.Center,
                ) {
                  val thumbRes = when (style) {
                    LockThemeStyle.MOSQUE_TWILIGHT -> R.drawable.lock_mosque_dusk
                    LockThemeStyle.BURSA_ULU_CAMII -> R.drawable.img_bursa_ulu_camii
                    LockThemeStyle.MEDINA_EMERALD -> R.drawable.img_medine_mescid
                    LockThemeStyle.KAABA_OBSIDIAN -> R.drawable.img_mekke_kabe
                    else -> null
                  }
                  if (thumbRes != null) {
                    Image(
                      painter = painterResource(id = thumbRes),
                      contentDescription = style.titleTr,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                  }
                  if (style == LockThemeStyle.CUSTOM_PHOTO) {
                    Icon(
                      imageVector = Icons.Outlined.Image,
                      contentDescription = "Fotoğraf seç",
                      tint = Color.White,
                    )
                  } else if (selected) {
                    Box(
                      modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Seçili",
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = style.titleTr,
                  style = MaterialTheme.typography.labelLarge,
                  maxLines = 1,
                )
                Text(
                  text = style.subtitleTr,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                )
              }
            }
          }
        }

        if (settings.themeStyle == LockThemeStyle.CUSTOM_PHOTO) {
          Spacer(modifier = Modifier.height(12.dp))
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Fotoğraf Karartma", style = MaterialTheme.typography.titleMedium)
                TextButton(
                  onClick = {
                    photoPickerLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  },
                ) {
                  Text("Fotoğraf Değiştir")
                }
              }
              Slider(
                value = settings.wallpaperDimAlpha,
                onValueChange = { viewModel.setWallpaperDimAlpha(it) },
                valueRange = 0.15f..0.8f,
              )
            }
          }
        }
      }
    }

    // Section 2: Clock Typography & Size
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Saat Tipografisi ve Boyutu",
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ClockFontStyle.entries.forEach { fontStyle ->
              FilterChip(
                selected = settings.clockFontStyle == fontStyle,
                onClick = { viewModel.setClockFontStyle(fontStyle) },
                label = { Text(fontStyle.titleTr) },
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Saat Ölçeği",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "${(settings.clockSizeScale * 100).toInt()}%",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Slider(
            value = settings.clockSizeScale,
            onValueChange = { viewModel.setClockSizeScale(it) },
            valueRange = 0.8f..1.25f,
          )
        }
      }
    }

    // Section 3: Customizable Lock Screen Widgets Header
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Özelleştirilebilir Widget'lar",
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = "Kilit ekranında görünecek widget'ları aç, boyutlandır ve sırala.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        TextButton(
          onClick = { viewModel.resetWidgetsToDefault() },
          modifier = Modifier.testTag("reset_widgets_btn"),
        ) {
          Icon(
            imageVector = Icons.Outlined.RestartAlt,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Sıfırla")
        }
      }
    }

    // Reorderable & Configurable Widget Cards
    itemsIndexed(
      items = orderedWidgets,
      key = { _, item -> item.type.name },
    ) { index, widget ->
      WidgetConfigCard(
        config = widget,
        isFirst = index == 0,
        isLast = index == orderedWidgets.lastIndex,
        settings = settings,
        viewModel = viewModel,
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp),
      )
    }
  }
}

@Composable
private fun WidgetConfigCard(
  config: LockWidgetConfig,
  isFirst: Boolean,
  isLast: Boolean,
  settings: LockScreenSettings,
  viewModel: TevhidViewModel,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.testTag("widget_config_${config.type.name.lowercase()}"),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(
      width = 1.dp,
      color = if (config.enabled) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
      } else {
        MaterialTheme.colorScheme.outlineVariant
      },
    ),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = config.type.titleTr,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = config.type.descriptionTr,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Switch(
          checked = config.enabled,
          onCheckedChange = { enabled -> viewModel.toggleWidgetEnabled(config.type, enabled) },
          modifier = Modifier.testTag("widget_switch_${config.type.name.lowercase()}"),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = config.compact,
            onClick = { viewModel.toggleWidgetCompact(config.type) },
            label = { Text(if (config.compact) "Boyut: Sıkışık" else "Boyut: Detaylı") },
          )
        }

        Row {
          IconButton(
            onClick = { viewModel.moveWidget(config.type, -1) },
            enabled = !isFirst,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Filled.ArrowUpward,
              contentDescription = "Yukarı taşı",
            )
          }
          IconButton(
            onClick = { viewModel.moveWidget(config.type, 1) },
            enabled = !isLast,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Filled.ArrowDownward,
              contentDescription = "Aşağı taşı",
            )
          }
        }
      }

      // Per-widget customization options when enabled
      if (config.enabled) {
        when (config.type) {
          LockWidgetType.AYET_CARD -> {
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
            Text(
              text = "Ayet Görünümü ve Değişim",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = settings.showArabicText,
                onClick = { viewModel.setVerseDisplayOptions(showArabic = !settings.showArabicText) },
                label = { Text("Arapça Metin") },
              )
              FilterChip(
                selected = settings.showTurkishMeal,
                onClick = { viewModel.setVerseDisplayOptions(showTurkish = !settings.showTurkishMeal) },
                label = { Text("Türkçe Meal") },
              )
              FilterChip(
                selected = settings.showSurahBadge,
                onClick = { viewModel.setVerseDisplayOptions(showSurahBadge = !settings.showSurahBadge) },
                label = { Text("Sure Adı") },
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              VerseChangeMode.entries.forEach { mode ->
                FilterChip(
                  selected = settings.verseChangeMode == mode,
                  onClick = { viewModel.setVerseChangeMode(mode) },
                  label = { Text(mode.titleTr) },
                )
              }
            }
          }

          LockWidgetType.PRAYER_TIMES -> {
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
            Text(
              text = "Vakit Şehri (${settings.selectedCity.name})",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              TurkishCity.presets.forEach { city ->
                FilterChip(
                  selected = settings.selectedCity.id == city.id,
                  onClick = { viewModel.setSelectedCity(city) },
                  label = { Text(city.name) },
                )
              }
            }
          }

          LockWidgetType.ZIKIRMATIK -> {
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
            Text(
              text = "Tesbihat ve Hedef",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              LockScreenSettings.zikirPhrases.forEachIndexed { idx, phrase ->
                FilterChip(
                  selected = settings.zikirPhraseIndex == idx,
                  onClick = { viewModel.setZikirPhraseIndex(idx) },
                  label = { Text(phrase) },
                )
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              listOf(33, 99, 100).forEach { target ->
                FilterChip(
                  selected = settings.zikirTarget == target,
                  onClick = { viewModel.setZikirTarget(target) },
                  label = { Text("Hedef: $target") },
                )
              }
              Spacer(modifier = Modifier.weight(1f))
              OutlinedButton(onClick = { viewModel.resetZikir() }) {
                Text("Sıfırla")
              }
            }
          }

          LockWidgetType.DAILY_NIYET -> {
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
            var draft by remember(settings.dailyNiyetText) {
              mutableStateOf(settings.dailyNiyetText)
            }
            OutlinedTextField(
              value = draft,
              onValueChange = {
                draft = it
                viewModel.setDailyNiyet(it)
              },
              label = { Text("Günün Niyeti / Dua Notun") },
              modifier = Modifier.fillMaxWidth(),
              maxLines = 3,
              shape = RoundedCornerShape(14.dp),
            )
          }

          LockWidgetType.HIJRI_DATE,
          LockWidgetType.ESMA_UL_HUSNA -> Unit
        }
      }
    }
  }
}
