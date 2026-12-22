package com.mehmetcansutsatan.kitapligimcompose.ag

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryServisi {
    @GET("search.json")
    suspend fun kitapAra(
        @Query("q") sorgu: String,
        @Query("fields") alanlar: String = "key,title,author_name,first_publish_year",
        @Query("limit") limit: Int = 20
    ): AramaYaniti
}
