@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.tuanfeng.bus.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tuanfeng.bus.core.LocalLocationController
import com.tuanfeng.bus.core.rememberLocationController

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "首页", Icons.Filled.Home),
    Tab("realtime", "实时", Icons.Filled.DirectionsBus),
    Tab("plan", "规划", Icons.Filled.Route),
    Tab("user", "我的", Icons.Filled.Person),
)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val locationController = rememberLocationController()
    CompositionLocalProvider(LocalLocationController provides locationController) {
        NavHost(navController = navController, startDestination = "home") {
        composable("home") { MainScaffold(navController, "home") { HomeScreen(navController) } }
        composable("realtime") { MainScaffold(navController, "realtime") { RealtimeScreen(navController) } }
        composable("plan") { MainScaffold(navController, "plan") { RoutePlanScreen(navController) } }
        composable("user") { MainScaffold(navController, "user") { UserScreen(navController) } }

        composable("search") { SearchScreen(navController) }
        composable("favorites") { FavoritesScreen(navController) }
        composable("history") { HistoryScreen(navController) }
        composable("news") { NewsScreen(navController) }
        composable("about") { AboutScreen(navController) }
        composable("stationMap") { StationMapScreen(navController) }
        composable("notice/{index}") { entry ->
            NoticeScreen(navController, entry.arguments?.getString("index")?.toIntOrNull() ?: 0)
        }
        composable("lineList/{station}") { entry ->
            LineListScreen(navController, entry.arguments?.getString("station").orEmpty())
        }
        composable("planDetail/{index}") { entry ->
            PlanDetailScreen(navController, entry.arguments?.getString("index")?.toIntOrNull() ?: 0)
        }
        composable(
            "route/{routeId}/{stopId}/{sequence}",
            arguments = listOf(
                navArgument("routeId") { type = NavType.StringType },
                navArgument("stopId") { type = NavType.StringType },
                navArgument("sequence") { type = NavType.IntType },
            ),
        ) { entry ->
            RouteDetailScreen(
                navController = navController,
                routeId = entry.arguments?.getString("routeId").orEmpty(),
                stopId = entry.arguments?.getString("stopId").orEmpty(),
                sequence = entry.arguments?.getInt("sequence") ?: 1,
            )
        }
        composable(
            "carList/{routeId}/{stopId}/{sequence}",
            arguments = listOf(
                navArgument("routeId") { type = NavType.StringType },
                navArgument("stopId") { type = NavType.StringType },
                navArgument("sequence") { type = NavType.IntType },
            ),
        ) { entry ->
            CarListScreen(
                navController = navController,
                routeId = entry.arguments?.getString("routeId").orEmpty(),
                stopId = entry.arguments?.getString("stopId").orEmpty(),
                sequence = entry.arguments?.getInt("sequence") ?: 1,
            )
        }
        composable(
            "map/{routeId}/{stopId}/{sequence}",
            arguments = listOf(
                navArgument("routeId") { type = NavType.StringType },
                navArgument("stopId") { type = NavType.StringType },
                navArgument("sequence") { type = NavType.IntType },
            ),
        ) { entry ->
            MapScreen(
                navController = navController,
                routeId = entry.arguments?.getString("routeId").orEmpty(),
                stopId = entry.arguments?.getString("stopId").orEmpty(),
                sequence = entry.arguments?.getInt("sequence") ?: 1,
            )
        }
        }
    }
}

@Composable
private fun MainScaffold(
    navController: NavHostController,
    current: String,
    content: @Composable () -> Unit,
) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
            ) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            if (currentRoute != tab.route) {
                                navController.navigate(tab.route) {
                                    popUpTo("home") { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) { content() }
    }
}
