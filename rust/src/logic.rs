//! 地理计算、到站估算、地图标注与速度着色，移植自 Python geo.py / services.py。
use serde_json::{json, Value};

use crate::data::{find_route, route_paths, stop_paths, to_json_string};

pub fn haversine(lat1: f64, lng1: f64, lat2: f64, lng2: f64) -> f64 {
    let la1 = lat1.to_radians();
    let la2 = lat2.to_radians();
    let dlat = la1 - la2;
    let dlng = lng1.to_radians() - lng2.to_radians();
    let a = (dlat / 2.0).sin().powi(2) + la1.cos() * la2.cos() * (dlng / 2.0).sin().powi(2);
    let dist = 2.0 * a.sqrt().asin() * 6378.137;
    (dist * 10000.0).round() / 10000.0
}

pub fn haversine1(lat1: f64, lng1: f64, lat2: f64, lng2: f64) -> f64 {
    let la1 = lat1.to_radians();
    let la2 = lat2.to_radians();
    let dlat = la1 - la2;
    let dlng = lng1.to_radians() - lng2.to_radians();
    let a = (dlat / 2.0).sin().powi(2) + la1.cos() * la2.cos() * (dlng / 2.0).sin().powi(2);
    let dist = 2.0 * a.sqrt().asin() * 6378.137;
    (dist * 10000.0).round() / 10.0
}

fn parse_buses(buses_json: &str) -> Vec<Vec<String>> {
    let raw: Vec<String> = serde_json::from_str(buses_json).unwrap_or_default();
    raw.into_iter()
        .filter_map(|line| {
            let parts: Vec<String> = line.split(':').map(|s| s.to_string()).collect();
            if parts.len() < 11 {
                return None;
            }
            let eta = parts[10].parse::<f64>().unwrap_or(0.0);
            if eta <= 0.0 {
                return None;
            }
            Some(parts)
        })
        .collect()
}

fn minutes_text(time_sec: f64) -> String {
    if time_sec < 60.0 {
        "小于1分钟".to_string()
    } else if time_sec <= 300.0 {
        format!("约{}分钟", (time_sec / 60.0).round() as i32)
    } else if time_sec <= 600.0 {
        "大于5分钟".to_string()
    } else if time_sec <= 900.0 {
        "大于10分钟".to_string()
    } else {
        "大于15分钟".to_string()
    }
}

pub fn arrivals_json(route_id: &str, sequence: i32, buses_json: &str, top_n: i32) -> String {
    let Some(route) = find_route(route_id) else {
        return "[]".to_string();
    };
    let mut buses = parse_buses(buses_json);
    buses.sort_by(|a, b| {
        a[10]
            .parse::<f64>()
            .unwrap_or(0.0)
            .partial_cmp(&b[10].parse::<f64>().unwrap_or(0.0))
            .unwrap_or(std::cmp::Ordering::Equal)
    });

    let paths = route_paths(&route);
    let mut result = Vec::new();
    for bus in buses.into_iter().take(top_n.max(0) as usize) {
        let bus_seq = bus[9].parse::<f64>().unwrap_or(0.0) as i32;
        let time_sec = bus[10].parse::<f64>().unwrap_or(0.0) / 1000.0;
        let bus_lat = bus[4].parse::<f64>().unwrap_or(0.0);
        let bus_lng = bus[5].parse::<f64>().unwrap_or(0.0);

        // 找到距离车辆最近的线路路径点
        let mut nearest_index: Option<usize> = None;
        let mut min_d = f64::INFINITY;
        if bus_seq >= 0 && (bus_seq as usize) < route.stops.len() {
            let stop = &route.stops[bus_seq as usize];
            for p in stop_paths(&paths, stop) {
                let plat = p["latitude"].as_f64().unwrap_or(0.0);
                let plng = p["longitude"].as_f64().unwrap_or(0.0);
                if let Some(idx) = paths.iter().position(|x| {
                    (x["latitude"].as_f64().unwrap_or(0.0) - plat).abs() < 1e-9
                        && (x["longitude"].as_f64().unwrap_or(0.0) - plng).abs() < 1e-9
                }) {
                    let d = haversine(bus_lat, bus_lng, plat, plng);
                    if d < min_d {
                        min_d = d;
                        nearest_index = Some(idx);
                    }
                }
            }
        }

        // 沿路径累计到目标站点的距离
        let mut dist_m = 0.0;
        if let Some(start_idx) = nearest_index {
            let target = route.stops.get((sequence - 1).max(0) as usize);
            for i in start_idx..paths.len().saturating_sub(1) {
                if sequence as usize >= route.stops.len() {
                    break;
                }
                let a = &paths[i];
                let b = &paths[i + 1];
                let alat = a["latitude"].as_f64().unwrap_or(0.0);
                let alng = a["longitude"].as_f64().unwrap_or(0.0);
                let blat = b["latitude"].as_f64().unwrap_or(0.0);
                let blng = b["longitude"].as_f64().unwrap_or(0.0);
                dist_m += haversine(alat, alng, blat, blng) * 1000.0;
                if let Some(t) = target {
                    if (blat - t.lat).abs() < 1e-9 && (blng - t.lng).abs() < 1e-9 {
                        break;
                    }
                }
            }
        }
        if dist_m < 1000.0 {
            dist_m = dist_m.max(10.0);
        }
        let distance_text = if dist_m < 1000.0 {
            format!("{:.0}米", dist_m)
        } else {
            format!("{:.1}km", dist_m / 1000.0)
        };
        let plate = if bus.len() > 1 { bus[1].clone() } else { String::new() };
        result.push(json!({
            "busNo": plate,
            "busId": bus.get(2).cloned().unwrap_or_default(),
            "plateNo": plate,
            "stopsAway": sequence - bus_seq,
            "timeText": minutes_text(time_sec),
            "distanceText": distance_text,
        }));
    }
    to_json_string(json!(result))
}

