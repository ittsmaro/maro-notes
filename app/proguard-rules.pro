# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses, Signature
-dontnote kotlinx.serialization.**
-keepclassmembers class maro.notes.data.** {
    *** Companion;
}
-keepclasseswithmembers class maro.notes.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class maro.notes.data.**$$serializer { *; }
-keep class maro.notes.data.** { *; }

# Compose
-dontwarn androidx.compose.**
