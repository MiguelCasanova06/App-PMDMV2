package com.example.appentrenamientov2.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data class con la información del peso corporal de un usuario.
 */
@Serializable
data class PesoCorporal(
    val id: Int = 0,
    @SerialName("user_id")
    val userId: String = "",
    val valor: Double = 0.0,
    val fecha: String = ""
)