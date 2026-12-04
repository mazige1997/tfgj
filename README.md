# 团风公交 · Android（Material Design 3 + Jetpack Compose + Rust）

团风公交 Android 客户端，由原 Python/Flask 版改写而来。界面采用 **Material Design 3 + Jetpack Compose**，线路数据、地理计算、到站估算与 AES/MD5 签名由 **Rust 核心库**实现，通过 JNI 供 Kotlin 调用。

## 构建 APK

需要 JDK 21、Android SDK（platform 35 / build-tools 35.0.0 / NDK 27.2.12479018）、Rust 与 cargo-ndk。

```bash
cd rust
cargo ndk -t arm64-v8a -t armeabi-v7a -o ../app/src/main/jniLibs build --release
cd ..
./gradlew :app:assembleRelease
```

产物：

- `app/build/outputs/apk/release/app-arm64-v8a-release.apk` —— 64 位
- `app/build/outputs/apk/release/app-armeabi-v7a-release.apk` —— 32 位

不生成 universal 包。

## 签名

`app/release.keystore` 是**公开签名密钥**，密码同样公开：

- keystore 密码：`tuanfeng2026`
- key alias：`tuanfeng`
- key 密码：`tuanfeng2026`

它仅用于让 CI 产物具有一致且可安装的签名，不代表任何安全边界。正式商业发行请替换为自己的私有 keystore，并从仓库中移除该文件。

## GitHub Actions

`.github/workflows/android.yml` 会在 push / PR / 手动触发时：

1. 安装 JDK 21、Android SDK 与 NDK 27；
2. 用 cargo-ndk 编译 `arm64-v8a`、`armeabi-v7a` 两个 ABI 的 `libbus_core.so`；
3. 构建 release APK 并用 `apksigner` 验签；
4. 分别上传 64 位 / 32 位 Artifact；
5. 推送 `v*` 标签时发布 Release，日常推送更新 `latest` 预发布。

## 目录结构

```text
.
├── app/src/main/java/com/tuanfeng/bus/
│   ├── core/NativeBridge.kt   # JNI 声明
│   ├── data/                  # 数据模型、Rust 仓库封装、本地存储
│   └── ui/                    # Compose 页面与 M3 主题
├── app/release.keystore       # 公开签名密钥
├── rust/src/data.rs           # 线路数据与 API 兼容结构
├── rust/src/logic.rs          # Haversine、到站估算、地图标注
├── rust/src/crypto.rs         # AES-CBC、MD5 签名
├── rust/src/lib.rs            # JNI 导出函数
└── .github/workflows/android.yml
```
