package com.edu.pe.automatch.data.remote.dtos

data class RecommendationDto(
    val mechanicProfileId: Long,
    val workshopName: String,
    val matchedSpecialty: String,
    val averageScore: Double,
    val ratingsCount: Int,
    val score: Double
)
