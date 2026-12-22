package com.mehmetcansutsatan.kitapligimcompose.ag

sealed interface AramaDurumu {
    object Bekliyor : AramaDurumu
    object Yukleniyor : AramaDurumu
    data class Basarili(val sonuclar: List<KitapSonucu>) : AramaDurumu
    data class Hata(val mesaj: String) : AramaDurumu
}
