package com.edu.pe.automatch.data.remote.dtos

data class AnalysisRequestDto(
    val symptoms: String
)

data class AnalysisResponseDto(
    val diagnosis: DiagnosisDto,
    val recommendations: List<RecommendationDto>
)
