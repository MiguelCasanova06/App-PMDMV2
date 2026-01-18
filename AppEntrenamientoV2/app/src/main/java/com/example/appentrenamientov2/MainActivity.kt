package com.example.appentrenamientov2

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.appentrenamientov2.ui.screens.*
import com.example.appentrenamientov2.ui.theme.AccentColor
import com.example.appentrenamientov2.ui.theme.AppEntrenamientoTheme
import com.example.appentrenamientov2.ui.theme.CardDark
import com.example.appentrenamientov2.ui.theme.TextMuted
import com.example.appentrenamientov2.viewmodel.AuthViewModel


class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AppEntrenamientoTheme {
                MainApp(
                    onSignOut = {
                        authViewModel.signOut {
                            startActivity(Intent(this, LoginActivity::class.java))
                            finish()
                        }
                    }
                )
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector?) {
    object Welcome : Screen("welcome", "Bienvenida", null)
    object Home : Screen("home", "Inicio", Icons.Default.Home)
    object Calendar : Screen("calendar", "Calendario", Icons.Default.CalendarMonth)
    object Results : Screen("results", "Resultados", Icons.Default.FitnessCenter)
    object About : Screen("about", "Info", Icons.Default.Info)
    object Entrenamiento : Screen("entrenamiento", "Entrenamiento", null)
}

@Composable
fun MainApp(onSignOut: () -> Unit) {
    val navController = rememberNavController()
    val items = listOf(Screen.Home, Screen.Calendar, Screen.Results, Screen.About)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val hideBottomBar = currentDestination?.route in listOf(
        Screen.Welcome.route,
        Screen. Entrenamiento.route
    )

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            if (! hideBottomBar) {
                NavigationBar(
                    containerColor = CardDark,
                    contentColor = Color.White
                ) {
                    items. forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                screen.icon?.let { Icon(it, contentDescription = screen.title) }
                            },
                            label = {
                                Text(
                                    when (screen) {
                                        Screen.Home -> stringResource(R.string. nav_inicio)
                                        Screen.Calendar -> stringResource(R.string. nav_calendario)
                                        Screen.Results -> stringResource(R.string. nav_resultados)
                                        Screen.About -> stringResource(R.string.nav_info)
                                        else -> screen.title
                                    }
                                )
                            },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentColor,
                                selectedTextColor = AccentColor,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = AccentColor. copy(alpha = 0.1f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Welcome.route,
            modifier = if (! hideBottomBar) Modifier.padding(innerPadding) else Modifier
        ) {
            composable(Screen.Welcome.route) {
                WelcomeScreen(
                    onStartClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Home.route) {
                MenuScreen(
                    onNavigateToEntrenamiento = {
                        navController.navigate(Screen.Entrenamiento.route)
                    }
                )
            }
            composable(Screen.Calendar.route) {
                CalendarScreen()
            }
            composable(Screen.Results.route) {
                ResultsScreen()
            }
            composable(Screen.About.route) {
                AboutScreen(onSignOut = onSignOut)
            }
            composable(Screen.Entrenamiento.route) {
                EntrenamientoScreen(
                    onFinish = { navController.popBackStack() }
                )
            }
        }
    }
}
