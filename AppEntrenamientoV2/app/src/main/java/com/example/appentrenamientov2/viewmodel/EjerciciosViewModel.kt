package com.example.appentrenamientov2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appentrenamientov2.data.model.Ejercicio
import com.example.appentrenamientov2.data.repository.EjerciciosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EjerciciosViewModel(application: Application) : AndroidViewModel(application) {

    private val _ejercicios = MutableStateFlow<List<Ejercicio>>(emptyList())
    val ejercicios: StateFlow<List<Ejercicio>> = _ejercicios

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadEjercicios()
    }

    fun loadEjercicios() {
        viewModelScope.launch {
            _isLoading.value = true
            _ejercicios.value = EjerciciosRepository.getAll()
            _isLoading.value = false
        }
    }

    fun getEjerciciosByMusculo(musculo: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _ejercicios.value = EjerciciosRepository.getByMusculo(musculo)
            _isLoading.value = false
        }
    }
}