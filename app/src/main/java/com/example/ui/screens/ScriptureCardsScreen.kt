package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AartiCategory
import com.example.data.AartiData
import com.example.data.ChalisaCategory
import com.example.data.ChalisaData
import com.example.data.MantraCategory
import com.example.data.MantraData
import com.example.data.PortalSection
import com.example.data.ScriptureItem
import com.example.data.ScriptureType
import com.example.ui.BhaktiUiState
import com.example.ui.components.SectionHeadingBar
import com.example.ui.components.SymbolAvatar
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.Marigold
import com.example.ui.theme.Maroon
import com.example.ui.theme.MaroonLight
import com.example.ui.theme.Parchment
import com.example.ui.theme.Saffron

@Composable
fun ScriptureCardsScreen(
  state: BhaktiUiState,
  onSearchChange: (String) -> Unit,
  onCategorySelect: (ChalisaCategory) -> Unit,
  onAartiCategorySelect: (AartiCategory) -> Unit,
  onMantraCategorySelect: (MantraCategory) -> Unit,
  onOpenItem: (String) -> Unit,
  onToggleBookmark: (String) -> Unit,
  onResetFilters: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val cards = state.filteredCards
  val (heading, subheading) =
    when (state.activeSection) {
      PortalSection.CHALISAS ->
        "Sacred Chalisa Collection (श्री चालीसा संग्रह)" to
          "Recite complete 40-verse Chalisas of major and local deities with Audio Path & 108-bead Jap Mala."
      PortalSection.AARTIS ->
        "Sampoorna Aarti Sangrah (सम्पूर्ण आरती संग्रह)" to
          "Sing traditional & regional deity Aartis with interactive Virtual Pooja Thali & Temple Ghanti."
      PortalSection.MANTRAS ->
        "Sacred Deity Mantras (श्री देव मंत्र संग्रह)" to
          "Chant Beej, Gayatri, protection, and regional deity mantras with Bhavarth meaning & Jap Mala."
      else ->
        "Saved Favorites & Bookmarks (पसंदीदा संग्रह)" to
          "Quick access to your saved Chalisas, Aartis, Mantras, Sunderkand Prasangs, and Ramayan Kands."
    }

  LazyVerticalGrid(
    columns = GridCells.Adaptive(minSize = 290.dp),
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Heading + Search + Category Filter Chips span full width
    item(span = { GridItemSpan(maxLineSpan) }) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeadingBar(title = heading, subtitle = subheading)

        OutlinedTextField(
          value = state.searchQuery,
          onValueChange = onSearchChange,
          modifier = Modifier.fillMaxWidth().testTag("search_input"),
          singleLine = true,
          shape = CircleShape,
          placeholder = {
            Text(
              text = stringResource(R.string.search_hint),
              style = MaterialTheme.typography.bodySmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = "Search",
              tint = Saffron,
            )
          },
          trailingIcon = {
            if (state.searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchChange("") },
                modifier = Modifier.testTag("clear_search_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Clear,
                  contentDescription = "Clear search",
                )
              }
            }
          },
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GoldBorder,
              unfocusedBorderColor = GoldBorder.copy(alpha = 0.65f),
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
        )

        if (state.activeSection == PortalSection.CHALISAS) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ChalisaCategory.entries.forEach { category ->
              val count =
                if (category == ChalisaCategory.ALL) ChalisaData.items.size
                else ChalisaData.items.count { it.category == category }
              val selected = state.activeCategory == category
              FilterChip(
                selected = selected,
                onClick = { onCategorySelect(category) },
                modifier = Modifier.testTag("category_chip_${category.name.lowercase()}"),
                label = {
                  Text(
                    text = "${category.labelEn} / ${category.labelHi} ($count)",
                    style = MaterialTheme.typography.labelMedium,
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Maroon,
                    selectedLabelColor = Marigold,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = GoldBorder.copy(alpha = 0.55f),
                    selectedBorderColor = GoldBorder,
                  ),
              )
            }
          }
        } else if (state.activeSection == PortalSection.AARTIS) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AartiCategory.entries.forEach { category ->
              val count =
                if (category == AartiCategory.ALL) AartiData.items.size
                else AartiData.items.count { it.aartiCategory == category }
              val selected = state.activeAartiCategory == category
              FilterChip(
                selected = selected,
                onClick = { onAartiCategorySelect(category) },
                modifier = Modifier.testTag("aarti_chip_${category.name.lowercase()}"),
                label = {
                  Text(
                    text = "${category.labelEn} / ${category.labelHi} ($count)",
                    style = MaterialTheme.typography.labelMedium,
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Maroon,
                    selectedLabelColor = Marigold,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = GoldBorder.copy(alpha = 0.55f),
                    selectedBorderColor = GoldBorder,
                  ),
              )
            }
          }
        } else if (state.activeSection == PortalSection.MANTRAS) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            MantraCategory.entries.forEach { category ->
              val count =
                if (category == MantraCategory.ALL) MantraData.items.size
                else MantraData.items.count { it.mantraCategory == category }
              val selected = state.activeMantraCategory == category
              FilterChip(
                selected = selected,
                onClick = { onMantraCategorySelect(category) },
                modifier = Modifier.testTag("mantra_chip_${category.name.lowercase()}"),
                label = {
                  Text(
                    text = "${category.labelEn} / ${category.labelHi} ($count)",
                    style = MaterialTheme.typography.labelMedium,
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Maroon,
                    selectedLabelColor = Marigold,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = GoldBorder.copy(alpha = 0.55f),
                    selectedBorderColor = GoldBorder,
                  ),
              )
            }
          }
        }
      }
    }

    if (cards.isEmpty()) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        EmptyHymnsCard(onReset = onResetFilters)
      }
    } else {
      items(items = cards, key = { it.id }) { item ->
        ScriptureCard(
          item = item,
          isBookmarked = item.id in state.bookmarks,
          onOpen = { onOpenItem(item.id) },
          onToggleBookmark = { onToggleBookmark(item.id) },
        )
      }
    }
  }
}

