package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PortalSection
import com.example.data.ScriptureType
import com.example.ui.BhaktiViewModel
import com.example.ui.components.SacredHeader
import com.example.ui.screens.LiveDarshanScreen
import com.example.ui.screens.RamayanScreen
import com.example.ui.screens.ScriptureCardsScreen
import com.example.ui.screens.ScriptureReaderScreen
import com.example.ui.screens.SunderkandScreen
import com.example.ui.theme.BhaktiSangrahTheme
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.Marigold
import com.example.ui.theme.Maroon
import com.example.ui.theme.MaroonDeep
import com.example.ui.theme.Parchment

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      BhaktiSangrahTheme {
        BhaktiSangrahApp()
      }
    }
  }
}

private data class NavDestination(
  val section: PortalSection,
  val labelRes: Int,
  val glyph: String,
  val testTag: String,
)

private val PRIMARY_DESTINATIONS =
  listOf(
    NavDestination(PortalSection.CHALISAS, R.string.nav_chalisas, "🕉️", "nav_chalisas"),
    NavDestination(PortalSection.AARTIS, R.string.nav_aartis, "🪔", "nav_aartis"),
    NavDestination(PortalSection.MANTRAS, R.string.nav_mantras, "📿", "nav_mantras"),
    NavDestination(PortalSection.SUNDERKAND, R.string.nav_epics, "🏹", "nav_ramayan"),
    NavDestination(PortalSection.LIVE_DARSHAN, R.string.nav_live, "📺", "nav_live"),
  )

