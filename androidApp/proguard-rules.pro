-optimizationpasses 5
-allowaccessmodification
-repackageclasses 'o'

# Strip debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
}

# Keep Room entities & DAOs
-keepclassmembers class * extends androidx.room.RoomDatabase {
    public <methods>;
}
