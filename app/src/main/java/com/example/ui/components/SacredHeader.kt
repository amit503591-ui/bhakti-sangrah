package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.Marigold
import com.example.ui.theme.Maroon
import com.example.ui.theme.MaroonDeep
import com.example.ui.theme.MaroonLight
import com.example.ui.theme.Parchment
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.Saffron
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SacredHeader(
  malaBeads: Int,
  malaCount: Int,
  savedCount: Int,
  isSavedSelected: Boolean,
  soundEnabled: Boolean,
  onMalaClick: () -> Unit,
  onSavedClick: () -> Unit,
  onSoundToggle: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "mandala")
  val rotation by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(90_000, easing = LinearEasing), RepeatMode.Restart),
      label = "mandala_rot",
    )

  Column(modifier = modifier.fillMaxWidth()) {
    // Decorative top temple gradient bar
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(4.dp)
          .background(Brush.horizontalGradient(listOf(MaroonDeep, Saffron, Marigold)))
    )

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(Brush.verticalGradient(listOf(Maroon, MaroonLight, Maroon)))
          .statusBarsPadding()
    ) {
      // Subtle animated geometric Mandala drawn in Canvas (0 KB image asset!)
      Canvas(modifier = Modifier.matchParentSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.92f
        val strokeColor = Marigold.copy(alpha = 0.12f)
        rotate(degrees = rotation, pivot = center) {
          drawCircle(color = strokeColor, radius = radius, center = center, style = Stroke(1.5f))
          drawCircle(color = strokeColor, radius = radius * 0.78f, center = center, style = Stroke(1.2f))
          drawCircle(color = strokeColor, radius = radius * 0.52f, center = center, style = Stroke(1.5f))
          val starPath = Path()
          for (i in 0 until 8) {
            val outerAngle = (i * 45.0) * PI / 180.0
            val innerAngle = ((i * 45.0) + 22.5) * PI / 180.0
            val ox = center.x + (radius * 0.92f * cos(outerAngle)).toFloat()
            val oy = center.y + (radius * 0.92f * sin(outerAngle)).toFloat()
            val ix = center.x + (radius * 0.45f * cos(innerAngle)).toFloat()
            val iy = center.y + (radius * 0.45f * sin(innerAngle)).toFloat()
            if (i == 0) starPath.moveTo(ox, oy) else starPath.lineTo(ox, oy)
            starPath.lineTo(ix, iy)
          }
          starPath.close()
          drawPath(starPath, color = strokeColor, style = Stroke(1.3f))
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Sacred Invocation Pill
        Surface(
          color = MaroonDeep.copy(alpha = 0.65f),
          shape = CircleShape,
          border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.45f)),
        ) {
          Text(
            text = stringResource(R.string.sacred_invocation),
            style = MaterialTheme.typography.labelSmall,
            color = Marigold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }

        Spacer(Modifier.height(6.dp))

        // Main Title Row
        Text(
          text = stringResource(R.string.app_title_hindi),
          style = MaterialTheme.typography.headlineMedium,
          color = Marigold,
          maxLines = 1,
        )
        Text(
          text = stringResource(R.string.app_title_english),
          style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
          color = Parchment,
          maxLines = 1,
        )

        Spacer(Modifier.height(10.dp))

        // Quick Controls Row: Mala Counter | Saved Bookmarks | Ghanti Sound Toggle
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          HeaderPillButton(
            text = "📿 $malaBeads/108 ($malaCount)",
            highlighted = false,
            onClick = onMalaClick,
            testTag = "header_mala_button",
          )
          HeaderPillButton(
            text = "★ ${stringResource(R.string.nav_saved)} ($savedCount)",
            highlighted = isSavedSelected,
            onClick = onSavedClick,
            testTag = "header_saved_button",
          )
          HeaderPillButton(
            text = if (soundEnabled) "🔔 ON" else "🔕 OFF",
            highlighted = false,
            onClick = onSoundToggle,
            testTag = "header_sound_toggle",
          )
        }
      }
    }

    // Antique gold border hairline
    Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(GoldBorder))
  }
}

@Composable
private fun HeaderPillButton(
  text: String,
  highlighted: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val bg = if (highlighted) Marigold else MaroonDeep.copy(alpha = 0.72f)
  val fg = if (highlighted) MaroonDeep else ParchmentDark
  val borderColor = if (highlighted) Parchment else GoldBorder.copy(alpha = 0.55f)

  Box(
    modifier =
      Modifier.testTag(testTag)
        .heightIn(min = 40.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(bg)
        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = fg,
      maxLines = 1,
    )
  }
}

@Composable
fun SectionHeadingBar(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth().padding(bottom = 8.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(top = 2.dp),
    )
  }
}

@Composable
fun SymbolAvatar(
  symbol: String,
  sizeDp: Int = 46,
) {
  Box(
    modifier =
      Modifier.size(sizeDp.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .border(1.dp, GoldBorder.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Text(text = symbol, fontSize = (sizeDp * 0.48f).sp)
  }
}