@Composable
fun BhaktiSangrahApp(vm: BhaktiViewModel = viewModel()) {
  val state by vm.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(state.toastMessage) {
    val msg = state.toastMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
    vm.clearToast()
  }

  // Handle back button when viewing Saved screen to return cleanly to previous section
  BackHandler(enabled = state.readerItem == null && state.activeSection == PortalSection.SAVED) {
    vm.returnFromSaved()
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 720.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      snackbarHost = {
        SnackbarHost(hostState = snackbarHostState) { data ->
          Snackbar(
            snackbarData = data,
            containerColor = Maroon,
            contentColor = Parchment,
            actionColor = Marigold,
          )
        }
      },
      bottomBar = {
        if (!useNavRail && state.readerItem == null) {
          NavigationBar(
            containerColor = Maroon,
            contentColor = Parchment,
            windowInsets = WindowInsets.navigationBars,
            tonalElevation = 4.dp,
          ) {
            PRIMARY_DESTINATIONS.forEach { dest ->
              val selected =
                state.activeSection == dest.section ||
                  (dest.section == PortalSection.SUNDERKAND &&
                    state.activeSection == PortalSection.RAMAYAN)
              NavigationBarItem(
                selected = selected,
                onClick = { vm.switchSection(dest.section) },
                modifier = Modifier.testTag(dest.testTag),
                icon = { Text(text = dest.glyph, fontSize = 18.sp) },
                label = {
                  Text(
                    text = stringResource(dest.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = MaroonDeep,
                    selectedTextColor = Marigold,
                    indicatorColor = Marigold,
                    unselectedIconColor = Parchment,
                    unselectedTextColor = Parchment.copy(alpha = 0.8f),
                  ),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        Row(modifier = Modifier.fillMaxSize()) {
          if (useNavRail && state.readerItem == null) {
            NavigationRail(
              modifier = Modifier.fillMaxHeight(),
              containerColor = Maroon,
              contentColor = Parchment,
            ) {
              PRIMARY_DESTINATIONS.forEach { dest ->
                val selected =
                  state.activeSection == dest.section ||
                    (dest.section == PortalSection.SUNDERKAND &&
                      state.activeSection == PortalSection.RAMAYAN)
                NavigationRailItem(
                  selected = selected,
                  onClick = { vm.switchSection(dest.section) },
                  modifier = Modifier.testTag(dest.testTag),
                  icon = { Text(text = dest.glyph, fontSize = 20.sp) },
                  label = {
                    Text(
                      text = stringResource(dest.labelRes),
                      style = MaterialTheme.typography.labelSmall,
                    )
                  },
                  colors =
                    NavigationRailItemDefaults.colors(
                      selectedIconColor = MaroonDeep,
                      selectedTextColor = Marigold,
                      indicatorColor = Marigold,
                      unselectedIconColor = Parchment,
                      unselectedTextColor = Parchment.copy(alpha = 0.82f),
                    ),
                )
              }
            }
          }

          Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            SacredHeader(
              malaBeads = state.malaBeads,
              malaCount = state.malaCount,
              savedCount = state.bookmarks.size,
              isSavedSelected = state.activeSection == PortalSection.SAVED,
              soundEnabled = state.soundEnabled,
              onMalaClick = { vm.switchSection(PortalSection.MANTRAS) },
              onSavedClick = {
                if (state.activeSection == PortalSection.SAVED) vm.returnFromSaved()
                else vm.switchSection(PortalSection.SAVED)
              },
              onSoundToggle = vm::toggleSound,
            )

            // Instant sub-switcher when viewing Sunderkand or Ramayan
            if (state.activeSection == PortalSection.SUNDERKAND || state.activeSection == PortalSection.RAMAYAN) {
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.45f)),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  val isSk = state.activeSection == PortalSection.SUNDERKAND
                  EpicSubTabButton(
                    label = "🐒 Sunderkand (12)",
                    selected = isSk,
                    onClick = { vm.switchSection(PortalSection.SUNDERKAND) },
                    testTag = "subtab_sunderkand",
                    modifier = Modifier.weight(1f),
                  )
                  EpicSubTabButton(
                    label = "🏹 Ramayan (7 Kands)",
                    selected = !isSk,
                    onClick = { vm.switchSection(PortalSection.RAMAYAN) },
                    testTag = "subtab_ramayan",
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }

            Box(modifier = Modifier.weight(1f)) {
              when (state.activeSection) {
                PortalSection.CHALISAS,
                PortalSection.AARTIS,
                PortalSection.MANTRAS,
                PortalSection.SAVED ->
                  ScriptureCardsScreen(
                    state = state,
                    onSearchChange = vm::updateSearch,
                    onCategorySelect = vm::selectChalisaCategory,
                    onAartiCategorySelect = vm::selectAartiCategory,
                    onMantraCategorySelect = vm::selectMantraCategory,
                    onOpenItem = vm::openItemById,
                    onToggleBookmark = vm::toggleBookmark,
                    onResetFilters = vm::resetFilters,
                  )
                PortalSection.SUNDERKAND ->
                  SunderkandScreen(
                    state = state,
                    onOpenPrasang = { idx -> vm.openChapter(ScriptureType.SUNDERKAND, idx) },
                    onToggleBookmark = vm::toggleBookmark,
                  )
                PortalSection.RAMAYAN ->
                  RamayanScreen(
                    state = state,
                    onOpenKand = { idx -> vm.openChapter(ScriptureType.RAMAYAN, idx) },
                    onOpenRamStuti = { vm.openItemById("ram-stuti") },
                    onJumpToSunderkand = { vm.switchSection(PortalSection.SUNDERKAND) },
                    onToggleBookmark = vm::toggleBookmark,
                  )
                PortalSection.LIVE_DARSHAN ->
                  LiveDarshanScreen(
                    state = state,
                    onFilterSelect = vm::selectDarshanFilter,
                    onSelectTemple = vm::selectLiveTemple,
                    onRingBell = { grand, msg -> vm.ringBell(grand = grand, toast = msg) },
                  )
              }
            }
          }
        }

        // Full-Screen Unified Scripture Reader Overlay
        state.readerItem?.let { currentItem ->
          ScriptureReaderScreen(
            item = currentItem,
            state = state,
            onClose = vm::closeReader,
            onToggleBookmark = { vm.toggleBookmark(currentItem.id) },
            onToggleAartiThali = vm::toggleAartiThali,
            onScriptModeChange = vm::setScriptMode,
            onToggleMeaning = vm::toggleMeaning,
            onAdjustFontSize = vm::adjustFontSize,
            onToggleCompleted = { vm.toggleChapterCompleted(currentItem.id) },
            onNavigateChapter = vm::navigateChapter,
            onRingGhanti = { grand -> vm.ringBell(grand = grand) },
            onPushpanjaliToast = {
              vm.showToast("🌸 Pushpanjali offered at the Lord’s lotus feet")
            },
            onChantBead = vm::chantMalaBead,
            onResetMala = vm::resetMala,
            onToggleRecitation = vm::toggleRecitation,
            onStopRecitation = { vm.stopRecitation(silent = false) },
            onVoiceGenderChange = vm::setVoiceGender,
            onRecitationSpeedChange = vm::setRecitationSpeed,
          )
        }
      }
    }
  }
}

@Composable
private fun EpicSubTabButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .testTag(testTag)
        .clip(RoundedCornerShape(12.dp))
        .background(if (selected) Maroon else MaterialTheme.colorScheme.surface)
        .clickable(onClick = onClick)
        .padding(vertical = 10.dp, horizontal = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = if (selected) Marigold else MaterialTheme.colorScheme.primary,
      maxLines = 1,
    )
  }
}
