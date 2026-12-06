package com.example.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.data.RecitationSegment
import com.example.data.RecitationSpeed
import com.example.data.ScriptMode
import com.example.data.ScriptureItem
import com.example.data.ScriptureType
import com.example.data.TtsPlaybackState
import com.example.data.VoiceGender
import java.util.Locale

/**
 * Zero-dependency offline-capable devotional scripture reciter powered by native Android TextToSpeech.
 * Supports Male/Female voice selection, speed control, Hindi/English script-aware narration,
 * verse-by-verse progress callbacks, and clean Pause/Resume/Stop semantics.
 */
class ScriptureReciter(
  context: Context,
  private val onStateChanged: (TtsPlaybackState, String?, String?) -> Unit,
  private val onCompleted: () -> Unit,
  private val onError: (String) -> Unit,
) {
  private val appContext = context.applicationContext
  private val mainHandler = Handler(Looper.getMainLooper())

  private var tts: TextToSpeech? = null
  private var isReady: Boolean = false
  private var pendingStart: Boolean = false

  private var queue: List<RecitationSegment> = emptyList()
  private var currentIndex: Int = -1
  private var playbackState: TtsPlaybackState = TtsPlaybackState.STOPPED
  private var sessionToken: Int = 0

  private var currentGender: VoiceGender = VoiceGender.FEMALE
  private var currentSpeed: RecitationSpeed = RecitationSpeed.NORMAL

  private fun ensureInitialized() {
    if (tts != null) return
    tts =
      TextToSpeech(appContext) { status ->
        mainHandler.post {
          if (status == TextToSpeech.SUCCESS) {
            isReady = true
            tts?.setOnUtteranceProgressListener(
              object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit

                override fun onDone(utteranceId: String?) {
                  val expected = "${sessionToken}_${currentIndex}"
                  mainHandler.post {
                    if (playbackState == TtsPlaybackState.PLAYING && utteranceId == expected) {
                      speakIndex(currentIndex + 1)
                    }
                  }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                  handleUtteranceError(utteranceId)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                  handleUtteranceError(utteranceId)
                }
              }
            )
            if (pendingStart && queue.isNotEmpty()) {
              pendingStart = false
              val startIdx = if (currentIndex in queue.indices) currentIndex else 0
              speakIndex(startIdx)
            }
          } else {
            isReady = false
            pendingStart = false
            stop(silent = true)
            onError("Voice playback engine is unavailable on this device.")
          }
        }
      }
  }

  private fun handleUtteranceError(utteranceId: String?) {
    val expected = "${sessionToken}_${currentIndex}"
    mainHandler.post {
      if (playbackState == TtsPlaybackState.PLAYING && utteranceId == expected) {
        stop(silent = true)
        onError("Unable to recite verse. Please check device Text-to-Speech voice pack.")
      }
    }
  }

  fun togglePlayPause(
    item: ScriptureItem,
    scriptMode: ScriptMode,
    gender: VoiceGender,
    speed: RecitationSpeed,
  ) {
    currentGender = gender
    currentSpeed = speed

    when (playbackState) {
      TtsPlaybackState.PLAYING -> {
        sessionToken++
        tts?.stop()
        playbackState = TtsPlaybackState.PAUSED
        val active = queue.getOrNull(currentIndex)
        onStateChanged(TtsPlaybackState.PAUSED, active?.blockId, active?.label)
      }
      TtsPlaybackState.PAUSED -> {
        val resumeIdx = if (currentIndex in queue.indices) currentIndex else 0
        if (queue.isEmpty()) {
          queue = buildQueue(item, scriptMode)
        }
        if (queue.isEmpty()) return
        ensureInitialized()
        if (isReady) {
          speakIndex(resumeIdx)
        } else {
          pendingStart = true
          currentIndex = resumeIdx
        }
      }
      TtsPlaybackState.STOPPED -> {
        queue = buildQueue(item, scriptMode)
        if (queue.isEmpty()) return
        currentIndex = 0
        ensureInitialized()
        if (isReady) {
          speakIndex(0)
        } else {
          pendingStart = true
          playbackState = TtsPlaybackState.PLAYING
          val first = queue.first()
          onStateChanged(TtsPlaybackState.PLAYING, first.blockId, first.label)
        }
      }
    }
  }

  fun updateSettings(
    item: ScriptureItem?,
    scriptMode: ScriptMode,
    gender: VoiceGender,
    speed: RecitationSpeed,
  ) {
    currentGender = gender
    currentSpeed = speed
    if (item == null || playbackState == TtsPlaybackState.STOPPED) return

    val savedIdx = currentIndex.coerceAtLeast(0)
    queue = buildQueue(item, scriptMode)
    if (queue.isEmpty()) {
      stop(silent = true)
      return
    }
    val clampedIdx = savedIdx.coerceIn(0, queue.lastIndex)
    if (playbackState == TtsPlaybackState.PLAYING && isReady) {
      speakIndex(clampedIdx)
    } else if (playbackState == TtsPlaybackState.PAUSED) {
      currentIndex = clampedIdx
      val seg = queue[clampedIdx]
      onStateChanged(TtsPlaybackState.PAUSED, seg.blockId, seg.label)
    }
  }

  fun stop(silent: Boolean = false) {
    sessionToken++
    pendingStart = false
    tts?.stop()
    playbackState = TtsPlaybackState.STOPPED
    currentIndex = -1
    queue = emptyList()
    onStateChanged(TtsPlaybackState.STOPPED, null, null)
    if (!silent) {
      // Caller handles toast feedback if needed
    }
  }

  fun shutdown() {
    sessionToken++
    pendingStart = false
    tts?.stop()
    tts?.shutdown()
    tts = null
    isReady = false
    playbackState = TtsPlaybackState.STOPPED
    currentIndex = -1
    queue = emptyList()
  }

  private fun speakIndex(index: Int) {
    if (index !in queue.indices) {
      stop(silent = true)
      onCompleted()
      return
    }

    val engine = tts ?: return
    sessionToken++
    currentIndex = index
    playbackState = TtsPlaybackState.PLAYING

    val segment = queue[index]
    onStateChanged(TtsPlaybackState.PLAYING, segment.blockId, segment.label)

    configureVoiceAndPitch(engine, currentGender, segment.isHindi)
    engine.setSpeechRate(currentSpeed.rate)

    val utteranceId = "${sessionToken}_${index}"
    val cleanText = cleanTextForSpeech(segment.text)
    val result = engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    if (result == TextToSpeech.ERROR) {
      stop(silent = true)
      onError("Speech synthesis could not start. Check your Android TTS settings.")
    }
  }

  private fun configureVoiceAndPitch(
    engine: TextToSpeech,
    gender: VoiceGender,
    preferHindi: Boolean,
  ) {
    val targetLocale = if (preferHindi) Locale.forLanguageTag("hi-IN") else Locale.forLanguageTag("en-IN")
    val availableVoices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())

    val langPrefix = if (preferHindi) "hi" else "en"
    var candidates =
      availableVoices.filter { voice ->
        !voice.isNetworkConnectionRequired &&
          voice.locale?.language.equals(langPrefix, ignoreCase = true)
      }
    if (candidates.isEmpty()) {
      candidates =
        availableVoices.filter { voice ->
          voice.locale?.language.equals(langPrefix, ignoreCase = true)
        }
    }
    if (candidates.isEmpty() && preferHindi) {
      candidates =
        availableVoices.filter { voice ->
          voice.locale?.country.equals("IN", ignoreCase = true)
        }
    }

    val keywords = if (gender == VoiceGender.FEMALE) FEMALE_KEYWORDS else MALE_KEYWORDS
    val matchedVoice: Voice? =
      candidates.firstOrNull { voice ->
        val nameLower = voice.name.lowercase(Locale.ROOT)
        keywords.any { kw -> nameLower.contains(kw) }
      }

    val chosenVoice = matchedVoice ?: candidates.firstOrNull()
    if (chosenVoice != null) {
      engine.voice = chosenVoice
    } else {
      val langStatus = engine.setLanguage(targetLocale)
      if (langStatus == TextToSpeech.LANG_MISSING_DATA || langStatus == TextToSpeech.LANG_NOT_SUPPORTED) {
        engine.setLanguage(Locale.US)
      }
    }

    // Gently calibrate pitch so Male vs Female sounds clearly distinct even on single-voice devices
    val pitch =
      if (matchedVoice != null) {
        if (gender == VoiceGender.FEMALE) 1.05f else 0.90f
      } else {
        if (gender == VoiceGender.FEMALE) 1.20f else 0.78f
      }
    engine.setPitch(pitch)
  }

  companion object {
    const val BLOCK_DOHA_OPEN = "doha-open"
    const val BLOCK_DOHA_CLOSE = "doha-close"
    fun verseBlockId(index: Int): String = "verse-$index"

    private val VERSE_NUMBER_HI_REGEX = Regex("॥\\s*[0-9०-९]+\\s*॥")
    private val VERSE_NUMBER_EN_REGEX = Regex("\\|\\|\\s*\\d+\\s*\\|\\|")

    private val FEMALE_KEYWORDS =
      listOf(
        "female",
        "woman",
        "swara",
        "lekha",
        "kalpana",
        "heera",
        "priya",
        "veena",
        "neerja",
        "aditi",
        "raveena",
        "hia",
        "hic",
        "ena",
        "enc",
        "samantha",
        "victoria",
        "zira",
        "aria",
      )

    private val MALE_KEYWORDS =
      listOf(
        "male",
        "man",
        "madhur",
        "hemant",
        "prabhat",
        "rishi",
        "ravi",
        "hid",
        "hie",
        "end",
        "ene",
        "daniel",
        "alex",
        "david",
        "mark",
        "guy",
      )

    fun buildQueue(item: ScriptureItem, scriptMode: ScriptMode): List<RecitationSegment> {
      val useHindi = scriptMode == ScriptMode.HINDI || scriptMode == ScriptMode.DUAL
      val isMantra = item.type == ScriptureType.MANTRA
      val segments = mutableListOf<RecitationSegment>()

      item.dohaOpening?.let { doha ->
        segments.add(
          RecitationSegment(
            blockId = BLOCK_DOHA_OPEN,
            text = if (useHindi) doha.hi else doha.en,
            isHindi = useHindi,
            label = if (isMantra) "Opening Invocation" else "Opening Doha",
          )
        )
      }

      item.verses.forEachIndexed { idx, verse ->
        segments.add(
          RecitationSegment(
            blockId = verseBlockId(idx),
            text = if (useHindi) verse.hi else verse.en,
            isHindi = useHindi,
            label =
              if (isMantra) "Mantra ${idx + 1} of ${item.verses.size}"
              else "Verse ${idx + 1} of ${item.verses.size}",
          )
        )
      }

      item.dohaClosing?.let { doha ->
        segments.add(
          RecitationSegment(
            blockId = BLOCK_DOHA_CLOSE,
            text = if (useHindi) doha.hi else doha.en,
            isHindi = useHindi,
            label = if (isMantra) "Closing Prayer" else "Closing Doha",
          )
        )
      }

      return segments
    }

    fun cleanTextForSpeech(raw: String): String =
      raw
        .replace(VERSE_NUMBER_HI_REGEX, ".")
        .replace("॥", ".")
        .replace("।", ",")
        .replace(VERSE_NUMBER_EN_REGEX, ".")
        .replace("\n", " ")
        .trim()
  }
}
