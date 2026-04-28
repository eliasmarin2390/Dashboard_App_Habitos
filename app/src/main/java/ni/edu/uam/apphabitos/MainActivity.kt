package ni.edu.uam.apphabitos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import ni.edu.uam.apphabitos.ui.theme.AppHabitosTheme

sealed class Screen {
    object Login : Screen()
    object Register : Screen()
    object Dashboard : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Estado de navegación
            var currentScreen by remember { mutableStateOf<Screen>(Screen.Register) }
            
            // Simulación de base de datos de usuarios (email -> Pair(nombre, password))
            val usersDatabase = remember { mutableStateMapOf<String, Pair<String, String>>() }
            
            // Nombre del usuario actual
            var currentUserName by remember { mutableStateOf("") }
            
            // Estado del tema
            var isDarkModeManual by remember { mutableStateOf<Boolean?>(null) }
            val useDarkMode = isDarkModeManual ?: androidx.compose.foundation.isSystemInDarkTheme()

            AppHabitosTheme(darkTheme = useDarkMode) {
                when (currentScreen) {
                    is Screen.Register -> {
                        RegisterScreen(
                            onRegisterSuccess = { name, email, password ->
                                usersDatabase[email] = Pair(name, password)
                                currentUserName = name
                                currentScreen = Screen.Dashboard
                            },
                            onGoToLogin = {
                                currentScreen = Screen.Login
                            }
                        )
                    }
                    is Screen.Login -> {
                        LoginScreen(
                            onLoginSuccess = { email, password ->
                                val user = usersDatabase[email]
                                if (user != null && user.second == password) {
                                    currentUserName = user.first
                                    currentScreen = Screen.Dashboard
                                    true
                                } else {
                                    false
                                }
                            },
                            onGoToRegister = {
                                currentScreen = Screen.Register
                            }
                        )
                    }
                    is Screen.Dashboard -> {
                        HabitDashboard(
                            userName = currentUserName,
                            onToggleTheme = {
                                isDarkModeManual = !useDarkMode
                            }
                        )
                    }
                }
            }
        }
    }
}
