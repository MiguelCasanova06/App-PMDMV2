package com.example.appentrenamientov2.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data class con la información de una sesión de entrenamiento.
 */
@Serializable
data class SesionEntrenamiento(
    val id: Int = 0,
    @SerialName("user_id")
    val userId: String = "",
    val fecha: String = "",
    val nombre: String = "Entrenamiento",
    @SerialName("duracion_minutos")
    val duracionMinutos: Int? = null,
    val completada: Boolean = false,
    val notas: String? = null
)