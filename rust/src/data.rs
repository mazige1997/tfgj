//! 线路数据集与原始 API 兼容结构，移植自 Python demo_data.py。
use std::collections::HashSet;
use std::time::{SystemTime, UNIX_EPOCH};

use serde_json::{json, Value};

#[derive(Clone, Debug)]
pub struct Stop {
    pub id: String,
    pub name: String,
    pub lat: f64,
    pub lng: f64,
}

#[derive(Clone, Debug)]
pub struct Route {
    pub id: String,
    pub parent_id: String,
    pub short: String,
    pub long: String,
    pub end: String,
    pub ticket: String,
    pub start: String,
    pub end_time: String,
    pub stops: Vec<Stop>,
}

fn route(
    id: &str,
    parent: &str,
    short: &str,
    long: &str,
    end: &str,
    ticket: &str,
    start: &str,
    end_time: &str,
    defs: &[(&str, &str, f64, f64)],
) -> Route {
    Route {
        id: id.to_string(),
        parent_id: parent.to_string(),
        short: short.to_string(),
        long: long.to_string(),
        end: end.to_string(),
        ticket: ticket.to_string(),
        start: start.to_string(),
        end_time: end_time.to_string(),
        stops: defs
            .iter()
            .map(|(id, name, lat, lng)| Stop {
                id: (*id).to_string(),
                name: (*name).to_string(),
                lat: *lat,
                lng: *lng,
            })
            .collect(),
    }
}

pub fn routes() -> Vec<Route> {
    vec![
        route(
            "1", "p1", "1路", "团风客运站 - 方家墩", "方家墩", "2", "06:00", "18:30",
            &[
                ("1-01", "团风客运站", 30.6431, 114.8721),
                ("1-02", "电影院", 30.6448, 114.8742),
                ("1-03", "建设银行", 30.6465, 114.8763),
                ("1-04", "县政府", 30.6482, 114.8784),
                ("1-05", "实验中学", 30.6501, 114.8806),
                ("1-06", "得胜桥", 30.6520, 114.8828),
                ("1-07", "方家墩", 30.6542, 114.8851),
            ],
        ),
        route(
            "2", "p2", "2路", "团风客运站 - 老王岗", "老王岗", "2", "06:10", "18:20",
            &[
                ("2-01", "团风客运站", 30.6431, 114.8721),
                ("2-02", "商贸城", 30.6418, 114.8750),
                ("2-03", "中国银行", 30.6402, 114.8778),
                ("2-04", "路口", 30.6388, 114.8802),
                ("2-05", "十里铺", 30.6370, 114.8830),
                ("2-06", "老王岗", 30.6351, 114.8860),
            ],
        ),
        route(
            "3", "p3", "3路", "城东新区 - 河西工业园", "河西工业园", "2", "06:30", "18:00",
            &[
                ("3-01", "城东新区", 30.6500, 114.8900),
                ("3-02", "财政局", 30.6480, 114.8860),
                ("3-03", "县政府", 30.6460, 114.8820),
                ("3-04", "电影院", 30.6445, 114.8780),
                ("3-05", "客运站", 30.6430, 114.8740),
                ("3-06", "河西工业园", 30.6410, 114.8680),
            ],
        ),
        route(
            "5", "p5", "5路", "团风高中 - 火车站", "火车站", "3", "05:50", "19:00",
            &[
                ("5-01", "团风高中", 30.6550, 114.8790),
                ("5-02", "图书馆", 30.6525, 114.8770),
                ("5-03", "实验中学", 30.6500, 114.8750),
                ("5-04", "建设银行", 30.6475, 114.8730),
                ("5-05", "客运站", 30.6450, 114.8710),
                ("5-06", "火车站", 30.6420, 114.8680),
            ],
        ),
        route(
            "6", "p6", "6路", "淋山河 - 团风县城", "团风县城", "3", "06:00", "18:00",
            &[
                ("6-01", "淋山河", 30.6700, 114.9100),
                ("6-02", "淋山河中学", 30.6650, 114.9050),
                ("6-03", "黄土岗", 30.6600, 114.8980),
                ("6-04", "方家墩", 30.6542, 114.8851),
                ("6-05", "县政府", 30.6482, 114.8784),
                ("6-06", "团风县城", 30.6435, 114.8725),
            ],
        ),
        route(
            "8", "p8", "8路", "团风客运站 - 但店镇", "但店镇", "4", "06:20", "17:40",
            &[
                ("8-01", "团风客运站", 30.6431, 114.8721),
                ("8-02", "商贸城", 30.6418, 114.8750),
                ("8-03", "十里铺", 30.6370, 114.8830),
                ("8-04", "总路咀", 30.6300, 114.8950),
                ("8-05", "但店镇", 30.6220, 114.9100),
            ],
        ),
    ]
}

