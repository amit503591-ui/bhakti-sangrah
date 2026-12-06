package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Lightweight zero-dependency persistence backed by Android SharedPreferences.
 */
class BhaktiPreferencesRepository(context: Context) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences("bhakti_sangrah_prefs", Context.MODE_PRIVATE)

  fun getBookmarks(): Set<String> = prefs.getStringSet(KEY_BOOKMARKS, emptySet()).orEmpty().toSet()

  fun saveBookmarks(ids: Set<String>) {
    prefs.edit { putStringSet(KEY_BOOKMARKS, ids) }
  }

  fun getCompletedChapters(): Set<String> =
    prefs.getStringSet(KEY_COMPLETED, emptySet()).orEmpty().toSet()

  fun saveCompletedChapters(ids: Set<String>) {
    prefs.edit { putStringSet(KEY_COMPLETED, ids) }
  }

  fun getMalaBeads(): Int = prefs.getInt(KEY_MALA_BEADS, 0).coerceIn(0, 107)

  fun getMalaCount(): Int = prefs.getInt(KEY_MALA_COUNT, 0).coerceAtLeast(0)

  fun saveMala(beads: Int, count: Int) {
    prefs.edit {
      putInt(KEY_MALA_BEADS, beads)
      putInt(KEY_MALA_COUNT, count)
    }
  }

  fun getSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND, true)

  fun saveSoundEnabled(enabled: Boolean) {
    prefs.edit { putBoolean(KEY_SOUND, enabled) }
  }

  fun getScriptMode(): ScriptMode {
    val saved = prefs.getString(KEY_SCRIPT, ScriptMode.HINDI.name)
    return ScriptMode.entries.firstOrNull { it.name == saved } ?: ScriptMode.HINDI
  }

  fun saveScriptMode(mode: ScriptMode) {
    prefs.edit { putString(KEY_SCRIPT, mode.name) }
  }

  fun getShowMeaning(): Boolean = prefs.getBoolean(KEY_MEANING, false)

  fun saveShowMeaning(show: Boolean) {
    prefs.edit { putBoolean(KEY_MEANING, show) }
  }

  fun getFontSizeIndex(): Int = prefs.getInt(KEY_FONT_SIZE, 1).coerceIn(0, 3)

  fun saveFontSizeIndex(index: Int) {
    prefs.edit { putInt(KEY_FONT_SIZE, index.coerceIn(0, 3)) }
  }

  fun getVoiceGender(): VoiceGender {
    val saved = prefs.getString(KEY_VOICE_GENDER, VoiceGender.FEMALE.name)
    return VoiceGender.entries.firstOrNull { it.name == saved } ?: VoiceGender.FEMALE
  }

  fun saveVoiceGender(gender: VoiceGender) {
    prefs.edit { putString(KEY_VOICE_GENDER, gender.name) }
  }

  fun getRecitationSpeed(): RecitationSpeed {
    val saved = prefs.getString(KEY_TTS_SPEED, RecitationSpeed.NORMAL.name)
    return RecitationSpeed.entries.firstOrNull { it.name == saved } ?: RecitationSpeed.NORMAL
  }

  fun saveRecitationSpeed(speed: RecitationSpeed) {
    prefs.edit { putString(KEY_TTS_SPEED, speed.name) }
  }

  companion object {
    private const val KEY_BOOKMARKS = "bookmarks"
    private const val KEY_COMPLETED = "completed_chapters"
    private const val KEY_MALA_BEADS = "mala_beads"
    private const val KEY_MALA_COUNT = "mala_count"
    private const val KEY_SOUND = "sound_enabled"
    private const val KEY_SCRIPT = "script_mode"
    private const val KEY_MEANING = "show_meaning"
    private const val KEY_FONT_SIZE = "font_size_index"
    private const val KEY_VOICE_GENDER = "voice_gender"
    private const val KEY_TTS_SPEED = "tts_speed"
  }
}
