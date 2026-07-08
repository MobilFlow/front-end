package com.edu.pe.automatch.presentation.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.pe.automatch.domain.model.Diagnosis
import com.edu.pe.automatch.domain.model.MechanicRecommendation
import com.edu.pe.automatch.domain.repository.ServiceRequestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SmartDiagnosisState {
    object Idle : SmartDiagnosisState()
    object Loading : SmartDiagnosisState()
    data class Success(val diagnosis: Diagnosis, val recommendations: List<MechanicRecommendation>) : SmartDiagnosisState()
    data class Error(val message: String) : SmartDiagnosisState()
}

class SmartDiagnosisViewModel(
    private val repository: ServiceRequestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SmartDiagnosisState>(SmartDiagnosisState.Idle)
    val uiState: StateFlow<SmartDiagnosisState> = _uiState.asStateFlow()

    private val _symptoms = MutableStateFlow("")
    val symptoms: StateFlow<String> = _symptoms.asStateFlow()

    private val _selectedMechanicProfileId = MutableStateFlow<Long?>(null)
    val selectedMechanicProfileId: StateFlow<Long?> = _selectedMechanicProfileId.asStateFlow()

    fun onSymptomsChanged(newSymptoms: String) {
        _symptoms.value = newSymptoms
    }

    fun analyzeSymptoms() {
        val currentSymptoms = _symptoms.value
        if (currentSymptoms.isBlank()) return

        viewModelScope.launch {
            _uiState.value = SmartDiagnosisState.Loading
            try {
                val result = repository.analyzeSymptoms(currentSymptoms)
                if (result != null) {
                    _uiState.value = SmartDiagnosisState.Success(result.diagnosis, result.recommendations)
                } else {
                    _uiState.value = SmartDiagnosisState.Error("Could not analyze symptoms. Please try again.")
                }
            } catch (e: Exception) {
                _uiState.value = SmartDiagnosisState.Error(e.message ?: "An unknown error occurred")
            }
        }
    }

    fun selectMechanic(profileId: Long) {
        _selectedMechanicProfileId.value = profileId
    }

    fun clearFlow() {
        _uiState.value = SmartDiagnosisState.Idle
        _symptoms.value = ""
        _selectedMechanicProfileId.value = null
    }
}
