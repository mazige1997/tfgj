@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.tuanfeng.bus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tuanfeng.bus.data.Arrival
import com.tuanfeng.bus.data.Repository
import com.tuanfeng.bus.data.RouteDetail
import com.tuanfeng.bus.data.StopItem
import com.tuanfeng.bus.data.Store
import kotlinx.coroutines.delay

@Composable
fun RouteDetailScreen(
    navController: NavHostController,
    routeId: String,
    stopId: String,
    sequence: Int,
) {
    var detail by remember { mutableStateOf<RouteDetail?>(null) }
    var reversed by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf(stopId) }
    var selectedSeq by remember { mutableIntStateOf(sequence) }
    var arrivals by remember { mutableStateOf<List<Arrival>>(emptyList()) }
    var isFavorite by remember { mutableStateOf(Store.isFavorite(routeId)) }

    LaunchedEffect(routeId) {
        val loaded = Repository.routeDetail(routeId)
        detail = loaded
        if (loaded != null && selectedId.isBlank()) {
            val last = loaded.stops.lastOrNull()
            selectedId = last?.id.orEmpty()
            selectedSeq = loaded.stops.size
        }
    }

    LaunchedEffect(routeId, selectedSeq) {
        while (true) {
            arrivals = Repository.arrivals(routeId, selectedSeq, 3)
            delay(5_000)
        }
    }

    val currentDetail = detail
    val stops: List<Pair<StopItem, Int>> = if (currentDetail == null) {
        emptyList()
    } else if (reversed) {
        currentDetail.stops.reversed().mapIndexed { index, s -> s to currentDetail.stops.size - index }
    } else {
        currentDetail.stops.mapIndexed { index, s -> s to index + 1 }
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(currentDetail?.shortName ?: "线路详情")
                    Text(
                        currentDetail?.longName ?: "正在加载…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "返回") }
            },
            actions = {
                IconButton(onClick = {
                    val d = currentDetail
                    if (d != null) {
                        isFavorite = Store.toggleFavorite(routeId, d.shortName, d.longName)
                    }
                }) {
                    Icon(
                        if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                        "收藏",
                        tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = {
                    navController.navigate("map/$routeId/$selectedId/$selectedSeq")
                }) { Icon(Icons.Filled.Map, "地图") }
            },
        )

        if (currentDetail == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("正在加载线路…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 10.dp, 16.dp, 10.dp),
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RouteBadge(currentDetail.shortName, size = 52)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(currentDetail.longName, style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "运营时间 ${currentDetail.startTime} - ${currentDetail.endTime} · 票价 ¥${currentDetail.ticket}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = {
                                reversed = !reversed
                                val total = currentDetail.stops.size
                                selectedSeq = total + 1 - selectedSeq
                                selectedId = stops.firstOrNull { it.second == selectedSeq }?.first?.id.orEmpty()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Filled.SwapVert, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (reversed) "切换去程" else "切换返程")
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text("最近车辆", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Spacer(Modifier.height(12.dp))
                        val nearest = arrivals.firstOrNull()
                        if (nearest != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${nearest.stopsAway} 站", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Text("距 ${stops.find { it.first.id == selectedId }?.first?.name ?: "当前站"} 到站", style = MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(nearest.timeText, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Spacer(Modifier.height(4.dp))
                                    Text(nearest.distanceText, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(4.dp))
                                    Text(nearest.busNo, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            if (arrivals.size > 1) {
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    "后续：${arrivals.drop(1).joinToString("、") { "${it.stopsAway}站/${it.timeText}" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        } else {
                            Text("暂无实时车辆，请稍后再试", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                SectionTitle(title = "途经站点", subtitle = "点击站点查看实时到站")
            }

            itemsIndexed(stops) { index, (stop, seq) ->
                val selected = stop.id == selectedId
                val speed = Repository.speedColor(routeId, seq)
                val dotColor = when (speed) {
                    "red" -> MaterialTheme.colorScheme.error
                    "yellow" -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.secondary
                }
                val arrival = arrivals.firstOrNull { it.stopsAway == seq - (stops.find { it.first.id == selectedId }?.second ?: 1) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedId = stop.id
                            selectedSeq = seq
                        }
                        .background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else Color.Transparent,
                            MaterialTheme.shapes.medium,
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Column(
                        modifier = Modifier.width(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier
                                .size(if (selected) 16.dp else 12.dp)
                                .background(dotColor, CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        )
                        if (index != stops.lastIndex) {
                            Box(Modifier.width(2.dp).height(34.dp).background(MaterialTheme.colorScheme.outline))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
                        Text(
                            stop.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "第 $seq 站 · ${if (speed == "red") "缓行" else if (speed == "yellow") "较慢" else "畅通"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (arrival != null) {
                        Text(
                            "${arrival.stopsAway}站",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else if (selected) {
                        Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(12.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = { navController.navigate("carList/$routeId/$selectedId/$selectedSeq") },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Filled.DirectionsBus, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("车辆列表")
            }
            Button(
                onClick = { navController.navigate("map/$routeId/$selectedId/$selectedSeq") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Icon(Icons.Filled.Map, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("线路地图")
            }
        }
    }
}
