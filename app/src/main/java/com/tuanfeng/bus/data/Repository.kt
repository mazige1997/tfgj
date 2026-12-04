package com.tuanfeng.bus.data

import com.tuanfeng.bus.core.NativeBridge
import org.json.JSONArray

private fun parseRouteArray(raw: String): List<RouteItem> = jsonArray(raw).let { arr ->
    (0 until arr.length()).map { i -> RouteItem.from(arr.getJSONObject(i)) }
}

/** 统一数据入口：所有计算均来自 Rust 核心库。 */
object Repository {

    val nativeReady: Boolean get() = NativeBridge.isLoaded

    fun version(): String = if (NativeBridge.isLoaded) NativeBridge.version() else "Rust 核心未加载"

    fun nearby(lng: Double, lat: Double): List<RouteItem> =
        if (NativeBridge.isLoaded) parseRouteArray(NativeBridge.nearby(lng, lat)) else emptyList()

    fun routeList(keyword: String): List<RouteItem> =
        if (NativeBridge.isLoaded) parseRouteArray(NativeBridge.routeList(keyword)) else emptyList()

    fun stopList(keyword: String): List<RouteItem> =
        if (NativeBridge.isLoaded) parseRouteArray(NativeBridge.stopList(keyword)) else emptyList()

    fun routeListByStop(station: String): List<RouteItem> =
        if (NativeBridge.isLoaded) parseRouteArray(NativeBridge.routeListByStop(station)) else emptyList()

    fun routeDetail(routeId: String): RouteDetail? =
        if (NativeBridge.isLoaded) RouteDetail.from(NativeBridge.routeDetail(routeId)) else null

    fun buses(routeId: String): List<String> = if (NativeBridge.isLoaded) {
        jsonArray(NativeBridge.buses(routeId)).let { arr ->
            (0 until arr.length()).map { i -> arr.optString(i, "") }
        }
    } else emptyList()

    fun arrivals(routeId: String, sequence: Int, topN: Int = 2): List<Arrival> {
        if (!NativeBridge.isLoaded) return emptyList()
        val buses = NativeBridge.buses(routeId)
        return jsonArray(NativeBridge.arrivals(routeId, sequence, buses, topN)).let { arr ->
            (0 until arr.length()).map { i -> Arrival.from(arr.getJSONObject(i)) }
        }
    }

    fun mapData(routeId: String): MapData = if (NativeBridge.isLoaded) {
        MapData.from(NativeBridge.mapMarkers(routeId, NativeBridge.buses(routeId)))
    } else MapData(emptyList(), emptyList())

    fun disStopCount(routeId: String, sequence: Int): Int =
        if (NativeBridge.isLoaded) NativeBridge.disStopCount(sequence, NativeBridge.buses(routeId)) else 0

    fun speedColor(routeId: String, sequence: Int): String =
        if (NativeBridge.isLoaded) NativeBridge.speedColor(routeId, sequence) else "green"

    fun announcements(): List<Announcement> = if (NativeBridge.isLoaded) {
        jsonArray(NativeBridge.announcements()).let { arr ->
            (0 until arr.length()).map { i -> Announcement.from(arr.getJSONObject(i)) }
        }
    } else emptyList()

    fun news(page: Int, row: Int): List<NewsItem> = if (NativeBridge.isLoaded) {
        jsonArray(NativeBridge.news(page, row)).let { arr ->
            (0 until arr.length()).map { i -> NewsItem.from(arr.getJSONObject(i)) }
        }
    } else emptyList()

    fun plans(): List<TravelPlan> =
        if (NativeBridge.isLoaded) TravelPlan.from(NativeBridge.plan()) else emptyList()

    fun taxi(startLat: Double, startLng: Double, endLat: Double, endLng: Double): TaxiInfo =
        if (NativeBridge.isLoaded) {
            TaxiInfo.from(NativeBridge.taxiInfo(startLat, startLng, endLat, endLng))
        } else TaxiInfo("--", "--")

    fun haversine(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double =
        if (NativeBridge.isLoaded) NativeBridge.haversine(lat1, lng1, lat2, lng2) else 0.0

    fun md5(value: String): String = if (NativeBridge.isLoaded) NativeBridge.md5(value) else ""
}