pub fn find_route(id: &str) -> Option<Route> {
    routes().into_iter().find(|r| r.id == id)
}

fn round6(value: f64) -> f64 {
    (value * 1_000_000.0).round() / 1_000_000.0
}

/// 生成线路折线路径（每个相邻站点之间插值 5 个点）。
pub fn route_paths(route: &Route) -> Vec<Value> {
    let mut paths = Vec::new();
    let stops = &route.stops;
    for i in 0..stops.len() {
        let a = &stops[i];
        paths.push(json!({
            "latitude": a.lat,
            "longitude": a.lng,
            "point_sequnce": i + 1,
        }));
        if i + 1 < stops.len() {
            let b = &stops[i + 1];
            for j in 1..6 {
                let k = j as f64 / 6.0;
                paths.push(json!({
                    "latitude": round6(a.lat + (b.lat - a.lat) * k),
                    "longitude": round6(a.lng + (b.lng - a.lng) * k),
                    "point_sequnce": i + 1,
                }));
            }
        }
    }
    paths
}

/// 还原 carMain 中为每个站点切分 routePaths 的逻辑。
pub fn stop_paths(paths: &[Value], stop: &Stop) -> Vec<Value> {
    let mut result = Vec::new();
    for p in paths {
        result.push(p.clone());
        let lat = p["latitude"].as_f64().unwrap_or(0.0);
        let lng = p["longitude"].as_f64().unwrap_or(0.0);
        if (lat - stop.lat).abs() < 1e-6 && (lng - stop.lng).abs() < 1e-6 {
            break;
        }
    }
    result
}

pub fn to_json_string(value: Value) -> String {
    serde_json::to_string(&value).unwrap_or_else(|_| "[]".to_string())
}

pub fn route_detail_json(route_id: &str) -> String {
    let Some(route) = find_route(route_id) else {
        return "{}".to_string();
    };
    let paths = route_paths(&route);
    let stops: Vec<Value> = route
        .stops
        .iter()
        .enumerate()
        .map(|(i, s)| {
            json!({
                "stop_id": s.id,
                "stop_short_name": s.name,
                "stop_latitude": s.lat,
                "stop_longitude": s.lng,
                "sequence": (i + 1).to_string(),
                "routePaths": stop_paths(&paths, s),
            })
        })
        .collect();
    to_json_string(json!({
        "route": {
            "route_id": route.id,
            "long_name": route.long,
            "short_name": route.short,
            "ticket": route.ticket,
            "end_stop": route.end,
        },
        "stops": stops,
        "routePaths": paths,
        "schedules": [{ "start_time": route.start, "end_time": route.end_time }],
    }))
}

pub fn route_list_json(keyword: &str) -> String {
    let mut out = Vec::new();
    for r in routes() {
        if !keyword.is_empty() && !r.long.contains(keyword) && !r.short.contains(keyword) {
            continue;
        }
        for (i, s) in r.stops.iter().enumerate() {
            out.push(json!({
                "route_id": r.id,
                "route_short_name": r.short,
                "route_long_name": r.long,
                "end_stop": r.end,
                "parent_id": r.parent_id,
                "stop_id": s.id,
                "stop_short_name": s.name,
                "stop_latitude": s.lat,
                "stop_longitude": s.lng,
                "sequence": (i + 1).to_string(),
                "ticket": r.ticket,
            }));
        }
    }
    to_json_string(json!(out))
}

