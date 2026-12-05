package com.example.model

enum class VerseCategory(val labelTr: String) {
  TEVHID("Tevhid"),
  SABIR("Sabır & Sekînet"),
  SUKUR("Şükür & Nimet"),
  RAHMET("Rahmet & Ümit"),
  DUA("Dua & Yakınlık"),
  TEFEKKUR("Tefekkür"),
}

data class Verse(
  val id: Int,
  val surahName: String,
  val surahNumber: Int,
  val ayahNumber: String,
  val arabic: String,
  val turkish: String,
  val category: VerseCategory,
) {
  val reference: String
    get() = "$surahName Suresi, $ayahNumber"
}

data class EsmaName(
  val id: Int,
  val arabic: String,
  val turkish: String,
  val meaning: String,
)
