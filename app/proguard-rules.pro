# Keep Kotlinx Serialization classes used for Bible JSON and Backup/Restore
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.quevaprimero.app.data.backup.**$$serializer { *; }
-keepclassmembers class com.quevaprimero.app.data.backup.** {
    *** Companion;
}
-keepclasseswithmembers class com.quevaprimero.app.data.backup.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.quevaprimero.app.data.seed.**$$serializer { *; }
-keepclassmembers class com.quevaprimero.app.data.seed.** {
    *** Companion;
}
-keepclasseswithmembers class com.quevaprimero.app.data.seed.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.quevaprimero.app.data.study.**$$serializer { *; }
-keepclassmembers class com.quevaprimero.app.data.study.** {
    *** Companion;
}
-keepclasseswithmembers class com.quevaprimero.app.data.study.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.quevaprimero.app.data.packs.**$$serializer { *; }
-keepclassmembers class com.quevaprimero.app.data.packs.** {
    *** Companion;
}
-keepclasseswithmembers class com.quevaprimero.app.data.packs.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.quevaprimero.app.audio.**$$serializer { *; }
-keepclassmembers class com.quevaprimero.app.audio.** {
    *** Companion;
}
-keepclasseswithmembers class com.quevaprimero.app.audio.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**
