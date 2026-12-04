//! Tuanfeng Bus native core.
//! Exposes the Rust implementation of the original Python project to Kotlin via JNI.

mod crypto;
mod data;
mod logic;

use jni::objects::{JClass, JString};
use jni::sys::{jdouble, jint, jlong, jstring};
use jni::JNIEnv;

fn read_string(env: &mut JNIEnv<'_>, value: &JString<'_>) -> String {
    env.get_string(value)
        .map(|s| s.to_string_lossy().into_owned())
        .unwrap_or_default()
}

fn write_string(env: &mut JNIEnv<'_>, value: String) -> jstring {
    env.new_string(value)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_version<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
) -> jstring {
    write_string(&mut env, "bus-core 1.0.0 (Rust)".to_string())
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_md5<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    value: JString<'local>,
) -> jstring {
    let input = read_string(&mut env, &value);
    write_string(&mut env, crypto::md5_hex(&input))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_sign<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    params: JString<'local>,
) -> jstring {
    let input = read_string(&mut env, &params);
    write_string(&mut env, crypto::sign(&input))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_signedPayload<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    req_type: JString<'local>,
    user_id: JString<'local>,
    datas: JString<'local>,
    timestamp: jlong,
) -> jstring {
    let req_type = read_string(&mut env, &req_type);
    let user_id = read_string(&mut env, &user_id);
    let datas = read_string(&mut env, &datas);
    write_string(&mut env, crypto::signed_payload(&req_type, &user_id, &datas, timestamp))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_aesEncrypt<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    value: JString<'local>,
) -> jstring {
    let input = read_string(&mut env, &value);
    write_string(&mut env, crypto::aes_encrypt(&input))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_aesDecrypt<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    value: JString<'local>,
) -> jstring {
    let input = read_string(&mut env, &value);
    write_string(&mut env, crypto::aes_decrypt(&input))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_haversine<'local>(
    _env: JNIEnv<'local>,
    _class: JClass<'local>,
    lat1: jdouble,
    lng1: jdouble,
    lat2: jdouble,
    lng2: jdouble,
) -> jdouble {
    logic::haversine(lat1, lng1, lat2, lng2)
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_haversine1<'local>(
    _env: JNIEnv<'local>,
    _class: JClass<'local>,
    lat1: jdouble,
    lng1: jdouble,
    lat2: jdouble,
    lng2: jdouble,
) -> jdouble {
    logic::haversine1(lat1, lng1, lat2, lng2)
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_routeList<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    keyword: JString<'local>,
) -> jstring {
    let keyword = read_string(&mut env, &keyword);
    write_string(&mut env, data::route_list_json(&keyword))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_stopList<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    keyword: JString<'local>,
) -> jstring {
    let keyword = read_string(&mut env, &keyword);
    write_string(&mut env, data::stop_list_json(&keyword))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_routeDetail<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    route_id: JString<'local>,
) -> jstring {
    let route_id = read_string(&mut env, &route_id);
    write_string(&mut env, data::route_detail_json(&route_id))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_nearby<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    lng: jdouble,
    lat: jdouble,
) -> jstring {
    write_string(&mut env, data::nearby_json(lng, lat))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_routeListByStop<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    station: JString<'local>,
) -> jstring {
    let station = read_string(&mut env, &station);
    write_string(&mut env, data::route_list_by_stop_json(&station))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_buses<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    route_id: JString<'local>,
) -> jstring {
    let route_id = read_string(&mut env, &route_id);
    write_string(&mut env, data::buses_json(&route_id))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_routeSpeed<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    route_id: JString<'local>,
) -> jstring {
    let route_id = read_string(&mut env, &route_id);
    write_string(&mut env, data::route_speed_json(&route_id))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_arrivals<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    route_id: JString<'local>,
    sequence: jint,
    buses: JString<'local>,
    top_n: jint,
) -> jstring {
    let route_id = read_string(&mut env, &route_id);
    let buses = read_string(&mut env, &buses);
    write_string(&mut env, logic::arrivals_json(&route_id, sequence, &buses, top_n))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_disStopCount<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    sequence: jint,
    buses: JString<'local>,
) -> jint {
    let buses = read_string(&mut env, &buses);
    logic::dis_stop_count(sequence, &buses)
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_mapMarkers<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    route_id: JString<'local>,
    buses: JString<'local>,
) -> jstring {
    let route_id = read_string(&mut env, &route_id);
    let buses = read_string(&mut env, &buses);
    write_string(&mut env, logic::map_markers_json(&route_id, &buses))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_speedColor<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    route_id: JString<'local>,
    sequence: jint,
) -> jstring {
    let route_id = read_string(&mut env, &route_id);
    write_string(&mut env, logic::speed_color(&route_id, sequence).to_string())
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_announcements<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
) -> jstring {
    write_string(&mut env, data::announcements_json())
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_news<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    page: jint,
    row: jint,
) -> jstring {
    write_string(&mut env, data::news_json(page, row))
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_plan<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
) -> jstring {
    write_string(&mut env, data::plan_json())
}

#[no_mangle]
pub extern "system" fn Java_com_tuanfeng_bus_core_NativeBridge_taxiInfo<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    start_lat: jdouble,
    start_lng: jdouble,
    end_lat: jdouble,
    end_lng: jdouble,
) -> jstring {
    write_string(&mut env, data::taxi_json(start_lat, start_lng, end_lat, end_lng))
}
