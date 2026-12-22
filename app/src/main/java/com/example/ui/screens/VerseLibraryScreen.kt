package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.VerseRepository
import com.example.model.LockScreenSettings
import com.example.model.VerseCategory
import com.example.ui.TevhidViewModel
import com.example.ui.components.AnimatedVerseSwitcher
import com.example.ui.components.TevhidFilterPill
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CopperAccent
import com.example.ui.theme.DeepSlateInk
import com.example.ui.theme.IznikMidnight
import com.example.ui.theme.IznikSkySoft
import com.example.ui.theme.IznikTeal
import com.example.ui.theme.MutedSlateInk
import com.example.ui.theme.PorcelainHairline
import com.example.ui.theme.TileWhite

@Composable
fun VerseLibraryScreen(
  settings: LockScreenSettings,
  viewModel: TevhidViewModel,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val verseTick by viewModel.verseChangeTick.collectAsStateWithLifecycle()
  var query by remember { mutableStateOf("") }
  var onlyFavorites by remember { mutableStateOf(false) }

  val activeVerse = remember(settings.currentVerseId) {
    VerseRepository.findById(settings.currentVerseId)
  }

  val categoryCounts = remember {
    VerseCategory.entries.associateWith { cat ->
      VerseRepository.verses.count { it.category == cat }
    }
  }

  val filteredVerses = remember(
    query,
    onlyFavorites,
    settings.selectedCategory,
    settings.favoriteVerseIds,
  ) {
    VerseRepository.verses.filter { verse ->
      val matchesFav = !onlyFavorites || verse.id in settings.favoriteVerseIds
      val matchesCat = settings.selectedCategory == null || verse.category == settings.selectedCategory
      val matchesQuery = query.isBlank() ||
        verse.surahName.contains(query, ignoreCase = true) ||
        verse.turkish.contains(query, ignoreCase = true)
      matchesFav && matchesCat && matchesQuery
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // 1. Editorial Featured Verse Banner
    item {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        shape = RoundedCornerShape(24.dp),
        color = IznikMidnight,
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "SEÇİLİ AYET • ${VerseRepository.verses.size} AYET ARŞİVİ",
              style = MaterialTheme.typography.labelSmall,
              color = CopperAccent,
            )
            Button(
              onClick = { viewModel.nextVerse() },
              shape = RoundedCornerShape(50),
              colors = ButtonDefaults.buttonColors(
                containerColor = CopperAccent,
                contentColor = Color.White,
              ),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Değiştir", style = MaterialTheme.typography.labelLarge)
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
          AnimatedVerseSwitcher(
            verse = activeVerse,
            transitionStyle = settings.verseTransitionStyle,
            tick = verseTick,
          ) { v ->
            Column {
              Text(
                text = v.reference,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.78f),
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "“${v.turkish}”",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    // 2. Pill Search & Category Count Chips
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
      ) {
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          leadingIcon = {
            Icon(
              imageVector = Icons.Outlined.Search,
              contentDescription = null,
              tint = MutedSlateInk,
            )
          },
          placeholder = { Text("Sure veya meal ara...", color = MutedSlateInk) },
          singleLine = true,
          shape = RoundedCornerShape(50),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = IznikTeal,
            unfocusedBorderColor = PorcelainHairline,
            focusedContainerColor = TileWhite,
            unfocusedContainerColor = TileWhite,
            focusedTextColor = DeepSlateInk,
            unfocusedTextColor = DeepSlateInk,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("verse_search_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TevhidFilterPill(
            label = "Tümü · ${VerseRepository.verses.size}",
            selected = !onlyFavorites && settings.selectedCategory == null,
            onClick = {
              onlyFavorites = false
              viewModel.setSelectedCategory(null)
            },
          )
          TevhidFilterPill(
            label = "Favoriler · ${settings.favoriteVerseIds.size}",
            selected = onlyFavorites,
            onClick = { onlyFavorites = !onlyFavorites },
          )
          VerseCategory.entries.forEach { cat ->
            TevhidFilterPill(
              label = "${cat.labelTr} · ${categoryCounts[cat] ?: 0}",
              selected = settings.selectedCategory == cat,
              onClick = {
                viewModel.setSelectedCategory(if (settings.selectedCategory == cat) null else cat)
              },
            )
          }
        }
      }
    }

    // 3. Magazine-Style Left-Accent Verse Rows
    if (filteredVerses.isEmpty()) {
      item {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp),
          shape = RoundedCornerShape(18.dp),
          color = TileWhite,
          border = BorderStroke(1.dp, PorcelainHairline),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "Eşleşen ayet bulunamadı",
              style = MaterialTheme.typography.titleMedium,
              color = IznikMidnight,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Arama veya kategori filtresini temizleyin",
              style = MaterialTheme.typography.bodyMedium,
              color = MutedSlateInk,
            )
          }
        }
      }
    } else {
      items(items = filteredVerses, key = { it.id }) { verse ->
        val isActive = verse.id == settings.currentVerseId
        val isFav = verse.id in settings.favoriteVerseIds
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp),
          shape = RoundedCornerShape(18.dp),
          color = TileWhite,
          border = BorderStroke(
            width = 1.dp,
            color = if (isActive) CopperAccent else PorcelainHairline,
          ),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(IntrinsicSize.Min),
          ) {
            // Architectural left rail accent bar
            Box(
              modifier = Modifier
                .width(5.dp)
                .fillMaxHeight()
                .background(if (isActive) CopperAccent else IznikTeal),
            )
            Column(
              modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${verse.reference} • ${verse.category.labelTr}",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (isActive) CopperAccent else IznikTeal,
                  modifier = Modifier.weight(1f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                  IconButton(onClick = { viewModel.toggleFavoriteVerse(verse.id) }) {
                    Icon(
                      imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                      contentDescription = "Favorile",
                      tint = if (isFav) CopperAccent else MutedSlateInk,
                    )
                  }
                  IconButton(
                    onClick = {
                      val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                          Intent.EXTRA_TEXT,
                          "${verse.arabic}\n\n“${verse.turkish}”\n(${verse.reference} — Tevhid)",
                        )
                      }
                      context.startActivity(Intent.createChooser(shareIntent, "Ayeti Paylaş"))
                    },
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Share,
                      contentDescription = "Ayeti paylaş",
                      tint = MutedSlateInk,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(4.dp))
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                  text = verse.arabic,
                  fontFamily = AmiriFontFamily,
                  fontSize = 21.sp,
                  lineHeight = 35.sp,
                  color = IznikMidnight,
                  textAlign = TextAlign.Right,
                  modifier = Modifier.fillMaxWidth(),
                )
              }
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "“${verse.turkish}”",
                style = MaterialTheme.typography.bodyLarge,
                color = DeepSlateInk,
              )
              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
              ) {
                Surface(
                  onClick = { viewModel.selectVerse(verse.id) },
                  modifier = Modifier.heightIn(min = 48.dp),
                  shape = RoundedCornerShape(50),
                  color = if (isActive) CopperAccent else IznikSkySoft,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    if (isActive) {
                      Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Kilit Ekranında Aktif",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                      )
                    } else {
                      Text(
                        text = "Kilit Ekranına Seç",
                        style = MaterialTheme.typography.labelLarge,
                        color = IznikMidnight,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
