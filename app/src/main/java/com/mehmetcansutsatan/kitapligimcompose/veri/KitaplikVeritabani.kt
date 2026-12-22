package com.mehmetcansutsatan.kitapligimcompose.veri

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.Dispatchers

@Database(entities = [KitapKaydi::class], version = 1, exportSchema = false)
abstract class KitaplikVeritabani : RoomDatabase() {

    abstract fun kitapDao(): KitapDao

    companion object {
        @Volatile
        private var INSTANCE: KitaplikVeritabani? = null

        fun veriTabaniAl(context: Context): KitaplikVeritabani {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KitaplikVeritabani::class.java,
                    "kitaplik_veritabani"
                )
                    .setDriver(AndroidSQLiteDriver())
                    .setQueryCoroutineContext(Dispatchers.IO)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
