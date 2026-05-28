package com.example.samsungmodule6praca5_6.domain.model

data class Prize(
    val id: Int,
    val awardYear: String,
    val category: String,
    val motivation: String?,
    val laureates: List<Laureate> = emptyList()
)

data class Laureate(
    val id: Int,
    val prizeId: Int,
    val fullName: String,
    val portion: String,
    val motivation: String,
    val portraitUrl: String
)
