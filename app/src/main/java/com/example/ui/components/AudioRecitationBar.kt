package com.example.ui.components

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RecitationSpeed
import com.example.data.TtsPlaybackState
import com.example.data.VoiceGender
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.Marigold
import com.example.ui.theme.Maroon
import com.example.ui.theme.Saffron

@Composable
fun AudioRecitationBar(
  ttsState: TtsPlaybackState,
  voiceGender: VoiceGender,
  recitationSpeed: RecitationSpeed,
  activeLabel: String?,
  onTogglePlayPause: () -> Unit,
  onStop: () -> Unit,
  onVoiceGenderChange: (VoiceGender) -> Unit,
  onSpeedChange: (RecitationSpeed) -> Unit,
) {
  val isPlaying = ttsState == TtsPlaybackState.PLAYING
  val isPaused = ttsState == TtsPlaybackState.PAUSED
  val isActive = ttsState != TtsPlaybackState.STOPPED

  val playLabel =
    when (ttsState) {
      TtsPlaybackState.PLAYING -> stringResource(R.string.tts_pause)
      TtsPlaybackState.PAUSED -> stringResource(R.string.tts_resume)
      TtsPlaybackState.STOPPED -> stringResource(R.string.tts_listen_path)
    }

  val statusText =
    when (ttsState) {
      TtsPlaybackState.PLAYING ->
        "Reciting (${voiceGender.label}): ${activeLabel ?: "Starting…"}"
      TtsPlaybackState.PAUSED ->
        "Paused (${voiceGender.label}): ${activeLabel ?: ""}".trimEnd(':', ' ')
      TtsPlaybackState.STOPPED ->
        "Audio Path • ${voiceGender.label} Voice"
    }

  Surface(
    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.5f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Row 1: Play/Pause + Stop + Female/Male Voice Selector
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Button(
            onClick = onTogglePlayPause,
            modifier =
              Modifier.defaultMinSize(minHeight = 40.dp).testTag("tts_play_pause_btn"),
            shape = RoundedCornerShape(20.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = if (isPlaying) Maroon else Saffron,
                contentColor = if (isPlaying) Marigold else Color.White,
              ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
          ) {
            if (isPlaying) {
              Canvas(modifier = Modifier.size(16.dp)) {
                val barW = size.width * 0.28f
                val barH = size.height * 0.72f
                val top = (size.height - barH) / 2f
                val radius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                drawRoundRect(
                  color = Marigold,
                  topLeft = Offset(size.width * 0.16f, top),
                  size = Size(barW, barH),
                  cornerRadius = radius,
                )
                drawRoundRect(
                  color = Marigold,
                  topLeft = Offset(size.width * 0.56f, top),
                  size = Size(barW, barH),
                  cornerRadius = radius,
                )
              }
            } else {
              Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = playLabel,
                modifier = Modifier.size(18.dp),
              )
            }
            Spacer(Modifier.width(4.dp))
            Text(
              text = playLabel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
            )
          }

          AnimatedVisibility(visible = isActive) {
            OutlinedButton(
              onClick = onStop,
              modifier = Modifier.defaultMinSize(minHeight = 40.dp).testTag("tts_stop_btn"),
              shape = RoundedCornerShape(20.dp),
              border = BorderStroke(1.dp, Maroon.copy(alpha = 0.5f)),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Canvas(modifier = Modifier.size(14.dp)) {
                val side = size.minDimension * 0.68f
                val offset = (size.minDimension - side) / 2f
                drawRoundRect(
                  color = Maroon,
                  topLeft = Offset(offset, offset),
                  size = Size(side, side),
                  cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )
              }
              Spacer(Modifier.width(4.dp))
              Text(
                text = stringResource(R.string.tts_stop),
                style = MaterialTheme.typography.labelMedium,
                color = Maroon,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        // Female / Male Segmented Selector
        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.surface)
              .padding(3.dp),
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          VoiceGender.entries.forEach { gender ->
            val selected = voiceGender == gender
            Box(
              modifier =
                Modifier.testTag("voice_gender_${gender.name.lowercase()}")
                  .clip(RoundedCornerShape(9.dp))
                  .background(if (selected) Maroon else Color.Transparent)
                  .clickable { onVoiceGenderChange(gender) }
                  .padding(horizontal = 9.dp, vertical = 6.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "${gender.icon} ${gender.label}",
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Marigold else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      // Row 2: Live Status Indicator + Speed Pills (0.8x / 1.0x / 1.15x)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier.size(8.dp)
                .clip(CircleShape)
                .background(
                  when {
                    isPlaying -> Saffron
                    isPaused -> Marigold
                    else -> GoldBorder
                  }
                )
          )
          Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(10.dp))
              .background(MaterialTheme.colorScheme.surface)
              .padding(2.dp),
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          RecitationSpeed.entries.forEach { speed ->
            val selected = recitationSpeed == speed
            Box(
              modifier =
                Modifier.testTag("tts_speed_${speed.name.lowercase()}")
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (selected) Saffron else Color.Transparent)
                  .clickable { onSpeedChange(speed) }
                  .padding(horizontal = 8.dp, vertical = 4.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = speed.shortLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
  }
}
