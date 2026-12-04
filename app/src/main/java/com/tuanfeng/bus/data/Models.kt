package com.tuanfeng.bus.data

import org.json.JSONArray
import org.json.JSONObject

private fun JSONObject.s(key: String): String = optString(key, "")
private fun JSONObject.i(key: String): Int = s(key).toIntOrNull() ?: 0
private fun JSONObject.d(key: String): Double = s(key).toDoubleOrNull() ?: 0.0

fun jsonArray(raw: String): JSONArray = try {
    JSONArray(raw)
} catch (t: Throwable) {
    JSONArray()
}

fun jsonObject(raw: String): JSONObject = try {
    JSONObject(raw)
} catch (t: Throwable) {
    JSONObject()
}

data class RouteItem(
    val routeId: String,
    val shortName: String,
    val longName: String,
    val endStop: String,
    val parentId: String,
    val stopId: String,
    val stopName: String,
    val sequence: Int,
    val ticket: String,
    val tRouteId: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val distance: Double = 0.0,
) {
    companion object {
        fun from(o: JSONObject) = RouteItem(
            routeId = o.s("route_id"),
            shortName = o.s("route_short_name"),
            longName = o.s("route_long_name"),
            endStop = o.s("end_stop"),
            parentId = o.s("parent_id"),
            stopId = o.s("stop_id"),
            stopName = o.s("stop_short_name"),
            sequence = o.i("sequence"),
            ticket = o.s("ticket"),
            tRouteId = o.s("tRoute_id"),
            lat = o.d("stop_latitude"),
            lng = o.d("stop_longitude"),
            distance = o.d("distance"),
        )
    }
}

data class StopItem(
    val id: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    val sequence: Int,
)

data class GeoPoint(val lat: Double, val lng: Double)

data class RouteDetail(
    val routeId: String,
    val shortName: String,
    val longName: String,
    val endStop: String,
    val ticket: String,
    val stops: List<StopItem>,
    val paths: List<GeoPoint>,
    val startTime: String,
    val endTime: String,
) {
    companion object {
        fun from(raw: String): RouteDetail? {
            val o = jsonObject(raw)
            if (o.length() == 0) return null
            val route = o.optJSONObject("route") ?: JSONObject()
            val stops = jsonArray(o.optJSONArray("stops")?.toString() ?: "[]").let { arr ->
                (0 until arr.length()).map { i ->
                    val s = arr.getJSONObject(i)
                    StopItem(
                        id = s.s("stop_id"),
                        name = s.s("stop_short_name"),
                        lat = s.d("stop_latitude"),
                        lng = s.d("stop_longitude"),
                        sequence = s.i("sequence"),
                    )
                }
            }
            val paths = jsonArray(o.optJSONArray("routePaths")?.toString() ?: "[]").let { arr ->
                (0 until arr.length()).map { i ->
                    val p = arr.getJSONObject(i)
                    GeoPoint(p.d("latitude"), p.d("longitude"))
                }
            }
            val schedule = o.optJSONArray("schedules")?.optJSONObject(0) ?: JSONObject()
            return RouteDetail(
                routeId = route.s("route_id"),
                shortName = route.s("short_name"),
                longName = route.s("long_name"),
                endStop = route.s("end_stop"),
                ticket = route.s("ticket"),
                stops = stops,
                paths = paths,
                startTime = schedule.s("start_time"),
                endTime = schedule.s("end_time"),
            )
        }
    }
}

data class Arrival(
    val busNo: String,
    val busId: String,
    val stopsAway: Int,
    val timeText: String,
    val distanceText: String,
) {
    companion object {
        fun from(o: JSONObject) = Arrival(
            busNo = o.s("busNo"),
            busId = o.s("busId"),
            stopsAway = o.i("stopsAway"),
            timeText = o.s("timeText"),
            distanceText = o.s("distanceText"),
        )
    }
}

data class Announcement(val title: String, val date: String, val content: String) {
    companion object {
        fun from(o: JSONObject) = Announcement(o.s("title"), o.s("createDate"), o.s("content"))
    }
}

data class NewsItem(val id: String, val title: String, val date: String, val summary: String) {
    companion object {
        fun from(o: JSONObject) = NewsItem(o.s("id"), o.s("title"), o.s("createDate"), o.s("summary"))
    }
}

data class Segment(
    val type: String,
    val distance: String,
    val duration: String,
    val instruction: String,
    val routeName: String = "",
    val routeId: String = "",
) {
    companion object {
        fun from(o: JSONObject) = Segment(
            type = o.s("type"),
            distance = o.s("distance"),
            duration = o.s("duration"),
            instruction = o.s("instruction"),
            routeName = o.s("routeName"),
            routeId = o.s("routeId"),
        )
    }
}

data class TravelPlan(
    val routeIds: String,
    val duration: String,
    val segments: List<Segment>,
) {
    companion object {
        fun from(raw: String): List<TravelPlan> = jsonArray(raw).let { arr ->
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val segs = jsonArray(o.optJSONArray("segments")?.toString() ?: "[]").let { sa ->
                    (0 until sa.length()).map { j -> Segment.from(sa.getJSONObject(j)) }
                }
                TravelPlan(o.s("routeIds"), o.s("duration"), segs)
            }
        }
    }
}

data class Marker(
    val id: String,
    val lat: Double,
    val lng: Double,
    val title: String,
    val type: String,
)

data class MapData(val markers: List<Marker>, val polyline: List<GeoPoint>) {
    companion object {
        fun from(raw: String): MapData {
            val o = jsonObject(raw)
            val markers = jsonArray(o.optJSONArray("markers")?.toString() ?: "[]").let { arr ->
                (0 until arr.length()).map { i ->
                    val m = arr.getJSONObject(i)
                    Marker(
                        id = m.opt("id")?.toString() ?: "",
                        lat = m.d("latitude"),
                        lng = m.d("longitude"),
                        title = m.s("title"),
                        type = m.s("type"),
                    )
                }
            }
            val polyline = jsonArray(o.optJSONArray("polyline")?.toString() ?: "[]").let { arr ->
                (0 until arr.length()).map { i ->
                    val p = arr.getJSONObject(i)
                    GeoPoint(p.d("latitude"), p.d("longitude"))
                }
            }
            return MapData(markers, polyline)
        }
    }
}

data class TaxiInfo(val cost: String, val distance: String) {
    companion object {
        fun from(raw: String): TaxiInfo {
            val o = jsonObject(raw)
            return TaxiInfo(o.s("taxi_cost"), o.s("distance"))
        }
    }
}
