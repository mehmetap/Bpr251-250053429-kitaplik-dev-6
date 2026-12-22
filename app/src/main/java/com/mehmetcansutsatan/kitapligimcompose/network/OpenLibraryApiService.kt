package com.mehmetcansutsatan.kitapligimcompose.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApiService {
    @GET("search.json")
    suspend fun kitapAra(@Query("q") sorgu: String): OpenLibraryResponse

    companion object {
        private const val BASE_URL = "https://openlibrary.org/"

        fun olustur(): OpenLibraryApiService {
            val json = Json { ignoreUnknownKeys = true; isLenient = true }
            val contentType = "application/json".toMediaType()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
                .create(OpenLibraryApiService::class.java)
        }
    }
}
