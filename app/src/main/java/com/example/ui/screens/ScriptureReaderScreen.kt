package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.ScriptureReciter
import com.example.data.EpicData
import com.example.data.RecitationSpeed
import com.example.data.ScriptMode
import com.example.data.ScriptureItem
import com.example.data.ScriptureType
import com.example.data.Verse
import com.example.data.VoiceGender
import com.example.ui.BhaktiUiState
import com.example.ui.components.AudioRecitationBar
import com.example.ui.components.JapMalaFooter
import com.example.ui.components.VirtualAartiStage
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
fun ScriptureReaderScreen(
  item: ScriptureItem,
  state: BhaktiUiState,
  onClose: () -> Unit,
  onToggleBookmark: () -> Unit,
  onToggleAartiThali: () -> Unit,
  onScriptModeChange: (ScriptMode) -> Unit,
  onToggleMeaning: () -> Unit,
  onAdjustFontSize: (Int) -> Unit,
  onToggleCompleted: () -> Unit,
  onNavigateChapter: (Int) -> Unit,
  onRingGhanti: (Boolean) -> Unit,
  onPushpanjaliToast: () -> Unit,
  onChantBead: () -> Unit,
  onResetMala: () -> Unit,
  onToggleRecitation: () -> Unit,
  onStopRecitation: () -> Unit,
  onVoiceGenderChange: (VoiceGender) -> Unit,
  onRecitationSpeedChange: (RecitationSpeed) -> Unit,
) {
  BackHandler(onBack = onClose)

  val listState = rememberLazyListState()
  var flowerBurstKey by remember { mutableIntStateOf(0) }

  LaunchedEffect(item.id) {
    listState.scrollToItem(0)
  }

  LaunchedEffect(state.activeRecitingBlockId, item.id) {
    val blockId = state.activeRecitingBlockId ?: return@LaunchedEffect
    val hasOpeningDoha = item.dohaOpening != null
    val versesStartIndex = if (hasOpeningDoha) 3 else 2
    val targetIndex =
      when {
        blockId == ScriptureReciter.BLOCK_DOHA_OPEN && hasOpeningDoha -> 1
        blockId == ScriptureReciter.BLOCK_DOHA_CLOSE && item.dohaClosing != null ->
          versesStartIndex + item.verses.size
        blockId.startsWith("verse-") -> {
          val verseIdx = blockId.removePrefix("verse-").toIntOrNull()
          if (verseIdx != null && verseIdx in item.verses.indices) versesStartIndex + verseIdx
          else null
        }
        else -> null
      }
    if (targetIndex != null) {
      listState.animateScrollToItem(targetIndex)
    }
  }

  val isBookmarked = item.id in state.bookmarks
  val isChapter = item.type == ScriptureType.SUNDERKAND || item.type == ScriptureType.RAMAYAN
  val isCompleted = item.id in state.completedChapters
  val chapterTotal =
    when (item.type) {
      ScriptureType.SUNDERKAND -> EpicData.sunderkand.size
      ScriptureType.RAMAYAN -> EpicData.ramayanKands.size
      else -> 0
    }
  val chapterUnit = if (item.type == ScriptureType.SUNDERKAND) "Prasang" else "Kand"

  val hiFontSp = when (state.fontSizeIndex) {
    0 -> 17.sp
    1 -> 20.sp
    2 -> 23.sp
    else -> 26.sp
  }
  val enFontSp = when (state.fontSizeIndex) {
    0 -> 14.sp
    1 -> 16.sp
    2 -> 18.sp
    else -> 21.sp
  }

  Surface(
    modifier = Modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background,
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Top Reader Header
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(Maroon, MaroonLight, Maroon)))
            .statusBarsPadding()
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.size(44.dp)
                .clip(CircleShape)
                .background(Marigold.copy(alpha = 0.2f))
                .padding(2.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = item.symbol, fontSize = 22.sp)
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = item.nameHi,
              style = MaterialTheme.typography.titleLarge,
              color = Marigold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${item.nameEn} • ${item.day}",
              style = MaterialTheme.typography.labelSmall,
              color = ParchmentDark,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          if (item.type == ScriptureType.AARTI) {
            Surface(
              modifier =
                Modifier.clip(RoundedCornerShape(10.dp))
                  .testTag("toggle_aarti_thali_btn")
                  .clickable(onClick = onToggleAartiThali),
              color = Marigold,
              shape = RoundedCornerShape(10.dp),
            ) {
              Text(
                text = if (state.aartiThaliOpen) "🪔 Hide" else "🪔 Thali",
                style = MaterialTheme.typography.labelMedium,
                color = MaroonDeep,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              )
            }
          }

          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier.size(48.dp).testTag("reader_bookmark_btn"),
          ) {
            Icon(
              imageVector = if (isBookmarked) Icons.Filled.Star else Icons.Outlined.Star,
              contentDescription =
                if (isBookmarked) stringResource(R.string.remove_bookmark)
                else stringResource(R.string.bookmark),
              tint = if (isBookmarked) Marigold else Parchment,
            )
          }

          IconButton(
            onClick = onClose,
            modifier = Modifier.size(48.dp).testTag("reader_close_btn"),
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = stringResource(R.string.close),
              tint = Parchment,
            )
          }
        }
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(GoldBorder))
      }

      // Reader Controls Toolbar (Script Toggle + Meaning + Font Size + Mark Read)
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            // Script Mode Segmented Pills
            Row(
              modifier =
                Modifier.clip(RoundedCornerShape(12.dp))
                  .background(MaterialTheme.colorScheme.surface)
                  .padding(3.dp),
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              ScriptMode.entries.forEach { mode ->
                val active = state.scriptMode == mode
                Box(
                  modifier =
                    Modifier.testTag("script_mode_${mode.name.lowercase()}")
                      .clip(RoundedCornerShape(9.dp))
                      .background(if (active) Saffron else Color.Transparent)
                      .clickable { onScriptModeChange(mode) }
                      .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                  Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) Color.White else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }

            // Font Size A- / A+
            Row(
              modifier =
                Modifier.clip(RoundedCornerShape(10.dp))
                  .background(MaterialTheme.colorScheme.surface),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier.testTag("font_decrease_btn")
                    .clickable(enabled = state.fontSizeIndex > 0) { onAdjustFontSize(-1) }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
              ) {
                Text(
                  text = "A-",
                  style = MaterialTheme.typography.labelLarge,
                  color =
                    if (state.fontSizeIndex > 0) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                )
              }
              Box(
                modifier =
                  Modifier.testTag("font_increase_btn")
                    .clickable(enabled = state.fontSizeIndex < 3) { onAdjustFontSize(1) }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
              ) {
                Text(
                  text = "A+",
                  style = MaterialTheme.typography.labelLarge,
                  color =
                    if (state.fontSizeIndex < 3) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              modifier =
                Modifier.clip(RoundedCornerShape(10.dp))
                  .testTag("toggle_meaning_btn")
                  .clickable(onClick = onToggleMeaning),
              color =
                if (state.showMeaning) Marigold.copy(alpha = 0.35f)
                else MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.65f)),
              shape = RoundedCornerShape(10.dp),
            ) {
              Text(
                text = if (state.showMeaning) "📖 Meaning: ON" else "📖 Meaning: OFF",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              )
            }

            if (isChapter) {
              Surface(
                modifier =
                  Modifier.clip(RoundedCornerShape(10.dp))
                    .testTag("mark_complete_btn")
                    .clickable(onClick = onToggleCompleted),
                color = if (isCompleted) EmeraldSacred else EmeraldSoft,
                border = BorderStroke(1.dp, EmeraldSacred),
                shape = RoundedCornerShape(10.dp),
              ) {
                Text(
                  text = if (isCompleted) "✓ Completed" else "✓ Mark Read",
                  style = MaterialTheme.typography.labelMedium,
                  color = if (isCompleted) Color.White else EmeraldSacred,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
              }
            }
          }
        }
      }

      // Audio Recitation Bar (Native Android Text-to-Speech)
      AudioRecitationBar(
        ttsState = state.ttsState,
        voiceGender = state.voiceGender,
        recitationSpeed = state.recitationSpeed,
        activeLabel = state.activeRecitingLabel,
        onTogglePlayPause = onToggleRecitation,
        onStop = onStopRecitation,
        onVoiceGenderChange = onVoiceGenderChange,
        onSpeedChange = onRecitationSpeedChange,
      )

      // Collapsible Virtual Aarti Thali Stage (Aarti mode)
      AnimatedVisibility(visible = item.type == ScriptureType.AARTI && state.aartiThaliOpen) {
        VirtualAartiStage(
          deityTitleHi = item.deityHi,
          flowerBurstKey = flowerBurstKey,
          onRingGhanti = { onRingGhanti(true) },
          onPushpanjali = {
            flowerBurstKey++
            onRingGhanti(false)
            onPushpanjaliToast()
          },
        )
      }

      // Scrollable Verses List
      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Sacred Invocation & Summary
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.55f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "॥ श्री गणेशाय नमः • सियावर रामचन्द्र की जय ॥",
                style = MaterialTheme.typography.titleSmall,
                color = Saffron,
                textAlign = TextAlign.Center,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = item.summary,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }

        // Opening Doha / Invocation (Chalisas & Mantras)
        item.dohaOpening?.let { doha ->
          item {
            val openBadge =
              if (item.type == ScriptureType.MANTRA) {
                if (state.scriptMode == ScriptMode.HINDI) "॥ ध्यान एवं आवाहन ॥"
                else "|| DHYAN & INVOCATION ||"
              } else {
                if (state.scriptMode == ScriptMode.HINDI) "॥ दोहा ॥" else "|| DOHA ||"
              }
            DohaCard(
              badge = openBadge,
              verse = doha,
              scriptMode = state.scriptMode,
              showMeaning = state.showMeaning,
              hiFontSp = hiFontSp,
              enFontSp = enFontSp,
              isReciting = state.activeRecitingBlockId == ScriptureReciter.BLOCK_DOHA_OPEN,
            )
          }
        }

        // Section Label Badge
        item {
          val badge =
            when (item.type) {
              ScriptureType.AARTI ->
                if (state.scriptMode == ScriptMode.HINDI) "॥ श्री आरती ॥" else "|| SACRED AARTI ||"
              ScriptureType.MANTRA ->
                if (state.scriptMode == ScriptMode.HINDI) "॥ पावन देव मंत्र ॥"
                else "|| SACRED DEITY MANTRAS ||"
              ScriptureType.SUNDERKAND,
              ScriptureType.RAMAYAN ->
                if (state.scriptMode == ScriptMode.HINDI) "॥ श्लोक, दोहा एवं चौपाई ॥"
                else "|| SHLOKA, DOHA & CHAUPAI ||"
              ScriptureType.CHALISA ->
                if (state.scriptMode == ScriptMode.HINDI) "॥ चौपाई ॥" else "|| CHAUPAI ||"
            }
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Surface(
              shape = CircleShape,
              color = Saffron.copy(alpha = 0.14f),
              border = BorderStroke(1.dp, Saffron.copy(alpha = 0.35f)),
            ) {
              Text(
                text = badge,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
              )
            }
          }
        }

        // Verses
        itemsIndexed(items = item.verses) { idx, verse ->
          VerseCard(
            verse = verse,
            scriptMode = state.scriptMode,
            showMeaning = state.showMeaning,
            hiFontSp = hiFontSp,
            enFontSp = enFontSp,
            isReciting = state.activeRecitingBlockId == ScriptureReciter.verseBlockId(idx),
          )
        }

        // Closing Doha / Samarpan (Chalisas & Mantras)
        item.dohaClosing?.let { doha ->
          item {
            val closeBadge =
              if (item.type == ScriptureType.MANTRA) {
                if (state.scriptMode == ScriptMode.HINDI) "॥ समर्पण एवं शान्ति ॥"
                else "|| SAMARPAN & SHANTI ||"
              } else {
                if (state.scriptMode == ScriptMode.HINDI) "॥ समापन दोहा ॥"
                else "|| CLOSING DOHA ||"
              }
            DohaCard(
              badge = closeBadge,
              verse = doha,
              scriptMode = state.scriptMode,
              showMeaning = state.showMeaning,
              hiFontSp = hiFontSp,
              enFontSp = enFontSp,
              isReciting = state.activeRecitingBlockId == ScriptureReciter.BLOCK_DOHA_CLOSE,
            )
          }
        }
      }

      // Prev / Next Chapter Bar (Sunderkand & Ramayan)
      if (isChapter && chapterTotal > 0) {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            OutlinedButton(
              onClick = { onNavigateChapter(-1) },
              enabled = state.readerChapterIndex > 0,
              modifier = Modifier.testTag("prev_chapter_btn"),
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, GoldBorder),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            ) {
              Text("← Prev $chapterUnit", style = MaterialTheme.typography.labelMedium)
            }

            Text(
              text = "$chapterUnit ${state.readerChapterIndex + 1} / $chapterTotal",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )

            Button(
              onClick = { onNavigateChapter(1) },
              enabled = state.readerChapterIndex < chapterTotal - 1,
              modifier = Modifier.testTag("next_chapter_btn"),
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Maroon, contentColor = Marigold),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            ) {
              Text("Next $chapterUnit →", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }

      // Built-in 108-Bead Digital Jap Mala Counter Footer
      JapMalaFooter(
        beads = state.malaBeads,
        malaCount = state.malaCount,
        onChantBead = onChantBead,
        onReset = onResetMala,
      )
    }
  }
}

