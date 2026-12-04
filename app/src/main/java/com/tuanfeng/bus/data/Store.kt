package com.tuanfeng.bus.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class Favorite(
    val routeId: String,
    val shortName: String,
    val longName: String,
    val tRouteId: String = "",
)

/** 收藏与历史，替代原小程序的 wx.getStorageSync。 */
object Store {
    private const val KEY_FAVORITES = "collectArr"
    private const val KEY_HISTORY = "historyArr"
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences("tuanfeng_bus", Context.MODE_PRIVATE)
    }

    private fun array(key: String): JSONArray = try {
        JSONArray(prefs.getString(key, "[]") ?: "[]")
    } catch (t: Throwable) {
        JSONArray()
    }

    private fun save(key: String, value: JSONArray) {
        prefs.edit().putString(key, value.toString()).apply()
    }

    fun favorites(): List<Favorite> = array(KEY_FAVORITES).let { arr ->
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Favorite(
                routeId = o.optString("routeId", ""),
                shortName = o.optString("shortName", ""),
                longName = o.optString("routeName", ""),
                tRouteId = o.optString("tRouteId", ""),
            )
        }
    }

    fun isFavorite(routeId: String): Boolean = favorites().any { it.routeId == routeId }

    fun toggleFavorite(routeId: String, shortName: String, longName: String, tRouteId: String = ""): Boolean {
        val current = favorites().toMutableList()
        val exists = current.any { it.routeId == routeId }
        if (exists) {
            current.removeAll { it.routeId == routeId }
        } else {
            current.add(0, Favorite(routeId, shortName, longName, tRouteId))
        }
        val arr = JSONArray()
        current.forEach {
            arr.put(JSONObject().apply {
                put("routeId", it.routeId)
                put("shortName", it.shortName)
                put("routeName", it.longName)
                put("tRouteId", it.tRouteId)
            })
        }
        save(KEY_FAVORITES, arr)
        return !exists
    }

    fun history(): List<RouteItem> = array(KEY_HISTORY).let { arr ->
        (0 until arr.length()).map { i -> RouteItem.from(arr.getJSONObject(i)) }
    }

    fun addHistory(item: RouteItem) {
        val current = history().filterNot { it.routeId == item.routeId }.toMutableList()
        current.add(0, item)
        val arr = JSONArray()
        current.take(20).forEach {
            arr.put(JSONObject().apply {
                put("route_id", it.routeId)
                put("route_short_name", it.shortName)
                put("route_long_name", it.longName)
                put("end_stop", it.endStop)
                put("parent_id", it.parentId)
                put("stop_id", it.stopId)
                put("stop_short_name", it.stopName)
                put("sequence", it.sequence.toString())
                put("ticket", it.ticket)
            })
        }
        save(KEY_HISTORY, arr)
    }

    fun clearHistory() = save(KEY_HISTORY, JSONArray())
}
