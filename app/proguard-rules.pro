# kotlinx.serialization keeps generated serializers via @Serializable; the
# plugin emits the needed rules, but keep model serializers defensively.
-keepclassmembers class com.learnforge.android.data.models.** {
    *** Companion;
}
-keepclasseswithmembers class com.learnforge.android.data.models.** {
    kotlinx.serialization.KSerializer serializer(...);
}
