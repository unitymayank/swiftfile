package com.swiftfile.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.swiftfile.app.data.AccentOption
import com.swiftfile.app.data.AppPreferences
import com.swiftfile.app.data.AppSettings
import com.swiftfile.app.data.AppTab
import com.swiftfile.app.data.CardStyle
import com.swiftfile.app.data.CornerStyle
import com.swiftfile.app.data.DateFormatOption
import com.swiftfile.app.data.FastTransferEngine
import com.swiftfile.app.data.FolderColorOption
import com.swiftfile.app.data.FontScaleOption
import com.swiftfile.app.data.GlassIntensity
import com.swiftfile.app.data.MotionFeel
import com.swiftfile.app.data.PasswordVault
import com.swiftfile.app.data.RowDensity
import com.swiftfile.app.data.SizeFormatOption
import com.swiftfile.app.data.ThemeMode
import com.swiftfile.app.data.TransferBufferPreset
import com.swiftfile.app.data.TrashRetention
import com.swiftfile.app.data.ViewMode
import com.swiftfile.app.ui.icons.SwiftIcons
import com.swiftfile.app.ui.theme.LiquidGlassSurface
import com.swiftfile.app.ui.theme.LocalSwiftPalette

@Composable
fun SettingsScreen(
    settings: AppSettings,
    cacheBytes: Int,
    onUpdate: (AppSettings) -> Unit,
    onClearCache: () -> Unit,
    onResetAppearance: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalSwiftPalette.current
    val cardShape = RoundedCornerShape(palette.cardRadius)

    var showVaultDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var savedPasswords by remember { mutableStateOf(PasswordVault.list(context)) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(key = "hdr") {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.displaySmall,
                color = palette.label,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Live Appearance Preview Card
        item(key = "preview") {
            LiquidGlassSurface(
                shape = cardShape,
                intensity = settings.glassIntensity,
                elevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = palette.rowVerticalPadDp.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(palette.rowIconSizeDp.dp)
                            .clip(RoundedCornerShape(palette.iconRadius))
                            .background(palette.folderTint.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(SwiftIcons.FolderFilled, contentDescription = null, tint = palette.folderTint, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (settings.showExtensions) "SwiftFile.apk" else "SwiftFile",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = palette.label
                        )
                        if (settings.showMetadata) {
                            Text("4.2 MB  ·  Live preview", style = MaterialTheme.typography.labelMedium, color = palette.labelSecondary)
                        }
                    }
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(palette.accent).padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(settings.themeMode.label, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
        }

        // APPEARANCE STUDIO
        item(key = "sec_appearance") {
            SettingsGroup(title = "APPEARANCE", settings = settings) {
                SettingsBlock("Theme", SwiftIcons.Palette, palette.accent) {
                    SegmentedChips(ThemeMode.entries, settings.themeMode, { it.label }) {
                        onUpdate(settings.copy(themeMode = it))
                    }
                }
                SettingsDivider()

                SettingsBlock("Accent Color", SwiftIcons.Sparkles, palette.purple) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        AccentOption.entries.forEach { option ->
                            val swatch = Color(if (palette.isDark) option.darkHex else option.lightHex)
                            val isSel = option == settings.accent
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .then(if (isSel) Modifier.border(2.5.dp, palette.label, CircleShape) else Modifier)
                                    .clickable { onUpdate(settings.copy(accent = option)) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSel) Icon(SwiftIcons.Check, contentDescription = option.label, tint = Color.White, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
                SettingsDivider()

                SettingsBlock("Folder Color", SwiftIcons.FolderFilled, palette.folderTint) {
                    SegmentedChips(FolderColorOption.entries, settings.folderColor, { it.label }) {
                        onUpdate(settings.copy(folderColor = it))
                    }
                }
                SettingsDivider()

                SettingsBlock("Liquid Glass", SwiftIcons.Layers, palette.teal) {
                    SegmentedChips(GlassIntensity.entries, settings.glassIntensity, { it.label }) {
                        onUpdate(settings.copy(glassIntensity = it))
                    }
                }
                SettingsDivider()

                SettingsBlock("Corners", SwiftIcons.GridView, palette.orange) {
                    SegmentedChips(CornerStyle.entries, settings.cornerStyle, { it.label }) {
                        onUpdate(settings.copy(cornerStyle = it))
                    }
                }
                SettingsDivider()

                SettingsBlock("Row Density", SwiftIcons.ListView, palette.green) {
                    SegmentedChips(RowDensity.entries, settings.rowDensity, { it.label }) {
                        onUpdate(settings.copy(rowDensity = it))
                    }
                }
                SettingsDivider()

                SettingsBlock("Font Size", SwiftIcons.Document, palette.accent) {
                    SegmentedChips(FontScaleOption.entries, settings.fontScale, { it.label }) {
                        onUpdate(settings.copy(fontScale = it))
                    }
                }
                SettingsDivider()

                SettingsBlock("List Style", SwiftIcons.Layers, palette.purple) {
                    SegmentedChips(CardStyle.entries, settings.cardStyle, { it.label }) {
                        onUpdate(settings.copy(cardStyle = it))
                    }
                }
                SettingsDivider()

                SettingsBlock("Animations", SwiftIcons.Bolt, palette.pink) {
                    SegmentedChips(MotionFeel.entries, settings.motionFeel, { it.label }) {
                        onUpdate(settings.copy(motionFeel = it))
                    }
                }
                SettingsDivider()

                SettingsToggleRow("Show rich thumbnails", SwiftIcons.Image, palette.green, settings.showThumbnails) {
                    onUpdate(settings.copy(showThumbnails = it))
                }
                SettingsDivider()
                SettingsToggleRow("Show row dividers", SwiftIcons.ListView, palette.gray, settings.showDividers) {
                    onUpdate(settings.copy(showDividers = it))
                }
                SettingsDivider()
                SettingsToggleRow("Show file extensions", SwiftIcons.Document, palette.teal, settings.showExtensions) {
                    onUpdate(settings.copy(showExtensions = it))
                }
                SettingsDivider()
                SettingsToggleRow("Show size & date details", SwiftIcons.Info, palette.accent, settings.showMetadata) {
                    onUpdate(settings.copy(showMetadata = it))
                }
                SettingsDivider()
                SettingsToggleRow("Haptic feedback", SwiftIcons.Bolt, palette.orange, settings.hapticsEnabled) {
                    onUpdate(settings.copy(hapticsEnabled = it))
                }
            }
        }

        // FILE MANAGER BEHAVIOR
        item(key = "sec_fm") {
            SettingsGroup(title = "FILE MANAGER", settings = settings) {
                SettingsBlock("Start Tab", SwiftIcons.FolderFilled, palette.accent) {
                    SegmentedChips(listOf(AppTab.RECENTS, AppTab.BROWSE, AppTab.STORAGE), settings.defaultTab, { it.label }) {
                        onUpdate(settings.copy(defaultTab = it))
                    }
                }
                SettingsDivider()
                SettingsBlock("Default View", SwiftIcons.GridView, palette.purple) {
                    SegmentedChips(ViewMode.entries, settings.defaultViewMode, { it.label }) {
                        onUpdate(settings.copy(defaultViewMode = it))
                    }
                }
                SettingsDivider()
                SettingsBlock("Date Format", SwiftIcons.Clock, palette.teal) {
                    SegmentedChips(DateFormatOption.entries, settings.dateFormat, { it.label }) {
                        onUpdate(settings.copy(dateFormat = it))
                    }
                }
                SettingsDivider()
                SettingsBlock("Size Format", SwiftIcons.Storage, palette.orange) {
                    SegmentedChips(SizeFormatOption.entries, settings.sizeFormat, { it.label }) {
                        onUpdate(settings.copy(sizeFormat = it))
                    }
                }
                SettingsDivider()
                SettingsBlock("Transfer Buffer", SwiftIcons.Bolt, palette.green) {
                    SegmentedChips(TransferBufferPreset.entries, settings.transferBuffer, { it.label }) {
                        onUpdate(settings.copy(transferBuffer = it))
                    }
                }
                SettingsDivider()
                SettingsBlock("Trash Retention", SwiftIcons.Trash, palette.red) {
                    SegmentedChips(TrashRetention.entries, settings.trashRetention, { it.label }) {
                        onUpdate(settings.copy(trashRetention = it))
                    }
                }
                SettingsDivider()
                SettingsToggleRow("Move deletes to Trash", SwiftIcons.Restore, palette.accent, settings.useTrash) {
                    onUpdate(settings.copy(useTrash = it))
                }
                SettingsDivider()
                SettingsToggleRow("Show hidden files", SwiftIcons.FolderOutline, palette.gray, settings.showHidden) {
                    onUpdate(settings.copy(showHidden = it))
                }
                SettingsDivider()
                SettingsToggleRow("Keep folders on top", SwiftIcons.Sort, palette.teal, settings.foldersFirst) {
                    onUpdate(settings.copy(foldersFirst = it))
                }
                SettingsDivider()
                SettingsToggleRow("Global search from anywhere", SwiftIcons.Search, palette.accent, settings.globalSearch) {
                    onUpdate(settings.copy(globalSearch = it))
                }
                SettingsDivider()
                SettingsToggleRow("Keep screen on during transfers", SwiftIcons.Bolt, palette.orange, settings.keepScreenOn) {
                    onUpdate(settings.copy(keepScreenOn = it))
                }
                SettingsDivider()
                SettingsToggleRow("Confirm before delete", SwiftIcons.Shield, palette.red, settings.confirmDelete) {
                    onUpdate(settings.copy(confirmDelete = it))
                }
            }
        }

        // SECURITY, BACKUP & ABOUT
        item(key = "sec_security") {
            SettingsGroup(title = "SECURITY & BACKUP", settings = settings) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showVaultDialog = true }.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(SwiftIcons.Lock, palette.purple)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Password Vault", style = MaterialTheme.typography.bodyLarge, color = palette.label)
                        Text("Android Keystore AES-256-GCM · ${savedPasswords.size} saved", style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                    }
                    Icon(SwiftIcons.ChevronRight, contentDescription = null, tint = palette.labelTertiary, modifier = Modifier.size(16.dp))
                }
                SettingsDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                        val json = AppPreferences.exportJson(settings)
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("swiftfile_settings", json))
                        Toast.makeText(context, "Settings JSON copied to clipboard", Toast.LENGTH_SHORT).show()
                    }.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(SwiftIcons.Copy, palette.accent)
                    Spacer(Modifier.width(12.dp))
                    Text("Export settings (JSON)", style = MaterialTheme.typography.bodyLarge, color = palette.label)
                }
                SettingsDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showImportDialog = true }.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(SwiftIcons.Paste, palette.green)
                    Spacer(Modifier.width(12.dp))
                    Text("Import settings (JSON)", style = MaterialTheme.typography.bodyLarge, color = palette.label)
                }
                SettingsDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onClearCache).padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(SwiftIcons.Trash, palette.orange)
                    Spacer(Modifier.width(12.dp))
                    Text("Clear thumbnail cache", style = MaterialTheme.typography.bodyLarge, color = palette.label, modifier = Modifier.weight(1f))
                    Text(FastTransferEngine.formatBytes(cacheBytes.toLong()), style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary)
                }
                SettingsDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onResetAppearance).padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(SwiftIcons.Refresh, palette.accent)
                    Spacer(Modifier.width(12.dp))
                    Text("Reset appearance defaults", style = MaterialTheme.typography.bodyLarge, color = palette.accentText)
                }
                SettingsDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(SwiftIcons.Shield, palette.green)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("SwiftFile v4.0.0", style = MaterialTheme.typography.bodyLarge, color = palette.label)
                        Text("Zero INTERNET permission · 100% Offline", style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                    }
                }
            }
        }
    }

    if (showVaultDialog) {
        var newLabel by remember { mutableStateOf("") }
        var newSecret by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showVaultDialog = false },
            containerColor = palette.bgElevated,
            title = { Text("Encrypted Password Vault", color = palette.label) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    savedPasswords.forEach { pw ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pw.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = palette.label)
                                Text(pw.scope, style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                            }
                            IconButton(onClick = {
                                PasswordVault.remove(context, pw.id)
                                savedPasswords = PasswordVault.list(context)
                            }) { Icon(SwiftIcons.Trash, contentDescription = "Remove", tint = palette.red, modifier = Modifier.size(18.dp)) }
                        }
                    }
                    OutlinedTextField(value = newLabel, onValueChange = { newLabel = it }, label = { Text("Label (e.g. Work ZIP)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newSecret, onValueChange = { newSecret = it }, label = { Text("Password") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(enabled = newLabel.isNotBlank() && newSecret.isNotBlank(), onClick = {
                    PasswordVault.add(context, newLabel, newSecret)
                    savedPasswords = PasswordVault.list(context)
                    newLabel = ""
                    newSecret = ""
                }) { Text("Save", color = palette.accentText) }
            },
            dismissButton = { TextButton(onClick = { showVaultDialog = false }) { Text("Done", color = palette.labelSecondary) } }
        )
    }

    if (showImportDialog) {
        var raw by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = palette.bgElevated,
            title = { Text("Import Settings JSON", color = palette.label) },
            text = {
                OutlinedTextField(value = raw, onValueChange = { raw = it }, placeholder = { Text("Paste exported JSON") }, modifier = Modifier.fillMaxWidth().height(120.dp))
            },
            confirmButton = {
                TextButton(onClick = {
                    val imported = AppPreferences.importJson(raw, settings)
                    if (imported != null) {
                        onUpdate(imported)
                        Toast.makeText(context, "Settings imported", Toast.LENGTH_SHORT).show()
                        showImportDialog = false
                    } else {
                        Toast.makeText(context, "Invalid JSON", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Import", color = palette.accentText) }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("Cancel", color = palette.labelSecondary) } }
        )
    }
}

@Composable
private fun SettingsGroup(title: String, settings: AppSettings, content: @Composable () -> Unit) {
    val palette = LocalSwiftPalette.current
    Column {
        Text(title, style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary, modifier = Modifier.padding(start = 12.dp, bottom = 6.dp))
        LiquidGlassSurface(shape = RoundedCornerShape(palette.cardRadius), intensity = settings.glassIntensity, modifier = Modifier.fillMaxWidth()) {
            Column { content() }
        }
    }
}

@Composable
private fun SettingsBlock(title: String, icon: ImageVector, iconTint: Color, content: @Composable () -> Unit) {
    val palette = LocalSwiftPalette.current
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SettingsIconBadge(icon, iconTint)
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, color = palette.label)
        }
        content()
    }
}

@Composable
private fun SettingsToggleRow(title: String, icon: ImageVector, iconTint: Color, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val palette = LocalSwiftPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon, iconTint)
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = palette.label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedTrackColor = palette.accent))
    }
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)).background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp)) }
}

@Composable
private fun SettingsDivider() {
    val palette = LocalSwiftPalette.current
    HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 58.dp))
}

@Composable
private fun <T> SegmentedChips(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    val palette = LocalSwiftPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(palette.bgPill).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { option ->
            val isSel = option == selected
            val bg by animateColorAsState(if (isSel) palette.accent else Color.Transparent, tween(160), label = "segBg")
            val fg by animateColorAsState(if (isSel) Color.White else palette.label, tween(160), label = "segFg")
            Box(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).background(bg).clickable { onSelect(option) }.padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label(option), style = MaterialTheme.typography.labelSmall, fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium, color = fg, maxLines = 1)
            }
        }
    }
}
