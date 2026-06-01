package com.jociles.kurcotrava

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun PantallaInicio() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        item {
            SeccionTuSerie()
            HorizontalDivider(color = Color.Black, thickness = 3.dp)
        }
        item { TarjetaActividad("Alberto Jociles", "A", "Yo ya", "14,02 km", "6:38 /km") }
        item { TarjetaActividad("Sara Lucas", "S", "Z2", "7,74 km", "6:27 /km") }
    }
}

@Composable
fun SeccionTuSerie() {
    val semanasRacha = 0

    // --- LÓGICA DE FECHAS MODERNA Y SIN FALLOS ---
    val hoy = LocalDate.now()
    val inicioSemana = hoy.with(DayOfWeek.MONDAY) // Clavamos el inicio en el Lunes
    val diasSemana = (0..6).map { inicioSemana.plusDays(it.toLong()) }

    // Aquí se guardarán las fechas en las que el usuario haya hecho deporte.
    // Como pediste, ahora mismo está VACÍA (no hay datos inventados).
    val diasConActividad = emptyList<LocalDate>()

    Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF121212)).padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Tu serie", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            OutlinedButton(
                onClick = { },
                border = BorderStroke(1.dp, Color.White),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Compartir", color = Color.White, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // COLUMNA DE LA RACHA
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(end = 16.dp)) {
                val colorLlama = if (semanasRacha > 0) Color(0xFFFC4C02) else Color.DarkGray
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = "Racha",
                    tint = colorLlama,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = semanasRacha.toString(),
                    color = if(semanasRacha > 0) Color.White else Color.Gray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text("Semanas", color = if (semanasRacha > 0) Color(0xFFFC4C02) else Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            // DÍAS DINÁMICOS
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                diasSemana.forEachIndexed { index, fecha ->
                    val letra = listOf("L", "M", "X", "J", "V", "S", "D")[index]
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(letra, color = Color.Gray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        val esHoy = fecha == hoy
                        val tieneActividad = diasConActividad.contains(fecha)

                        if (tieneActividad) {
                            Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.DirectionsRun, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    // Todos están rodeados por un gris oscuro, y "hoy" resalta en blanco brillante
                                    .border(1.dp, if(esHoy) Color.White else Color(0xFF333333), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(fecha.dayOfMonth.toString(), color = if(esHoy) Color.White else Color.Gray, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaActividad(nombre: String, inicial: String, titulo: String, distancia: String, ritmo: String) {
    Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF121212)).padding(vertical = 12.dp)) {
        Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF007BFF)), contentAlignment = Alignment.Center) {
                Text(inicial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(nombre, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Ayer a las 19:15 · Badajoz, Extremadura", color = Color.Gray, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(titulo, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Distancia", color = Color.Gray, fontSize = 12.sp)
                    Text(distancia, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ritmo", color = Color.Gray, fontSize = 12.sp)
                    Text(ritmo, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.fillMaxWidth().height(200.dp).background(Color(0xFF1E2633))) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(size.width * 0.1f, size.height * 0.8f)
                    quadraticBezierTo(size.width * 0.4f, size.height * 0.8f, size.width * 0.5f, size.height * 0.5f)
                    quadraticBezierTo(size.width * 0.6f, size.height * 0.2f, size.width * 0.9f, size.height * 0.1f)
                }
                drawPath(path = path, color = Color(0xFFFC4C02), style = Stroke(width = 8f))
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = {}) { Icon(Icons.Outlined.ThumbUp, contentDescription = "Kudos", tint = Color.White) }
            IconButton(onClick = {}) { Icon(Icons.Outlined.MailOutline, contentDescription = "Comentar", tint = Color.White) }
            IconButton(onClick = {}) { Icon(Icons.Outlined.Share, contentDescription = "Compartir", tint = Color.White) }
        }
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp), color = Color.Black, thickness = 3.dp)
    }
}