package com.example.data

enum class PortalSection {
  CHALISAS,
  AARTIS,
  MANTRAS,
  SUNDERKAND,
  RAMAYAN,
  LIVE_DARSHAN,
  SAVED,
}

enum class ScriptureType {
  CHALISA,
  AARTI,
  MANTRA,
  SUNDERKAND,
  RAMAYAN,
}

enum class ChalisaCategory(val labelEn: String, val labelHi: String) {
  ALL("All", "सभी"),
  GODS("Gods", "देव"),
  GODDESSES("Goddesses", "देवी"),
  NAVAGRAHA("Navagraha & Sants", "नवग्रह व संत"),
  LOCAL_DEITIES("Local & Regional", "लोक देवता"),
}

enum class AartiCategory(val labelEn: String, val labelHi: String) {
  ALL("All", "सभी"),
  MAJOR("Major Deities", "प्रमुख देव"),
  LOCAL_DEITIES("Local & Regional", "लोक देवता"),
}

enum class MantraCategory(val labelEn: String, val labelHi: String) {
  ALL("All", "सभी"),
  MAJOR_GODS("Gods", "देव मंत्र"),
  GODDESSES("Goddesses", "शक्ति मंत्र"),
  PROTECTION_GRAHA("Navagraha & Raksha", "ग्रह व रक्षा"),
  LOCAL_DEITIES("Local & Regional", "लोक देवता"),
}

enum class DarshanCategory(val label: String, val icon: String) {
  ALL("All Temples", "🛕"),
  JYOTIRLINGA("Jyotirlinga & Dham", "🔱"),
  KRISHNA_RAM("Ram, Krishna & Hanuman", "🏹"),
  SHAKTI_GANESH("Shakti & Ganesh", "🐘"),
  SAI("Sai Baba", "🙏"),
}

enum class ScriptMode(val label: String) {
  HINDI("हिन्दी"),
  ENGLISH("English"),
  DUAL("Dual"),
}

enum class VoiceGender(val label: String, val icon: String) {
  FEMALE("Female", "👩"),
  MALE("Male", "👨"),
}

enum class RecitationSpeed(val rate: Float, val shortLabel: String, val label: String) {
  CALM(0.8f, "0.8x", "0.8x Calm"),
  NORMAL(0.95f, "1.0x", "1.0x Normal"),
  BRISK(1.15f, "1.15x", "1.15x Brisk"),
}

enum class TtsPlaybackState {
  STOPPED,
  PLAYING,
  PAUSED,
}

data class RecitationSegment(
  val blockId: String,
  val text: String,
  val isHindi: Boolean,
  val label: String,
)

data class Verse(
  val hi: String,
  val en: String,
  val meaning: String = "",
)

data class ScriptureItem(
  val id: String,
  val type: ScriptureType,
  val category: ChalisaCategory = ChalisaCategory.ALL,
  val aartiCategory: AartiCategory = AartiCategory.MAJOR,
  val mantraCategory: MantraCategory = MantraCategory.MAJOR_GODS,
  val number: Int = 0,
  val nameHi: String,
  val nameEn: String,
  val deityHi: String,
  val deityEn: String,
  val day: String,
  val symbol: String,
  val isFullText: Boolean = false,
  val summary: String,
  val dohaOpening: Verse? = null,
  val verses: List<Verse>,
  val dohaClosing: Verse? = null,
)

data class LiveTemple(
  val id: String,
  val category: DarshanCategory,
  val nameHi: String,
  val nameEn: String,
  val location: String,
  val deity: String,
  val symbol: String,
  val status: String,
  val timings: String,
  val channelName: String,
  val embedUrl: String,
  val youtubeUrl: String,
  val sankalpa: String,
)
