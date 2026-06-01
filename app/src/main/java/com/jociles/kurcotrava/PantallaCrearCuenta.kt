package com.jociles.kurcotrava

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// IMPORTACIÓN DE FIREBASE
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCrearCuenta(onBack: () -> Unit, onSuccess: () -> Unit) {
    val colorFondo = Color(0xFF121212)
    val colorTexto = Color.White

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") } // Para avisar si algo falla

    val auth = FirebaseAuth.getInstance() // Llamamos a Firebase

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = colorTexto)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorFondo)
            )
        },
        containerColor = colorFondo
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(24.dp).fillMaxSize()) {
            Text("Crear una cuenta", color = colorTexto, fontSize = 28.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedButton(
                onClick = { /* Lógica Google en el futuro */ },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Continuar con Google", color = colorTexto)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("o", color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))

            // Campo Email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colorTexto,
                    unfocusedTextColor = colorTexto,
                    focusedBorderColor = Color(0xFFFC4C02),
                    unfocusedBorderColor = Color.DarkGray
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo Contraseña
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña", color = Color.Gray) },
                visualTransformation = PasswordVisualTransformation(), // Oculta las letras con puntitos
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colorTexto,
                    unfocusedTextColor = colorTexto,
                    focusedBorderColor = Color(0xFFFC4C02),
                    unfocusedBorderColor = Color.DarkGray
                )
            )

            // Si hay error, lo mostramos en rojo
            if (mensajeError.isNotEmpty()) {
                Text(
                    text = mensajeError,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    mensajeError = "" // Limpiamos errores previos
                    // MAGIA DE FIREBASE: Creamos el usuario
                    auth.createUserWithEmailAndPassword(email.trim(), password)
                        .addOnCompleteListener { tarea ->
                            if (tarea.isSuccessful) {
                                onSuccess() // Si va bien, entramos al mapa
                            } else {
                                mensajeError = tarea.exception?.message ?: "Error al crear la cuenta"
                            }
                        }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFC4C02).copy(alpha = if(email.isEmpty() || password.length < 6) 0.5f else 1f)),
                enabled = email.isNotEmpty() && password.length >= 6 // Firebase exige mínimo 6 letras
            ) {
                Text("Suscribir", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}