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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EpicData
import com.example.data.PortalSection
import com.example.data.ScriptureItem
import com.example.data.ScriptureType
import com.example.ui.BhaktiUiState
import com.example.ui.components.SymbolAvatar
import com.example.ui.theme.EmeraldSacred
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.Marigold
import com.example.ui.theme.Maroon
import com.example.ui.theme.MaroonDeep
import com.example.ui.theme.MaroonLight
import com.example.ui.theme.Parchment
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.Saffron

@Composable
fun SunderkandScreen(
  state: BhaktiUiState,
  onOpenPrasang: (Int) -> Unit,
  onToggleBookmark: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val completed = state.sunderkandCompletedCount
  val total = EpicData.sunderkand.size
  val progress = if (total > 0) completed.toFloat() / total else 0f

  LazyVerticalGrid(
    columns = GridCells.Adaptive(minSize = 300.dp),
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(span = { GridItemSpan(maxLineSpan) }) {
      Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, GoldBorder),
        colors = CardDefaults.cardColors(containerColor = Maroon),
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .background(Brush.horizontalGradient(listOf(Maroon, MaroonLight, Maroon)))
              .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            color = Marigold.copy(alpha = 0.18f),
            shape = CircleShape,
            border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.55f)),
          ) {
            Text(
              text = "गोस्वामी तुलसीदास कृत श्रीरामचरितमानस • पञ्चम सोपान",
              style = MaterialTheme.typography.labelSmall,
              color = Marigold,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }

          Text(
            text = "श्री सुन्दरकाण्ड पाठ (Sampoorna Sunderkand)",
            style = MaterialTheme.typography.headlineSmall,
            color = Marigold,
          )
          Text(
            text =
              "The fifth canto of Shri Ramcharitmanas celebrating Hanuman Ji’s leap across the ocean, discovery of Mata Sita in Ashok Vatika, Lanka Dahan, Vibhishana’s surrender, and Ram Setu.",
            style = MaterialTheme.typography.bodySmall,
            color = ParchmentDark.copy(alpha = 0.92f),
          )

          Surface(
            color = MaroonDeep.copy(alpha = 0.72f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.45f)),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "READING PROGRESS",
                  style = MaterialTheme.typography.labelSmall,
                  color = ParchmentDark,
                )
                Text(
                  text = "$completed / $total Prasangs",
                  style = MaterialTheme.typography.labelLarge,
                  color = Marigold,
                )
              }
              Spacer(Modifier.height(6.dp))
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                color = Marigold,
                trackColor = Maroon,
              )
              Spacer(Modifier.height(10.dp))
              Button(
                onClick = { onOpenPrasang(0) },
                modifier = Modifier.fillMaxWidth().testTag("begin_parayan_button"),
                shape = RoundedCornerShape(12.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = Marigold,
                    contentColor = MaroonDeep,
                  ),
              ) {
                Text(
                  text = "Begin Parayan (Start Reading)",
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      }
    }

    itemsIndexed(items = EpicData.sunderkand, key = { _, item -> item.id }) { index, prasang ->
      EpicChapterCard(
        item = prasang,
        isDone = prasang.id in state.completedChapters,
        isBookmarked = prasang.id in state.bookmarks,
        badgeLabel = if (prasang.id in state.completedChapters) "✓ Completed" else "Prasang ${prasang.number}",
        buttonLabel = "प्रसंग पढ़ें • Read Prasang ${prasang.number}",
        onOpen = { onOpenPrasang(index) },
        onToggleBookmark = { onToggleBookmark(prasang.id) },
      )
    }
  }
}

