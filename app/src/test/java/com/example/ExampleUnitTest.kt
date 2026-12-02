package com.example

import com.example.data.AartiData
import com.example.data.ChalisaData
import com.example.data.EpicData
import com.example.data.LiveTempleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun datasetsAreCompleteAndUnique() {
    assertEquals(26, ChalisaData.items.size)
    assertEquals(14, AartiData.items.size)
    assertEquals(12, EpicData.sunderkand.size)
    assertEquals(7, EpicData.ramayanKands.size)
    assertEquals(20, LiveTempleData.temples.size)

    val allScriptureIds =
      (ChalisaData.items + AartiData.items + EpicData.sunderkand + EpicData.ramayanKands)
        .map { it.id }
    assertEquals(allScriptureIds.size, allScriptureIds.toSet().size)
  }

  @Test
  fun hanumanChalisaHasAllFortyVersesAndDohas() {
    val hanuman = ChalisaData.findById("hanuman")
    assertNotNull(hanuman)
    assertEquals(40, hanuman!!.verses.size)
    assertNotNull(hanuman.dohaOpening)
    assertNotNull(hanuman.dohaClosing)
  }

  @Test
  fun liveTemplesHaveValidEmbedAndYoutubeUrls() {
    assertTrue(LiveTempleData.temples.all { it.embedUrl.startsWith("https://www.youtube-nocookie.com/embed/") })
    assertTrue(LiveTempleData.temples.all { it.youtubeUrl.startsWith("https://www.youtube.com/watch?v=") })
  }
}
