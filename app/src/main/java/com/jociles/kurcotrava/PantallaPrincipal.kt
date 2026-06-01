package com.jociles.kurcotrava

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal() {
    var pantallaActual by remember { mutableStateOf("inicio") }
    var ocultarBarraNavegacion by remember { mutableStateOf(false) }

    // Simulación de notificaciones (Cambia a 1 o más para ver la magia)
    var notificacionesPendientes by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            if (pantallaActual == "inicio") {
                TopAppBar(
                    title = { Text("Inicio", fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                    actions = {
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF007BFF))
                                .clickable { /* Perfil */ },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("A", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        IconButton(onClick = { /* Chat */ }) {
                            Icon(Icons.Outlined.MailOutline, contentDescription = "Chat")
                        }

                        IconButton(onClick = { /* Buscar */ }) {
                            Icon(Icons.Outlined.Search, contentDescription = "Buscar")
                        }

                        // LÓGICA DE ICONO DE NOTIFICACIONES
                        IconButton(onClick = { /* Notificaciones */ }) {
                            if (notificacionesPendientes > 0) {
                                BadgedBox(
                                    badge = { Badge(containerColor = Color.Red) { Text(notificacionesPendientes.toString()) } }
                                ) {
                                    Icon(Icons.Filled.Notifications, contentDescription = "Notis")
                                }
                            } else {
                                // Icono vacío (Outlined) si no hay nada
                                Icon(Icons.Outlined.Notifications, contentDescription = "Sin Notis")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF1E1E1E),
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            }
        },
        bottomBar = {
            if (!ocultarBarraNavegacion) {
                NavigationBar(containerColor = Color(0xFF1E1E1E), contentColor = Color.White) {
                    NavigationBarItem(
                        icon = { Icon(if(pantallaActual=="inicio") Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Inicio") },
                        label = { Text("Inicio") },
                        selected = pantallaActual == "inicio",
                        onClick = { pantallaActual = "inicio" },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFFFC4C02), unselectedIconColor = Color.Gray, indicatorColor = Color.Transparent)
                    )
                    NavigationBarItem(
                        icon = { Icon(if(pantallaActual=="mapas") Icons.Filled.LocationOn else Icons.Outlined.LocationOn, contentDescription = "Mapas") },
                        label = { Text("Mapas") },
                        selected = pantallaActual == "mapas",
                        onClick = { pantallaActual = "mapas" },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFFFC4C02), unselectedIconColor = Color.Gray, indicatorColor = Color.Transparent)
                    )
                    NavigationBarItem(
                        icon = { Icon(if(pantallaActual=="registrar") Icons.Filled.AddCircle else Icons.Outlined.AddCircle, contentDescription = "Registrar") },
                        label = { Text("Registrar") },
                        selected = pantallaActual == "registrar",
                        onClick = { pantallaActual = "registrar" },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFFFC4C02), unselectedIconColor = Color.Gray, indicatorColor = Color.Transparent)
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Outlined.Person, contentDescription = "Tú") },
                        label = { Text("Tú") },
                        selected = false,
                        onClick = { }
                    )
                }
            }
        },
        containerColor = Color(0xFF121212)
    ) { paddingValues ->
        Box(modifier = Modifier.padding(if (ocultarBarraNavegacion) PaddingValues(0.dp) else paddingValues)) {
            when (pantallaActual) {
                "inicio" -> PantallaInicio()
                "mapas" -> PantallaMapas(onModoDibujoChange = { ocultarBarraNavegacion = it })
                "registrar" -> PantallaRegistrar(onCerrar = { pantallaActual = "inicio" })
            }
        }
    }
}