package com.edu.pe.automatch.data.repository

import android.util.Log
import com.edu.pe.automatch.data.mapper.toDomain
import com.edu.pe.automatch.data.remote.dtos.AnalysisRequestDto
import com.edu.pe.automatch.data.remote.dtos.ConfirmServiceRequestDto
import com.edu.pe.automatch.data.remote.dtos.CreateServiceRequestDto
import com.edu.pe.automatch.data.remote.services.ServiceRequestService
import com.edu.pe.automatch.domain.model.Diagnosis
import com.edu.pe.automatch.domain.model.MechanicRecommendation
import com.edu.pe.automatch.domain.model.ServiceRequestInfo
import com.edu.pe.automatch.domain.model.SmartAnalysis
import com.edu.pe.automatch.domain.repository.ServiceRequestRepository

class ServiceRequestRepositoryImpl(
    private val serviceRequestService: ServiceRequestService
) : ServiceRequestRepository {

    override suspend fun createServiceRequest(
        serviceId: Long?,
        driverProfileId: Long,
        mechanicProfileId: Long?,
        carId: Long?,
        description: String?,
        scheduledDate: String?
    ): ServiceRequestInfo {
        val request = CreateServiceRequestDto(
            serviceId = serviceId,
            driverProfileId = driverProfileId,
            mechanicProfileId = mechanicProfileId,
            carId = carId,
            description = description,
            scheduledDate = scheduledDate
        )
        val response = serviceRequestService.createServiceRequest(request)
        if (!response.isSuccessful) throw Exception("Error creating service request")
        return response.body()?.toDomain() ?: throw Exception("Empty response")
    }

    override suspend fun getRequestsByDriver(driverProfileId: Long): List<ServiceRequestInfo> {
        val response = serviceRequestService.getRequestsByDriver(driverProfileId)
        return if (response.isSuccessful) {
            response.body()?.map { it.toDomain() } ?: emptyList()
        } else emptyList()
    }

    override suspend fun getServiceHistory(driverProfileId: Long): List<ServiceRequestInfo> {
        val response = serviceRequestService.getServiceHistory(driverProfileId)
        return if (response.isSuccessful) {
            response.body()?.map { it.toDomain() } ?: emptyList()
        } else emptyList()
    }

    override suspend fun getServiceRequestById(serviceId: Long): ServiceRequestInfo? {
        val response = serviceRequestService.getServiceRequest(serviceId)
        return if (response.isSuccessful) response.body()?.toDomain() else null
    }

    override suspend fun getRequestsByMechanic(mechanicProfileId: Long): List<ServiceRequestInfo> {
        val response = serviceRequestService.getRequestsByMechanic(mechanicProfileId)
        return if (response.isSuccessful) {
            response.body()?.map { it.toDomain() } ?: emptyList()
        } else emptyList()
    }

    override suspend fun confirmService(requestId: Long, actorProfileId: Long, role: String): ServiceRequestInfo? {
        val response = serviceRequestService.confirmService(requestId, ConfirmServiceRequestDto(actorProfileId, role))
        Log.d("SERVICE_DEBUG", "confirmService(req=$requestId, actor=$actorProfileId, role=$role) -> code=${response.code()}, error=${response.errorBody()?.string()}")
        return if (response.isSuccessful) response.body()?.toDomain() else null
    }

    override suspend fun cancelService(requestId: Long, actorProfileId: Long, role: String): ServiceRequestInfo? {
        val response = serviceRequestService.cancelService(requestId, ConfirmServiceRequestDto(actorProfileId, role))
        Log.d("SERVICE_DEBUG", "cancelService(req=$requestId, actor=$actorProfileId, role=$role) -> code=${response.code()}, error=${response.errorBody()?.string()}")
        return if (response.isSuccessful) response.body()?.toDomain() else null
    }

    override suspend fun generateDiagnosis(requestId: Long): Diagnosis? {
        val response = serviceRequestService.generateDiagnosis(requestId)
        if (response.isSuccessful) {
            return response.body()?.toDomain()
        }
        if (response.code() == 409) {
            val getResponse = serviceRequestService.getDiagnosis(requestId)
            if (getResponse.isSuccessful) {
                return getResponse.body()?.toDomain()
            }
        }
        return null
    }

    override suspend fun getRecommendations(requestId: Long): List<MechanicRecommendation> {
        val response = serviceRequestService.getRecommendations(requestId)
        return if (response.isSuccessful) {
            response.body()?.map { it.toDomain() } ?: emptyList<MechanicRecommendation>()
        } else emptyList<MechanicRecommendation>()
    }

    override suspend fun analyzeSymptoms(symptoms: String): SmartAnalysis? {
        val response = serviceRequestService.analyzeSymptoms(AnalysisRequestDto(symptoms))
        return if (response.isSuccessful) response.body()?.toDomain() else null
    }
}
