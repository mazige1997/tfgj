package com.tuanfeng.bus.core

/**
 * Rust 核心库的 JNI 入口。
 * 对应 android/rust/src/lib.rs 中的 Java_com_tuanfeng_bus_core_NativeBridge_* 函数。
 */
object NativeBridge {

    /** 原生库是否成功加载。未执行 cargo-ndk 时为 false，界面会给出提示。 */
    val isLoaded: Boolean = try {
        System.loadLibrary("bus_core")
        true
    } catch (t: Throwable) {
        false
    }

    external fun version(): String

    // 加密与签名
    external fun md5(value: String): String
    external fun sign(paramsJson: String): String
    external fun signedPayload(reqType: String, userId: String, datasJson: String, timestamp: Long): String
    external fun aesEncrypt(value: String): String
    external fun aesDecrypt(value: String): String

    // 地理计算
    external fun haversine(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double
    external fun haversine1(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double

    // 数据与业务
    external fun routeList(keyword: String): String
    external fun stopList(keyword: String): String
    external fun routeDetail(routeId: String): String
    external fun nearby(lng: Double, lat: Double): String
    external fun routeListByStop(station: String): String
    external fun buses(routeId: String): String
    external fun routeSpeed(routeId: String): String
    external fun arrivals(routeId: String, sequence: Int, buses: String, topN: Int): String
    external fun disStopCount(sequence: Int, buses: String): Int
    external fun mapMarkers(routeId: String, buses: String): String
    external fun speedColor(routeId: String, sequence: Int): String
    external fun announcements(): String
    external fun news(page: Int, row: Int): String
    external fun plan(): String
    external fun taxiInfo(startLat: Double, startLng: Double, endLat: Double, endLng: Double): String
}
