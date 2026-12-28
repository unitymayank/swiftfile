# R8-friendly keep rules (no broad package-wide keeps)
# Compose, Coroutines, and AndroidX ship their own consumer keep rules.
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
}
