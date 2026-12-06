package com.example

import com.example.audio.ScriptureReciter
import com.example.data.AartiData
import com.example.data.ChalisaData
import com.example.data.EpicData
import com.example.data.LiveTempleData
import com.example.data.ScriptMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  private fun toDevanagariDigits(n: Int): String =
    n.toString().map { ch -> if (ch in '0'..'9') ('०'.code + (ch - '0')).toChar() else ch }.joinToString("")

  @Test
  fun datasetsAreCompleteAndUnique() {
    assertEquals(28, ChalisaData.items.size)
    assertEquals(16, AartiData.items.size)
    assertEquals(12, EpicData.sunderkand.size)
    assertEquals(7, EpicData.ramayanKands.size)
    assertEquals(20, LiveTempleData.temples.size)

    val allScriptureIds =
      (ChalisaData.items + AartiData.items + EpicData.sunderkand + EpicData.ramayanKands)
        .map { it.id }
    assertEquals(allScriptureIds.size, allScriptureIds.toSet().size)
  }

  @Test
  fun everyChalisaHasCompleteFortyVersesAndDohasWithNoGaps() {
    val expectedIds =
      listOf(
        "hanuman",
        "shiv",
        "ganesh",
        "durga",
        "lakshmi",
        "saraswati",
        "ram",
        "krishna",
        "shani",
        "sai",
        "kabir",
        "ravidas",
        "vishnu",
        "gayatri",
        "kali",
        "surya",
        "radha",
        "kartikeya",
        "bhairav",
        "parvati",
        "ganga",
        "tulsi",
        "santoshi",
        "kubera",
        "vishwakarma",
        "navagraha",
        "tulsidas",
        "narasimha",
      )
    assertEquals(expectedIds, ChalisaData.items.map { it.id })

    ChalisaData.items.forEach { chalisa ->
      assertTrue("${chalisa.id} must have isFullText=true", chalisa.isFullText)
      val openDoha = chalisa.dohaOpening
      val closeDoha = chalisa.dohaClosing
      assertNotNull("${chalisa.id} missing opening doha", openDoha)
      assertNotNull("${chalisa.id} missing closing doha", closeDoha)
      assertTrue("${chalisa.id} opening doha hi blank", openDoha!!.hi.isNotBlank())
      assertTrue("${chalisa.id} opening doha en blank", openDoha.en.isNotBlank())
      assertTrue("${chalisa.id} closing doha hi blank", closeDoha!!.hi.isNotBlank())
      assertTrue("${chalisa.id} closing doha en blank", closeDoha.en.isNotBlank())
      assertEquals("${chalisa.id} must have exactly 40 verses", 40, chalisa.verses.size)

      chalisa.verses.forEachIndexed { idx, verse ->
        val num = idx + 1
        val hiNum = toDevanagariDigits(num)
        val enMarker = Regex("\\|\\|\\s*$num\\s*\\|\\|")
        val hiMarker = Regex("॥\\s*($hiNum|$num)\\s*॥")
        assertTrue("${chalisa.id} verse $num hi blank", verse.hi.isNotBlank())
        assertTrue("${chalisa.id} verse $num en blank", verse.en.isNotBlank())
        assertTrue("${chalisa.id} verse $num meaning blank", verse.meaning.isNotBlank())
        assertTrue(
          "${chalisa.id} verse $num en missing ||$num||: ${verse.en}",
          enMarker.containsMatchIn(verse.en),
        )
        assertTrue(
          "${chalisa.id} verse $num hi missing ॥$hiNum॥: ${verse.hi}",
          hiMarker.containsMatchIn(verse.hi),
        )
      }
    }
  }

  @Test
  fun everyAartiIsCompleteWithSequentialVersesAndNoMissingStanzas() {
    val expectedCounts =
      linkedMapOf(
        "jagdish-aarti" to 9,
        "ganesh-aarti" to 6,
        "hanuman-aarti" to 12,
        "shiv-aarti" to 8,
        "durga-aarti" to 11,
        "lakshmi-aarti" to 8,
        "saraswati-aarti" to 7,
        "krishna-aarti" to 6,
        "ram-stuti" to 6,
        "santoshi-aarti" to 6,
        "surya-aarti" to 5,
        "sai-aarti" to 7,
        "shani-aarti" to 6,
        "ganga-aarti" to 5,
        "banke-bihari-aarti" to 5,
        "khatu-shyam-aarti" to 6,
      )

    assertEquals(expectedCounts.keys.toList(), AartiData.items.map { it.id })

    AartiData.items.forEach { aarti ->
      val expectedSize = expectedCounts.getValue(aarti.id)
      assertEquals("${aarti.id} verse count mismatch", expectedSize, aarti.verses.size)
      aarti.verses.forEachIndexed { idx, verse ->
        val num = idx + 1
        val hiNum = toDevanagariDigits(num)
        val enMarker = Regex("\\|\\|\\s*$num\\s*\\|\\|")
        val hiMarker = Regex("॥\\s*($hiNum|$num)\\s*॥")
        assertTrue("${aarti.id} verse $num hi blank", verse.hi.isNotBlank())
        assertTrue("${aarti.id} verse $num en blank", verse.en.isNotBlank())
        assertTrue("${aarti.id} verse $num meaning blank", verse.meaning.isNotBlank())
        assertTrue(
          "${aarti.id} verse $num en missing ||$num||: ${verse.en}",
          enMarker.containsMatchIn(verse.en),
        )
        assertTrue(
          "${aarti.id} verse $num hi missing ॥$hiNum॥: ${verse.hi}",
          hiMarker.containsMatchIn(verse.hi),
        )
      }
    }
  }

  @Test
  fun scriptureReciterBuildsCompleteQueueAndCleansVerseMarkers() {
    val hanuman = ChalisaData.findById("hanuman")!!
    val hiQueue = ScriptureReciter.buildQueue(hanuman, ScriptMode.HINDI)
    assertEquals(42, hiQueue.size) // Opening Doha + 40 verses + Closing Doha
    assertEquals(ScriptureReciter.BLOCK_DOHA_OPEN, hiQueue.first().blockId)
    assertEquals(ScriptureReciter.BLOCK_DOHA_CLOSE, hiQueue.last().blockId)
    assertTrue(hiQueue.all { it.isHindi })

    val enQueue = ScriptureReciter.buildQueue(hanuman, ScriptMode.ENGLISH)
    assertEquals(42, enQueue.size)
    assertTrue(enQueue.none { it.isHindi })

    val cleanedHi = ScriptureReciter.cleanTextForSpeech("जय हनुमान ज्ञान गुन सागर।\nजय कपीस तिहुँ लोक उजागर ॥१॥")
    assertFalse(cleanedHi.contains("॥"))
    assertFalse(cleanedHi.contains("\n"))

    val cleanedEn = ScriptureReciter.cleanTextForSpeech("Jai Hanuman gyan gun sagar ||1||")
    assertFalse(cleanedEn.contains("||1||"))
  }

  @Test
  fun liveTemplesHaveValidEmbedAndYoutubeUrls() {
    assertTrue(LiveTempleData.temples.all { it.embedUrl.startsWith("https://www.youtube-nocookie.com/embed/") })
    assertTrue(LiveTempleData.temples.all { it.youtubeUrl.startsWith("https://www.youtube.com/watch?v=") })
  }
}
