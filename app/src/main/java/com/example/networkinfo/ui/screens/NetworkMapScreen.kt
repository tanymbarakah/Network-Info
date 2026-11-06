package com.example.networkinfo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import com.example.networkinfo.ui.theme.*
import com.example.networkinfo.viewmodel.CellularViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.Locale

@Composable
fun NetworkMapScreen(viewModel: CellularViewModel) {
    val context = LocalContext.current
    val location by viewModel.locationInfo.collectAsState()
    val tower by viewModel.towerAnalysis.collectAsState()

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var hasCenteredInitial by remember { mutableStateOf(false) }

    remember {
        try {
            val prefs = context.getSharedPreferences("osmdroid", 0)
            Configuration.getInstance().load(context, prefs)
            Configuration.getInstance().userAgentValue = context.packageName
        } catch (e: Exception) {
            e.printStackTrace()
        }
        true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TelecomDarkBackground)
    ) {
        // Map fills the entire background
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    minZoomLevel = 4.0
                    maxZoomLevel = 20.0
                    controller.setZoom(16.0)
                    setUseDataConnection(true)
                    mapViewRef = this
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { mapView ->
                mapViewRef = mapView
                if (location.hasFix && location.latitude != 0.0 && location.longitude != 0.0) {
                    val geoPoint = GeoPoint(location.latitude, location.longitude)

                    if (!hasCenteredInitial) {
                        mapView.controller.setCenter(geoPoint)
                        hasCenteredInitial = true
                    }

                    mapView.overlays.clear()
                    val marker = Marker(mapView).apply {
                        position = geoPoint
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        title = "Device Location (Accuracy: ${location.accuracy}m)"
                    }
                    mapView.overlays.add(marker)

                    if (tower.estimatedLatitude != 0.0 && tower.estimatedLongitude != 0.0) {
                        val towerPoint = GeoPoint(tower.estimatedLatitude, tower.estimatedLongitude)
                        val towerMarker = Marker(mapView).apply {
                            position = towerPoint
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            title = "Estimated Tower"
                        }
                        mapView.overlays.add(towerMarker)
                    }

                    mapView.invalidate()
                }
            }
        )

        // Subtle dark gradient overlay over the upper portion of the map
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.75f),
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
                .zIndex(2f)
        )

        // Rounded Glassmorphism Network Map Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .zIndex(2f)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                color = TelecomSurface.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                tonalElevation = 8.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "NETWORK MAP",
                            color = TelecomPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = if (location.hasFix) "Lat: ${String.format(Locale.US, "%.4f", location.latitude)}, Lon: ${String.format(Locale.US, "%.4f", location.longitude)}" else "Acquiring GPS Fix...",
                            color = TelecomTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Dedicated My Location Floating Action Button
        FloatingActionButton(
            onClick = {
                if (location.hasFix && location.latitude != 0.0 && location.longitude != 0.0) {
                    mapViewRef?.controller?.animateTo(GeoPoint(location.latitude, location.longitude))
                    mapViewRef?.controller?.setZoom(16.0)
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .zIndex(2f),
            containerColor = TelecomPrimary,
            contentColor = TelecomDarkBackground
        ) {
            Icon(Icons.Default.MyLocation, contentDescription = "My Location")
        }
    }
}
