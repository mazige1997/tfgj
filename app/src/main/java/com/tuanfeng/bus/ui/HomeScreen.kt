@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.tuanfeng.bus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tuanfeng.bus.core.LocalLocationController
import com.tuanfeng.bus.data.Announcement
import com.tuanfeng.bus.data.Repository
import com.tuanfeng.bus.data.RouteItem
import com.tuanfeng.bus.data.Store

private const val DEFAULT_LNG = 114.872364
private const val DEFAULT_LAT = 30.643225

@Composable
fun HomeScreen(navController: NavHostController) {
    val location = LocalLocationController.current
    var nearby by remember { mutableStateOf<List<RouteItem>>(emptyList()) }
    var notices by remember { mutableStateOf<List<Announcement>>(emptyList()) }
    var favorites by remember { mutableStateOf(Store.favorites()) }
    val userLocation = location.location

    LaunchedEffect(userLocation) {
        nearby = Repository.nearby(
            userLocation?.longitude ?: DEFAULT_LNG,
            userLocation?.latitude ?: DEFAULT_LAT,
        )
    }
    LaunchedEffect(Unit) {
        notices = Repository.announcements()
        favorites = Store.favorites()
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("团风公交", style = MaterialTheme.typography.titleLarge)
                    Text("实时 · 精准 · 便捷", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            actions = {
                IconButton(onClick = { location.requestLocation() }) {
                    Icon(Icons.Filled.MyLocation, "我的位置")
                }
                IconButton(onClick = { navController.navigate("news") }) {
                    Icon(Icons.Filled.Article, "公交资讯")
                }
                IconButton(onClick = { navController.navigate("stationMap") }) {
                    Icon(Icons.Filled.Map, "站点地图")
                }
                IconButton(onClick = { navController.navigate("search") }) {
                    Icon(Icons.Filled.Search, "搜索")
                }
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
        ) {
            item {
                if (!Repository.nativeReady) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    ) {
                        Text(
                            "Rust 核心库未加载，请先执行 cargo-ndk 构建。",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                HeroCard(
                    title = "出行从这里开始",
                    subtitle = if (location.isLocating) {
                        "正在定位我的位置…"
                    } else {
                        "附近 ${nearby.size} 条线路 · 实时到站随时查"
                    },
                    chips = listOf("团风县", "实时公交", "绿色出行"),
                ) {
                    Button(
                        onClick = { navController.navigate("search") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = MaterialTheme.colorScheme.primary,
                        ),
                    ) { Text("查线路") }
                    Button(
                        onClick = { navController.navigate("plan") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White,
                        ),
                    ) { Text("规划出行") }
                }
            }

            if (notices.isNotEmpty()) {
                item {
                    SectionTitle(title = "公告资讯", subtitle = "最新运营动态", actionText = "更多") {
                        navController.navigate("news")
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        notices.forEachIndexed { index, notice ->
                            Card(
                                modifier = Modifier
                                    .width(260.dp)
                                    .clickable { navController.navigate("notice/$index") },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Notifications,
                                            null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(notice.date, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        notice.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 2,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }

            item {
                SectionTitle(title = "附近站点", subtitle = "按距离由近到远", actionText = "实时公交") {
                    navController.navigate("realtime")
                }
            }
            val groups = nearby.groupBy { it.stopName }.values.take(3)
            items(groups, key = { it.first().stopId }) { group ->
                val nearest = group.first()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .clickable {
                            navController.navigate("route/${nearest.routeId}/${nearest.stopId}/${nearest.sequence}")
                        },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.DirectionsBus, null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(nearest.stopName, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "距您 ${nearest.distance.toInt()} 米 · ${group.size} 条线路经过",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                group.take(4).forEach { route ->
                                    RouteBadge(route.shortName, size = 30)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
                SectionTitle(title = "我的收藏", subtitle = "常用线路一键直达", actionText = "全部") {
                    navController.navigate("favorites")
                }
                if (favorites.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Text(
                            "还没有收藏线路，进入线路详情点击星标即可收藏。",
                            modifier = Modifier.padding(18.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    favorites.take(3).forEach { fav ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 5.dp)
                                .clickable {
                                    navController.navigate("route/${fav.routeId}/1/1")
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                RouteBadge(fav.shortName)
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(fav.longName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text("点击查看详情", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
