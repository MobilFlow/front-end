package com.edu.pe.automatch.domain.model

data class MechanicRecommendation(
    val mechanicProfileId: Long,
    val workshopName: String,
    val matchedSpecialty: String,
    val averageScore: Double,
    val ratingsCount: Int,
    val score: Double
)
