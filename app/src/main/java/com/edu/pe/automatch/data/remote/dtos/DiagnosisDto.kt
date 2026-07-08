package com.edu.pe.automatch.data.remote.dtos

data class DiagnosisDto(
    val id: Long,
    val serviceRequestId: Long,
    val summary: String,
    val recommendedSpecialty: String,
    val createdAt: String
)
