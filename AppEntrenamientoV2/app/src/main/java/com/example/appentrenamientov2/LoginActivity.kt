package com.example.appentrenamientov2

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.appentrenamientov2.ui.screens.LoginScreen
import com.example.appentrenamientov2.ui.theme.AppEntrenamientoTheme
import com.example.appentrenamientov2.viewmodel.AuthViewModel

class LoginActivity : ComponentActivity() {

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AppEntrenamientoTheme {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {
                        startActivity(Intent(this, MainActivity::class. java))
                        finish()
                    }
                )
            }
        }
    }
}