pub fn stop_list_json(keyword: &str) -> String {
    let mut out = Vec::new();
    let mut seen = HashSet::new();
    for r in routes() {
        for s in &r.stops {
            if !keyword.is_empty() && !s.name.contains(keyword) {
                continue;
            }
            if seen.insert(s.id.clone()) {
                out.push(json!({
                    "stop_id": s.id,
                    "stop_short_name": s.name,
                    "stop_latitude": s.lat,
                    "stop_longitude": s.lng,
                }));
            }
        }
    }
    to_json_string(json!(out))
}

pub fn nearby_json(lng: f64, lat: f64) -> String {
    let mut out: Vec<Value> = Vec::new();
    for r in routes() {
        for (i, s) in r.stops.iter().enumerate() {
            let distance = ((s.lat - lat).powi(2) + (s.lng - lng).powi(2)).sqrt() * 111_000.0;
            if distance > 3000.0 {
                continue;
            }
            out.push(json!({
                "route_id": r.id,
                "parent_id": r.parent_id,
                "route_short_name": r.short,
                "route_long_name": r.long,
                "end_stop": r.end,
                "stop_id": s.id,
                "stop_short_name": s.name,
                "sequence": (i + 1).to_string(),
                "distance": distance,
                "schedule_interval": "l3",
                "realtime_route": 1,
                "ticket": r.ticket,
                "tRoute_id": format!("{}-r", r.id),
            }));
        }
    }
    out.sort_by(|a, b| {
        a["distance"]
            .as_f64()
            .unwrap_or(0.0)
            .partial_cmp(&b["distance"].as_f64().unwrap_or(0.0))
            .unwrap_or(std::cmp::Ordering::Equal)
    });
    to_json_string(json!(out))
}

pub fn route_list_by_stop_json(station: &str) -> String {
    let mut out = Vec::new();
    for r in routes() {
        for (i, s) in r.stops.iter().enumerate() {
            if s.name == station {
                out.push(json!({
                    "route_id": r.id,
                    "route_short_name": r.short,
                    "route_long_name": r.long,
                    "end_stop": r.end,
                    "parent_id": r.parent_id,
                    "stop_id": s.id,
                    "stop_short_name": s.name,
                    "sequence": (i + 1).to_string(),
                    "ticket": r.ticket,
                    "tRoute_id": format!("{}-r", r.id),
                }));
            }
        }
    }
    to_json_string(json!(out))
}

/// 生成冒号分隔的实时车辆数据，结构与原 API 完全一致。
pub fn buses_json(route_id: &str) -> String {
    let Some(route) = find_route(route_id) else {
        return "[]".to_string();
    };
    let numeric_id = route_id.parse::<u32>().unwrap_or(0);
    let secs = SystemTime::now()
        .duration_since(UNIX_EPOCH)
        .unwrap_or_default()
        .as_secs();
    let mut out = Vec::new();
    for (i, bus_idx) in [1usize, 3, 5].iter().enumerate() {
        if *bus_idx >= route.stops.len() {
            continue;
        }
        let s = &route.stops[*bus_idx];
        let plate = format!("鄂J·{:05}", 10000 + numeric_id * 100 + i as u32);
        let bus_id = format!("bus{}{:02}", route_id, i);
        let eta = ((secs + i as u64 * 120) % 900) * 1000;
        out.push(format!(
            "{}:{}:{}:0:{}:{}:1:{}:{}:{}:{}:0:0:0:0",
            route_id, plate, bus_id, s.lat, s.lng, s.id, s.name, bus_idx + 1, eta
        ));
    }
    to_json_string(json!(out))
}

pub fn route_speed_json(route_id: &str) -> String {
    let Some(route) = find_route(route_id) else {
        return String::new();
    };
    route
        .stops
        .iter()
        .enumerate()
        .map(|(i, _)| format!("{}:{}", i + 1, 5 + (i * 7) % 25))
        .collect::<Vec<_>>()
        .join(";")
}

