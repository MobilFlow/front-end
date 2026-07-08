package com.edu.pe.automatch.presentation.driver

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.edu.pe.automatch.di.RepositoryModule
import com.edu.pe.automatch.domain.model.Diagnosis
import com.edu.pe.automatch.domain.model.MechanicRecommendation
import com.edu.pe.automatch.presentation.components.RecommendedMechanicCard
import com.edu.pe.automatch.presentation.components.SpecialtyChip
import com.edu.pe.automatch.presentation.navigation.Screen
import com.edu.pe.automatch.presentation.theme.DarkGray
import com.edu.pe.automatch.presentation.theme.Primary
import com.edu.pe.automatch.presentation.theme.SoftBackground
import kotlinx.coroutines.launch

@Composable
fun DiagnosisDetailScreen(
    navController: NavController,
    requestId: Long,
    smartDiagnosisViewModel: SmartDiagnosisViewModel? = null
) {
    var diagnosis by remember { mutableStateOf<Diagnosis?>(null) }
    var isDiagnosisLoading by remember { mutableStateOf(true) }
    var diagnosisErrorMessage by remember { mutableStateOf<String?>(null) }
    
    var recommendations by remember { mutableStateOf<List<MechanicRecommendation>>(emptyList()) }
    var isRecommendationsLoading by remember { mutableStateOf(false) }
    var recommendationsErrorMessage by remember { mutableStateOf<String?>(null) }
    
    val scope = rememberCoroutineScope()
    val serviceRequestRepo = remember { RepositoryModule.provideServiceRequestRepository() }

    fun loadRecommendations() {
        if (requestId == -1L && smartDiagnosisViewModel != null) {
            val state = smartDiagnosisViewModel.uiState.value
            if (state is SmartDiagnosisState.Success) {
                recommendations = state.recommendations
            }
            return
        }
        scope.launch {
            isRecommendationsLoading = true
            recommendationsErrorMessage = null
            try {
                val result = serviceRequestRepo.getRecommendations(requestId)
                recommendations = result
            } catch (e: Exception) {
                recommendationsErrorMessage = "Error al cargar recomendaciones."
            } finally {
                isRecommendationsLoading = false
            }
        }
    }

    fun loadDiagnosis() {
        if (requestId == -1L && smartDiagnosisViewModel != null) {
            val state = smartDiagnosisViewModel.uiState.value
            if (state is SmartDiagnosisState.Success) {
                diagnosis = state.diagnosis
                recommendations = state.recommendations
                isDiagnosisLoading = false
            } else {
                diagnosisErrorMessage = "No diagnostic data found."
                isDiagnosisLoading = false
            }
            return
        }
        scope.launch {
            isDiagnosisLoading = true
            diagnosisErrorMessage = null
            try {
                val result = serviceRequestRepo.generateDiagnosis(requestId)
                if (result != null) {
                    diagnosis = result
                    loadRecommendations()
                } else {
                    diagnosisErrorMessage = "No se pudo generar el diagnóstico técnico. Por favor, intente más tarde."
                }
            } catch (e: Exception) {
                diagnosisErrorMessage = "Error de conexión: ${e.message}"
            } finally {
                isDiagnosisLoading = false
            }
        }
    }

    LaunchedEffect(requestId) {
        loadDiagnosis()
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { 
                    navController.navigate(Screen.DriverHome.route) {
                        popUpTo(Screen.DriverHome.route) { inclusive = true }
                    }
                }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = DarkGray)
                }
                Text(text = "Technical Diagnosis", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkGray)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(SoftBackground),
            contentAlignment = Alignment.Center
        ) {
            when {
                isDiagnosisLoading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Analizando síntomas...", color = DarkGray)
                    }
                }
                diagnosisErrorMessage != null -> {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(diagnosisErrorMessage!!, textAlign = TextAlign.Center, color = DarkGray)
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { loadDiagnosis() },
                            colors = ButtonDefaults.buttonColors(containerColor = Primary)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
                diagnosis != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Primary, modifier = Modifier.size(40.dp))
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Text("Diagnosis Summary", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = diagnosis!!.summary,
                                    fontSize = 16.sp,
                                    color = DarkGray,
                                    lineHeight = 22.sp
                                )
                                
                                Spacer(modifier = Modifier.height(24.dp))
                                Divider(color = Color.LightGray.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(24.dp))

                                Text("Recommended Specialty", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Spacer(modifier = Modifier.height(12.dp))
                                SpecialtyChip(label = diagnosis!!.recommendedSpecialty)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // RECOMMENDATIONS SECTION
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Recommended Mechanics",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGray
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            when {
                                isRecommendationsLoading -> {
                                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = Primary, strokeWidth = 2.dp)
                                    }
                                }
                                recommendationsErrorMessage != null -> {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0F0))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(recommendationsErrorMessage!!, color = Color.Red, modifier = Modifier.weight(1f), fontSize = 14.sp)
                                            TextButton(onClick = { loadRecommendations() }) {
                                                Text("Retry", color = Primary, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                recommendations.isEmpty() -> {
                                    Text(
                                        "No se encontraron mecánicos con una especialidad compatible.",
                                        fontSize = 14.sp,
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                                    )
                                }
                                else -> {
                                    recommendations.take(3).forEach { mechanic ->
                                        RecommendedMechanicCard(
                                            recommendation = mechanic,
                                            onClick = {
                                                navController.navigate(
                                                    Screen.MechanicProfileScreenD.createRoute(
                                                        mechanic.mechanicProfileId.toString(),
                                                        null // Pass null serviceId as we haven't selected one yet
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = {
                                if (requestId == -1L || smartDiagnosisViewModel?.uiState?.value is SmartDiagnosisState.Success) {
                                    smartDiagnosisViewModel?.clearFlow()
                                }
                                navController.navigate(Screen.DriverHome.route) {
                                    popUpTo(Screen.DriverHome.route) { inclusive = true }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary)
                        ) {
                            Text("Got it", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
