package com.example.nobelserver.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Prize(
    val id: Int,
    val awardYear: String,
    val category: String,
    val motivation: String?,
    val laureates: List<Laureate> = emptyList()
)

@Serializable
data class Laureate(
    val id: Int,
    val prizeId: Int,
    val fullName: String,
    val portion: String,
    val motivation: String,
    val portraitUrl: String
)
