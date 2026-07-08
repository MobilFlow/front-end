package com.edu.pe.automatch.data.mapper

import com.edu.pe.automatch.data.remote.dtos.AnalysisResponseDto
import com.edu.pe.automatch.data.remote.dtos.DiagnosisDto
import com.edu.pe.automatch.data.remote.dtos.RecommendationDto
import com.edu.pe.automatch.data.remote.dtos.ServiceRequestDto
import com.edu.pe.automatch.domain.model.Diagnosis
import com.edu.pe.automatch.domain.model.MechanicRecommendation
import com.edu.pe.automatch.domain.model.ServiceRequestInfo
import com.edu.pe.automatch.domain.model.SmartAnalysis

fun ServiceRequestDto.toDomain() = ServiceRequestInfo(
    id = id,
    serviceId = serviceId,
    driverProfileId = driverProfileId,
    mechanicProfileId = mechanicProfileId,
    carId = carId,
    description = description,
    scheduledDate = scheduledDate,
    status = status,
    driverConfirmed = driverConfirmed,
    mechanicConfirmed = mechanicConfirmed,
    completedAt = completedAt,
    createdAt = createdAt
)

fun DiagnosisDto.toDomain() = Diagnosis(
    id = id,
    serviceRequestId = serviceRequestId,
    summary = summary,
    recommendedSpecialty = recommendedSpecialty,
    createdAt = createdAt
)

fun RecommendationDto.toDomain() = MechanicRecommendation(
    mechanicProfileId = mechanicProfileId,
    workshopName = workshopName,
    matchedSpecialty = matchedSpecialty,
    averageScore = averageScore,
    ratingsCount = ratingsCount,
    score = score
)

fun AnalysisResponseDto.toDomain() = SmartAnalysis(
    diagnosis = diagnosis.toDomain(),
    recommendations = recommendations.map { it.toDomain() }
)
