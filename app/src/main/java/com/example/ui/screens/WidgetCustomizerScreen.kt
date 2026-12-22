package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ClockFontStyle
import com.example.model.LockScreenSettings
import com.example.model.LockThemeStyle
import com.example.model.LockWidgetConfig
import com.example.model.LockWidgetType
import com.example.model.TurkishCity
import com.example.model.VerseChangeMode
import com.example.model.VerseTransitionStyle
import com.example.ui.TevhidViewModel
import com.example.ui.components.TevhidFilterPill
import com.example.ui.components.TevhidHairlineCard
import com.example.ui.components.TevhidSegmentedControl
import com.example.ui.components.TevhidSwitch
import com.example.ui.components.TevhidThinSlider
import com.example.ui.components.paletteForTheme
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CopperAccent
import com.example.ui.theme.DeepSlateInk
import com.example.ui.theme.IznikMidnight
import com.example.ui.theme.IznikSkySoft
import com.example.ui.theme.IznikTeal
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlateInk
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PorcelainHairline
import com.example.ui.theme.RecessedSlate
import com.example.ui.theme.TileWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
  val liveClockText = remember {
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
  }
  val previewFontFamily = when (settings.clockFontStyle) {
    ClockFontStyle.MODERN_SANS -> PlusJakartaFontFamily
    ClockFontStyle.EDITORIAL_SERIF -> PlayfairFontFamily
    ClockFontStyle.TABULAR_MONO -> JetBrainsMonoFontFamily
    ClockFontStyle.CALLIGRAPHIC_AMIRI -> AmiriFontFamily
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // 1. Live Clock Typography Studio Banner
    item {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        shape = RoundedCornerShape(24.dp),
        color = IznikMidnight,
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "WIDGET & TEMA STÜDYOSU",
            style = MaterialTheme.typography.labelSmall,
            color = CopperAccent,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = liveClockText,
            style = TextStyle(
              fontFamily = previewFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = (54 * settings.clockSizeScale).sp,
              color = Color.White,
            ),
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ClockFontStyle.entries.forEach { fontStyle ->
              val selected = settings.clockFontStyle == fontStyle
              Surface(
                onClick = { viewModel.setClockFontStyle(fontStyle) },
                shape = RoundedCornerShape(50),
                color = if (selected) CopperAccent else Color.White.copy(alpha = 0.12f),
                modifier = Modifier.heightIn(min = 48.dp),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                  Text(
                    text = fontStyle.titleTr,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                  )
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Ölçek",
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.72f),
            )
            Spacer(modifier = Modifier.width(10.dp))
            TevhidThinSlider(
              value = settings.clockSizeScale,
              onValueChange = { viewModel.setClockSizeScale(it) },
              valueRange = 0.8f..1.25f,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "%${(settings.clockSizeScale * 100).toInt()}",
              style = MaterialTheme.typography.labelLarge,
              color = CopperAccent,
            )
          }
        }
      }
    }

    // 2. Tall Poster Theme Carousel
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
      ) {
        Text(
          text = "Duvar Kağıdı",
          style = MaterialTheme.typography.titleLarge,
          color = IznikMidnight,
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          LockThemeStyle.entries.forEach { style ->
            val selected = settings.themeStyle == style
            val palette = paletteForTheme(style)
            val thumbRes = when (style) {
              LockThemeStyle.MOSQUE_TWILIGHT -> R.drawable.lock_mosque_dusk
              LockThemeStyle.BURSA_ULU_CAMII -> R.drawable.img_bursa_ulu_camii
              LockThemeStyle.MEDINA_EMERALD -> R.drawable.img_medine_mescid
              LockThemeStyle.KAABA_OBSIDIAN -> R.drawable.img_mekke_kabe
              else -> null
            }
            Surface(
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
                .width(126.dp)
                .height(164.dp)
                .testTag("theme_card_${style.name.lowercase()}"),
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) CopperAccent else PorcelainHairline,
              ),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(Brush.verticalGradient(palette.gradientColors)),
              ) {
                if (thumbRes != null) {
                  Image(
                    painter = painterResource(id = thumbRes),
                    contentDescription = style.titleTr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .background(
                      Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xBA0F2433)),
                        startY = 120f,
                      )
                    ),
                )
                if (style == LockThemeStyle.CUSTOM_PHOTO) {
                  Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = "Fotoğraf seç",
                    tint = Color.White,
                    modifier = Modifier
                      .align(Alignment.Center)
                      .size(28.dp),
                  )
                } else if (selected) {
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

        if (settings.themeStyle == LockThemeStyle.CUSTOM_PHOTO) {
          Spacer(modifier = Modifier.height(12.dp))
          TevhidHairlineCard(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Fotoğraf Karartma",
                style = MaterialTheme.typography.titleMedium,
                color = IznikMidnight,
              )
              TextButton(
                onClick = {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                },
                modifier = Modifier.heightIn(min = 48.dp),
              ) {
                Text("Değiştir", color = CopperAccent)
              }
            }
            TevhidThinSlider(
              value = settings.wallpaperDimAlpha,
              onValueChange = { viewModel.setWallpaperDimAlpha(it) },
              valueRange = 0.15f..0.8f,
            )
          }
        }
      }
    }

    // 3. Reorderable Widget Header
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Kilit Widget'ları",
          style = MaterialTheme.typography.titleLarge,
          color = IznikMidnight,
        )
        TextButton(
          onClick = { viewModel.resetWidgetsToDefault() },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("reset_widgets_btn"),
        ) {
          Icon(
            imageVector = Icons.Outlined.RestartAlt,
            contentDescription = null,
            tint = CopperAccent,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Sıfırla", color = CopperAccent)
        }
      }
    }

    itemsIndexed(
      items = orderedWidgets,
      key = { _, item -> item.type.name },
    ) { index, widget ->
      WidgetConfigCard(
        position = index + 1,
        config = widget,
        isFirst = index == 0,
        isLast = index == orderedWidgets.lastIndex,
        settings = settings,
        viewModel = viewModel,
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
      )
    }
  }
}

