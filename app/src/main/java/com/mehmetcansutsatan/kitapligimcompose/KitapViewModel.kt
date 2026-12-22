package com.mehmetcansutsatan.kitapligimcompose

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mehmetcansutsatan.kitapligimcompose.ag.AgIstemcisi
import com.mehmetcansutsatan.kitapligimcompose.ag.AramaDurumu
import com.mehmetcansutsatan.kitapligimcompose.veri.AyarDeposu
import com.mehmetcansutsatan.kitapligimcompose.veri.KitapKaydi
import com.mehmetcansutsatan.kitapligimcompose.veri.KitaplikVeritabani
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class KitapViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = KitaplikVeritabani.veriTabaniAl(application).kitapDao()
    private val ayarDeposu = AyarDeposu(application)

    val turler: List<String> = listOf("Roman", "Tarih", "Felsefe", "Bilim Kurgu", "Şiir", "Diğer")

    val secilenTur: StateFlow<String> = ayarDeposu.secilenTurAkisi
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "Tümü")

    val filtrelenmisKitaplar: StateFlow<List<KitapKaydi>> = combine(
        dao.tumKitaplariGetir(),
        ayarDeposu.secilenTurAkisi
    ) { kitaplar, tur ->
        if (tur == "Tümü") kitaplar else kitaplar.filter { it.tur == tur }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Arama Durumu (Sealed Interface)
    private val _aramaDurumu = MutableStateFlow<AramaDurumu>(AramaDurumu.Bekliyor)
    val aramaDurumu: StateFlow<AramaDurumu> = _aramaDurumu.asStateFlow()

    init {
        viewModelScope.launch {
            if (dao.kitapSayisiGetir() == 0) {
                val baslangicKitaplari = listOf(
                    KitapKaydi(ad = "Suç ve Ceza", yazar = "Dostoyevski", tur = "Roman", sayfaSayisi = 400, okunanSayfa = 0, puan = null),
                    KitapKaydi(ad = "Sefiller", yazar = "Victor Hugo", tur = "Roman", sayfaSayisi = 500, okunanSayfa = 0, puan = null),
                    KitapKaydi(ad = "Nutuk", yazar = "Mustafa Kemal Atatürk", tur = "Tarih", sayfaSayisi = 600, okunanSayfa = 200, puan = null),
                    KitapKaydi(ad = "Kuyucaklı Yusuf", yazar = "Sabahattin Ali", tur = "Roman", sayfaSayisi = 220, okunanSayfa = 110, puan = null),
                    KitapKaydi(ad = "Simyacı", yazar = "Paulo Coelho", tur = "Felsefe", sayfaSayisi = 184, okunanSayfa = 184, puan = 5),
                    KitapKaydi(ad = "Yabancı", yazar = "Albert Camus", tur = "Felsefe", sayfaSayisi = 120, okunanSayfa = 120, puan = 4),
                    KitapKaydi(ad = "Şeker Portakalı", yazar = "Jose Mauro", tur = "Roman", sayfaSayisi = 200, okunanSayfa = 50, puan = null),
                    KitapKaydi(ad = "Korku", yazar = "Stefan Zweig", tur = "Roman", sayfaSayisi = 96, okunanSayfa = 96, puan = 5)
                )
                for (kitap in baslangicKitaplari) {
                    dao.kitapEkle(kitap)
                }
            }
        }
    }

    fun turSec(tur: String) {
        viewModelScope.launch {
            ayarDeposu.turKaydet(tur)
        }
    }

    suspend fun kitapBul(id: Int): KitapKaydi? {
        return dao.kitapBulById(id)
    }

    fun kitapEkle(ad: String, yazar: String, tur: String, sayfaSayisi: Int, openLibraryAnahtari: String? = null, onEklendi: (Int) -> Unit = {}) {
        viewModelScope.launch {
            val yeniKitap = KitapKaydi(
                ad = ad.trim(),
                yazar = yazar.trim(),
                tur = tur,
                sayfaSayisi = sayfaSayisi,
                okunanSayfa = 0,
                puan = null,
                openLibraryAnahtari = openLibraryAnahtari
            )
            val id = dao.kitapEkle(yeniKitap).toInt()
            onEklendi(id)
        }
    }

    fun kitapAraOnline(sorgu: String) {
        if (sorgu.length < 2) return
        viewModelScope.launch {
            _aramaDurumu.value = AramaDurumu.Yukleniyor
            try {
                val yanit = AgIstemcisi.servis.kitapAra(sorgu)
                if (yanit.docs.isEmpty()) {
                    _aramaDurumu.value = AramaDurumu.Hata("Sonuç bulunamadı.")
                } else {
                    _aramaDurumu.value = AramaDurumu.Basarili(yanit.docs)
                }
            } catch (e: IOException) {
                _aramaDurumu.value = AramaDurumu.Hata("Bağlantı kurulamadı")
            } catch (e: HttpException) {
                _aramaDurumu.value = AramaDurumu.Hata("İstek hatalı (kod ${e.code()})")
            } catch (e: SerializationException) {
                _aramaDurumu.value = AramaDurumu.Hata("Beklenmeyen yanıt")
            } catch (e: Exception) {
                _aramaDurumu.value = AramaDurumu.Hata("Bir hata oluştu: ${e.localizedMessage}")
            }
        }
    }

    suspend fun kitapVarMiOpenLibrary(anahtar: String): KitapKaydi? {
        return dao.kitapBulOpenLibrary(anahtar)
    }

    fun okunanSayfaGuncelle(id: Int, yeniOkunan: Int) {
        viewModelScope.launch {
            val kitap = dao.kitapBulById(id)
            if (kitap != null) {
                val sinirliOkunan = yeniOkunan.coerceIn(0, kitap.sayfaSayisi)
                val yeniPuan = if (sinirliOkunan < kitap.sayfaSayisi) null else kitap.puan
                val guncellenmis = kitap.copy(okunanSayfa = sinirliOkunan, puan = yeniPuan)
                dao.kitapGuncelle(guncellenmis)
            }
        }
    }

    fun puanVer(id: Int, puan: Int) {
        viewModelScope.launch {
            val kitap = dao.kitapBulById(id)
            if (kitap != null && kitap.okunduMu()) {
                val gecerliPuan = puan.coerceIn(1, 5)
                val guncellenmis = kitap.copy(puan = gecerliPuan)
                dao.kitapGuncelle(guncellenmis)
            }
        }
    }

    fun kitapSil(kitap: KitapKaydi) {
        viewModelScope.launch {
            dao.kitapSil(kitap)
        }
    }
}
