package com.example.data

enum class PortalSection {
  CHALISAS,
  AARTIS,
  SUNDERKAND,
  RAMAYAN,
  LIVE_DARSHAN,
  SAVED,
}

enum class ScriptureType {
  CHALISA,
  AARTI,
  SUNDERKAND,
  RAMAYAN,
}

enum class ChalisaCategory(val labelEn: String, val labelHi: String) {
  ALL("All", "सभी"),
  GODS("Gods", "देव"),
  GODDESSES("Goddesses", "देवी"),
  NAVAGRAHA("Navagraha & Sants", "नवग्रह व संत"),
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

data class Verse(
  val hi: String,
  val en: String,
  val meaning: String = "",
)

data class ScriptureItem(
  val id: String,
  val type: ScriptureType,
  val category: ChalisaCategory = ChalisaCategory.ALL,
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
