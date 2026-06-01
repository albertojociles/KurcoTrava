package com.jociles.kurcotrava

import android.location.Address
import android.location.Geocoder
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Pool
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

import com.mapbox.geojson.LineString
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.animation.flyTo
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.CircleAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.CircleAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createCircleAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.createPolylineAnnotationManager
import com.mapbox.maps.plugin.attribution.attribution
import com.mapbox.maps.plugin.gestures.addOnMapClickListener
import com.mapbox.maps.plugin.locationcomponent.OnIndicatorPositionChangedListener
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.logo.logo
import com.mapbox.maps.plugin.scalebar.scalebar

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class DeporteMapa(val nombre: String, val icono: ImageVector)

val listaDeportesMapa = listOf(
    DeporteMapa("Carrera", Icons.Outlined.DirectionsRun),
    DeporteMapa("Ciclismo", Icons.Outlined.DirectionsBike),
    DeporteMapa("Caminata", Icons.Outlined.DirectionsWalk),
    DeporteMapa("Natación", Icons.Outlined.Pool),
    DeporteMapa("Entrenamiento", Icons.Outlined.FitnessCenter)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMapas(onModoDibujoChange: (Boolean) -> Unit) { // <--- RECIBIMOS LA FUNCIÓN DE AVISO
    var estiloActual by remember { mutableStateOf(Style.DARK) }
    var es3D by remember { mutableStateOf(false) }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var miUbicacionActual by remember { mutableStateOf<Point?>(null) }
    var zoomInicialHecho by remember { mutableStateOf(false) }

    var deporteElegido by remember { mutableStateOf(listaDeportesMapa[0]) }
    var mostrarMenuDeportes by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var textoBusqueda by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current
    var sugerencias by remember { mutableStateOf(emptyList<Address>()) }
    var mostrandoSugerencias by remember { mutableStateOf(false) }

    var modoDibujo by remember { mutableStateOf(false) }
    var puntosRuta by remember { mutableStateOf(listOf<Point>()) }
    var distanciaTotal by remember { mutableStateOf(0.0) }
    var puntoClicado by remember { mutableStateOf<Point?>(null) }

    var circleManager by remember { mutableStateOf<CircleAnnotationManager?>(null) }
    var polylineManager by remember { mutableStateOf<PolylineAnnotationManager?>(null) }

    LaunchedEffect(miUbicacionActual) {
        if (miUbicacionActual != null && !zoomInicialHecho) {
            mapViewRef?.getMapboxMap()?.setCamera(
                CameraOptions.Builder().center(miUbicacionActual).zoom(17.0).build()
            )
            zoomInicialHecho = true
        }
    }

    LaunchedEffect(textoBusqueda) {
        if (textoBusqueda.length > 3 && mostrandoSugerencias && !modoDibujo) {
            delay(500)
            withContext(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val resultados = geocoder.getFromLocationName(textoBusqueda, 4)
                    withContext(Dispatchers.Main) { sugerencias = resultados ?: emptyList() }
                } catch (e: Exception) {}
            }
        } else {
            sugerencias = emptyList()
        }
    }

    LaunchedEffect(puntoClicado) {
        if (puntoClicado != null && modoDibujo) {
            puntosRuta = puntosRuta + puntoClicado!!
            puntoClicado = null
        }
    }

    LaunchedEffect(puntosRuta) {
        var dist = 0.0
        if (puntosRuta.size > 1) {
            for (i in 0 until puntosRuta.size - 1) {
                val resultados = FloatArray(1)
                android.location.Location.distanceBetween(
                    puntosRuta[i].latitude(), puntosRuta[i].longitude(),
                    puntosRuta[i+1].latitude(), puntosRuta[i+1].longitude(),
                    resultados
                )
                dist += (resultados[0] / 1000.0)
            }
        }
        distanciaTotal = dist

        circleManager?.deleteAll()
        polylineManager?.deleteAll()

        if (puntosRuta.isNotEmpty()) {
            val circleOptions = puntosRuta.map {
                CircleAnnotationOptions()
                    .withPoint(it)
                    .withCircleRadius(6.0)
                    .withCircleColor("#FC4C02")
            }
            circleManager?.create(circleOptions)
        }

        if (puntosRuta.size > 1) {
            val lineOptions = PolylineAnnotationOptions()
                .withGeometry(LineString.fromLngLats(puntosRuta))
                .withLineColor("#FC4C02")
                .withLineWidth(4.0)
            polylineManager?.create(lineOptions)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        AndroidView(
            factory = { ctx ->
                MapView(ctx).also { mapView ->
                    mapViewRef = mapView
                    mapView.getMapboxMap().loadStyleUri(estiloActual)
                    mapView.logo.updateSettings { enabled = false }
                    mapView.attribution.updateSettings { enabled = false }
                    mapView.scalebar.updateSettings { enabled = false }
                    mapView.location.updateSettings { enabled = true; pulsingEnabled = true }

                    val annotationApi = mapView.annotations
                    circleManager = annotationApi.createCircleAnnotationManager()
                    polylineManager = annotationApi.createPolylineAnnotationManager()

                    mapView.location.addOnIndicatorPositionChangedListener(object : OnIndicatorPositionChangedListener {
                        override fun onIndicatorPositionChanged(point: Point) {
                            miUbicacionActual = point
                        }
                    })

                    mapView.getMapboxMap().addOnMapClickListener { point ->
                        puntoClicado = point
                        true
                    }
                }
            },
            update = { mapView ->
                mapView.getMapboxMap().loadStyleUri(estiloActual)
                mapView.getMapboxMap().setCamera(CameraOptions.Builder().pitch(if (es3D) 45.0 else 0.0).build())
            },
            modifier = Modifier.fillMaxSize()
        )

        if (!modoDibujo) {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp, start = 16.dp, end = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF1E1E1E)).border(0.5.dp, Color.DarkGray, RoundedCornerShape(8.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Row(modifier = Modifier.fillMaxHeight().clickable { mostrarMenuDeportes = true }.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(deporteElegido.icono, contentDescription = null, tint = Color(0xFFFC4C02), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color(0xFFFC4C02), modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(expanded = mostrarMenuDeportes, onDismissRequest = { mostrarMenuDeportes = false }, modifier = Modifier.background(Color(0xFF1E1E1E))) {
                            listaDeportesMapa.forEach { deporte ->
                                DropdownMenuItem(
                                    text = { Text(deporte.nombre, color = Color.White) },
                                    onClick = { deporteElegido = deporte; mostrarMenuDeportes = false },
                                    leadingIcon = { Icon(deporte.icono, contentDescription = null, tint = Color(0xFFFC4C02)) }
                                )
                            }
                        }
                    }
                    Divider(modifier = Modifier.width(1.dp).height(24.dp), color = Color.DarkGray)
                    Spacer(modifier = Modifier.width(12.dp))
                    BasicTextField(
                        value = textoBusqueda,
                        onValueChange = { textoBusqueda = it; mostrandoSugerencias = true },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                mostrandoSugerencias = false
                                keyboardController?.hide()
                                if (textoBusqueda.isNotBlank()) {
                                    coroutineScope.launch(Dispatchers.IO) {
                                        try {
                                            val geocoder = Geocoder(context, Locale.getDefault())
                                            val direcciones = geocoder.getFromLocationName(textoBusqueda, 1)
                                            withContext(Dispatchers.Main) {
                                                if (!direcciones.isNullOrEmpty()) {
                                                    val pt = Point.fromLngLat(direcciones[0].longitude, direcciones[0].latitude)
                                                    mapViewRef?.getMapboxMap()?.flyTo(CameraOptions.Builder().center(pt).zoom(18.0).build())
                                                } else { Toast.makeText(context, "No se encontró", Toast.LENGTH_SHORT).show() }
                                            }
                                        } catch (e: Exception) {}
                                    }
                                }
                            }
                        ),
                        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                        modifier = Modifier.weight(1f).padding(end = 16.dp),
                        decorationBox = { innerTextField ->
                            if (textoBusqueda.isEmpty()) Text("Buscar ubicaciones", color = Color.Gray, fontSize = 16.sp)
                            innerTextField()
                        }
                    )
                }

                if (sugerencias.isNotEmpty() && mostrandoSugerencias) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Column {
                            sugerencias.forEach { direccion ->
                                val nombreLugar = direccion.getAddressLine(0) ?: ""
                                Text(
                                    text = nombreLugar, color = Color.White,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        textoBusqueda = nombreLugar; mostrandoSugerencias = false; keyboardController?.hide()
                                        val pt = Point.fromLngLat(direccion.longitude, direccion.latitude)
                                        mapViewRef?.getMapboxMap()?.flyTo(CameraOptions.Builder().center(pt).zoom(18.0).build())
                                    }.padding(16.dp)
                                )
                                Divider(color = Color.DarkGray, thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BotonFlotanteMapa(onClick = { estiloActual = if (estiloActual == Style.DARK) Style.SATELLITE_STREETS else Style.DARK }) { Icon(Icons.Default.Layers, contentDescription = null, tint = Color.White) }
                BotonFlotanteMapa(onClick = { es3D = !es3D }) { Text("3D", color = if (es3D) Color(0xFFFC4C02) else Color.White, fontWeight = FontWeight.Bold) }
                BotonFlotanteMapa(onClick = { miUbicacionActual?.let { pt -> mapViewRef?.getMapboxMap()?.flyTo(CameraOptions.Builder().center(pt).zoom(17.0).build()) } }) { Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color.White) }

                // BOTÓN DEL LÁPIZ: Activa el modo dibujo y oculta la barra
                BotonFlotanteMapa(onClick = {
                    modoDibujo = true
                    onModoDibujoChange(true) // Le decimos a la app: "¡Esconde el menú!"
                }) { Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White) }
            }
        }
        else {
            Box(modifier = Modifier.fillMaxWidth().padding(top = 32.dp), contentAlignment = Alignment.TopCenter) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFFFC4C02)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Text(
                        text = String.format("Distancia: %.2f km", distanciaTotal),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
                    .background(Color(0xFF1E1E1E).copy(alpha = 0.9f), RoundedCornerShape(24.dp))
                    .border(1.dp, Color.DarkGray, RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { if (puntosRuta.isNotEmpty()) puntosRuta = puntosRuta.dropLast(1) }) {
                    Icon(Icons.Default.Undo, tint = Color.White, contentDescription = "Deshacer")
                }

                IconButton(onClick = { puntosRuta = emptyList() }) {
                    Icon(Icons.Default.Delete, tint = Color.White, contentDescription = "Borrar todo")
                }

                // BOTÓN SALIR: Desactiva el modo dibujo, muestra la barra y limpia el mapa
                IconButton(onClick = {
                    modoDibujo = false
                    onModoDibujoChange(false) // Le decimos a la app: "¡Muestra el menú!"

                    // Limpieza total de la ruta
                    puntosRuta = emptyList()
                    circleManager?.deleteAll()
                    polylineManager?.deleteAll()
                }) {
                    Icon(Icons.Default.Close, tint = Color(0xFFFC4C02), contentDescription = "Salir", modifier = Modifier.size(32.dp))
                }
            }
        }
    }
}

@Composable
fun BotonFlotanteMapa(onClick: () -> Unit, contenido: @Composable () -> Unit) {
    Box(
        modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFF1E1E1E)).border(1.dp, Color.DarkGray, CircleShape).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { contenido() }
}