@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.tuanfeng.bus.ui

import android.location.Location
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tuanfeng.bus.core.LocalLocationController
import com.tuanfeng.bus.data.GeoPoint
import com.tuanfeng.bus.data.MapData
import com.tuanfeng.bus.data.Repository
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min

@Composable
fun MapScreen(
    navController: NavHostController,
    routeId: String,
    stopId: String,
    sequence: Int,
) {
    var mapData by remember { mutableStateOf(MapData(emptyList(), emptyList())) }
    val detail = remember(routeId) { Repository.routeDetail(routeId) }
    val location = LocalLocationController.current
    val userLocation = location.location

    LaunchedEffect(routeId) {
        while (true) {
            mapData = Repository.mapData(routeId)
            delay(5_000)
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("线路地图")
                    Text(detail?.longName ?: "实时轨迹", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "返回") }
            },
            actions = {
                IconButton(onClick = { location.requestLocation() }) {
                    Icon(Icons.Filled.MyLocation, "我的位置")
                }
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 10.dp, 16.dp, 24.dp),
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        RouteCanvas(mapData, userLocation)
                    }
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        LegendDot(MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text("站点", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.width(18.dp))
                        LegendDot(MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(6.dp))
                        Text("实时车辆", style = MaterialTheme.typography.bodySmall)
                        if (userLocation != null) {
                            Spacer(Modifier.width(18.dp))
                            LegendDot(MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(6.dp))
                            Text("我的位置", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                SectionTitle(title = "站点顺序", subtitle = "共 ${detail?.stops?.size ?: 0} 站")
            }
            items(detail?.stops.orEmpty()) { stop ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(stop.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (stop.id == stopId) {
                            Text("当前站", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color) {
    Box(Modifier.size(12.dp).background(color, RoundedCornerShape(50)))
}

@Composable
private fun RouteCanvas(data: MapData, userLocation: Location?) {
    val lineColor = MaterialTheme.colorScheme.primary
    val stopColor = MaterialTheme.colorScheme.primary
    val busColor = MaterialTheme.colorScheme.tertiary
    val meColor = MaterialTheme.colorScheme.error
    Canvas(modifier = Modifier.fillMaxSize()) {
        val points = data.polyline + data.markers.map { GeoPoint(it.lat, it.lng) } +
            listOfNotNull(userLocation?.let { GeoPoint(it.latitude, it.longitude) })
        if (points.isEmpty()) return@Canvas
        val pad = 36f
        val minLng = points.minOf { it.lng }
        val maxLng = points.maxOf { it.lng }
        val minLat = points.minOf { it.lat }
        val maxLat = points.maxOf { it.lat }
        val lngSpan = max(maxLng - minLng, 0.0001)
        val latSpan = max(maxLat - minLat, 0.0001)
        val w = size.width - pad * 2
        val h = size.height - pad * 2

        fun offset(lat: Double, lng: Double) = Offset(
            x = pad + ((lng - minLng) / lngSpan * w).toFloat(),
            y = pad + ((maxLat - lat) / latSpan * h).toFloat(),
        )

        if (data.polyline.size > 1) {
            val path = Path().apply {
                data.polyline.forEachIndexed { i, p ->
                    val o = offset(p.lat, p.lng)
                    if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
                }
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
        data.markers.forEach { marker ->
            val o = offset(marker.lat, marker.lng)
            if (marker.type == "bus") {
                drawCircle(color = busColor, radius = 11.dp.toPx(), center = o)
                drawCircle(color = Color.White, radius = 4.dp.toPx(), center = o)
            } else {
                drawCircle(color = Color.White, radius = 8.dp.toPx(), center = o)
                drawCircle(color = stopColor, radius = 6.dp.toPx(), center = o)
            }
        }
        if (userLocation != null) {
            val o = offset(userLocation.latitude, userLocation.longitude)
            drawCircle(color = Color.White, radius = 11.dp.toPx(), center = o)
            drawCircle(color = meColor, radius = 7.dp.toPx(), center = o)
        }
    }
}
