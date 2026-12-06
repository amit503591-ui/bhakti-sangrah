package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.audio.ScriptureReciter
import com.example.audio.TempleBellPlayer
import com.example.data.AartiCategory
import com.example.data.AartiData
import com.example.data.BhaktiPreferencesRepository
import com.example.data.ChalisaCategory
import com.example.data.ChalisaData
import com.example.data.DarshanCategory
import com.example.data.EpicData
import com.example.data.LiveTemple
import com.example.data.LiveTempleData
import com.example.data.MantraCategory
import com.example.data.MantraData
import com.example.data.PortalSection
import com.example.data.RecitationSpeed
import com.example.data.ScriptMode
import com.example.data.ScriptureItem
import com.example.data.ScriptureType
import com.example.data.TtsPlaybackState
import com.example.data.VoiceGender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BhaktiUiState(
  val activeSection: PortalSection = PortalSection.CHALISAS,
  val previousSection: PortalSection = PortalSection.CHALISAS,
  val searchQuery: String = "",
  val activeCategory: ChalisaCategory = ChalisaCategory.ALL,
  val activeAartiCategory: AartiCategory = AartiCategory.ALL,
  val activeMantraCategory: MantraCategory = MantraCategory.ALL,
  val darshanFilter: DarshanCategory = DarshanCategory.ALL,
  val selectedTempleId: String = LiveTempleData.temples.first().id,
  val bookmarks: Set<String> = emptySet(),
  val completedChapters: Set<String> = emptySet(),
  val malaBeads: Int = 0,
  val malaCount: Int = 0,
  val scriptMode: ScriptMode = ScriptMode.HINDI,
  val showMeaning: Boolean = false,
  val fontSizeIndex: Int = 1,
  val soundEnabled: Boolean = true,
  val voiceGender: VoiceGender = VoiceGender.FEMALE,
  val recitationSpeed: RecitationSpeed = RecitationSpeed.NORMAL,
  val ttsState: TtsPlaybackState = TtsPlaybackState.STOPPED,
  val activeRecitingBlockId: String? = null,
  val activeRecitingLabel: String? = null,
  val readerItem: ScriptureItem? = null,
  val readerChapterIndex: Int = 0,
  val aartiThaliOpen: Boolean = false,
  val toastMessage: String? = null,
) {
  val selectedTemple: LiveTemple
    get() = LiveTempleData.temples.firstOrNull { it.id == selectedTempleId } ?: LiveTempleData.temples.first()

  val filteredCards: List<ScriptureItem>
    get() {
      val base =
        when (activeSection) {
          PortalSection.CHALISAS ->
            if (activeCategory == ChalisaCategory.ALL) ChalisaData.items
            else ChalisaData.items.filter { it.category == activeCategory }
          PortalSection.AARTIS ->
            if (activeAartiCategory == AartiCategory.ALL) AartiData.items
            else AartiData.items.filter { it.aartiCategory == activeAartiCategory }
          PortalSection.MANTRAS ->
            if (activeMantraCategory == MantraCategory.ALL) MantraData.items
            else MantraData.items.filter { it.mantraCategory == activeMantraCategory }
          PortalSection.SAVED ->
            (ChalisaData.items + AartiData.items + MantraData.items + EpicData.sunderkand + EpicData.ramayanKands)
              .filter { it.id in bookmarks }
          else -> emptyList()
        }
      val q = searchQuery.trim().lowercase()
      if (q.isEmpty()) return base
      return base.filter { item ->
        item.nameHi.lowercase().contains(q) ||
          item.deityHi.lowercase().contains(q) ||
          item.nameEn.lowercase().contains(q) ||
          item.deityEn.lowercase().contains(q) ||
          item.day.lowercase().contains(q) ||
          item.summary.lowercase().contains(q)
      }
    }

  val filteredTemples: List<LiveTemple>
    get() =
      if (darshanFilter == DarshanCategory.ALL) LiveTempleData.temples
      else LiveTempleData.temples.filter { it.category == darshanFilter }

  val sunderkandCompletedCount: Int
    get() = EpicData.sunderkand.count { it.id in completedChapters }
}

class BhaktiViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = BhaktiPreferencesRepository(application)

  private val _uiState =
    MutableStateFlow(
      BhaktiUiState(
        bookmarks = repo.getBookmarks(),
        completedChapters = repo.getCompletedChapters(),
        malaBeads = repo.getMalaBeads(),
        malaCount = repo.getMalaCount(),
        scriptMode = repo.getScriptMode(),
        showMeaning = repo.getShowMeaning(),
        fontSizeIndex = repo.getFontSizeIndex(),
        soundEnabled = repo.getSoundEnabled(),
        voiceGender = repo.getVoiceGender(),
        recitationSpeed = repo.getRecitationSpeed(),
      )
    )
  val uiState: StateFlow<BhaktiUiState> = _uiState.asStateFlow()

  private val reciter =
    ScriptureReciter(
      context = application,
      onStateChanged = { playbackState, blockId, label ->
        _uiState.update {
          it.copy(
            ttsState = playbackState,
            activeRecitingBlockId = blockId,
            activeRecitingLabel = label,
          )
        }
      },
      onCompleted = {
        ringBell(grand = true, toast = "🪔 Sacred recitation completed! 🙏")
      },
      onError = { message ->
        showToast("⚠️ $message")
      },
    )

  fun switchSection(section: PortalSection) {
    _uiState.update { current ->
      val prev =
        if (section == PortalSection.SAVED && current.activeSection != PortalSection.SAVED) {
          current.activeSection
        } else {
          current.previousSection
        }
      current.copy(activeSection = section, previousSection = prev)
    }
  }

  fun returnFromSaved() {
    _uiState.update { it.copy(activeSection = it.previousSection) }
  }

  fun updateSearch(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun selectChalisaCategory(category: ChalisaCategory) {
    _uiState.update { it.copy(activeCategory = category) }
  }

  fun selectAartiCategory(category: AartiCategory) {
    _uiState.update { it.copy(activeAartiCategory = category) }
  }

  fun selectMantraCategory(category: MantraCategory) {
    _uiState.update { it.copy(activeMantraCategory = category) }
  }

  fun resetFilters() {
    _uiState.update {
      it.copy(
        searchQuery = "",
        activeCategory = ChalisaCategory.ALL,
        activeAartiCategory = AartiCategory.ALL,
        activeMantraCategory = MantraCategory.ALL,
        activeSection = if (it.activeSection == PortalSection.SAVED) PortalSection.CHALISAS else it.activeSection,
      )
    }
  }

  fun selectDarshanFilter(category: DarshanCategory) {
    _uiState.update { it.copy(darshanFilter = category) }
  }

  fun selectLiveTemple(templeId: String) {
    val temple = LiveTempleData.temples.firstOrNull { it.id == templeId } ?: return
    _uiState.update {
      it.copy(
        selectedTempleId = temple.id,
        toastMessage = "${temple.symbol} Connected to ${temple.nameEn}",
      )
    }
    ringBell(grand = false)
  }

  fun openItemById(id: String) {
    val skIndex = EpicData.sunderkand.indexOfFirst { it.id == id }
    if (skIndex >= 0) {
      openChapter(ScriptureType.SUNDERKAND, skIndex)
      return
    }
    val ramIndex = EpicData.ramayanKands.indexOfFirst { it.id == id }
    if (ramIndex >= 0) {
      openChapter(ScriptureType.RAMAYAN, ramIndex)
      return
    }
    val item = ChalisaData.findById(id) ?: return
    reciter.stop(silent = true)
    _uiState.update {
      it.copy(
        readerItem = item,
        readerChapterIndex = 0,
        aartiThaliOpen = item.type == ScriptureType.AARTI,
      )
    }
    ringBell(grand = false)
  }

  fun openChapter(type: ScriptureType, index: Int) {
    val list = if (type == ScriptureType.SUNDERKAND) EpicData.sunderkand else EpicData.ramayanKands
    if (index !in list.indices) return
    reciter.stop(silent = true)
    _uiState.update {
      it.copy(
        readerItem = list[index],
        readerChapterIndex = index,
        aartiThaliOpen = false,
      )
    }
    ringBell(grand = false)
  }

  fun navigateChapter(delta: Int) {
    val current = _uiState.value
    val item = current.readerItem ?: return
    if (item.type != ScriptureType.SUNDERKAND && item.type != ScriptureType.RAMAYAN) return
    openChapter(item.type, current.readerChapterIndex + delta)
  }

  fun closeReader() {
    reciter.stop(silent = true)
    _uiState.update { it.copy(readerItem = null, aartiThaliOpen = false) }
  }

  fun toggleRecitation() {
    val state = _uiState.value
    val item = state.readerItem ?: return
    reciter.togglePlayPause(
      item = item,
      scriptMode = state.scriptMode,
      gender = state.voiceGender,
      speed = state.recitationSpeed,
    )
  }

  fun stopRecitation(silent: Boolean = false) {
    reciter.stop(silent = silent)
    if (!silent) {
      showToast("⏹ Recitation stopped")
    }
  }

  fun setVoiceGender(gender: VoiceGender) {
    repo.saveVoiceGender(gender)
    _uiState.update {
      it.copy(
        voiceGender = gender,
        toastMessage = "${gender.icon} Switched to ${gender.label} Recitation Voice",
      )
    }
    val state = _uiState.value
    reciter.updateSettings(
      item = state.readerItem,
      scriptMode = state.scriptMode,
      gender = gender,
      speed = state.recitationSpeed,
    )
  }

  fun setRecitationSpeed(speed: RecitationSpeed) {
    repo.saveRecitationSpeed(speed)
    _uiState.update { it.copy(recitationSpeed = speed) }
    val state = _uiState.value
    reciter.updateSettings(
      item = state.readerItem,
      scriptMode = state.scriptMode,
      gender = state.voiceGender,
      speed = speed,
    )
  }

  fun toggleAartiThali() {
    _uiState.update { it.copy(aartiThaliOpen = !it.aartiThaliOpen) }
  }

  fun toggleBookmark(id: String) {
    val item = ChalisaData.findById(id)
    _uiState.update { state ->
      val updated = state.bookmarks.toMutableSet()
      val added =
        if (id in updated) {
          updated.remove(id)
          false
        } else {
          updated.add(id)
          true
        }
      repo.saveBookmarks(updated)
      val label = item?.nameEn ?: "Hymn"
      state.copy(
        bookmarks = updated,
        toastMessage = if (added) "★ Saved $label" else "☆ Removed $label",
      )
    }
  }

  fun toggleChapterCompleted(id: String) {
    _uiState.update { state ->
      val updated = state.completedChapters.toMutableSet()
      val marked =
        if (id in updated) {
          updated.remove(id)
          false
        } else {
          updated.add(id)
          true
        }
      repo.saveCompletedChapters(updated)
      if (marked) ringBell(grand = false)
      state.copy(
        completedChapters = updated,
        toastMessage = if (marked) "✓ Marked as Read! Jai Shri Ram 🙏" else "↺ Marked as Unread",
      )
    }
  }

  fun setScriptMode(mode: ScriptMode) {
    repo.saveScriptMode(mode)
    _uiState.update { it.copy(scriptMode = mode) }
    val state = _uiState.value
    reciter.updateSettings(
      item = state.readerItem,
      scriptMode = mode,
      gender = state.voiceGender,
      speed = state.recitationSpeed,
    )
  }

  fun toggleMeaning() {
    _uiState.update { state ->
      val next = !state.showMeaning
      repo.saveShowMeaning(next)
      state.copy(showMeaning = next)
    }
  }

  fun adjustFontSize(delta: Int) {
    _uiState.update { state ->
      val next = (state.fontSizeIndex + delta).coerceIn(0, 3)
      repo.saveFontSizeIndex(next)
      state.copy(fontSizeIndex = next)
    }
  }

  fun toggleSound() {
    _uiState.update { state ->
      val next = !state.soundEnabled
      repo.saveSoundEnabled(next)
      if (next) TempleBellPlayer.play(grandChime = false)
      state.copy(
        soundEnabled = next,
        toastMessage = if (next) "🔔 Temple Ghanti ON" else "🔕 Temple Ghanti OFF",
      )
    }
  }

  fun chantMalaBead() {
    _uiState.update { state ->
      val nextBead = state.malaBeads + 1
      val (finalBeads, finalMalas, toast) =
        if (nextBead >= 108) {
          val m = state.malaCount + 1
          if (state.soundEnabled) TempleBellPlayer.play(grandChime = true)
          Triple(0, m, "📿 Hari Om! Completed 108 Beads (Malas: $m)")
        } else {
          if (state.soundEnabled) TempleBellPlayer.play(grandChime = false)
          Triple(nextBead, state.malaCount, null)
        }
      repo.saveMala(finalBeads, finalMalas)
      state.copy(
        malaBeads = finalBeads,
        malaCount = finalMalas,
        toastMessage = toast ?: state.toastMessage,
      )
    }
  }

  fun resetMala() {
    repo.saveMala(0, 0)
    _uiState.update {
      it.copy(malaBeads = 0, malaCount = 0, toastMessage = "🔄 Jap Mala counter reset to 0")
    }
  }

  fun ringBell(grand: Boolean = false, toast: String? = null) {
    if (_uiState.value.soundEnabled) {
      TempleBellPlayer.play(grandChime = grand)
    }
    if (toast != null) {
      _uiState.update { it.copy(toastMessage = toast) }
    }
  }

  fun showToast(message: String) {
    _uiState.update { it.copy(toastMessage = message) }
  }

  fun clearToast() {
    _uiState.update { it.copy(toastMessage = null) }
  }

  override fun onCleared() {
    reciter.shutdown()
    super.onCleared()
  }
}
