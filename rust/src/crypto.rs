//! AES-CBC / MD5 签名逻辑，精确还原 Python crypto_utils.py。
use aes::cipher::{generic_array::GenericArray, BlockDecrypt, BlockEncrypt, KeyInit};
use base64::{engine::general_purpose::STANDARD, Engine as _};
use md5::{Digest, Md5};
use serde_json::{json, Map, Value};

const AES_KEY: &[u8; 16] = b"5ffa84ac56bbcf6f";
const AES_IV: &[u8; 16] = b"8ca2947273da4144";
const SIGN_KEY: &str = "dalianyitongchuangxin";
const APP_ID: &str = "pd5ebso0vnja";
const APP_VERSION: &str = "9.9.9";
const CITY_CODE: &str = "tuanfeng";

pub fn md5_hex(input: &str) -> String {
    let digest = Md5::digest(input.as_bytes());
    digest.iter().map(|b| format!("{:02x}", b)).collect()
}

fn js_value_string(value: &Value) -> String {
    match value {
        Value::Null => "null".to_string(),
        Value::Bool(v) => v.to_string(),
        Value::String(v) => v.clone(),
        Value::Number(v) => v.to_string(),
        Value::Array(_) | Value::Object(_) => serde_json::to_string(value).unwrap_or_default(),
    }
}

pub fn sign(params_json: &str) -> String {
    let params: Map<String, Value> = serde_json::from_str(params_json).unwrap_or_default();
    let mut keys: Vec<&String> = params.keys().collect();
    keys.sort();
    let raw = keys
        .iter()
        .map(|k| format!("{}={}&", k, js_value_string(&params[*k])))
        .collect::<String>()
        + "key="
        + SIGN_KEY;
    md5_hex(&raw)
}

pub fn signed_payload(req_type: &str, user_id: &str, datas_json: &str, timestamp_ms: i64) -> String {
    let datas: Value = serde_json::from_str(datas_json).unwrap_or_else(|_| json!({}));
    let mut params = Map::new();
    params.insert("appVersion".into(), json!(APP_VERSION));
    params.insert("cityCode".into(), json!(CITY_CODE));
    params.insert("datas".into(), datas);
    params.insert("appId".into(), json!(APP_ID));
    params.insert("deviceId".into(), json!("wx"));
    params.insert("deviceBrand".into(), json!("Rust"));
    params.insert("deviceModel".into(), json!("Android"));
    params.insert("reqType".into(), json!(req_type));
    params.insert("timestamp".into(), json!(timestamp_ms));
    if !user_id.is_empty() {
        params.insert("userId".into(), json!(user_id));
    }
    let signature = sign(&serde_json::to_string(&params).unwrap_or_default());
    params.insert("sign".into(), json!(signature));
    serde_json::to_string(&params).unwrap_or_default()
}

fn pad_pkcs7(data: &[u8]) -> Vec<u8> {
    let pad = 16 - (data.len() % 16);
    let mut out = data.to_vec();
    out.extend(std::iter::repeat(pad as u8).take(pad));
    out
}

pub fn aes_encrypt(plain: &str) -> String {
    let cipher = aes::Aes128::new(GenericArray::from_slice(AES_KEY));
    let padded = pad_pkcs7(plain.as_bytes());
    let mut prev = *AES_IV;
    let mut encrypted = Vec::with_capacity(padded.len());
    for chunk in padded.chunks_exact(16) {
        let mut block = [0u8; 16];
        for i in 0..16 {
            block[i] = chunk[i] ^ prev[i];
        }
        let mut array = GenericArray::clone_from_slice(&block);
        cipher.encrypt_block(&mut array);
        encrypted.extend_from_slice(&array);
        prev.copy_from_slice(&array);
    }
    STANDARD.encode(encrypted)
}

pub fn aes_decrypt(cipher_text: &str) -> String {
    let Ok(raw) = STANDARD.decode(cipher_text) else {
        return cipher_text.to_string();
    };
    if raw.is_empty() || raw.len() % 16 != 0 {
        return cipher_text.to_string();
    }
    let cipher = aes::Aes128::new(GenericArray::from_slice(AES_KEY));
    let mut prev = *AES_IV;
    let mut plain = Vec::with_capacity(raw.len());
    for chunk in raw.chunks_exact(16) {
        let mut array = GenericArray::clone_from_slice(chunk);
        cipher.decrypt_block(&mut array);
        for i in 0..16 {
            plain.push(array[i] ^ prev[i]);
        }
        prev.copy_from_slice(chunk);
    }
    if let Some(&pad) = plain.last() {
        if pad > 0 && pad <= 16 && plain.len() >= pad as usize && plain[plain.len() - pad as usize..].iter().all(|&b| b == pad) {
            plain.truncate(plain.len() - pad as usize);
        }
    }
    String::from_utf8_lossy(&plain).into_owned()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn md5_matches_reference() {
        assert_eq!(md5_hex("abc"), "900150983cd24fb0d6963f7d28e17f72");
    }

    #[test]
    fn sign_matches_python() {
        assert_eq!(
            sign(r#"{"b":"2","a":"1"}"#),
            "6b060752656699840b501f73d010f7ab"
        );
    }

    #[test]
    fn aes_roundtrip() {
        let cipher = aes_encrypt("团风公交实时查询");
        assert_eq!(aes_decrypt(&cipher), "团风公交实时查询");
    }
}