pub fn dis_stop_count(sequence: i32, buses_json: &str) -> i32 {
    let raw: Vec<String> = serde_json::from_str(buses_json).unwrap_or_default();
    let mut min_count = 999;
    for line in raw {
        let parts: Vec<&str> = line.split(':').collect();
        if parts.len() < 10 {
            continue;
        }
        let Ok(bus_seq) = parts[9].parse::<i32>() else { continue };
        if sequence >= bus_seq {
            let diff = sequence - bus_seq;
            if diff < min_count {
                min_count = diff;
            }
        }
    }
    min_count
}

pub fn map_markers_json(route_id: &str, buses_json: &str) -> String {
    let Some(route) = find_route(route_id) else {
        return json!({"markers": [], "polyline": []}).to_string();
    };
    let mut markers = Vec::new();
    for (i, s) in route.stops.iter().enumerate() {
        markers.push(json!({
            "id": i,
            "latitude": s.lat,
            "longitude": s.lng,
            "title": s.name,
            "type": "stop",
        }));
    }
    let raw: Vec<String> = serde_json::from_str(buses_json).unwrap_or_default();
    for line in raw {
        let parts: Vec<&str> = line.split(':').collect();
        if parts.len() < 6 {
            continue;
        }
        let Ok(lat) = parts[4].parse::<f64>() else { continue };
        let Ok(lng) = parts[5].parse::<f64>() else { continue };
        markers.push(json!({
            "id": format!("bus{}", parts[2]),
            "latitude": lat,
            "longitude": lng,
            "title": parts[1],
            "type": "bus",
        }));
    }
    let polyline: Vec<Value> = route_paths(&route)
        .into_iter()
        .map(|p| json!({
            "latitude": p["latitude"],
            "longitude": p["longitude"],
        }))
        .collect();
    to_json_string(json!({"markers": markers, "polyline": polyline}))
}

pub fn speed_color(route_id: &str, sequence: i32) -> &'static str {
    let Some(route) = find_route(route_id) else { return "green" };
    let idx = (sequence - 1).max(0) as usize;
    if idx >= route.stops.len() {
        return "green";
    }
    let speed = 5 + (idx * 7) % 25;
    if speed <= 10 {
        "red"
    } else if speed <= 20 {
        "yellow"
    } else {
        "green"
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::data;

    #[test]
    fn haversine_rounding_matches_python() {
        let d = haversine(30.6431, 114.8721, 30.6448, 114.8742);
        assert!(d > 0.0 && d < 1.0);
        assert_eq!(d, ((d * 10000.0).round()) / 10000.0);
        assert_eq!(haversine1(30.6431, 114.8721, 30.6448, 114.8742) * 10.0,
                   (haversine1(30.6431, 114.8721, 30.6448, 114.8742) * 10.0).round());
    }

    #[test]
    fn arrivals_and_markers_are_valid_json() {
        let buses = data::buses_json("1");
        let arrivals: Value = serde_json::from_str(&arrivals_json("1", 4, &buses, 2)).unwrap();
        assert_eq!(arrivals.as_array().unwrap().len(), 2);
        assert!(!arrivals[0]["timeText"].as_str().unwrap().is_empty());
        let map: Value = serde_json::from_str(&map_markers_json("1", &buses)).unwrap();
        assert_eq!(map["markers"].as_array().unwrap().len(), 10);
        assert!(map["polyline"].as_array().unwrap().len() > 7);
    }

    #[test]
    fn speed_color_thresholds() {
        assert_eq!(speed_color("1", 1), "red");
        assert_eq!(speed_color("1", 6), "yellow");
    }
}
