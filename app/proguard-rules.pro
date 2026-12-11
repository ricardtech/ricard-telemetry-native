-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-keep class kotlin.Metadata { *; }

# Modelos Gson / Retrofit
-keep class com.ricardtech.telemetry.data.model.** { *; }
-keepclassmembers class com.ricardtech.telemetry.data.model.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Interface Retrofit e métodos de API
-keep,allowobfuscation,allowshrinking interface com.ricardtech.telemetry.data.api.AptabaseApi { *; }
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# ViewModels instanciados via reflexão pelo Lifecycle / Compose
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    <init>(android.app.Application);
}
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>();
}
-keep class com.ricardtech.telemetry.viewmodel.TelemetryViewModel {
    <init>(android.app.Application);
}

# Gson TypeToken
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
