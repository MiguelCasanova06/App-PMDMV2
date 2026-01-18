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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appentrenamientov2.R
import com.example.appentrenamientov2.ui.components.GradientButton
import com.example.appentrenamientov2.ui.components.ModernCard
import com.example.appentrenamientov2.ui.components.ModernTextField
import com.example.appentrenamientov2.ui.components.SectionTitle
import com.example.appentrenamientov2.ui.components.StatCard
import com.example.appentrenamientov2.ui.theme.AccentColor
import com.example.appentrenamientov2.ui.theme.AccentColorLight
import com.example.appentrenamientov2.ui.theme.PrimaryDark
import com.example.appentrenamientov2.ui.theme.PrimaryMedium
import com.example.appentrenamientov2.ui.theme.SuccessColor
import com.example.appentrenamientov2.ui.theme.TextSecondary
import com.example.appentrenamientov2.ui.theme.WarningColor
import com.example.appentrenamientov2.viewmodel.EntrenamientoViewModel
import com.example.appentrenamientov2.viewmodel.PesoViewModel
import com.example.appentrenamientov2.viewmodel.SesionViewModel

@Composable
fun MenuScreen(
    onNavigateToEntrenamiento: () -> Unit,
    pesoViewModel: PesoViewModel = viewModel(),
    sesionViewModel: SesionViewModel = viewModel(),
    entrenamientoViewModel: EntrenamientoViewModel = viewModel()
) {
    val context = LocalContext.current
    var pesoText by remember { mutableStateOf("") }

    val pesos by pesoViewModel.pesos.collectAsState()
    val sesiones by sesionViewModel.sesiones.collectAsState()
    val entrenamientos by entrenamientoViewModel.entrenamientos.collectAsState()

    val ultimoPeso = pesos.firstOrNull()?.valor?.toString() ?: stringResource(R.string.sin_datos)
    val totalSesiones = sesiones.filter { it.completada }.size
    val totalEjercicios = entrenamientos.size

    val pesoRegistradoMsg = stringResource(R.string.peso_registrado)
    val pesoInvalidoMsg = stringResource(R.string.peso_invalido)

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
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.saludo),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                    Text(
                        text = stringResource(R.string.listo_entrenar),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        . background(
                            Brush.linearGradient(
                                colors = listOf(AccentColor, AccentColorLight)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = stringResource(R.string.peso_actual),
                    value = "$ultimoPeso ${stringResource(R.string.unidad_kg)}",
                    icon = Icons.Default.MonitorWeight,
                    color = AccentColor,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = stringResource(R.string.sesiones),
                    value = totalSesiones.toString(),
                    icon = Icons.Default.DirectionsRun,
                    color = SuccessColor,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = stringResource(R.string.ejercicios),
                    value = totalEjercicios.toString(),
                    icon = Icons.Default.TrendingUp,
                    color = WarningColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            SectionTitle(title = stringResource(R.string.registrar_peso))
            Spacer(modifier = Modifier.height(12.dp))

            ModernCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AccentColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonitorWeight,
                                contentDescription = null,
                                tint = AccentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R. string.peso_corporal),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.progreso_diario),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ModernTextField(
                        value = pesoText,
                        onValueChange = { pesoText = it },
                        label = stringResource(R.string.peso_en_kg),
                        keyboardType = KeyboardType. Decimal,
                        leadingIcon = Icons.Default.MonitorWeight
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    GradientButton(
                        text = stringResource(R.string. guardar_peso),
                        onClick = {
                            val peso = pesoText.toDoubleOrNull()
                            if (peso != null && peso > 0) {
                                pesoViewModel.insert(peso) { success ->
                                    if (success) {
                                        Toast. makeText(
                                            context,
                                            pesoRegistradoMsg.replace("%1\$s", peso.toString()),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        pesoText = ""
                                    }
                                }
                            } else {
                                Toast.makeText(context, pesoInvalidoMsg, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            SectionTitle(title = stringResource(R. string.entrenamiento))
            Spacer(modifier = Modifier.height(12.dp))

            ModernCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onNavigateToEntrenamiento
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    AccentColor.copy(alpha = 0.1f),
                                    AccentColorLight.copy(alpha = 0.05f)
                                )
                            )
                        )
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.empezar_entrenamiento),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.rutina_personalizada),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(AccentColor, AccentColorLight)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsRun,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
