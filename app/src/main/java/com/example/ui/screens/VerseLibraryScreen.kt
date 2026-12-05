package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VerseRepository
import com.example.model.LockScreenSettings
import com.example.model.VerseCategory
import com.example.ui.TevhidViewModel
import com.example.ui.theme.AmiriFontFamily

@Composable
fun VerseLibraryScreen(
  settings: LockScreenSettings,
  viewModel: TevhidViewModel,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var query by remember { mutableStateOf("") }
  var onlyFavorites by remember { mutableStateOf(false) }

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
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp),
      ) {
        Text(
          text = "Ayet Arşivi ve Favoriler",
          style = MaterialTheme.typography.titleLarge,
        )
        Text(
          text = "Kilit ekranında öncelikli gösterilecek kategori veya ayeti seç.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
          placeholder = { Text("Sure adı veya meal ara...") },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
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
          FilterChip(
            selected = !onlyFavorites && settings.selectedCategory == null,
            onClick = {
              onlyFavorites = false
              viewModel.setSelectedCategory(null)
            },
            label = { Text("Tümü") },
          )
          FilterChip(
            selected = onlyFavorites,
            onClick = { onlyFavorites = !onlyFavorites },
            label = { Text("Favoriler (${settings.favoriteVerseIds.size})") },
          )
          VerseCategory.entries.forEach { cat ->
            FilterChip(
              selected = settings.selectedCategory == cat,
              onClick = {
                viewModel.setSelectedCategory(if (settings.selectedCategory == cat) null else cat)
              },
              label = { Text(cat.labelTr) },
            )
          }
        }
      }
    }

    if (filteredVerses.isEmpty()) {
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Arama filtresini veya kategori seçimini temizleyip tekrar deneyin.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(items = filteredVerses, key = { it.id }) { verse ->
        val isActive = verse.id == settings.currentVerseId
        val isFav = verse.id in settings.favoriteVerseIds
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(
            width = if (isActive) 1.5.dp else 0.8.dp,
            color = if (isActive) {
              MaterialTheme.colorScheme.primary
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
              Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "${verse.reference} • ${verse.category.labelTr}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }

              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.toggleFavoriteVerse(verse.id) }) {
                  Icon(
                    imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorile",
                    tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
              Text(
                text = verse.arabic,
                fontFamily = AmiriFontFamily,
                fontSize = 22.sp,
                lineHeight = 36.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth(),
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "“${verse.turkish}”",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
            ) {
              FilledTonalButton(
                onClick = { viewModel.selectVerse(verse.id) },
                shape = RoundedCornerShape(12.dp),
              ) {
                if (isActive) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Kilit Ekranında Aktif")
                } else {
                  Text("Kilit Ekranına Seç")
                }
              }
            }
          }
        }
      }
    }
  }
}
