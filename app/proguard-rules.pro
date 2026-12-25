# Kotlin metadata & reflection
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class kotlin.Metadata { *; }

# Compose runtime & compiler stability
-keep class androidx.compose.runtime.** { *; }
-keepclasseswithmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}

# App entry point & config/network data classes
-keep class com.coilfoundation.dclock.MainActivity { *; }
-keep class com.coilfoundation.dclock.ClockConfig { *; }
-keep class com.coilfoundation.dclock.IpLocationInfo { *; }

# Keep R / resource identifiers if referenced dynamically
-keepclassmembers class **.R$* {
    public static <fields>;
}