@Composable
private fun ScriptureCard(
  item: ScriptureItem,
  isBookmarked: Boolean,
  onOpen: () -> Unit,
  onToggleBookmark: () -> Unit,
) {
  val badgeText =
    when (item.type) {
      ScriptureType.CHALISA ->
        if (item.category == ChalisaCategory.LOCAL_DEITIES) "40 Verses • Local"
        else if (item.isFullText) "40 Verses"
        else "Essential"
      ScriptureType.AARTI ->
        if (item.aartiCategory == AartiCategory.LOCAL_DEITIES) "🪔 Regional" else "🪔 Aarti"
      ScriptureType.MANTRA -> "📿 ${item.verses.size} Mantras"
      ScriptureType.SUNDERKAND -> "Prasang ${item.number}"
      ScriptureType.RAMAYAN -> "Kand ${item.number}"
    }
  val ctaLabel =
    when (item.type) {
      ScriptureType.CHALISA -> "चालीसा पढ़ें • Read Chalisa"
      ScriptureType.AARTI -> "आरती करें • Sing Aarti"
      ScriptureType.MANTRA -> "मंत्र जप करें • Chant Mantras"
      ScriptureType.SUNDERKAND -> "पाठ पढ़ें • Read Prasang"
      ScriptureType.RAMAYAN -> "काण्ड पढ़ें • Read Kand"
    }

  Card(
    modifier = Modifier.fillMaxWidth().testTag("scripture_card_${item.id}").clickable(onClick = onOpen),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.25.dp, GoldBorder.copy(alpha = 0.55f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(5.dp)
            .background(Brush.horizontalGradient(listOf(Saffron, Marigold, Maroon)))
      )

      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          SymbolAvatar(symbol = item.symbol)

          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.tertiaryContainer,
              border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.5f)),
            ) {
              Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Spacer(Modifier.width(4.dp))
            IconButton(
              onClick = onToggleBookmark,
              modifier = Modifier.size(48.dp).testTag("bookmark_btn_${item.id}"),
            ) {
              Icon(
                imageVector = if (isBookmarked) Icons.Filled.Star else Icons.Outlined.Star,
                contentDescription =
                  if (isBookmarked) stringResource(R.string.remove_bookmark)
                  else stringResource(R.string.bookmark),
                tint = if (isBookmarked) Saffron else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Spacer(Modifier.height(8.dp))

        Text(
          text = item.nameHi,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = item.nameEn,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(top = 2.dp),
        )

        Spacer(Modifier.height(8.dp))

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(0.8.dp, GoldBorder.copy(alpha = 0.35f)),
        ) {
          Text(
            text = "🗓️ ${item.day}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }

        Spacer(Modifier.height(8.dp))

        Text(
          text = item.summary,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(14.dp))

        Button(
          onClick = onOpen,
          modifier = Modifier.fillMaxWidth().testTag("read_btn_${item.id}"),
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = Maroon,
              contentColor = Parchment,
            ),
          contentPadding = PaddingValues(vertical = 10.dp),
        ) {
          Text(text = ctaLabel, style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun EmptyHymnsCard(onReset: () -> Unit) {
  Card(
    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(text = "🪔", fontSize = 38.sp)
      Spacer(Modifier.height(10.dp))
      Text(
        text = stringResource(R.string.empty_hymns_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.empty_hymns_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(16.dp))
      Button(
        onClick = onReset,
        modifier = Modifier.testTag("reset_filters_button"),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Saffron, contentColor = Color.White),
      ) {
        Text(text = stringResource(R.string.reset_filters))
      }
    }
  }
}
