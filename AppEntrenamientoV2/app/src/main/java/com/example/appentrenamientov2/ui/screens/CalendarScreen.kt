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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.appentrenamientov2.ui.components.ModernCard
import com.example.appentrenamientov2.ui.components.SectionTitle
import com.example.appentrenamientov2.ui.components.StatCard
import com.example.appentrenamientov2.ui.theme.AccentColor
import com.example.appentrenamientov2.ui.theme.PrimaryDark
import com.example.appentrenamientov2.ui.theme.PrimaryMedium
import com.example.appentrenamientov2.ui.theme.SuccessColor
import com.example.appentrenamientov2.ui.theme.TextSecondary
import com.example.appentrenamientov2.ui.theme.WarningColor
import com.example.appentrenamientov2.viewmodel.SesionViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CalendarScreen(
    sesionViewModel: SesionViewModel = viewModel()
) {
    val sesiones by sesionViewModel.sesiones.collectAsState()

    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId. systemDefault())
    val dayFormatter = DateTimeFormatter.ofPattern("EEEE", Locale("es", "ES")).withZone(ZoneId.systemDefault())

    val sesionesCompletadas = sesiones.filter { it.completada }
    val fechasEntrenamiento = sesionesCompletadas
        .sortedByDescending { it.fecha }
        .mapNotNull { sesion ->
            try {
                val instant = Instant.parse(sesion.fecha)
                Triple(
                    dateFormatter.format(instant),
                    dayFormatter.format(instant).replaceFirstChar { it.uppercase() },
                    sesion.duracionMinutos ?: 0
                )
            } catch (e: Exception) {
                null
            }
        }
        .distinctBy { it.first }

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
                        text = stringResource(R.string.calendario),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.historial_entrenamientos),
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
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = AccentColor,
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
                    title = stringResource(R.string.total_dias),
                    value = fechasEntrenamiento.size.toString(),
                    icon = Icons.Default.CalendarMonth,
                    color = AccentColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionTitle(title = stringResource(R.string.dias_entrenamiento))

            Spacer(modifier = Modifier.height(12.dp))

            if (fechasEntrenamiento.isEmpty()) {
                ModernCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "📅",
                            style = MaterialTheme.typography.displayMedium
                        )
                        Spacer(modifier = Modifier. height(12.dp))
                        Text(
                            text = stringResource(R.string.sin_entrenamientos),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = stringResource(R.string.primer_entrenamiento),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(fechasEntrenamiento) { (fecha, dia, duracion) ->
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
                                        . clip(CircleShape)
                                        .background(SuccessColor.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment. Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = SuccessColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.size(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dia,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = fecha,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                if (duracion > 0) {
                                    Text(
                                        text = stringResource(R.string.minutos_corto, duracion),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AccentColor,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
