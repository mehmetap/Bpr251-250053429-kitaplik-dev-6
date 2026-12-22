package com.mehmetcansutsatan.kitapligimcompose.veri

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kitaplar")
data class KitapKaydi(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val ad: String,
    val yazar: String,
    val tur: String,
    val sayfaSayisi: Int,
    val okunanSayfa: Int = 0,
    val puan: Int? = null,
    val openLibraryAnahtari: String? = null
) {
    fun okunduMu(): Boolean {
        return okunanSayfa >= sayfaSayisi && sayfaSayisi > 0
    }
}

typealias Kitap = KitapKaydi
