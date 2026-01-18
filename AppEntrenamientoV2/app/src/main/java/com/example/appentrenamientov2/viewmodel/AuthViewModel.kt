package com.example.appentrenamientov2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appentrenamientov2.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    suspend fun onSignIn(email:  String, password: String): Boolean {
        return AuthRepository.signIn(email, password)
    }

    suspend fun onSignUp(email: String, password: String): Boolean {
        return AuthRepository.signUp(email, password)
    }

    fun signOut(onComplete: () -> Unit) {
        viewModelScope.launch {
            AuthRepository.signOut()
            onComplete()
        }
    }

    fun isUserLoggedIn(): Boolean {
        return AuthRepository.isLoggedIn()
    }

    fun getCurrentUserId(): String? {
        return AuthRepository.getCurrentUserId()
    }
}