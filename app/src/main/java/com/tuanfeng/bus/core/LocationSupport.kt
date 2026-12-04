package com.tuanfeng.bus.core

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

/** 基于系统 LocationManager 的单次定位，避免引入额外 GMS 依赖。 */
object LocationHelper {

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun current(context: Context): Location? = withContext(Dispatchers.IO) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
        if (providers.isEmpty()) return@withContext null

        // 两分钟内缓存的位置可以直接使用，减少等待。
        val recent = providers
            .mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
            .filter { System.currentTimeMillis() - it.time <= 120_000L }
            .maxByOrNull { it.time }
        if (recent != null) return@withContext recent

        suspendCancellableCoroutine<Location?> { cont ->
            lateinit var cleanup: () -> Unit
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    if (cont.isActive) {
                        cleanup()
                        cont.resume(location)
                    }
                }

                @Deprecated("Deprecated by the Android framework")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

                override fun onProviderEnabled(provider: String) = Unit

                override fun onProviderDisabled(provider: String) = Unit
            }
            cleanup = {
                providers.forEach { provider -> runCatching { manager.removeUpdates(listener) } }
            }

            val handler = Handler(Looper.getMainLooper())
            val timeout = Runnable {
                if (cont.isActive) {
                    cleanup()
                    cont.resume(null)
                }
            }
            providers.forEach { provider ->
                runCatching { manager.requestLocationUpdates(provider, 0L, 0f, listener) }
            }
            handler.postDelayed(timeout, 12_000L)
            cont.invokeOnCancellation {
                handler.removeCallbacks(timeout)
                cleanup()
            }
        }
    }
}

/** Compose 侧统一的定位入口：负责权限申请、状态展示和结果分发。 */
class LocationController internal constructor(
    private val context: Context,
    private val scope: CoroutineScope,
    private val requestPermissions: (Array<String>, (Boolean) -> Unit) -> Unit,
) {
    var location by mutableStateOf<Location?>(null)
        private set
    var isLocating by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    val permissionGranted: Boolean get() = LocationHelper.hasPermission(context)

    fun requestLocation() {
        if (permissionGranted) {
            locate()
            return
        }
        message = "需要定位权限才能获取我的位置"
        requestPermissions(LOCATION_PERMISSIONS) { granted ->
            if (granted) {
                locate()
            } else {
                show("未获得定位权限，无法获取我的位置")
            }
        }
    }

    private fun locate() {
        scope.launch {
            isLocating = true
            show("正在获取我的位置…")
            val result = LocationHelper.current(context)
            isLocating = false
            location = result
            if (result == null) {
                show("定位失败，请检查系统定位开关")
            } else {
                show("已定位：%.5f, %.5f".format(result.latitude, result.longitude))
            }
        }
    }

    private fun show(text: String) {
        message = text
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    }
}

val LocalLocationController = compositionLocalOf<LocationController> {
    error("LocationController 未在 AppNavHost 中提供")
}

@Composable
fun rememberLocationController(): LocationController {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pending = remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        val callback = pending.value
        pending.value = null
        callback?.invoke(results.values.all { it })
    }
    return remember(context.applicationContext, scope, launcher) {
        LocationController(context.applicationContext, scope) { permissions, callback ->
            pending.value = callback
            launcher.launch(permissions)
        }
    }
}
