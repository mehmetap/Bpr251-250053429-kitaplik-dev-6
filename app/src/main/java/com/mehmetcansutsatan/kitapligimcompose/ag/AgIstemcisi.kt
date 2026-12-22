package com.mehmetcansutsatan.kitapligimcompose.ag

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

object AgIstemcisi {
    private const val BASE_URL = "https://openlibrary.org/"

    val servis: OpenLibraryServisi by lazy {
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val contentType = "application/json".toMediaType()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(OpenLibraryServisi::class.java)
    }
}
