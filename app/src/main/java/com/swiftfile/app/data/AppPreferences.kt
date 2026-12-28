package com.swiftfile.app.data

import android.content.Context
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("AMOLED"),
    EINK("E-Ink")
}

enum class AccentOption(val label: String, val lightHex: Long, val darkHex: Long) {
    BLUE("Blue", 0xFF007AFF, 0xFF0A84FF),
    INDIGO("Indigo", 0xFF5856D6, 0xFF7D7AFF),
    PURPLE("Purple", 0xFFAF52DE, 0xFFBF5AF2),
    PINK("Pink", 0xFFFF2D55, 0xFFFF375F),
    ORANGE("Orange", 0xFFD96B00, 0xFFFF9F0A),
    GREEN("Green", 0xFF1F9D45, 0xFF30D158)
}

enum class FolderColorOption(val label: String, val lightHex: Long, val darkHex: Long) {
    MATCH("Accent", 0L, 0L),
    SKY("Sky", 0xFF0A84FF, 0xFF5AC8FA),
    AMBER("Amber", 0xFFE68A00, 0xFFFFB340),
    MINT("Mint", 0xFF00A389, 0xFF30D1B8),
    SLATE("Slate", 0xFF5C6673, 0xFF98A2B3)
}

enum class CornerStyle(val label: String, val cardDp: Int, val iconDp: Int) {
    SHARP("Sharp", 10, 7),
    SOFT("Soft", 16, 11),
    PILL("Round", 22, 14)
}

enum class RowDensity(val label: String, val verticalPadDp: Int, val iconSizeDp: Int) {
    COMPACT("Compact", 7, 36),
    COMFORTABLE("Balanced", 11, 44),
    SPACIOUS("Spacious", 15, 48)
}

