@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.tuanfeng.bus.ui

import android.location.Location
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tuanfeng.bus.core.LocalLocationController
import com.tuanfeng.bus.data.GeoPoint
import com.tuanfeng.bus.data.Repository
import com.tuanfeng.bus.data.RouteItem
import com.tuanfeng.bus.data.Store
import kotlin.math.max

@Composable
fun UserScreen(navController: NavHostController) {
    val location = LocalLocationController.current
    var favCount by remember { mutableIntStateOf(Store.favorites().size) }
    var historyCount by remember { mutableIntStateOf(Store.history().size) }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("个人中心") })
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 10.dp, 16.dp, 24.dp),
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(64.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(34.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("团风乘客", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(4.dp))
                            Text("让每一次出行都更从容", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row {
                    StatCard("收藏线路", favCount.toString(), Modifier.weight(1f))
                    Spacer(Modifier.width(12.dp))
                    StatCard("浏览历史", historyCount.toString(), Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                SectionTitle(title = "常用功能")
            }
            item {
                SettingsItem(
                    Icons.Filled.MyLocation,
                    "我的位置",
                    if (location.permissionGranted) "已授权 · 点击更新位置" else "点击申请定位权限",
                ) { location.requestLocation() }
                SettingsItem(Icons.Filled.Favorite, "我的收藏", "$favCount 条") { navController.navigate("favorites") }
                SettingsItem(Icons.Filled.History, "浏览历史", "$historyCount 条") { navController.navigate("history") }
                SettingsItem(Icons.Filled.Map, "站点地图", "查看附近站点") { navController.navigate("stationMap") }
                SettingsItem(Icons.Filled.Article, "公交资讯", "运营动态") { navController.navigate("news") }
                SettingsItem(Icons.Filled.Info, "关于我们", Repository.version()) { navController.navigate("about") }
                SettingsItem(Icons.Filled.Delete, "清除历史", "", tint = MaterialTheme.colorScheme.error) {
                    Store.clearHistory()
                    historyCount = 0
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun FavoritesScreen(navController: NavHostController) {
    var favorites by remember { mutableStateOf(Store.favorites()) }
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("我的收藏") },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "返回") }
            },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 10.dp, 16.dp, 24.dp),
        ) {
            items(favorites, key = { it.routeId }) { fav ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        RouteBadge(fav.shortName, modifier = Modifier.clickable {
                            navController.navigate("route/${fav.routeId}/1/1")
                        })
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f).clickable {
                            navController.navigate("route/${fav.routeId}/1/1")
                        }) {
                            Text(fav.longName, style = MaterialTheme.typography.titleMedium)
                            Text("点击查看实时到站", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            Store.toggleFavorite(fav.routeId, fav.shortName, fav.longName, fav.tRouteId)
                            favorites = Store.favorites()
                        }) { Icon(Icons.Filled.Delete, "取消收藏", tint = MaterialTheme.colorScheme.error) }
                    }
                }
            }
            if (favorites.isEmpty()) {
                item { EmptyHint("暂无收藏线路") }
            }
        }
    }
}

@Composable
fun HistoryScreen(navController: NavHostController) {
    var history by remember { mutableStateOf(Store.history()) }
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("浏览历史") },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "返回") }
            },
            actions = {
                IconButton(onClick = {
                    Store.clearHistory()
                    history = emptyList()
                }) { Icon(Icons.Filled.Delete, "清空") }
            },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 10.dp, 16.dp, 24.dp),
        ) {
            items(history, key = { it.routeId }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable {
                        navController.navigate("route/${item.routeId}/${item.stopId}/${item.sequence}")
                    },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        RouteBadge(item.shortName, size = 38)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.longName, style = MaterialTheme.typography.titleMedium)
                            Text("${item.stopName} · 第 ${item.sequence} 站", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            if (history.isEmpty()) {
                item { EmptyHint("暂无浏览历史") }
            }
        }
    }
}

@Composable
fun LineListScreen(navController: NavHostController, station: String) {
    val routes = remember(station) { Repository.routeListByStop(station) }
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("$station · 经过线路") },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "返回") }
            },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 10.dp, 16.dp, 24.dp),
        ) {
            items(routes, key = { it.routeId }) { route ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable {
                        navController.navigate("route/${route.routeId}/${route.stopId}/${route.sequence}")
                    },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        RouteBadge(route.shortName)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(route.longName, style = MaterialTheme.typography.titleMedium)
                            Text("第 ${route.sequence} 站 · 票价 ¥${route.ticket}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            if (routes.isEmpty()) {
                item { EmptyHint("暂无线路经过该站点") }
            }
        }
    }
}

@Composable
fun StationMapScreen(navController: NavHostController) {
    val stops = remember { Repository.stopList("") }
    val location = LocalLocationController.current
    val userLocation = location.location
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("站点地图") },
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
                        Modifier.fillMaxWidth().height(280.dp).padding(12.dp).clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        StationCanvas(stops, userLocation)
                    }
                }
                Spacer(Modifier.height(12.dp))
                SectionTitle(title = "全部站点", subtitle = "共 ${stops.size} 个")
            }
            items(stops, key = { it.stopId }) { stop ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
                        navController.navigate("lineList/${stop.stopName}")
                    },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(stop.stopName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text("查看线路", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun StationCanvas(stops: List<RouteItem>, userLocation: Location?) {
    val dotColor = MaterialTheme.colorScheme.primary
    val meColor = MaterialTheme.colorScheme.error
    Canvas(Modifier.fillMaxSize()) {
        val stopPoints = stops.map { GeoPoint(it.lat, it.lng) }
        val allPoints = stopPoints + listOfNotNull(userLocation?.let { GeoPoint(it.latitude, it.longitude) })
        if (allPoints.isEmpty()) return@Canvas
        val pad = 36f
        val minLng = allPoints.minOf { it.lng }
        val maxLng = allPoints.maxOf { it.lng }
        val minLat = allPoints.minOf { it.lat }
        val maxLat = allPoints.maxOf { it.lat }
        val lngSpan = max(maxLng - minLng, 0.0001)
        val latSpan = max(maxLat - minLat, 0.0001)
        val w = size.width - pad * 2
        val h = size.height - pad * 2
        fun offset(p: GeoPoint) = Offset(
            x = pad + ((p.lng - minLng) / lngSpan * w).toFloat(),
            y = pad + ((maxLat - p.lat) / latSpan * h).toFloat(),
        )
        stopPoints.forEachIndexed { i, p ->
            val o = offset(p)
            if (i > 0) {
                drawLine(
                    color = dotColor.copy(alpha = 0.25f),
                    start = offset(stopPoints[i - 1]),
                    end = o,
                    strokeWidth = 2.dp.toPx(),
                )
            }
            drawCircle(Color.White, 8.dp.toPx(), o)
            drawCircle(dotColor, 6.dp.toPx(), o)
        }
        if (userLocation != null) {
            val o = offset(GeoPoint(userLocation.latitude, userLocation.longitude))
            drawCircle(Color.White, 11.dp.toPx(), o)
            drawCircle(meColor, 7.dp.toPx(), o)
        }
    }
}