@Composable
fun RamayanScreen(
  state: BhaktiUiState,
  onOpenKand: (Int) -> Unit,
  onOpenRamStuti: () -> Unit,
  onJumpToSunderkand: () -> Unit,
  onToggleBookmark: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyVerticalGrid(
    columns = GridCells.Adaptive(minSize = 310.dp),
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(span = { GridItemSpan(maxLineSpan) }) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(1.5.dp, GoldBorder),
          colors = CardDefaults.cardColors(containerColor = Maroon),
        ) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Maroon, MaroonLight, Maroon)))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              color = Marigold.copy(alpha = 0.18f),
              shape = CircleShape,
              border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.55f)),
            ) {
              Text(
                text = "सप्त सोपान • श्रीरामचरितमानस एवं वाल्मीकि रामायण सार",
                style = MaterialTheme.typography.labelSmall,
                color = Marigold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Text(
              text = "श्री रामायण — सप्त काण्ड दर्शन",
              style = MaterialTheme.typography.headlineSmall,
              color = Marigold,
            )
            Text(
              text =
                "Explore the sacred journey of Maryada Purushottam Bhagwan Shri Ram across all seven Kands—from Ayodhya to Lanka and Ram Rajya.",
              style = MaterialTheme.typography.bodySmall,
              color = ParchmentDark.copy(alpha = 0.92f),
            )
            Button(
              onClick = onOpenRamStuti,
              modifier = Modifier.testTag("ram_stuti_shortcut_button"),
              shape = RoundedCornerShape(12.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = Marigold,
                  contentColor = MaroonDeep,
                ),
            ) {
              Text("🪔 Shri Ram Stuti & Aarti", style = MaterialTheme.typography.labelLarge)
            }
          }
        }

        // Quick-jump Kand Pills
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          EpicData.ramayanKands.forEachIndexed { index, kand ->
            val isDone = kand.id in state.completedChapters
            Surface(
              modifier =
                Modifier.clip(CircleShape)
                  .testTag("ramayan_pill_${kand.number}")
                  .clickable { onOpenKand(index) },
              color = if (isDone) EmeraldSoft else MaterialTheme.colorScheme.surfaceVariant,
              border =
                BorderStroke(
                  1.dp,
                  if (isDone) EmeraldSacred else GoldBorder.copy(alpha = 0.6f),
                ),
              shape = CircleShape,
            ) {
              val shortTitle = kand.nameHi.substringBefore("(").trim()
              Text(
                text = "${kand.symbol} $shortTitle${if (isDone) " ✓" else ""}",
                style = MaterialTheme.typography.labelMedium,
                color = if (isDone) EmeraldSacred else MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              )
            }
          }
        }
      }
    }

    itemsIndexed(items = EpicData.ramayanKands, key = { _, item -> item.id }) { index, kand ->
      EpicChapterCard(
        item = kand,
        isDone = kand.id in state.completedChapters,
        isBookmarked = kand.id in state.bookmarks,
        badgeLabel = if (kand.id in state.completedChapters) "✓ Read" else "Kand ${kand.number} of 7",
        buttonLabel = "काण्ड दर्शन • Read Kand ${kand.number}",
        extraActionLabel = if (kand.number == 5) "12 Prasangs →" else null,
        onExtraAction = if (kand.number == 5) onJumpToSunderkand else null,
        onOpen = { onOpenKand(index) },
        onToggleBookmark = { onToggleBookmark(kand.id) },
      )
    }
  }
}

@Composable
private fun EpicChapterCard(
  item: ScriptureItem,
  isDone: Boolean,
  isBookmarked: Boolean,
  badgeLabel: String,
  buttonLabel: String,
  extraActionLabel: String? = null,
  onExtraAction: (() -> Unit)? = null,
  onOpen: () -> Unit,
  onToggleBookmark: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("epic_card_${item.id}").clickable(onClick = onOpen),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        1.5.dp,
        if (isDone) EmeraldSacred.copy(alpha = 0.75f) else GoldBorder.copy(alpha = 0.55f),
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(5.dp)
            .background(
              if (isDone) Brush.horizontalGradient(listOf(EmeraldSacred, EmeraldSacred))
              else Brush.horizontalGradient(listOf(Maroon, Saffron, Marigold))
            )
      )

      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          SymbolAvatar(symbol = item.symbol)
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              shape = CircleShape,
              color = if (isDone) EmeraldSoft else MaterialTheme.colorScheme.tertiaryContainer,
              border = BorderStroke(1.dp, if (isDone) EmeraldSacred else GoldBorder.copy(alpha = 0.5f)),
            ) {
              Text(
                text = badgeLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isDone) EmeraldSacred else MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Spacer(Modifier.width(4.dp))
            IconButton(
              onClick = onToggleBookmark,
              modifier = Modifier.size(48.dp).testTag("bookmark_epic_${item.id}"),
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
        )
        Text(
          text = item.nameEn,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(top = 2.dp),
        )
        if (item.type == ScriptureType.RAMAYAN) {
          Spacer(Modifier.height(6.dp))
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = "📜 ${item.day}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
        Spacer(Modifier.height(8.dp))
        Text(
          text = item.summary,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(14.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onOpen,
            modifier = Modifier.weight(1f).testTag("read_epic_${item.id}"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Maroon, contentColor = Parchment),
            contentPadding = PaddingValues(vertical = 10.dp),
          ) {
            Text(
              text = buttonLabel,
              style = MaterialTheme.typography.labelMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          if (extraActionLabel != null && onExtraAction != null) {
            OutlinedButton(
              onClick = onExtraAction,
              modifier = Modifier.testTag("sunderkand_shortcut_btn"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, GoldBorder),
            ) {
              Text(
                text = extraActionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }
  }
}
