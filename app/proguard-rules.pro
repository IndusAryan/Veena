-keep class com.indus.veena.contract.** { *; }
-keepclassmembers class com.indus.veena.contract.** { *; }

# Keep ExtensionHost implementation and Addon class loading infrastructure
-keep class com.indus.veena.extension.** { *; }
-keepclassmembers class com.indus.veena.extension.** { *; }

-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, AnnotationDefault

-keepclassmembers class * {
    *** Companion;
}
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keep class **$$serializer { *; }
-keepclassmembers class **$$serializer {
    public static ** INSTANCE;
}

# Keep navigation destinations (Compose Navigation Serialization)
-keep class com.indus.veena.navigation.** { *; }
-keepclassmembers class com.indus.veena.navigation.** { *; }

# Keep App Data Models, SQLite Entities & Backup Classes
-keep class com.indus.veena.models.** { *; }
-keepclassmembers class com.indus.veena.models.** { *; }
-keep class com.indus.veena.database.** { *; }
-keepclassmembers class com.indus.veena.database.** { *; }

# Keep MediaSessionService implementation
-keep class com.indus.veena.service.MusicService { *; }

-keep class com.dokar.quickjs.** { *; }
-keepclassmembers class com.dokar.quickjs.** { *; }
-keepclasseswithmembernames class * {
    native <methods>;
}
-dontwarn com.google.re2j.**
-dontwarn java.beans.**
-dontwarn org.jsoup.**

# Line number table & source file for debugging stack traces
-keepattributes SourceFile,LineNumberTable
