package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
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
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun VirtualAartiStage(
  deityTitleHi: String,
  flowerBurstKey: Int,
  onRingGhanti: () -> Unit,
  onPushpanjali: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "aarti_thali")
  val orbitAngle by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
      label = "orbit",
    )
  val flameScale by
    infinite.animateFloat(
      initialValue = 0.94f,
      targetValue = 1.12f,
      animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "flame",
    )

  Box(
    modifier =
      modifier.fillMaxWidth()
        .background(Brush.verticalGradient(listOf(Maroon, Color(0xFF1C1311), Maroon)))
        .border(BorderStroke(1.dp, GoldBorder.copy(alpha = 0.6f)))
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
          color = Marigold.copy(alpha = 0.2f),
          shape = CircleShape,
          border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.45f)),
        ) {
          Text(
            text = "॥ शुभ आरती पूजा थाली ॥",
            style = MaterialTheme.typography.labelSmall,
            color = Marigold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Text(
          text = deityTitleHi,
          style = MaterialTheme.typography.titleLarge,
          color = Marigold,
        )
        Text(
          text = "Offer Panchamrit Diya, flowers, and ring the Ghanti while singing.",
          style = MaterialTheme.typography.bodySmall,
          color = ParchmentDark.copy(alpha = 0.85f),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = onRingGhanti,
            modifier = Modifier.testTag("aarti_ring_ghanti_btn"),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Marigold, contentColor = MaroonDeep),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          ) {
            Text("🔔 ${stringResource(R.string.ring_ghanti)}", style = MaterialTheme.typography.labelMedium)
          }
          Button(
            onClick = onPushpanjali,
            modifier = Modifier.testTag("aarti_pushpanjali_btn"),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Saffron, contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          ) {
            Text("🌸 ${stringResource(R.string.pushpanjali)}", style = MaterialTheme.typography.labelMedium)
          }
        }
      }

      Spacer(Modifier.width(12.dp))

      // Orbiting Golden Pooja Thali drawn in Compose Canvas
      Box(modifier = Modifier.size(108.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          // Outer golden aura
          drawCircle(
            color = Marigold.copy(alpha = 0.14f),
            radius = size.minDimension * 0.48f,
            center = Offset(cx, cy),
          )
          drawCircle(
            color = GoldBorder.copy(alpha = 0.35f),
            radius = size.minDimension * 0.48f,
            center = Offset(cx, cy),
            style = Stroke(1.5f),
          )

          val orbitR = size.minDimension * 0.14f
          val rad = orbitAngle * PI / 180.0
          val tx = cx + (orbitR * cos(rad)).toFloat()
          val ty = cy + (orbitR * sin(rad)).toFloat()
          val thaliR = size.minDimension * 0.31f

          // Golden Thali Glow & Rim
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Marigold.copy(alpha = 0.45f), Color.Transparent),
              center = Offset(tx, ty),
              radius = thaliR * 1.45f,
            ),
            radius = thaliR * 1.45f,
            center = Offset(tx, ty),
          )
          drawCircle(
            brush = Brush.linearGradient(listOf(Color(0xFFD97706), Color(0xFFFDE047), Color(0xFFF59E0B))),
            radius = thaliR,
            center = Offset(tx, ty),
          )
          drawCircle(
            color = Color(0xFF451A03),
            radius = thaliR * 0.85f,
            center = Offset(tx, ty),
          )

          // Kumkum & Haldi dots
          drawCircle(color = Color(0xFFDC2626), radius = 3.5.dp.toPx(), center = Offset(tx - thaliR * 0.45f, ty + thaliR * 0.32f))
          drawCircle(color = Color(0xFFFACC15), radius = 3.5.dp.toPx(), center = Offset(tx + thaliR * 0.45f, ty + thaliR * 0.32f))

          // Diya bowl
          drawArc(
            color = Marigold,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(tx - thaliR * 0.36f, ty + thaliR * 0.04f),
            size = Size(thaliR * 0.72f, thaliR * 0.42f),
          )

          // Flickering Flame teardrop
          val fh = thaliR * 0.56f * flameScale
          val fw = thaliR * 0.24f * flameScale
          val flameBaseY = ty + thaliR * 0.18f
          val outerFlame = Path().apply {
            moveTo(tx, flameBaseY - fh)
            cubicTo(tx + fw, flameBaseY - fh * 0.4f, tx + fw, flameBaseY, tx, flameBaseY)
            cubicTo(tx - fw, flameBaseY, tx - fw, flameBaseY - fh * 0.4f, tx, flameBaseY - fh)
            close()
          }
          drawPath(
            path = outerFlame,
            brush = Brush.verticalGradient(
              colors = listOf(Color.White, Color(0xFFFDE047), Saffron),
              startY = flameBaseY - fh,
              endY = flameBaseY,
            ),
          )
        }
      }
    }

    FlowerShowerOverlay(burstKey = flowerBurstKey, modifier = Modifier.matchParentSize())
  }
}

