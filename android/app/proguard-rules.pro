# Keep Retrofit / Gson DTOs intact if minification is enabled later
-keep class com.seporsi.app.core.network.dto.** { *; }
-keep class com.seporsi.app.core.network.ApiEnvelope { *; }
