package com.mehmetcansutsatan.kitapligimcompose.ag

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AramaYaniti(
    @SerialName("docs")
    val docs: List<KitapSonucu> = emptyList()
)

@Serializable
data class KitapSonucu(
    @SerialName("key")
    val key: String,
    @SerialName("title")
    val title: String,
    @SerialName("author_name")
    val authorName: List<String>? = null,
    @SerialName("first_publish_year")
    val firstPublishYear: Int? = null
)