@Composable
private fun WidgetConfigCard(
  position: Int,
  config: LockWidgetConfig,
  isFirst: Boolean,
  isLast: Boolean,
  settings: LockScreenSettings,
  viewModel: TevhidViewModel,
  modifier: Modifier = Modifier,
) {
  TevhidHairlineCard(
    modifier = modifier.testTag("widget_config_${config.type.name.lowercase()}"),
    highlighted = config.enabled,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(if (config.enabled) IznikTeal else RecessedSlate),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "$position",
            style = MaterialTheme.typography.labelLarge,
            color = if (config.enabled) Color.White else MutedSlateInk,
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = config.type.titleTr,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = IznikMidnight,
          )
          Text(
            text = config.type.descriptionTr,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSlateInk,
          )
        }
      }
      Spacer(modifier = Modifier.width(10.dp))
      TevhidSwitch(
        checked = config.enabled,
        onCheckedChange = { enabled -> viewModel.toggleWidgetEnabled(config.type, enabled) },
        modifier = Modifier.testTag("widget_switch_${config.type.name.lowercase()}"),
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TevhidSegmentedControl(
        items = listOf(true, false),
        selectedItem = config.compact,
        labelFor = { compact -> if (compact) "Sıkışık" else "Detaylı" },
        onSelect = { targetCompact ->
          if (targetCompact != config.compact) {
            viewModel.toggleWidgetCompact(config.type)
          }
        },
        modifier = Modifier.weight(1f),
      )

      Spacer(modifier = Modifier.width(8.dp))

      Row {
        IconButton(
          onClick = { viewModel.moveWidget(config.type, -1) },
          enabled = !isFirst,
        ) {
          Icon(
            imageVector = Icons.Filled.ArrowUpward,
            contentDescription = "Yukarı taşı",
            tint = if (!isFirst) IznikTeal else MutedSlateInk.copy(alpha = 0.3f),
          )
        }
        IconButton(
          onClick = { viewModel.moveWidget(config.type, 1) },
          enabled = !isLast,
        ) {
          Icon(
            imageVector = Icons.Filled.ArrowDownward,
            contentDescription = "Aşağı taşı",
            tint = if (!isLast) IznikTeal else MutedSlateInk.copy(alpha = 0.3f),
          )
        }
      }
    }

    if (config.enabled) {
      when (config.type) {
        LockWidgetType.AYET_CARD -> {
          HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            thickness = 1.dp,
            color = PorcelainHairline,
          )
          Text(
            text = "Görünüm, Değişim & Animasyon",
            style = MaterialTheme.typography.labelLarge,
            color = CopperAccent,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TevhidFilterPill(
              label = "Arapça",
              selected = settings.showArabicText,
              onClick = { viewModel.setVerseDisplayOptions(showArabic = !settings.showArabicText) },
            )
            TevhidFilterPill(
              label = "Meal",
              selected = settings.showTurkishMeal,
              onClick = { viewModel.setVerseDisplayOptions(showTurkish = !settings.showTurkishMeal) },
            )
            TevhidFilterPill(
              label = "Sure Adı",
              selected = settings.showSurahBadge,
              onClick = { viewModel.setVerseDisplayOptions(showSurahBadge = !settings.showSurahBadge) },
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            VerseChangeMode.entries.forEach { mode ->
              TevhidFilterPill(
                label = mode.titleTr,
                selected = settings.verseChangeMode == mode,
                onClick = { viewModel.setVerseChangeMode(mode) },
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            VerseTransitionStyle.entries.forEach { anim ->
              TevhidFilterPill(
                label = anim.titleTr,
                selected = settings.verseTransitionStyle == anim,
                onClick = { viewModel.setVerseTransitionStyle(anim) },
              )
            }
          }
        }

        LockWidgetType.PRAYER_TIMES -> {
          HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            thickness = 1.dp,
            color = PorcelainHairline,
          )
          Text(
            text = "Şehir (${settings.selectedCity.name})",
            style = MaterialTheme.typography.labelLarge,
            color = CopperAccent,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TurkishCity.presets.forEach { city ->
              TevhidFilterPill(
                label = city.name,
                selected = settings.selectedCity.id == city.id,
                onClick = { viewModel.setSelectedCity(city) },
              )
            }
          }
        }

        LockWidgetType.ZIKIRMATIK -> {
          HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            thickness = 1.dp,
            color = PorcelainHairline,
          )
          Text(
            text = "Tesbihat ve Hedef",
            style = MaterialTheme.typography.labelLarge,
            color = CopperAccent,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LockScreenSettings.zikirPhrases.forEachIndexed { idx, phrase ->
              TevhidFilterPill(
                label = phrase,
                selected = settings.zikirPhraseIndex == idx,
                onClick = { viewModel.setZikirPhraseIndex(idx) },
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            listOf(33, 99, 100).forEach { target ->
              TevhidFilterPill(
                label = "$target",
                selected = settings.zikirTarget == target,
                onClick = { viewModel.setZikirTarget(target) },
              )
            }
            Spacer(modifier = Modifier.weight(1f))
            OutlinedButton(
              onClick = { viewModel.resetZikir() },
              shape = RoundedCornerShape(50),
              border = BorderStroke(1.dp, PorcelainHairline),
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = IznikSkySoft,
                contentColor = IznikMidnight,
              ),
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Text("Sıfırla")
            }
          }
        }

        LockWidgetType.DAILY_NIYET -> {
          HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            thickness = 1.dp,
            color = PorcelainHairline,
          )
          var draft by remember(settings.dailyNiyetText) {
            mutableStateOf(settings.dailyNiyetText)
          }
          OutlinedTextField(
            value = draft,
            onValueChange = {
              draft = it
              viewModel.setDailyNiyet(it)
            },
            label = { Text("Günün Niyeti") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = IznikTeal,
              unfocusedBorderColor = PorcelainHairline,
              focusedContainerColor = TileWhite,
              unfocusedContainerColor = RecessedSlate,
              focusedTextColor = DeepSlateInk,
              unfocusedTextColor = DeepSlateInk,
            ),
          )
        }

        LockWidgetType.HIJRI_DATE,
        LockWidgetType.ESMA_UL_HUSNA -> Unit
      }
    }
  }
}
