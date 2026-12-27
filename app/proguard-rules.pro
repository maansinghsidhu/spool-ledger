# R8 / ProGuard keep rules for SpoolLedger (io.appfactory.spoolledger)
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-dontwarn kotlin.annotations.jvm.**

# kotlinx.serialization
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-dontwarn kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class io.appfactory.spoolledger.**.**$$serializer { *; }
-keepclassmembers class io.appfactory.spoolledger.**.** {
    *** Companion;
}
-keepclasseswithmembers class io.appfactory.spoolledger.**.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}

# Enums resolved by name / valueOf at runtime
-keepclassmembers enum io.appfactory.spoolledger.domain.FilamentMaterial {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum io.appfactory.spoolledger.platform.AppTier {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Room & domain models
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keep class io.appfactory.spoolledger.data.** { *; }
-keep class io.appfactory.spoolledger.domain.** { *; }

# Jetpack Glance AppWidget & Receivers
-keep class io.appfactory.spoolledger.platform.SpoolLedgerGlanceWidget { *; }
-keep class io.appfactory.spoolledger.platform.SpoolLedgerWidgetReceiver { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }

# Coroutines, Firestore, Play Billing & Firebase AI Logic (Play flavor)
-dontwarn kotlinx.coroutines.debug.**
-dontwarn com.google.firebase.ai.**
-dontwarn com.google.firebase.firestore.**
-dontwarn com.android.billingclient.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn io.ktor.**
