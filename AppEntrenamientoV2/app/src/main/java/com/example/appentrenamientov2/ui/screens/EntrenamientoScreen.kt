package com.example.appentrenamientov2.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appentrenamientov2.R
import com.example.appentrenamientov2.data.model.Ejercicio
import com.example.appentrenamientov2.ui.components.GradientButton
import com.example.appentrenamientov2.ui.theme.AccentColor
import com.example.appentrenamientov2.ui.theme.CardDark
import com.example.appentrenamientov2.ui.theme.PrimaryDark
import com.example.appentrenamientov2.ui.theme.PrimaryMedium
import com.example.appentrenamientov2.ui.theme.TextMuted
import com.example.appentrenamientov2.ui.theme.TextPrimary
import com.example.appentrenamientov2.ui.theme.TextSecondary
import com.example.appentrenamientov2.viewmodel.EjerciciosViewModel
import com.example.appentrenamientov2.viewmodel.EntrenamientoViewModel
import com.example.appentrenamientov2.viewmodel.SesionViewModel
import java.util.Calendar


data class EjercicioInput(
    val ejercicio: Ejercicio,
    var series: String = "",
    var reps: String = "",
    var peso: String = ""
)

@OptIn(ExperimentalMaterial3Api:: class)
@Composable
fun EntrenamientoScreen(
    onFinish: () -> Unit,
    ejerciciosViewModel: EjerciciosViewModel = viewModel(),
    entrenamientoViewModel: EntrenamientoViewModel = viewModel(),
    sesionViewModel: SesionViewModel = viewModel()
) {
    val context = LocalContext.current
    val todosLosEjercicios by ejerciciosViewModel.ejercicios.collectAsState()

    var ejerciciosRutina by remember { mutableStateOf<List<EjercicioInput>>(emptyList()) }
    var sesionId by remember { mutableIntStateOf(0) }
    val fechaInicio = remember { System.currentTimeMillis() }

    val errorSesionMsg = stringResource(R.string.error_sesion)
    val entrenamientoGuardadoMsg = stringResource(R.string.entrenamiento_guardado)
    val sinEjerciciosMsg = stringResource(R.string.sin_ejercicios)

    LaunchedEffect(todosLosEjercicios) {
        if (todosLosEjercicios.isNotEmpty() && ejerciciosRutina.isEmpty()) {
            val rutina = obtenerRutinaPorDia(todosLosEjercicios)
            ejerciciosRutina = rutina.map { EjercicioInput(it) }

            sesionViewModel.crearSesion { id ->
                sesionId = id ?: 0
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = obtenerNombreRutina(),
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryDark,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PrimaryDark, PrimaryMedium, PrimaryDark)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(ejerciciosRutina) { index, item ->
                        EjercicioCard(
                            ejercicioInput = item,
                            onSeriesChange = {
                                ejerciciosRutina = ejerciciosRutina.toMutableList().apply {
                                    this[index] = item.copy(series = it)
                                }
                            },
                            onRepsChange = {
                                ejerciciosRutina = ejerciciosRutina.toMutableList().apply {
                                    this[index] = item.copy(reps = it)
                                }
                            },
                            onPesoChange = {
                                ejerciciosRutina = ejerciciosRutina.toMutableList().apply {
                                    this[index] = item.copy(peso = it)
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                GradientButton(
                    text = stringResource(R.string.finalizar_entrenamiento),
                    onClick = {
                        if (sesionId == 0) {
                            Toast.makeText(context, errorSesionMsg, Toast.LENGTH_SHORT).show()
                            return@GradientButton
                        }

                        val ejerciciosValidos = ejerciciosRutina.filter {
                            it.series.isNotBlank() || it.reps.isNotBlank() || it.peso.isNotBlank()
                        }

                        if (ejerciciosValidos.isNotEmpty()) {
                            val ejerciciosData = ejerciciosValidos.map {
                                Triple(
                                    it.ejercicio.id,
                                    it.series.toIntOrNull() ?: 0,
                                    it.reps.toIntOrNull() ?: 0
                                )
                            }
                            val pesos = ejerciciosValidos.map { it.peso.toDoubleOrNull() ?: 0.0 }

                            entrenamientoViewModel.guardarEntrenamientos(
                                sesionId = sesionId,
                                ejercicios = ejerciciosData,
                                pesos = pesos
                            ) { success ->
                                if (success) {
                                    val duracion = ((System.currentTimeMillis() - fechaInicio) / 1000 / 60).toInt()
                                    sesionViewModel.finalizarSesion(sesionId, duracion)
                                    Toast.makeText(context, entrenamientoGuardadoMsg, Toast.LENGTH_SHORT).show()
                                    onFinish()
                                }
                            }
                        } else {
                            Toast.makeText(context, sinEjerciciosMsg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun EjercicioCard(
    ejercicioInput: EjercicioInput,
    onSeriesChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onPesoChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement. spacedBy(12.dp)
        ) {
            Text(
                text = ejercicioInput.ejercicio.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = ejercicioInput.ejercicio.musculo,
                style = MaterialTheme.typography.bodySmall,
                color = AccentColor
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ejercicioInput.series,
                    onValueChange = onSeriesChange,
                    label = { Text(stringResource(R.string.series)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults. colors(
                        focusedBorderColor = AccentColor,
                        unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                        focusedContainerColor = CardDark,
                        unfocusedContainerColor = CardDark,
                        cursorColor = AccentColor,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = AccentColor,
                        unfocusedLabelColor = TextSecondary
                    ),
                    singleLine = true
                )
                OutlinedTextField(
                    value = ejercicioInput.reps,
                    onValueChange = onRepsChange,
                    label = { Text(stringResource(R.string.repeticiones)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentColor,
                        unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                        focusedContainerColor = CardDark,
                        unfocusedContainerColor = CardDark,
                        cursorColor = AccentColor,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = AccentColor,
                        unfocusedLabelColor = TextSecondary
                    ),
                    singleLine = true
                )
                OutlinedTextField(
                    value = ejercicioInput.peso,
                    onValueChange = onPesoChange,
                    label = { Text(stringResource(R.string.peso)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentColor,
                        unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                        focusedContainerColor = CardDark,
                        unfocusedContainerColor = CardDark,
                        cursorColor = AccentColor,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = AccentColor,
                        unfocusedLabelColor = TextSecondary
                    ),
                    singleLine = true
                )
            }
        }
    }
}

private fun obtenerRutinaPorDia(ejercicios: List<Ejercicio>): List<Ejercicio> {
    if (ejercicios.isEmpty()) return emptyList()

    val dia = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    val musculos = when (dia) {
        Calendar. MONDAY -> listOf("Pecho", "Tríceps")
        Calendar.TUESDAY -> listOf("Espalda", "Bíceps")
        Calendar.WEDNESDAY -> listOf("Piernas")
        Calendar.THURSDAY -> listOf("Hombros", "Abdominales")
        Calendar.FRIDAY -> listOf("Pecho", "Espalda", "Piernas", "Hombros", "Bíceps", "Tríceps", "Abdominales")
        else -> ejercicios.map { it.musculo }.distinct()
    }

    return ejercicios.filter { it. musculo in musculos }.take(7)
}

@Composable
private fun obtenerNombreRutina(): String {
    val dia = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    return when (dia) {
        Calendar.MONDAY -> stringResource(R.string.rutina_pecho_triceps)
        Calendar.TUESDAY -> stringResource(R.string. rutina_espalda_biceps)
        Calendar.WEDNESDAY -> stringResource(R.string. rutina_piernas)
        Calendar.THURSDAY -> stringResource(R.string.rutina_hombros_abdominales)
        Calendar.FRIDAY -> stringResource(R.string.rutina_cuerpo_completo)
        else -> stringResource(R.string.rutina_variada)
    }
}
