package com.example.appentrenamientov2.data.repository

import android.util.Log
import com.example.appentrenamientov2.data.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

/**
 * Repositorio para manejar la autenticación de usuarios.
 */
object AuthRepository {

    suspend fun signIn(email: String, password: String): Boolean {
        return try {
            SupabaseClient.client.auth.clearSession()
            SupabaseClient.client.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            true
        } catch (e: Exception) {
            Log.e("AuthRepository", "SignIn error:  ${e.message}")
            false
        }
    }

    suspend fun signUp(email: String, password: String): Boolean {
        return try {
            SupabaseClient.client.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            true
        } catch (e: Exception) {
            Log. e("AuthRepository", "SignUp error:  ${e.message}")
            false
        }
    }

    suspend fun signOut() {
        try {
            SupabaseClient.client.auth.signOut()
        } catch (e: Exception) {
            Log. e("AuthRepository", "SignOut error:  ${e.message}")
        }
    }

    fun getCurrentUserId(): String? {
        return try {
            SupabaseClient.client.auth.currentUserOrNull()?. id
        } catch (e: Exception) {
            null
        }
    }

    fun isLoggedIn(): Boolean {
        return getCurrentUserId() != null
    }
}