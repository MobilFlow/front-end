package com.edu.pe.automatch.domain.model

data class SmartAnalysis(
    val diagnosis: Diagnosis,
    val recommendations: List<MechanicRecommendation>
)
