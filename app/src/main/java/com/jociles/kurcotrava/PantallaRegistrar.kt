package com.jociles.kurcotrava

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationListener
import android.location.LocationManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk // Senderismo
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

// Mapbox core
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.scalebar.scalebar
import com.mapbox.maps.plugin.viewport.viewport
import com.mapbox.maps.plugin.viewport.data.FollowPuckViewportStateOptions

// Importaciones para controlar los Puntos de Interés
import com.mapbox.maps.extension.style.layers.generated.SymbolLayer
import com.mapbox.maps.extension.style.layers.getLayerAs
import com.mapbox.maps.extension.style.layers.properties.generated.Visibility

// --- NUESTRA LISTA OFICIAL DE DEPORTES ---
enum class Deporte(val nombre: String, val icono: ImageVector) {
    CARRERA("Carrera", Icons.AutoMirrored.Filled.DirectionsRun),
    SENDERISMO("Senderismo", Icons.AutoMirrored.Filled.DirectionsWalk),
    CICLISMO("Ciclismo", Icons.Default.DirectionsBike),
    PADEL("Pádel", Icons.Default.SportsTennis),
    PICKLEBALL("Pickleball", Icons.Default.SportsTennis) // He corregido Pickeball -> Pickleball ;)
}

enum class EstadoGPS(val texto: String, val colorFondo: Color, val colorTexto: Color) {
    BUSCANDO("Buscando señal GPS...", Color(0xFF4A4A4A), Color.White),
    OBTENIDA("Señal GPS obtenida", Color(0xFF1A3300), Color(0xFF4CAF50)),
    SIN_SENAL("Sin señal GPS", Color(0xFF4D0000), Color(0xFFFF5252))
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("MissingPermission")
@Composable
fun PantallaRegistrar(onCerrar: () -> Unit) {
    val context = LocalContext.current
    var estadoGps by remember { mutableStateOf(EstadoGPS.BUSCANDO) }

    // --- ESTADOS DE CONTROL DE MENÚS ---
    var mostrarMenuMapas by remember { mutableStateOf(false) }
    var mostrarMenuDeportes by remember { mutableStateOf(false) } // NUEVO ESTADO PARA DEPORTES

    // Variables del mapa
    var estiloActual by remember { mutableStateOf(Style.DARK) }
    var capaGlobalActiva by remember { mutableStateOf(false) }
    var capaSemanalActiva by remember { mutableStateOf(false) }
    var capaPersonalActiva by remember { mutableStateOf(false) }
    var puntosInteresActivos by remember { mutableStateOf(true) }
    var es3DActivo by remember { mutableStateOf(false) }
    var centrarCamaraTrigger by remember { mutableStateOf(0) }
    val ultimoTrigger = remember { intArrayOf(0) }

    // NUEVO: Memoria del deporte elegido (Por defecto empezamos corriendo)
    var deporteElegido by remember { mutableStateOf(Deporte.CARRERA) }

    DisposableEffect(Unit) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val locationListener = LocationListener { location ->
            if (location.accuracy < 20f) estadoGps = EstadoGPS.OBTENIDA else estadoGps = EstadoGPS.BUSCANDO
        }
        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 0f, locationListener)
        } catch (e: Exception) {
            estadoGps = EstadoGPS.BUSCANDO
        }
        onDispose { locationManager.removeUpdates(locationListener) }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // MAPA REAL
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    scalebar.updateSettings { enabled = false }
                    getMapboxMap().loadStyleUri(estiloActual) { style ->
                        location.updateSettings { enabled = true; pulsingEnabled = true }
                        viewport.transitionTo(viewport.makeFollowPuckViewportState(
                            FollowPuckViewportStateOptions.Builder()
                                .zoom(16.0)
                                .pitch(0.0)
                                .build()
                        ))
                    }
                    tag = estiloActual
                }
            },
            update = { mapView ->
                val mapboxMap = mapView.getMapboxMap()
                val estiloCargado = mapView.tag as? String

                fun actualizarPOIs(style: Style) {
                    val visibilidad = if (puntosInteresActivos) Visibility.VISIBLE else Visibility.NONE
                    style.styleLayers.forEach { layer ->
                        val idCapa = layer.id
                        if (idCapa.contains("poi") || idCapa.contains("transit") || idCapa.contains("place")) {
                            try {
                                style.getLayerAs<SymbolLayer>(idCapa)?.visibility(visibilidad)
                            } catch (e: Exception) { }
                        }
                    }
                }

                if (estiloCargado != estiloActual) {
                    mapboxMap.loadStyleUri(estiloActual) { style ->
                        mapView.location.updateSettings { enabled = true; pulsingEnabled = true }
                        actualizarPOIs(style)
                    }
                    mapView.tag = estiloActual
                } else {
                    mapboxMap.getStyle()?.let { style ->
                        actualizarPOIs(style)
                    }
                }

                val pitchDeseado = if (es3DActivo) 60.0 else 0.0
                if (mapboxMap.cameraState.pitch.toInt() != pitchDeseado.toInt()) {
                    mapboxMap.setCamera(CameraOptions.Builder().pitch(pitchDeseado).build())
                }

                if (centrarCamaraTrigger != ultimoTrigger[0]) {
                    mapView.viewport.transitionTo(mapView.viewport.makeFollowPuckViewportState(
                        FollowPuckViewportStateOptions.Builder()
                            .zoom(16.0)
                            .pitch(pitchDeseado)
                            .build()
                    ))
                    ultimoTrigger[0] = centrarCamaraTrigger
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Botón Cerrar
        IconButton(onClick = onCerrar, modifier = Modifier.align(Alignment.TopStart).padding(16.dp).size(40.dp).clip(CircleShape).background(Color(0xFF121212))) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Cerrar", tint = Color.White)
        }

        // Botones flotantes
        Column(
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 330.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box {
                FloatingActionButton(
                    onClick = { mostrarMenuMapas = true },
                    containerColor = Color(0xCC121212),
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Layers, contentDescription = "Capas", tint = Color.White)
                }

                val capasExtraActivas = listOf(capaGlobalActiva, capaSemanalActiva, capaPersonalActiva).count { it }
                if (capasExtraActivas > 0) {
                    Box(modifier = Modifier.align(Alignment.TopEnd).size(18.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                        Text(capasExtraActivas.toString(), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                }
            }

            FloatingActionButton(
                onClick = { es3DActivo = !es3DActivo },
                containerColor = Color(0xCC121212),
                modifier = Modifier.size(48.dp),
                shape = CircleShape
            ) {
                Text(
                    text = "3D",
                    color = if (es3DActivo) Color(0xFFFC4C02) else Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            FloatingActionButton(
                onClick = { centrarCamaraTrigger++ },
                containerColor = Color(0xCC121212),
                modifier = Modifier.size(48.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Mi Ubicación", tint = Color.White)
            }
        }

        // Panel Inferior (Estadísticas y Play)
        Column(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().background(estadoGps.colorFondo).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.SignalCellularAlt, contentDescription = "Señal", tint = estadoGps.colorTexto, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(estadoGps.texto, color = estadoGps.colorTexto, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.OpenInFull, contentDescription = "Expandir", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ColumnaEstadistica("00:00", "Duración")
                    ColumnaEstadistica("-:--", "Promedio de parcial (/km)")
                    ColumnaEstadistica("0", "Distancia (km)")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)).background(Color(0xFF121212)).padding(bottom = 32.dp)) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.width(32.dp).height(4.dp).background(Color.Gray, RoundedCornerShape(2.dp)))
                }
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {

                    // BOTÓN DE SELECCIÓN DE DEPORTE (AHORA ES DINÁMICO Y CLICKABLE)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { mostrarMenuDeportes = true } // Abre el menú
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(modifier = Modifier.size(56.dp)) {
                                Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0xFF2C2C2C)), contentAlignment = Alignment.Center) {
                                    Icon(deporteElegido.icono, contentDescription = "Deporte", tint = Color(0xFFFC4C02))
                                }
                                Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 2.dp).size(14.dp).clip(CircleShape).background(Color(0xFFFC4C02)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(deporteElegido.nombre, color = Color.White, fontSize = 12.sp)
                        }
                    }

                    Box(modifier = Modifier.size(80.dp).clip(CircleShape).background(Color(0xFFFC4C02)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Iniciar", tint = Color.White, modifier = Modifier.size(40.dp))
                    }
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    // ==========================================
    // 🏃‍♂️ MENÚ DESPLEGABLE DE DEPORTES
    // ==========================================
    if (mostrarMenuDeportes) {
        ModalBottomSheet(
            onDismissRequest = { mostrarMenuDeportes = false },
            containerColor = Color(0xFF121212),
            dragHandle = { BottomSheetDefaults.DragHandle(color = Color.Gray) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Elige un deporte",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(start = 24.dp, bottom = 16.dp)
                )

                // Recorremos la lista oficial de deportes y dibujamos una fila por cada uno
                Deporte.values().forEach { deporte ->
                    DeporteListItem(
                        deporte = deporte,
                        isSelected = deporteElegido == deporte,
                        onClick = {
                            deporteElegido = deporte // Guardamos el deporte
                            mostrarMenuDeportes = false // Cerramos el menú
                        }
                    )
                }
            }
        }
    }

    // MENÚ DE CAPAS CON IMÁGENES
    if (mostrarMenuMapas) {
        ModalBottomSheet(
            onDismissRequest = { mostrarMenuMapas = false },
            containerColor = Color(0xFF121212),
            dragHandle = { BottomSheetDefaults.DragHandle(color = Color.Gray) }
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp).verticalScroll(rememberScrollState())) {

                MenuSectionTitle("Tipos de mapa")
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MapOptionItem("Estándar", R.drawable.mapa_estandar, isSelected = estiloActual == Style.DARK) {
                        estiloActual = Style.DARK; mostrarMenuMapas = false
                    }
                    MapOptionItem("Satélite", R.drawable.mapa_satelite, isSelected = estiloActual == Style.SATELLITE) {
                        estiloActual = Style.SATELLITE; mostrarMenuMapas = false
                    }
                    MapOptionItem("Híbrido", R.drawable.mapa_hibrido, isSelected = estiloActual == Style.SATELLITE_STREETS) {
                        estiloActual = Style.SATELLITE_STREETS; mostrarMenuMapas = false
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                MenuSectionTitle("Mapas de actividad", showInfo = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MapOptionItem("Global", R.drawable.mapa_global, isSelected = capaGlobalActiva) { capaGlobalActiva = !capaGlobalActiva }
                    MapOptionItem("Semanal", R.drawable.mapa_semanal, isSelected = capaSemanalActiva) { capaSemanalActiva = !capaSemanalActiva }
                    MapOptionItem("Personal", R.drawable.mapa_personal, isSelected = capaPersonalActiva) { capaPersonalActiva = !capaPersonalActiva }
                }

                Spacer(modifier = Modifier.height(24.dp))

                MenuSectionTitle("Capas", showInfo = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MapOptionItem("Puntos de\ninterés", R.drawable.mapa_puntos_interes, isSelected = puntosInteresActivos) {
                        puntosInteresActivos = !puntosInteresActivos
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// ---------------- FUNCIONES AUXILIARES ----------------

// NUEVO: Fila para la lista de deportes
@Composable
fun DeporteListItem(deporte: Deporte, isSelected: Boolean, onClick: () -> Unit) {
    val colorActivo = if (isSelected) Color(0xFFFC4C02) else Color.White

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp, horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(deporte.icono, contentDescription = deporte.nombre, tint = colorActivo, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = deporte.nombre,
            color = colorActivo,
            fontSize = 18.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        if (isSelected) {
            Icon(Icons.Default.Check, contentDescription = "Seleccionado", tint = Color(0xFFFC4C02), modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
fun ColumnaEstadistica(valor: String, titulo: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(titulo, color = Color.LightGray, fontSize = 11.sp)
    }
}

@Composable
fun MenuSectionTitle(title: String, showInfo: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        if (showInfo) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Outlined.Info, contentDescription = "Info", tint = Color.Gray, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun MapOptionItem(nombre: String, imagenResId: Int, isSelected: Boolean = false, onClick: () -> Unit = {}) {
    val colorTexto = if (isSelected) Color(0xFFFC4C02) else Color.White
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(76.dp).clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(12.dp))
                .then(if (isSelected) Modifier.border(2.dp, Color(0xFFFC4C02), RoundedCornerShape(12.dp)) else Modifier)
        ) {
            Image(
                painter = painterResource(id = imagenResId),
                contentDescription = nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = nombre,
            color = colorTexto,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            lineHeight = 14.sp
        )
    }
}