enum class FontScaleOption(val label: String, val factor: Float) {
    SMALL("Small", 0.90f),
    NORMAL("Normal", 1.0f),
    LARGE("Large", 1.12f)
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

enum class GlassIntensity(val label: String, val lightAlpha: Float, val darkAlpha: Float) {
    SUBTLE("Subtle", 0.84f, 0.78f),
    REGULAR("Regular", 0.68f, 0.62f),
    VIBRANT("Vibrant", 0.50f, 0.44f),
    SOLID("Solid", 0.98f, 0.96f)
}

enum class TransferBufferPreset(val label: String, val chunkBytes: Long) {
    BALANCED("2 MB", 2L * 1024L * 1024L),
    TURBO("4 MB", 4L * 1024L * 1024L),
    ULTRA("8 MB", 8L * 1024L * 1024L)
}

enum class TrashRetention(val label: String, val days: Int) {
    DAYS_7("7d", 7),
    DAYS_14("14d", 14),
    DAYS_30("30d", 30),
    DAYS_90("90d", 90)
}

enum class DateFormatOption(val label: String, val pattern: String) {
    SHORT("d MMM", "d MMM"),
    ISO("YYYY-MM-DD", "yyyy-MM-dd"),
    FULL("MMM d, yy", "MMM d, yy")
}

enum class SizeFormatOption(val label: String, val base: Double) {
    BINARY("KiB/MiB", 1024.0),
    DECIMAL("KB/MB", 1000.0)
}

@Immutable
data class AppSettings(
    // Appearance
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accent: AccentOption = AccentOption.BLUE,
    val folderColor: FolderColorOption = FolderColorOption.MATCH,
    val cornerStyle: CornerStyle = CornerStyle.SOFT,
    val rowDensity: RowDensity = RowDensity.COMFORTABLE,
    val fontScale: FontScaleOption = FontScaleOption.NORMAL,
    val cardStyle: CardStyle = CardStyle.GROUPED,
    val motionFeel: MotionFeel = MotionFeel.SMOOTH,
    val glassIntensity: GlassIntensity = GlassIntensity.REGULAR,
    val showThumbnails: Boolean = true,
    val showDividers: Boolean = true,
    val showExtensions: Boolean = true,
    val showMetadata: Boolean = true,
    val hapticsEnabled: Boolean = true,
    // File Manager Behavior
    val defaultTab: AppTab = AppTab.BROWSE,
    val defaultViewMode: ViewMode = ViewMode.DETAILED,
    val showHidden: Boolean = false,
    val foldersFirst: Boolean = true,
    val confirmDelete: Boolean = true,
    val useTrash: Boolean = true,
    val trashRetention: TrashRetention = TrashRetention.DAYS_30,
    val globalSearch: Boolean = false,
    val keepScreenOn: Boolean = true,
    val dateFormat: DateFormatOption = DateFormatOption.SHORT,
    val sizeFormat: SizeFormatOption = SizeFormatOption.BINARY,
    val transferBuffer: TransferBufferPreset = TransferBufferPreset.TURBO,
    // Pinned favorite folder paths
    val pinnedFolders: Set<String> = emptySet(),
    // Favorited audio track paths (persisted for Sound mini player)
    val favoriteAudioPaths: Set<String> = emptySet()
)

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
            folderColor = readEnum(p.getString("folderColor", null), FolderColorOption.MATCH),
            cornerStyle = readEnum(p.getString("cornerStyle", null), CornerStyle.SOFT),
            rowDensity = readEnum(p.getString("rowDensity", null), RowDensity.COMFORTABLE),
            fontScale = readEnum(p.getString("fontScale", null), FontScaleOption.NORMAL),
            cardStyle = readEnum(p.getString("cardStyle", null), CardStyle.GROUPED),
            motionFeel = readEnum(p.getString("motionFeel", null), MotionFeel.SMOOTH),
            glassIntensity = readEnum(p.getString("glassIntensity", null), GlassIntensity.REGULAR),
            showThumbnails = p.getBoolean("showThumbnails", true),
            showDividers = p.getBoolean("showDividers", true),
            showExtensions = p.getBoolean("showExtensions", true),
            showMetadata = p.getBoolean("showMetadata", true),
            hapticsEnabled = p.getBoolean("hapticsEnabled", true),
            defaultTab = readEnum(p.getString("defaultTab", null), AppTab.BROWSE),
            defaultViewMode = readEnum(p.getString("defaultViewMode", null), ViewMode.DETAILED),
            showHidden = p.getBoolean("showHidden", false),
            foldersFirst = p.getBoolean("foldersFirst", true),
            confirmDelete = p.getBoolean("confirmDelete", true),
            useTrash = p.getBoolean("useTrash", true),
            trashRetention = readEnum(p.getString("trashRetention", null), TrashRetention.DAYS_30),
            globalSearch = p.getBoolean("globalSearch", false),
            keepScreenOn = p.getBoolean("keepScreenOn", true),
            dateFormat = readEnum(p.getString("dateFormat", null), DateFormatOption.SHORT),
            sizeFormat = readEnum(p.getString("sizeFormat", null), SizeFormatOption.BINARY),
            transferBuffer = readEnum(p.getString("transferBuffer", null), TransferBufferPreset.TURBO),
            pinnedFolders = p.getStringSet("pinnedFolders", emptySet())?.toSet() ?: emptySet(),
            favoriteAudioPaths = p.getStringSet("favoriteAudioPaths", emptySet())?.toSet() ?: emptySet()
        )
    }

    fun save(context: Context, s: AppSettings) {
        prefs(context).edit()
            .putString("themeMode", s.themeMode.name)
            .putString("accent", s.accent.name)
            .putString("folderColor", s.folderColor.name)
            .putString("cornerStyle", s.cornerStyle.name)
            .putString("rowDensity", s.rowDensity.name)
            .putString("fontScale", s.fontScale.name)
            .putString("cardStyle", s.cardStyle.name)
            .putString("motionFeel", s.motionFeel.name)
            .putString("glassIntensity", s.glassIntensity.name)
            .putBoolean("showThumbnails", s.showThumbnails)
            .putBoolean("showDividers", s.showDividers)
            .putBoolean("showExtensions", s.showExtensions)
            .putBoolean("showMetadata", s.showMetadata)
            .putBoolean("hapticsEnabled", s.hapticsEnabled)
            .putString("defaultTab", s.defaultTab.name)
            .putString("defaultViewMode", s.defaultViewMode.name)
            .putBoolean("showHidden", s.showHidden)
            .putBoolean("foldersFirst", s.foldersFirst)
            .putBoolean("confirmDelete", s.confirmDelete)
            .putBoolean("useTrash", s.useTrash)
            .putString("trashRetention", s.trashRetention.name)
            .putBoolean("globalSearch", s.globalSearch)
            .putBoolean("keepScreenOn", s.keepScreenOn)
            .putString("dateFormat", s.dateFormat.name)
            .putString("sizeFormat", s.sizeFormat.name)
            .putString("transferBuffer", s.transferBuffer.name)
            .putStringSet("pinnedFolders", s.pinnedFolders)
            .putStringSet("favoriteAudioPaths", s.favoriteAudioPaths)
            .apply()
    }

    fun exportJson(s: AppSettings): String {
        val obj = JSONObject()
        obj.put("themeMode", s.themeMode.name)
        obj.put("accent", s.accent.name)
        obj.put("folderColor", s.folderColor.name)
        obj.put("cornerStyle", s.cornerStyle.name)
        obj.put("rowDensity", s.rowDensity.name)
        obj.put("fontScale", s.fontScale.name)
        obj.put("cardStyle", s.cardStyle.name)
        obj.put("motionFeel", s.motionFeel.name)
        obj.put("glassIntensity", s.glassIntensity.name)
        obj.put("showThumbnails", s.showThumbnails)
        obj.put("showDividers", s.showDividers)
        obj.put("showExtensions", s.showExtensions)
        obj.put("showMetadata", s.showMetadata)
        obj.put("hapticsEnabled", s.hapticsEnabled)
        obj.put("defaultTab", s.defaultTab.name)
        obj.put("defaultViewMode", s.defaultViewMode.name)
        obj.put("showHidden", s.showHidden)
        obj.put("foldersFirst", s.foldersFirst)
        obj.put("confirmDelete", s.confirmDelete)
        obj.put("useTrash", s.useTrash)
        obj.put("trashRetention", s.trashRetention.name)
        obj.put("globalSearch", s.globalSearch)
        obj.put("keepScreenOn", s.keepScreenOn)
        obj.put("dateFormat", s.dateFormat.name)
        obj.put("sizeFormat", s.sizeFormat.name)
        obj.put("transferBuffer", s.transferBuffer.name)
        val pins = JSONArray()
        s.pinnedFolders.forEach { pins.put(it) }
        obj.put("pinnedFolders", pins)
        val favs = JSONArray()
        s.favoriteAudioPaths.forEach { favs.put(it) }
        obj.put("favoriteAudioPaths", favs)
        return obj.toString(2)
    }

    fun importJson(raw: String, fallback: AppSettings): AppSettings? {
        return try {
            val obj = JSONObject(raw)
            val pins = mutableSetOf<String>()
            obj.optJSONArray("pinnedFolders")?.let { arr ->
                for (i in 0 until arr.length()) arr.optString(i)?.takeIf { it.isNotBlank() }?.let { pins.add(it) }
            }
            val favs = mutableSetOf<String>()
            obj.optJSONArray("favoriteAudioPaths")?.let { arr ->
                for (i in 0 until arr.length()) arr.optString(i)?.takeIf { it.isNotBlank() }?.let { favs.add(it) }
            }
            fallback.copy(
                themeMode = readEnum(obj.optString("themeMode", fallback.themeMode.name), fallback.themeMode),
                accent = readEnum(obj.optString("accent", fallback.accent.name), fallback.accent),
                folderColor = readEnum(obj.optString("folderColor", fallback.folderColor.name), fallback.folderColor),
                cornerStyle = readEnum(obj.optString("cornerStyle", fallback.cornerStyle.name), fallback.cornerStyle),
                rowDensity = readEnum(obj.optString("rowDensity", fallback.rowDensity.name), fallback.rowDensity),
                fontScale = readEnum(obj.optString("fontScale", fallback.fontScale.name), fallback.fontScale),
                cardStyle = readEnum(obj.optString("cardStyle", fallback.cardStyle.name), fallback.cardStyle),
                motionFeel = readEnum(obj.optString("motionFeel", fallback.motionFeel.name), fallback.motionFeel),
                glassIntensity = readEnum(obj.optString("glassIntensity", fallback.glassIntensity.name), fallback.glassIntensity),
                showThumbnails = obj.optBoolean("showThumbnails", fallback.showThumbnails),
                showDividers = obj.optBoolean("showDividers", fallback.showDividers),
                showExtensions = obj.optBoolean("showExtensions", fallback.showExtensions),
                showMetadata = obj.optBoolean("showMetadata", fallback.showMetadata),
                hapticsEnabled = obj.optBoolean("hapticsEnabled", fallback.hapticsEnabled),
                defaultTab = readEnum(obj.optString("defaultTab", fallback.defaultTab.name), fallback.defaultTab),
                defaultViewMode = readEnum(obj.optString("defaultViewMode", fallback.defaultViewMode.name), fallback.defaultViewMode),
                showHidden = obj.optBoolean("showHidden", fallback.showHidden),
                foldersFirst = obj.optBoolean("foldersFirst", fallback.foldersFirst),
                confirmDelete = obj.optBoolean("confirmDelete", fallback.confirmDelete),
                useTrash = obj.optBoolean("useTrash", fallback.useTrash),
                trashRetention = readEnum(obj.optString("trashRetention", fallback.trashRetention.name), fallback.trashRetention),
                globalSearch = obj.optBoolean("globalSearch", fallback.globalSearch),
                keepScreenOn = obj.optBoolean("keepScreenOn", fallback.keepScreenOn),
                dateFormat = readEnum(obj.optString("dateFormat", fallback.dateFormat.name), fallback.dateFormat),
                sizeFormat = readEnum(obj.optString("sizeFormat", fallback.sizeFormat.name), fallback.sizeFormat),
                transferBuffer = readEnum(obj.optString("transferBuffer", fallback.transferBuffer.name), fallback.transferBuffer),
                pinnedFolders = if (pins.isEmpty()) fallback.pinnedFolders else pins,
                favoriteAudioPaths = if (favs.isEmpty()) fallback.favoriteAudioPaths else favs
            )
        } catch (_: Exception) {
            null
        }
    }
}
