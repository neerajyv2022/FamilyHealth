# Keep API DTO field names for Gson serialization
-keepclassmembers class com.familyhealth.data.remote.dto.** {
    <fields>;
}

# Keep Gson TypeToken generics
-keepattributes Signature
-keepattributes *Annotation*

# OkHttp
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
