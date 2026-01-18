package com.example.appentrenamientov2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appentrenamientov2.data.model.SesionEntrenamiento
import com.example.appentrenamientov2.data.repository.AuthRepository
import com.example.appentrenamientov2.data.repository.SesionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Instant

class SesionViewModel(application: Application) : AndroidViewModel(application) {

    private val _sesiones = MutableStateFlow<List<SesionEntrenamiento>>(emptyList())
    val sesiones: StateFlow<List<SesionEntrenamiento>> = _sesiones

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadSesiones()
    }

    fun loadSesiones() {
        val userId = AuthRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _sesiones.value = SesionRepository.getAll(userId)
            _isLoading.value = false
        }
    }

    fun crearSesion(onResult: (Int?) -> Unit) {
        val userId = AuthRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            val sesion = SesionEntrenamiento(
                userId = userId,
                fecha = Instant.now().toString(),
                completada = false
            )
            val id = SesionRepository.insert(sesion)
            onResult(id)
        }
    }

    fun finalizarSesion(sesionId: Int, duracionMinutos: Int) {
        viewModelScope.launch {
            val sesion = SesionEntrenamiento(
                id = sesionId,
                completada = true,
                duracionMinutos = duracionMinutos
            )
            SesionRepository.update(sesion)
            loadSesiones()
        }
    }
}