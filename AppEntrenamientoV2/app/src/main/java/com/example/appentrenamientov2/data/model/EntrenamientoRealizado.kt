package com.example.appentrenamientov2.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * data class con la información de un entrenamiento realizado.
 */
@Serializable
data class EntrenamientoRealizado(
    val id: Int = 0,
    @SerialName("sesion_id")
    val sesionId: Int = 0,
    @SerialName("ejercicio_id")
    val ejercicioId: Int = 0,
    val series: Int = 0,
    val repeticiones: Int = 0,
    val peso: Double = 0.0,
    val fecha: String = "",
    val notas: String? = null,
    val ejercicio: Ejercicio? = null
)