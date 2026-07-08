package com.edu.pe.automatch.domain.model

data class Diagnosis(
    val id: Long,
    val serviceRequestId: Long,
    val summary: String,
    val recommendedSpecialty: String,
    val createdAt: String
)
