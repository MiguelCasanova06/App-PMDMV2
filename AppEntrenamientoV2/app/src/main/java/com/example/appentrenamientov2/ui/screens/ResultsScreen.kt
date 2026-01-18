package com.example.appentrenamientov2.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appentrenamientov2.R
import com.example.appentrenamientov2.data.model.EntrenamientoRealizado
import com.example.appentrenamientov2.data.model.PesoCorporal
import com.example.appentrenamientov2.ui.components.ModernCard
import com.example.appentrenamientov2.ui.theme.AccentColor
import com.example.appentrenamientov2.ui.theme.CardDark
import com.example.appentrenamientov2.ui.theme.PrimaryDark
import com.example.appentrenamientov2.ui.theme.PrimaryMedium
import com.example.appentrenamientov2.ui.theme.SuccessColor
import com.example.appentrenamientov2.ui.theme.TextSecondary
import com.example.appentrenamientov2.viewmodel.EntrenamientoViewModel
import com.example.appentrenamientov2.viewmodel.PesoViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Sealed class para representar un elemento en la lista de resultados, que puede ser una sesión de entrenamiento
 * o un registro del peso.
 */
sealed class ItemResultado(val fecha: String) {
    class ItemEntrenamiento(val entrenamiento: EntrenamientoRealizado) : ItemResultado(entrenamiento.fecha)
    class ItemPeso(val peso: PesoCorporal) : ItemResultado(peso.fecha)
}

@Composable
fun ResultsScreen(
    entrenamientoViewModel:  EntrenamientoViewModel = viewModel(),
    pesoViewModel: PesoViewModel = viewModel()
) {
    val entrenamientos by entrenamientoViewModel.entrenamientos.collectAsState()
    val pesos by pesoViewModel.pesos.collectAsState()

    var mostrarEntrenamientos by remember { mutableStateOf(true) }
    var mostrarPesos by remember { mutableStateOf(true) }

    val items = buildList {
        if (mostrarEntrenamientos) {
            entrenamientos.forEach { add(ItemResultado.ItemEntrenamiento(it)) }
        }
        if (mostrarPesos) {
            pesos.forEach { add(ItemResultado.ItemPeso(it)) }
        }
    }. sortedByDescending { it.fecha }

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
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.resultados),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.tu_progreso),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(AccentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = AccentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = mostrarEntrenamientos,
                    onClick = { mostrarEntrenamientos = !mostrarEntrenamientos },
                    label = { Text(stringResource(R.string.entrenamientos)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AccentColor,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                        containerColor = CardDark,
                        labelColor = TextSecondary,
                        iconColor = TextSecondary
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                FilterChip(
                    selected = mostrarPesos,
                    onClick = { mostrarPesos = !mostrarPesos },
                    label = { Text(stringResource(R.string.pesos)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.MonitorWeight,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SuccessColor,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                        containerColor = CardDark,
                        labelColor = TextSecondary,
                        iconColor = TextSecondary
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (items.isEmpty()) {
                ModernCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "📊",
                            style = MaterialTheme.typography.displayMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.sin_resultados),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(items) { item ->
                        when (item) {
                            is ItemResultado.ItemEntrenamiento -> EntrenamientoResultItem(item.entrenamiento)
                            is ItemResultado.ItemPeso -> PesoResultItem(item.peso)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EntrenamientoResultItem(entrenamiento: EntrenamientoRealizado) {
    val fechaFormateada = formatearFecha(entrenamiento.fecha)
    val nombreEjercicio = entrenamiento.ejercicio?.nombre ?: "Ejercicio"

    ModernCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                . fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AccentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = AccentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nombreEjercicio,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = "${entrenamiento.series}x${entrenamiento.repeticiones} · ${entrenamiento. peso}kg",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AccentColor
                )
                Text(
                    text = fechaFormateada,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun PesoResultItem(peso: PesoCorporal) {
    val fechaFormateada = formatearFecha(peso.fecha)

    ModernCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(SuccessColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MonitorWeight,
                    contentDescription = null,
                    tint = SuccessColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.etiqueta_peso_corporal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = fechaFormateada,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Text(
                text = "${peso.valor} kg",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = SuccessColor
            )
        }
    }
}

private fun formatearFecha(fechaString: String): String {
    return try {
        val instant = Instant.parse(fechaString)
        val formatter = DateTimeFormatter
            .ofPattern("dd MMM yyyy", Locale("es", "ES"))
            .withZone(ZoneId.systemDefault())
        formatter.format(instant)
    } catch (e: Exception) {
        fechaString
    }
}