@Composable
private fun DohaCard(
  badge: String,
  verse: Verse,
  scriptMode: ScriptMode,
  showMeaning: Boolean,
  hiFontSp: androidx.compose.ui.unit.TextUnit,
  enFontSp: androidx.compose.ui.unit.TextUnit,
  isReciting: Boolean = false,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (isReciting) Marigold.copy(alpha = 0.28f)
          else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
      ),
    border = BorderStroke(if (isReciting) 2.5.dp else 1.5.dp, if (isReciting) Saffron else GoldBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isReciting) 4.dp else 0.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(color = if (isReciting) Saffron else Maroon, shape = CircleShape) {
        Text(
          text = if (isReciting) "🔊 $badge" else badge,
          style = MaterialTheme.typography.labelSmall,
          color = if (isReciting) Color.White else Marigold,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
        )
      }
      VerseTextContent(
        verse = verse,
        scriptMode = scriptMode,
        hiFontSp = hiFontSp,
        enFontSp = enFontSp,
        primaryColor = MaterialTheme.colorScheme.primary,
        bold = true,
      )
      if (showMeaning && verse.meaning.isNotBlank()) {
        HorizontalDivider(color = GoldBorder.copy(alpha = 0.4f))
        Text(
          text = verse.meaning,
          style = MaterialTheme.typography.bodySmall,
          fontStyle = FontStyle.Italic,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun VerseCard(
  verse: Verse,
  scriptMode: ScriptMode,
  showMeaning: Boolean,
  hiFontSp: androidx.compose.ui.unit.TextUnit,
  enFontSp: androidx.compose.ui.unit.TextUnit,
  isReciting: Boolean = false,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (isReciting) Marigold.copy(alpha = 0.24f)
          else MaterialTheme.colorScheme.surface
      ),
    border =
      BorderStroke(
        width = if (isReciting) 2.dp else 1.dp,
        color = if (isReciting) Saffron else GoldBorder.copy(alpha = 0.45f),
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isReciting) 4.dp else 1.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      VerseTextContent(
        verse = verse,
        scriptMode = scriptMode,
        hiFontSp = hiFontSp,
        enFontSp = enFontSp,
        primaryColor = MaterialTheme.colorScheme.onSurface,
        bold = false,
      )
      if (showMeaning && verse.meaning.isNotBlank()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
          text = "Bhavarth: ${verse.meaning}",
          style = MaterialTheme.typography.bodySmall,
          fontStyle = FontStyle.Italic,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun VerseTextContent(
  verse: Verse,
  scriptMode: ScriptMode,
  hiFontSp: androidx.compose.ui.unit.TextUnit,
  enFontSp: androidx.compose.ui.unit.TextUnit,
  primaryColor: Color,
  bold: Boolean,
) {
  val weight = if (bold) FontWeight.SemiBold else FontWeight.Normal
  when (scriptMode) {
    ScriptMode.HINDI -> {
      Text(
        text = verse.hi,
        fontFamily = FontFamily.Serif,
        fontSize = hiFontSp,
        lineHeight = hiFontSp * 1.48f,
        fontWeight = weight,
        color = primaryColor,
        textAlign = TextAlign.Center,
      )
    }
    ScriptMode.ENGLISH -> {
      Text(
        text = verse.en,
        fontFamily = FontFamily.Serif,
        fontSize = enFontSp,
        lineHeight = enFontSp * 1.48f,
        fontWeight = weight,
        color = primaryColor,
        textAlign = TextAlign.Center,
      )
    }
    ScriptMode.DUAL -> {
      Text(
        text = verse.hi,
        fontFamily = FontFamily.Serif,
        fontSize = hiFontSp,
        lineHeight = hiFontSp * 1.46f,
        fontWeight = weight,
        color = primaryColor,
        textAlign = TextAlign.Center,
      )
      Text(
        text = verse.en,
        fontFamily = FontFamily.Serif,
        fontSize = enFontSp,
        lineHeight = enFontSp * 1.44f,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}
