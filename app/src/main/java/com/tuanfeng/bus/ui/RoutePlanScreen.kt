@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.tuanfeng.bus.ui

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.tuanfeng.bus.core.LocalLocationController
import com.tuanfeng.bus.data.Repository
import com.tuanfeng.bus.data.TaxiInfo
import com.tuanfeng.bus.data.TravelPlan

@Composable
fun RoutePlanScreen(navController: NavHostController) {
    val location = LocalLocationController.current
    var start by remember { mutableStateOf("我的位置") }
    var startPoint by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var end by remember { mutableStateOf("") }
    var plans by remember { mutableStateOf<List<TravelPlan>>(emptyList()) }
    var taxi by remember { mutableStateOf(TaxiInfo("--", "--")) }
    var searched by remember { mutableStateOf(false) }
    val userLocation = location.location

    LaunchedEffect(userLocation) {
        if (userLocation != null) {
            startPoint = userLocation.latitude to userLocation.longitude
            start = "我的位置（%.4f, %.4f）".format(userLocation.latitude, userLocation.longitude)
        }
    }

    fun doSearch() {
        val target = end.ifBlank { "县政府" }
        end = target
        plans = Repository.plans()
        taxi = Repository.taxi(
            startPoint?.first ?: 30.643225,
            startPoint?.second ?: 114.872364,
            30.6482,
            114.8784,
        )
        searched = true
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("出行规划")
                    Text("公交优先，绿色出行", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "返回") }
            },
        )
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = start,
                    onValueChange = { start = it },
                    label = { Text("起点") },
                    leadingIcon = { Icon(Icons.Filled.LocationOn, null) },
                    trailingIcon = {
                        IconButton(onClick = { location.requestLocation() }) {
                            if (location.isLocating) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.MyLocation, "使用我的位置")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(32.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        IconButton(onClick = {
                            val temp = start
                            start = end
                            end = temp
                        }) { Icon(Icons.Filled.SwapVert, "交换", tint = MaterialTheme.colorScheme.primary) }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("交换起终点", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it },
                    label = { Text("终点") },
                    leadingIcon = { Icon(Icons.Filled.PinDrop, null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = { doSearch() }, modifier = Modifier.fillMaxWidth()) {
                    Text("开始规划")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 4.dp, 16.dp, 24.dp),
        ) {
            if (searched) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.DirectionsBus, null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("打车约 ¥${taxi.cost}", style = MaterialTheme.typography.titleMedium)
                                Text("全程 ${taxi.distance} km", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    SectionTitle(title = "推荐方案", subtitle = "共 ${plans.size} 套方案")
                }
                itemsIndexed(plans) { index, plan ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { navController.navigate("planDetail/$index") },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("方案 ${index + 1}", style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.width(12.dp))
                                Text("约 ${plan.duration} 分钟", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(12.dp))
                            plan.segments.forEach { seg ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RouteBadge(
                                        if (seg.type == "bus") seg.routeName else "步",
                                        size = 30,
                                        color = if (seg.type == "bus") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(seg.instruction, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text("${seg.duration}分钟", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text("想去哪里？", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(8.dp))
                            Text("输入起点和终点，我们会为您推荐公交与步行组合方案，并给出打车参考价。", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
