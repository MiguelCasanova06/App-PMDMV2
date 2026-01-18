package com.example.appentrenamientov2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appentrenamientov2.data.model.EntrenamientoRealizado
import com.example.appentrenamientov2.data.repository.EntrenamientoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Instant

class EntrenamientoViewModel(application: Application) : AndroidViewModel(application) {

    private val _entrenamientos = MutableStateFlow<List<EntrenamientoRealizado>>(emptyList())
    val entrenamientos: StateFlow<List<EntrenamientoRealizado>> = _entrenamientos

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadEntrenamientos()
    }

    fun loadEntrenamientos() {
        viewModelScope.launch {
            _isLoading.value = true
            _entrenamientos.value = EntrenamientoRepository.getAll()
            _isLoading.value = false
        }
    }

    fun guardarEntrenamientos(
        sesionId: Int,
        ejercicios: List<Triple<Int, Int, Int>>, // ejercicioId, series, reps
        pesos: List<Double>,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val entrenamientos = ejercicios.mapIndexed { index, (ejercicioId, series, reps) ->
                EntrenamientoRealizado(
                    sesionId = sesionId,
                    ejercicioId = ejercicioId,
                    series = series,
                    repeticiones = reps,
                    peso = pesos. getOrElse(index) { 0.0 },
                    fecha = Instant. now().toString()
                )
            }
            val result = EntrenamientoRepository.insertAll(entrenamientos)
            if (result) loadEntrenamientos()
            onResult(result)
        }
    }
}