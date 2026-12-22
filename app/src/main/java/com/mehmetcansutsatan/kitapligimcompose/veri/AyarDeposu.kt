package com.mehmetcansutsatan.kitapligimcompose.veri

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ayarlar")

class AyarDeposu(private val context: Context) {
    companion object {
        private val SECILEN_TUR_KEY = stringPreferencesKey("secilen_tur")
    }

    val secilenTurAkisi: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[SECILEN_TUR_KEY] ?: "Tümü" }

    suspend fun turKaydet(tur: String) {
        context.dataStore.edit { preferences ->
            preferences[SECILEN_TUR_KEY] = tur
        }
    }
}
