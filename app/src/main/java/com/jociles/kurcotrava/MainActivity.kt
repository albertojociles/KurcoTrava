package com.jociles.kurcotrava

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen // <--- LA MAGIA DEL LOGO
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        // 1. INSTALAR LA PANTALLA DE CARGA NATIVA (EL LOGO DE KURCO)
        installSplashScreen()

        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {

                // 2. GESTIÓN DE PERMISOS
                val lanzadorPermisos = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions(),
                    onResult = { }
                )
                LaunchedEffect(Unit) {
                    lanzadorPermisos.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                }

                // 3. LA SOLUCIÓN DE MEMORIA DEFINITIVA DE FIREBASE
                var destinoInicial by remember { mutableStateOf("cargando") }

                LaunchedEffect(Unit) {
                    val auth = FirebaseAuth.getInstance()
                    // El Listener espera a que Firebase haya leído la memoria de verdad
                    auth.addAuthStateListener { firebaseAuth ->
                        if (firebaseAuth.currentUser != null) {
                            destinoInicial = "app" // ¡Sí hay alguien guardado!
                        } else {
                            destinoInicial = "bienvenida" // No hay nadie
                        }
                    }
                }

                // Mientras Firebase busca la sesión, mostramos la pantalla de carga de Compose
                // (Esto hará una transición perfecta desde el logo de Kurco hasta que cargue la app)
                if (destinoInicial == "cargando") {
                    PantallaCarga()
                    return@MaterialTheme
                }

                // 4. NAVEGACIÓN
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = destinoInicial) {
                    composable("bienvenida") {
                        PantallaBienvenida(
                            onUnirseClick = { navController.navigate("registro") },
                            onIniciarSesionClick = { navController.navigate("login") }
                        )
                    }
                    composable("registro") {
                        PantallaCrearCuenta(
                            onBack = { navController.popBackStack() },
                            onSuccess = {
                                navController.navigate("app") { popUpTo("bienvenida") { inclusive = true } }
                            }
                        )
                    }
                    composable("login") {
                        PantallaLogin(
                            onBack = { navController.popBackStack() },
                            onSuccess = {
                                navController.navigate("app") { popUpTo("bienvenida") { inclusive = true } }
                            }
                        )
                    }
                    composable("app") {
                        PantallaPrincipal()
                    }
                }
            }
        }
    }
}