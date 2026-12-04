# Keep JNI entry points
-keep class com.tuanfeng.bus.core.NativeBridge { *; }
-keepclasseswithmembernames class * {
    native <methods>;
}
