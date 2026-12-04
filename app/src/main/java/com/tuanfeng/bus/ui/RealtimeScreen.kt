@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.tuanfeng.bus.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tuanfeng.bus.data.Arrival
import com.tuanfeng.bus.data.Repository
import com.tuanfeng.bus.data.RouteItem
import com.tuanfeng.bus.data.Store
import kotlinx.coroutines.delay

private const val DEFAULT_LNG = 114.872364
private const val DEFAULT_LAT = 30.643225

@Composable
fun RealtimeScreen(navController: NavHostController) {
    var all by remember { mutableStateOf<List<RouteItem>>(emptyList()) }
    var refreshing by remember { mutableStateOf(true) }
    var direction by remember { mutableStateOf(mapOf<String, Int>()) }
    var arrivals by remember { mutableStateOf<Map<String, List<Arrival>>>(emptyMap()) }

    LaunchedEffect(Unit) {
        while (true) {
            refreshing = true
            val fresh = Repository.nearby(DEFAULT_LNG, DEFAULT_LAT)
            all = fresh
            val grouped = fresh.groupBy { it.parentId }.values.map { it.first() }
            arrivals = grouped.associate { route ->
                route.routeId to Repository.arrivals(route.routeId, route.sequence, 1)
            }
            refreshing = false
            delay(10_000)
        }
    }

    val shown = all.groupBy { it.parentId }.values.map { group ->
        val idx = direction[group.first().parentId] ?: 0
        group[idx % group.size]
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("实时公交")
                    Text("每 10 秒自动刷新", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            actions = {
                IconButton(onClick = { navController.navigate("search") }) {
                    Icon(Icons.Filled.Search, "搜索")
                }
            },
        )
        if (refreshing) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 12.dp, 16.dp, 24.dp),
        ) {
            items(shown, key = { it.parentId + it.routeId }) { route ->
                val arrival = arrivals[route.routeId]?.firstOrNull()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable {
                            Store.addHistory(route)
                            navController.navigate("route/${route.routeId}/${route.stopId}/${route.sequence}")
                        },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RouteBadge(route.shortName)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(route.longName, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    "${route.stopName} · 距您 ${route.distance.toInt()} 米",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = {
                                val groupSize = all.count { it.parentId == route.parentId }
                                direction = direction + (route.parentId to ((direction[route.parentId] ?: 0) + 1) % groupSize.coerceAtLeast(1))
                            }) {
                                Icon(Icons.Filled.SwapHoriz, "切换方向", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InfoChip(
                                text = when (route.scheduleIntervalText()) {
                                    "l3" -> "约 3 分钟一班"
                                    else -> "实时运营中"
                                },
                            )
                            Spacer(Modifier.width(8.dp))
                            if (arrival != null) {
                                Text(
                                    "最近车辆 ${arrival.stopsAway} 站 · ${arrival.timeText}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            } else {
                                Text("暂无实时车辆", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.SwapHoriz,
                                null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "终点：${route.endStop} · 票价 ¥${route.ticket}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun RouteItem.scheduleIntervalText(): String = "l3"
