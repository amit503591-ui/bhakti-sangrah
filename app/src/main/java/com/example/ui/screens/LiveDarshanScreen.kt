package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.net.toUri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.DarshanCategory
import com.example.data.LiveTemple
import com.example.data.LiveTempleData
import com.example.ui.BhaktiUiState
import com.example.ui.components.FlowerShowerOverlay
import com.example.ui.components.SymbolAvatar
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.Marigold
import com.example.ui.theme.Maroon
import com.example.ui.theme.MaroonDeep
import com.example.ui.theme.MaroonLight
import com.example.ui.theme.Parchment
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.Saffron
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LiveDarshanScreen(
  state: BhaktiUiState,
  onFilterSelect: (DarshanCategory) -> Unit,
  onSelectTemple: (String) -> Unit,
  onRingBell: (Boolean, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val gridState = rememberLazyGridState()
  val scope = rememberCoroutineScope()
  val temple = state.selectedTemple

  var istClock by remember { mutableStateOf("--:--:-- IST") }
  var aartiWindow by remember { mutableStateOf("नित्य गर्भगृह दर्शन (Regular Darshan)") }
  var flowerBurstKey by remember { mutableIntStateOf(0) }
  var wavingDiya by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    val istZone = TimeZone.getTimeZone("Asia/Kolkata")
    val formatter = SimpleDateFormat("hh:mm:ss a", Locale.US).apply { timeZone = istZone }
    while (true) {
      val now = Date()
      istClock = "${formatter.format(now).uppercase(Locale.US)} IST"
      val cal = Calendar.getInstance(istZone).apply { time = now }
      val hour = cal.get(Calendar.HOUR_OF_DAY)
      aartiWindow =
        when (hour) {
          in 4..6 -> "🌅 मंगला आरती दर्शन (Mangala Aarti)"
          in 7..10 -> "🌺 श्रृंगार आरती दर्शन (Shringar Aarti)"
          in 11..13 -> "🍛 राजभोग आरती दर्शन (Rajbhog Aarti)"
          in 18..20 -> "🪔 संध्या आरती दर्शन (Sandhya Aarti)"
          in 21..22 -> "🌙 शयन आरती दर्शन (Shayan Aarti)"
          else -> "नित्य गर्भगृह दर्शन (Regular Darshan)"
        }
      delay(1000L)
    }
  }

  LaunchedEffect(wavingDiya) {
    if (wavingDiya) {
      delay(6000L)
      wavingDiya = false
    }
  }

  fun openExternalYoutube(url: String) {
    runCatching {
      context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }
  }

  LazyVerticalGrid(
    state = gridState,
    columns = GridCells.Adaptive(minSize = 295.dp),
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 1. Live IST Clock & Daily Schedule Banner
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
              .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            color = LiveCrimson.copy(alpha = 0.28f),
            shape = CircleShape,
            border = BorderStroke(1.dp, Color(0xFFF87171)),
          ) {
            Text(
              text = "● दिव्य लाइव मंदिर दर्शन • DIRECT TEMPLE TELECAST",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFFECACA),
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }

          Text(
            text = "दिव्य लाइव मंदिर दर्शन (Live Mandir Darshan)",
            style = MaterialTheme.typography.headlineSmall,
            color = Marigold,
          )

          Surface(
            color = MaroonDeep.copy(alpha = 0.78f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.5f)),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "🇮🇳 India Standard Time",
                  style = MaterialTheme.typography.labelSmall,
                  color = ParchmentDark,
                )
                Text(
                  text = istClock,
                  style = MaterialTheme.typography.titleMedium,
                  color = Marigold,
                  fontWeight = FontWeight.Bold,
                )
              }
              Spacer(Modifier.height(4.dp))
              Text(
                text = aartiWindow,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFDE68A),
              )
            }
          }

          // Daily 5 Aarti Schedule Horizontal Strip
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              "🌅 Mangala" to "04:00 – 06:30",
              "🌺 Shringar" to "07:00 – 09:30",
              "🍛 Rajbhog" to "11:30 – 13:00",
              "🪔 Sandhya" to "18:30 – 20:30",
              "🌙 Shayan" to "21:30 – 22:30",
            ).forEach { (title, time) ->
              Surface(
                color = MaroonDeep.copy(alpha = 0.6f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.8.dp, GoldBorder.copy(alpha = 0.35f)),
              ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                  Text(text = title, style = MaterialTheme.typography.labelSmall, color = Marigold, fontWeight = FontWeight.Bold)
                  Text(text = "$time IST", style = MaterialTheme.typography.labelSmall, color = ParchmentDark)
                }
              }
            }
          }
        }
      }
    }

    // 2. Featured Theater Stage Player + Virtual Offerings Bar
    item(span = { GridItemSpan(maxLineSpan) }) {
      TheaterStageCard(
        temple = temple,
        flowerBurstKey = flowerBurstKey,
        wavingDiya = wavingDiya,
        onOpenYoutube = { openExternalYoutube(temple.youtubeUrl) },
        onRingBell = { onRingBell(true, "🔔 Temple Ghanti rung during Darshan") },
        onWaveDiya = {
          wavingDiya = true
          onRingBell(false, "🪔 Waving Panchamrit Aarti Diya")
        },
        onShowerFlowers = {
          flowerBurstKey++
          onRingBell(false, "🌼 Marigold petals offered in Live Darshan")
        },
        onReciteSankalpa = { onRingBell(true, "🙏 ${temple.sankalpa}") },
      )
    }

    // 3. Filter Pills
    item(span = { GridItemSpan(maxLineSpan) }) {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DarshanCategory.entries.forEach { cat ->
          val count =
            if (cat == DarshanCategory.ALL) LiveTempleData.temples.size
            else LiveTempleData.temples.count { it.category == cat }
          val selected = state.darshanFilter == cat
          FilterChip(
            selected = selected,
            onClick = { onFilterSelect(cat) },
            modifier = Modifier.testTag("darshan_filter_${cat.name.lowercase()}"),
            label = {
              Text(
                text = "${cat.icon} ${cat.label} ($count)",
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

    // 4. Grid of 20 Sacred Temples
    items(items = state.filteredTemples, key = { it.id }) { item ->
      LiveTempleCard(
        temple = item,
        isSelected = item.id == state.selectedTempleId,
        onWatch = {
          onSelectTemple(item.id)
          scope.launch { gridState.animateScrollToItem(1) }
        },
        onOpenYoutube = { openExternalYoutube(item.youtubeUrl) },
      )
    }
  }
}

@Composable
private fun TheaterStageCard(
  temple: LiveTemple,
  flowerBurstKey: Int,
  wavingDiya: Boolean,
  onOpenYoutube: () -> Unit,
  onRingBell: () -> Unit,
  onWaveDiya: () -> Unit,
  onShowerFlowers: () -> Unit,
  onReciteSankalpa: () -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "diya_orbit")
  val orbitDeg by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
      label = "diya_deg",
    )

  Card(
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.5.dp, GoldBorder),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF140E0D)),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Stage Top Info Bar
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(Maroon, MaroonLight, Maroon)))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.size(42.dp)
                .clip(CircleShape)
                .background(Marigold.copy(alpha = 0.2f))
                .border(1.dp, GoldBorder, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = temple.symbol, fontSize = 20.sp)
          }
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Surface(color = LiveCrimson, shape = CircleShape) {
                Text(
                  text = "● ${temple.status}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
              Text(
                text = temple.location,
                style = MaterialTheme.typography.labelSmall,
                color = ParchmentDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = temple.nameHi,
              style = MaterialTheme.typography.titleMedium,
              color = Marigold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${temple.nameEn} • ${temple.channelName}",
              style = MaterialTheme.typography.labelSmall,
              color = ParchmentDark.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Button(
          onClick = onOpenYoutube,
          modifier = Modifier.fillMaxWidth().testTag("stage_youtube_direct_btn"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Marigold, contentColor = MaroonDeep),
          contentPadding = PaddingValues(vertical = 8.dp),
        ) {
          Text(
            text = "▶  ${stringResource(R.string.watch_youtube)} ↗",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      // 16:9 Embedded YouTube Stream WebView + Floating Flower Layer
      Box(
        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color(0xFF1C1917))
      ) {
        YouTubeEmbedWebView(embedUrl = temple.embedUrl, modifier = Modifier.fillMaxSize())
        FlowerShowerOverlay(burstKey = flowerBurstKey, modifier = Modifier.matchParentSize())
      }

      // Interactive Virtual Offerings Bar
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(Maroon, Color(0xFF231614), Maroon)))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          val offsetX = if (wavingDiya) (10.0 * cos(orbitDeg * PI / 180.0)).roundToInt() else 0
          val offsetY = if (wavingDiya) (10.0 * sin(orbitDeg * PI / 180.0)).roundToInt() else 0
          Box(
            modifier =
              Modifier.size(44.dp)
                .offset { IntOffset(offsetX, offsetY) }
                .clip(CircleShape)
                .background(Color(0xFF451A03))
                .border(1.dp, GoldBorder, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = "🪔", fontSize = 22.sp)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "आभासी दीप एवं पुष्पांजलि अर्पण",
              style = MaterialTheme.typography.titleSmall,
              color = Marigold,
            )
            Text(
              text = temple.sankalpa,
              style = MaterialTheme.typography.labelSmall,
              fontStyle = FontStyle.Italic,
              color = ParchmentDark.copy(alpha = 0.9f),
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onRingBell,
            modifier = Modifier.testTag("darshan_ring_bell_btn"),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Marigold, contentColor = MaroonDeep),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Text("🔔 Ring Ghanti", style = MaterialTheme.typography.labelMedium)
          }
          Button(
            onClick = onWaveDiya,
            modifier = Modifier.testTag("darshan_wave_diya_btn"),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B), contentColor = MaroonDeep),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Text("🪔 Wave Diya", style = MaterialTheme.typography.labelMedium)
          }
          Button(
            onClick = onShowerFlowers,
            modifier = Modifier.testTag("darshan_flowers_btn"),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Saffron, contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Text("🌼 Shower Petals", style = MaterialTheme.typography.labelMedium)
          }
          OutlinedButton(
            onClick = onReciteSankalpa,
            modifier = Modifier.testTag("darshan_sankalpa_btn"),
            shape = CircleShape,
            border = BorderStroke(1.dp, GoldBorder),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Text("🙏 Sankalpa", style = MaterialTheme.typography.labelMedium, color = Marigold)
          }
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeEmbedWebView(
  embedUrl: String,
  modifier: Modifier = Modifier,
) {
  var webViewRef by remember { mutableStateOf<WebView?>(null) }

  DisposableEffect(Unit) {
    onDispose {
      webViewRef?.apply {
        stopLoading()
        loadUrl("about:blank")
        destroy()
      }
      webViewRef = null
    }
  }

  fun buildEmbedHtml(url: String): String =
    """
    <!DOCTYPE html>
    <html>
      <head>
        <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1"/>
        <style>
          html,body{margin:0;padding:0;width:100%;height:100%;background:#1C1917;overflow:hidden;}
          iframe{border:0;width:100%;height:100%;}
        </style>
      </head>
      <body>
        <iframe src="$url" referrerpolicy="strict-origin-when-cross-origin"
          allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
          allowfullscreen></iframe>
      </body>
    </html>
    """.trimIndent()

  AndroidView(
    modifier = modifier,
    factory = { ctx ->
      WebView(ctx).apply {
        setBackgroundColor(0xFF1C1917.toInt())
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        webChromeClient = WebChromeClient()
        webViewClient = WebViewClient()
        tag = embedUrl
        loadDataWithBaseURL(
          "https://www.youtube-nocookie.com",
          buildEmbedHtml(embedUrl),
          "text/html",
          "utf-8",
          null,
        )
        webViewRef = this
      }
    },
    update = { view ->
      if (view.tag != embedUrl) {
        view.tag = embedUrl
        view.loadDataWithBaseURL(
          "https://www.youtube-nocookie.com",
          buildEmbedHtml(embedUrl),
          "text/html",
          "utf-8",
          null,
        )
      }
    },
  )
}

