package com.example.appentrenamientov2.data.model

import kotlinx.serialization.Serializable

/**
 * Data class con la información de un ejercicio.
 */
@Serializable
data class Ejercicio(
    val id: Int = 0,
    val nombre: String = "",
    val musculo: String = "",
    val ejecucion: String = ""
)