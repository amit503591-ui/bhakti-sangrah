package com.example.data

object ChalisaData {
  val items: List<ScriptureItem> =
    ChalisaDataSet1.items +
      ChalisaDataSet2.items +
      ChalisaDataSet3.items +
      ChalisaDataSet4.items +
      ChalisaDataSet5.items +
      ChalisaDataSet6.items +
      ChalisaDataSet7.items +
      ChalisaDataSet8.items +
      ChalisaDataSet9.items

  fun findById(id: String): ScriptureItem? =
    items.firstOrNull { it.id == id }
      ?: AartiData.items.firstOrNull { it.id == id }
      ?: MantraData.items.firstOrNull { it.id == id }
      ?: EpicData.sunderkand.firstOrNull { it.id == id }
      ?: EpicData.ramayanKands.firstOrNull { it.id == id }
}
