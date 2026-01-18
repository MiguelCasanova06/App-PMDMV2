package com.example.appentrenamientov2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appentrenamientov2.data.model.PesoCorporal
import com.example.appentrenamientov2.data.repository.AuthRepository
import com.example.appentrenamientov2.data.repository.PesoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Instant

class PesoViewModel(application: Application) : AndroidViewModel(application) {

    private val _pesos = MutableStateFlow<List<PesoCorporal>>(emptyList())
    val pesos: StateFlow<List<PesoCorporal>> = _pesos

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadPesos()
    }

    fun loadPesos() {
        val userId = AuthRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _pesos.value = PesoRepository.getAll(userId)
            _isLoading.value = false
        }
    }

    fun insert(valor: Double, onResult: (Boolean) -> Unit) {
        val userId = AuthRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            val peso = PesoCorporal(
                userId = userId,
                valor = valor,
                fecha = Instant.now().toString()
            )
            val result = PesoRepository.insert(peso)
            if (result) loadPesos()
            onResult(result)
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            if (PesoRepository.delete(id)) {
                loadPesos()
            }
        }
    }
}