pub fn announcements_json() -> String {
    to_json_string(json!([
        {
            "title": "关于1路公交线路调整的通知",
            "createDate": "2026-11-20",
            "content": "因城区道路施工，1路公交自11月25日起临时改道，具体站点以实际运营为准，敬请广大乘客留意。"
        },
        {
            "title": "冬季运营时间调整公告",
            "createDate": "2026-11-01",
            "content": "自11月起，所有线路末班车提前30分钟发车，首班车时间不变。请乘客合理安排出行时间。"
        }
    ]))
}

pub fn news_json(page: i32, row: i32) -> String {
    let all = [
        json!({"id": "101", "title": "团风公交推出实时查询服务", "createDate": "2026-10-15", "summary": "为方便市民出行，团风公交现已开通实时车辆查询功能。"}),
        json!({"id": "102", "title": "绿色出行 公交优先", "createDate": "2026-09-28", "summary": "倡导绿色出行，共同营造文明、和谐的城市交通环境。"}),
        json!({"id": "103", "title": "关于开通6路公交线路的公告", "createDate": "2026-08-10", "summary": "为满足城东新区居民出行需求，新开通6路公交线路。"}),
    ];
    let start = ((page - 1).max(0) * row.max(0)) as usize;
    let end = (start + row.max(0) as usize).min(all.len());
    let slice = if start >= end { Vec::new() } else { all[start..end].to_vec() };
    to_json_string(json!(slice))
}

pub fn plan_json() -> String {
    to_json_string(json!([
        {
            "routeIds": "1",
            "duration": "24",
            "segments": [
                {"type": "walking", "distance": "450", "duration": "6", "instruction": "步行至 团风客运站"},
                {"type": "bus", "routeName": "1路", "routeId": "1", "distance": "3200", "duration": "12", "instruction": "乘坐 1路 至 县政府"},
                {"type": "walking", "distance": "300", "duration": "4", "instruction": "步行至目的地"}
            ]
        },
        {
            "routeIds": "3",
            "duration": "19",
            "segments": [
                {"type": "walking", "distance": "350", "duration": "5", "instruction": "步行至 客运站"},
                {"type": "bus", "routeName": "3路", "routeId": "3", "distance": "4000", "duration": "14", "instruction": "乘坐 3路 至 电影院"}
            ]
        }
    ]))
}

pub fn taxi_json(start_lat: f64, start_lng: f64, end_lat: f64, end_lng: f64) -> String {
    let distance = (((start_lat - end_lat).powi(2) + (start_lng - end_lng).powi(2)).sqrt() * 111_000.0).max(800.0);
    let cost = (8.0 + distance / 1000.0 * 2.2 * 100.0).round() / 100.0;
    to_json_string(json!({
        "taxi_cost": format!("{:.2}", cost),
        "distance": format!("{:.2}", distance / 1000.0),
    }))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn route_detail_has_stops_and_paths() {
        let raw = route_detail_json("1");
        let value: Value = serde_json::from_str(&raw).unwrap();
        assert_eq!(value["route"]["short_name"], "1路");
        assert_eq!(value["stops"].as_array().unwrap().len(), 7);
        assert!(value["routePaths"].as_array().unwrap().len() > 7);
    }

    #[test]
    fn nearby_is_sorted_and_filtered() {
        let raw = nearby_json(114.872364, 30.643225);
        let arr: Vec<Value> = serde_json::from_str(&raw).unwrap();
        assert!(!arr.is_empty());
        let d0 = arr[0]["distance"].as_f64().unwrap();
        let d1 = arr[1]["distance"].as_f64().unwrap();
        assert!(d0 <= d1);
        assert!(arr.iter().all(|x| x["distance"].as_f64().unwrap() <= 3000.0));
    }

    #[test]
    fn buses_follow_original_colon_format() {
        let raw = buses_json("1");
        let arr: Vec<String> = serde_json::from_str(&raw).unwrap();
        assert_eq!(arr.len(), 3);
        assert_eq!(arr[0].split(':').count(), 15);
    }
}
