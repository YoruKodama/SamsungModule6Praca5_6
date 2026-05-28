package com.example.samsungmodule6praca5_6.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PrizeDto(
    val id: Int,
    val awardYear: String,
    val category: String,
    val motivation: String? = null,
    val laureates: List<LaureateDto> = emptyList()
)

@Serializable
data class LaureateDto(
    val id: Int,
    val prizeId: Int,
    val fullName: String,
    val portion: String,
    val motivation: String,
    val portraitUrl: String
)