@Composable
fun FlowerShowerOverlay(
  burstKey: Int,
  modifier: Modifier = Modifier,
) {
  if (burstKey <= 0) return
  val progress = remember(burstKey) { Animatable(0f) }
  LaunchedEffect(burstKey) {
    progress.snapTo(0f)
    progress.animateTo(1f, animationSpec = tween(1200, easing = FastOutSlowInEasing))
  }
  if (progress.value >= 1f) return

  val petals = remember { listOf("🌼", "🌸", "🌺", "🪷", "🏵️") }
  BoxWithConstraints(modifier = modifier) {
    val maxW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
    val maxH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
    for (i in 0 until 14) {
      val xFrac = ((i * 37 + burstKey * 19) % 86 + 7) / 100f
      val speed = 0.75f + ((i * 13) % 5) * 0.08f
      val yPos = (-20f + (maxH + 30f) * (progress.value * speed).coerceAtMost(1f))
      val xPos = maxW * xFrac + (sin((progress.value * 6f + i).toDouble()) * 16f).toFloat()
      Text(
        text = petals[i % petals.size],
        fontSize = 18.sp,
        modifier =
          Modifier.offset { IntOffset(xPos.roundToInt(), yPos.roundToInt()) }
            .rotate(progress.value * 240f + i * 25f)
            .alpha((1f - progress.value).coerceIn(0f, 1f)),
      )
    }
  }
}

@Composable
fun JapMalaFooter(
  beads: Int,
  malaCount: Int,
  onChantBead: () -> Unit,
  onReset: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  val progress = (beads.toFloat() / 108f).coerceIn(0f, 1f)

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = Maroon,
    border = BorderStroke(1.dp, GoldBorder),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(Brush.horizontalGradient(listOf(Maroon, MaroonLight, Maroon)))
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
              drawCircle(color = MaroonDeep.copy(alpha = 0.75f), style = stroke)
              drawArc(
                color = Marigold,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = stroke,
              )
            }
            Text(
              text = "$beads",
              style = MaterialTheme.typography.labelLarge,
              color = Marigold,
            )
          }

          Spacer(Modifier.width(10.dp))

          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "माला जप (Jap Mala)",
                style = MaterialTheme.typography.titleSmall,
                color = Marigold,
              )
              Spacer(Modifier.width(6.dp))
              Surface(
                color = Marigold.copy(alpha = 0.2f),
                shape = CircleShape,
                border = BorderStroke(0.8.dp, GoldBorder.copy(alpha = 0.5f)),
              ) {
                Text(
                  text = "Malas: $malaCount",
                  style = MaterialTheme.typography.labelSmall,
                  color = Marigold,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = "108 Beads = 1 Mala • Tap to chant",
              style = MaterialTheme.typography.labelSmall,
              color = ParchmentDark.copy(alpha = 0.85f),
            )
          }
        }

        OutlinedButton(
          onClick = onReset,
          modifier = Modifier.testTag("reset_mala_button"),
          shape = CircleShape,
          border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.6f)),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        ) {
          Text(
            text = stringResource(R.string.reset),
            style = MaterialTheme.typography.labelMedium,
            color = ParchmentDark,
          )
        }
      }

      Button(
        onClick = {
          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onChantBead()
        },
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("chant_bead_button"),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Marigold, contentColor = MaroonDeep),
      ) {
        Text(
          text = "📿  ${stringResource(R.string.chant_bead)}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}
