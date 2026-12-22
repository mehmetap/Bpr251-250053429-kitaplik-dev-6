package com.mehmetcansutsatan.kitapligimcompose.veri

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KitapDao {

    @Query("SELECT * FROM kitaplar ORDER BY ad ASC")
    fun tumKitaplariGetir(): Flow<List<KitapKaydi>>

    @Query("SELECT COUNT(*) FROM kitaplar")
    suspend fun kitapSayisiGetir(): Int

    @Query("SELECT * FROM kitaplar WHERE openLibraryAnahtari = :anahtar LIMIT 1")
    suspend fun kitapBulOpenLibrary(anahtar: String): KitapKaydi?

    @Insert
    suspend fun kitapEkle(kitap: KitapKaydi): Long

    @Update
    suspend fun kitapGuncelle(kitap: KitapKaydi)

    @Delete
    suspend fun kitapSil(kitap: KitapKaydi)

    @Query("SELECT * FROM kitaplar WHERE id = :id LIMIT 1")
    suspend fun kitapBulById(id: Int): KitapKaydi?
}
