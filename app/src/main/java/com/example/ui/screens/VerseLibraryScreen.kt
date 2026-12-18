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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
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
import com.example.ui.components.TevhidFilterPill
import com.example.ui.components.TevhidHairlineCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EucalyptusElevated
import com.example.ui.theme.EucalyptusInset
import com.example.ui.theme.MossBackground
import com.example.ui.theme.OffWhiteText
import com.example.ui.theme.SageHairline
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.SandCream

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
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Column {
            Text(
              text = "Ayetler",
              style = MaterialTheme.typography.titleLarge,
              color = OffWhiteText,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Kilit ekranı için kategori veya ayet seçin",
              style = MaterialTheme.typography.bodyMedium,
              color = SageMutedText,
            )
          }
          Text(
            text = "${filteredVerses.size} ayet",
            style = MaterialTheme.typography.labelLarge,
            color = ChampagneGold,
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          leadingIcon = {
            Icon(
              imageVector = Icons.Outlined.Search,
              contentDescription = null,
              tint = SageMutedText,
            )
          },
          placeholder = { Text("Sure veya meal ara...", color = SageMutedText) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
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
            .testTag("verse_search_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TevhidFilterPill(
            label = "Tümü",
            selected = !onlyFavorites && settings.selectedCategory == null,
            onClick = {
              onlyFavorites = false
              viewModel.setSelectedCategory(null)
            },
          )
          TevhidFilterPill(
            label = "Favoriler (${settings.favoriteVerseIds.size})",
            selected = onlyFavorites,
            onClick = { onlyFavorites = !onlyFavorites },
          )
          VerseCategory.entries.forEach { cat ->
            TevhidFilterPill(
              label = cat.labelTr,
              selected = settings.selectedCategory == cat,
              onClick = {
                viewModel.setSelectedCategory(if (settings.selectedCategory == cat) null else cat)
              },
            )
          }
        }
      }
    }

    if (filteredVerses.isEmpty()) {
      item {
        TevhidHairlineCard(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "Eşleşen ayet bulunamadı",
              style = MaterialTheme.typography.titleMedium,
              color = OffWhiteText,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Arama veya kategori filtresini temizleyin",
              style = MaterialTheme.typography.bodyMedium,
              color = SageMutedText,
            )
          }
        }
      }
    } else {
      items(items = filteredVerses, key = { it.id }) { verse ->
        val isActive = verse.id == settings.currentVerseId
        val isFav = verse.id in settings.favoriteVerseIds
        TevhidHairlineCard(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp),
          highlighted = isActive,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              color = ChampagneGold.copy(alpha = 0.14f),
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.28f)),
            ) {
              Text(
                text = "${verse.reference} • ${verse.category.labelTr}",
                style = MaterialTheme.typography.labelLarge,
                color = ChampagneGold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = { viewModel.toggleFavoriteVerse(verse.id) }) {
                Icon(
                  imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                  contentDescription = "Favorile",
                  tint = if (isFav) SandCream else SageMutedText,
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
                  tint = SageMutedText,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
              text = verse.arabic,
              fontFamily = AmiriFontFamily,
              fontSize = 22.sp,
              lineHeight = 36.sp,
              color = ChampagneGold,
              textAlign = TextAlign.Right,
              modifier = Modifier.fillMaxWidth(),
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "“${verse.turkish}”",
            style = MaterialTheme.typography.bodyLarge,
            color = OffWhiteText,
          )
          Spacer(modifier = Modifier.height(14.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            Surface(
              onClick = { viewModel.selectVerse(verse.id) },
              modifier = Modifier.heightIn(min = 48.dp),
              shape = RoundedCornerShape(12.dp),
              color = if (isActive) SandCream else EucalyptusElevated,
              border = if (isActive) null else BorderStroke(1.dp, SageHairline),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (isActive) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MossBackground,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Kilit Ekranında Aktif",
                    style = MaterialTheme.typography.labelLarge,
                    color = MossBackground,
                  )
                } else {
                  Text(
                    text = "Kilit Ekranına Seç",
                    style = MaterialTheme.typography.labelLarge,
                    color = SandCream,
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
