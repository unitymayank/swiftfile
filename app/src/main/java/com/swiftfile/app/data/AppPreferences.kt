package com.swiftfile.app.data

import android.content.Context
import androidx.compose.runtime.Immutable

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("AMOLED")
}

enum class AccentOption(val label: String, val lightHex: Long, val darkHex: Long) {
    BLUE("Blue", 0xFF007AFF, 0xFF0A84FF),
    INDIGO("Indigo", 0xFF5856D6, 0xFF7D7AFF),
    PURPLE("Purple", 0xFFAF52DE, 0xFFBF5AF2),
    PINK("Pink", 0xFFFF2D55, 0xFFFF375F),
    ORANGE("Orange", 0xFFD96B00, 0xFFFF9F0A),
    GREEN("Green", 0xFF1F9D45, 0xFF30D158)
}

enum class CornerStyle(val label: String, val cardDp: Int, val iconDp: Int) {
    SHARP("Sharp", 10, 7),
    SOFT("Soft", 16, 11),
    PILL("Round", 22, 14)
}

enum class RowDensity(val label: String, val verticalPadDp: Int, val iconSizeDp: Int) {
    COMPACT("Compact", 8, 38),
    COMFORTABLE("Balanced", 11, 44),
    SPACIOUS("Spacious", 15, 48)
}

enum class CardStyle(val label: String) {
    GROUPED("Grouped"),
    ELEVATED("Floating"),
    MINIMAL("Minimal")
}

enum class MotionFeel(val label: String) {
    SNAPPY("Snappy"),
    SMOOTH("Smooth"),
    REDUCED("Reduced")
}

enum class TransferBufferPreset(val label: String, val chunkBytes: Long) {
    BALANCED("2 MB", 2L * 1024L * 1024L),
    TURBO("4 MB", 4L * 1024L * 1024L),
    ULTRA("8 MB", 8L * 1024L * 1024L)
}

enum class GlassIntensity(val label: String, val lightAlpha: Float, val darkAlpha: Float) {
    SUBTLE("Subtle", 0.86f, 0.80f),
    REGULAR("Regular", 0.72f, 0.66f),
    VIBRANT("Vibrant", 0.56f, 0.50f),
    SOLID("Solid", 0.98f, 0.96f)
}

@Immutable
data class AppSettings(
    // Appearance
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accent: AccentOption = AccentOption.BLUE,
    val cornerStyle: CornerStyle = CornerStyle.SOFT,
    val rowDensity: RowDensity = RowDensity.COMFORTABLE,
    val cardStyle: CardStyle = CardStyle.GROUPED,
    val motionFeel: MotionFeel = MotionFeel.SMOOTH,
    val glassIntensity: GlassIntensity = GlassIntensity.REGULAR,
    val showThumbnails: Boolean = true,
    val showExtensions: Boolean = true,
    val showMetadata: Boolean = true,
    val hapticsEnabled: Boolean = true,
    // File Manager Behavior
    val defaultTab: AppTab = AppTab.BROWSE,
    val defaultGridView: Boolean = false,
    val showHidden: Boolean = false,
    val foldersFirst: Boolean = true,
    val confirmDelete: Boolean = true,
    val globalSearch: Boolean = false,
    val transferBuffer: TransferBufferPreset = TransferBufferPreset.TURBO,
    // Pinned favorite folder paths
    val pinnedFolders: Set<String> = emptySet()
)

/**
 * Lightweight persistent preferences wrapper backed by SharedPreferences.
 */
object AppPreferences {
    private const val PREFS_NAME = "swiftfile_prefs"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private inline fun <reified T : Enum<T>> readEnum(raw: String?, fallback: T): T =
        raw?.let { name -> enumValues<T>().firstOrNull { it.name == name } } ?: fallback

    fun load(context: Context): AppSettings {
        val p = prefs(context)
        return AppSettings(
            themeMode = readEnum(p.getString("themeMode", null), ThemeMode.SYSTEM),
            accent = readEnum(p.getString("accent", null), AccentOption.BLUE),
            cornerStyle = readEnum(p.getString("cornerStyle", null), CornerStyle.SOFT),
            rowDensity = readEnum(p.getString("rowDensity", null), RowDensity.COMFORTABLE),
            cardStyle = readEnum(p.getString("cardStyle", null), CardStyle.GROUPED),
            motionFeel = readEnum(p.getString("motionFeel", null), MotionFeel.SMOOTH),
            glassIntensity = readEnum(p.getString("glassIntensity", null), GlassIntensity.REGULAR),
            showThumbnails = p.getBoolean("showThumbnails", true),
            showExtensions = p.getBoolean("showExtensions", true),
            showMetadata = p.getBoolean("showMetadata", true),
            hapticsEnabled = p.getBoolean("hapticsEnabled", true),
            defaultTab = readEnum(p.getString("defaultTab", null), AppTab.BROWSE),
            defaultGridView = p.getBoolean("defaultGridView", false),
            showHidden = p.getBoolean("showHidden", false),
            foldersFirst = p.getBoolean("foldersFirst", true),
            confirmDelete = p.getBoolean("confirmDelete", true),
            globalSearch = p.getBoolean("globalSearch", false),
            transferBuffer = readEnum(p.getString("transferBuffer", null), TransferBufferPreset.TURBO),
            pinnedFolders = p.getStringSet("pinnedFolders", emptySet())?.toSet() ?: emptySet()
        )
    }

    fun save(context: Context, s: AppSettings) {
        prefs(context).edit()
            .putString("themeMode", s.themeMode.name)
            .putString("accent", s.accent.name)
            .putString("cornerStyle", s.cornerStyle.name)
            .putString("rowDensity", s.rowDensity.name)
            .putString("cardStyle", s.cardStyle.name)
            .putString("motionFeel", s.motionFeel.name)
            .putString("glassIntensity", s.glassIntensity.name)
            .putBoolean("showThumbnails", s.showThumbnails)
            .putBoolean("showExtensions", s.showExtensions)
            .putBoolean("showMetadata", s.showMetadata)
            .putBoolean("hapticsEnabled", s.hapticsEnabled)
            .putString("defaultTab", s.defaultTab.name)
            .putBoolean("defaultGridView", s.defaultGridView)
            .putBoolean("showHidden", s.showHidden)
            .putBoolean("foldersFirst", s.foldersFirst)
            .putBoolean("confirmDelete", s.confirmDelete)
            .putBoolean("globalSearch", s.globalSearch)
            .putString("transferBuffer", s.transferBuffer.name)
            .putStringSet("pinnedFolders", s.pinnedFolders)
            .apply()
    }
}
