package com.jociles.kurcotrava

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun PantallaBienvenida(
    onUnirseClick: () -> Unit,
    onIniciarSesionClick: () -> Unit
) {
    // 1. FORZAMOS EL MODO OSCURO
    val colorFondo = Color(0xFF121212)
    val colorTextoPrincipal = Color.White

    // 2. LÓGICA DEL CARRUSEL
    val imagenesCarrusel = listOf(
        R.drawable.carrusel_1, // Asegúrate de tener estas fotos en res/drawable
        R.drawable.carrusel_2,
        R.drawable.carrusel_3,
        R.drawable.carrusel_4
    )
    var indiceActual by remember { mutableStateOf(0) }

    // Temporizador automático: cada 3 segundos cambia al siguiente índice
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            indiceActual = (indiceActual + 1) % imagenesCarrusel.size
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorFondo)
    ) {
        // Mitad superior: Carrusel de Fotos y Logo
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f)
        ) {
            // Animación suave de transición entre las fotos
            Crossfade(
                targetState = indiceActual,
                animationSpec = tween(durationMillis = 800),
                label = "animacion_carrusel"
            ) { indice ->
                Image(
                    painter = painterResource(id = imagenesCarrusel[indice]),
                    contentDescription = "Foto Carrusel",
                    contentScale = ContentScale.Crop, // Recorta para llenar la caja
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Capa oscura sutil encima de las fotos para que el logo se lea bien siempre
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))

            // El Logo siempre encima
            Text(
                text = "KURCOTRAVA",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 60.dp)
            )
        }

        // Mitad inferior: Textos y Botones
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Sigue todas tus actividades en un solo lugar.",
                color = colorTextoPrincipal,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 28.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Puntitos dinámicos
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in imagenesCarrusel.indices) {
                    val colorPunto = if (i == indiceActual) Color(0xFFFC4C02) else Color.Gray
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(colorPunto))
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = onUnirseClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFC4C02)),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("Unirse gratis", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = onIniciarSesionClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Iniciar sesión", color = Color(0xFFFC4C02), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}