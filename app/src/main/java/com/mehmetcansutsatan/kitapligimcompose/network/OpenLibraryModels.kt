package com.mehmetcansutsatan.kitapligimcompose.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenLibraryResponse(
    @SerialName("docs")
    val docs: List<OpenLibraryBookDto> = emptyList()
)

@Serializable
data class OpenLibraryBookDto(
    @SerialName("key")
    val key: String,
    @SerialName("title")
    val title: String,
    @SerialName("author_name")
    val authorName: List<String>? = null,
    @SerialName("number_of_pages_median")
    val numberOfPagesMedian: Int? = null
)