@Composable
private fun LiveTempleCard(
  temple: LiveTemple,
  isSelected: Boolean,
  onWatch: () -> Unit,
  onOpenYoutube: () -> Unit,
) {
  val isLive = temple.status == "LIVE STREAMING"

  Card(
    modifier = Modifier.fillMaxWidth().testTag("temple_card_${temple.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        if (isSelected) 2.dp else 1.2.dp,
        if (isSelected) Saffron else GoldBorder.copy(alpha = 0.55f),
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 5.dp else 2.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(5.dp)
            .background(
              if (isSelected) Brush.horizontalGradient(listOf(LiveCrimson, Saffron, Marigold))
              else Brush.horizontalGradient(listOf(Maroon, Saffron, Marigold))
            )
      )

      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          SymbolAvatar(symbol = temple.symbol)
          Surface(
            shape = CircleShape,
            color = if (isLive) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.tertiaryContainer,
            border = BorderStroke(1.dp, if (isLive) LiveCrimson.copy(alpha = 0.45f) else GoldBorder),
          ) {
            Text(
              text = "● ${temple.status}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (isLive) Color(0xFF991B1B) else MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

        Spacer(Modifier.height(8.dp))
        Text(
          text = temple.nameHi,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = temple.nameEn,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(6.dp))
        Text("📍 ${temple.location}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("🕉️ ${temple.deity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("🕒 ${temple.timings}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)

        Spacer(Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onWatch,
            modifier = Modifier.weight(1f).testTag("watch_temple_${temple.id}"),
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = if (isSelected) Saffron else Maroon,
                contentColor = if (isSelected) Color.White else Parchment,
              ),
            contentPadding = PaddingValues(vertical = 10.dp),
          ) {
            Text(
              text = if (isSelected) "📺 Watching Now" else "📺 Watch Live",
              style = MaterialTheme.typography.labelMedium,
            )
          }
          OutlinedButton(
            onClick = onOpenYoutube,
            modifier = Modifier.testTag("youtube_temple_${temple.id}"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldBorder),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          ) {
            Text("↗", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
          }
        }
      }
    }
  }
}
