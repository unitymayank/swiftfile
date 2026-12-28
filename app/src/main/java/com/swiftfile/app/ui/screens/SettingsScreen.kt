package com.swiftfile.app.ui.screens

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.swiftfile.app.data.AccentOption
import com.swiftfile.app.data.AppSettings
import com.swiftfile.app.data.AppTab
import com.swiftfile.app.data.CardStyle
import com.swiftfile.app.data.CornerStyle
import com.swiftfile.app.data.FastTransferEngine
import com.swiftfile.app.data.GlassIntensity
import com.swiftfile.app.data.MotionFeel
import com.swiftfile.app.data.RowDensity
import com.swiftfile.app.data.ThemeMode
import com.swiftfile.app.data.TransferBufferPreset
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
    val palette = LocalSwiftPalette.current
    val cardShape = RoundedCornerShape(palette.cardRadius)

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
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
                elevation = 3.dp,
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
                            .background(palette.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SwiftIcons.FolderFilled,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (settings.showExtensions) "DesignSystem.fig" else "DesignSystem",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = palette.label
                        )
                        if (settings.showMetadata) {
                            Text(
                                text = "4.2 MB  ·  Live preview",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.labelSecondary
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.accent)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = settings.glassIntensity.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // APPEARANCE SECTION
        item(key = "sec_appearance") {
            SettingsGroup(title = "APPEARANCE", settings = settings) {
                // Theme Mode
                SettingsBlock(title = "Theme", icon = SwiftIcons.Palette, iconTint = palette.accent) {
                    SegmentedChips(
                        options = ThemeMode.entries,
                        selected = settings.themeMode,
                        label = { it.label },
                        onSelect = { onUpdate(settings.copy(themeMode = it)) }
                    )
                }
                SettingsDivider()

                // Accent Color
                SettingsBlock(title = "Accent Color", icon = SwiftIcons.Sparkles, iconTint = palette.purple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AccentOption.entries.forEach { option ->
                            val swatch = Color(if (palette.isDark) option.darkHex else option.lightHex)
                            val isSelected = option == settings.accent
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .then(
                                        if (isSelected) Modifier.border(2.5.dp, palette.label, CircleShape)
                                        else Modifier
                                    )
                                    .clickable { onUpdate(settings.copy(accent = option)) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        SwiftIcons.Check,
                                        contentDescription = option.label,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                SettingsDivider()

                // Liquid Glass Intensity
                SettingsBlock(title = "Liquid Glass", icon = SwiftIcons.Layers, iconTint = palette.teal) {
                    SegmentedChips(
                        options = GlassIntensity.entries,
                        selected = settings.glassIntensity,
                        label = { it.label },
                        onSelect = { onUpdate(settings.copy(glassIntensity = it)) }
                    )
                }
                SettingsDivider()

                // Corner Style
                SettingsBlock(title = "Corners", icon = SwiftIcons.GridView, iconTint = palette.orange) {
                    SegmentedChips(
                        options = CornerStyle.entries,
                        selected = settings.cornerStyle,
                        label = { it.label },
                        onSelect = { onUpdate(settings.copy(cornerStyle = it)) }
                    )
                }
                SettingsDivider()

                // Row Density
                SettingsBlock(title = "Row Density", icon = SwiftIcons.ListView, iconTint = palette.green) {
                    SegmentedChips(
                        options = RowDensity.entries,
                        selected = settings.rowDensity,
                        label = { it.label },
                        onSelect = { onUpdate(settings.copy(rowDensity = it)) }
                    )
                }
                SettingsDivider()

                // Card Style
                SettingsBlock(title = "List Style", icon = SwiftIcons.Document, iconTint = palette.accent) {
                    SegmentedChips(
                        options = CardStyle.entries,
                        selected = settings.cardStyle,
                        label = { it.label },
                        onSelect = { onUpdate(settings.copy(cardStyle = it)) }
                    )
                }
                SettingsDivider()

                // Animation Feel
                SettingsBlock(title = "Animations", icon = SwiftIcons.Bolt, iconTint = palette.pink) {
                    SegmentedChips(
                        options = MotionFeel.entries,
                        selected = settings.motionFeel,
                        label = { it.label },
                        onSelect = { onUpdate(settings.copy(motionFeel = it)) }
                    )
                }
                SettingsDivider()

                SettingsToggleRow(
                    title = "Show image thumbnails",
                    icon = SwiftIcons.Image,
                    iconTint = palette.green,
                    checked = settings.showThumbnails,
                    onCheckedChange = { onUpdate(settings.copy(showThumbnails = it)) }
                )
                SettingsDivider()

                SettingsToggleRow(
                    title = "Show file extensions",
                    icon = SwiftIcons.Document,
                    iconTint = palette.gray,
                    checked = settings.showExtensions,
                    onCheckedChange = { onUpdate(settings.copy(showExtensions = it)) }
                )
                SettingsDivider()

                SettingsToggleRow(
                    title = "Show size & date details",
                    icon = SwiftIcons.Info,
                    iconTint = palette.teal,
                    checked = settings.showMetadata,
                    onCheckedChange = { onUpdate(settings.copy(showMetadata = it)) }
                )
                SettingsDivider()

                SettingsToggleRow(
                    title = "Haptic feedback",
                    icon = SwiftIcons.Bolt,
                    iconTint = palette.orange,
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { onUpdate(settings.copy(hapticsEnabled = it)) }
                )
            }
        }

        // FILE MANAGER SECTION
        item(key = "sec_fm") {
            SettingsGroup(title = "FILE MANAGER", settings = settings) {
                SettingsBlock(title = "Start Tab", icon = SwiftIcons.FolderFilled, iconTint = palette.accent) {
                    SegmentedChips(
                        options = listOf(AppTab.RECENTS, AppTab.BROWSE, AppTab.STORAGE),
                        selected = settings.defaultTab,
                        label = { it.label },
                        onSelect = { onUpdate(settings.copy(defaultTab = it)) }
                    )
                }
                SettingsDivider()

                SettingsBlock(title = "Transfer Buffer", icon = SwiftIcons.Bolt, iconTint = palette.orange) {
                    SegmentedChips(
                        options = TransferBufferPreset.entries,
                        selected = settings.transferBuffer,
                        label = { it.label },
                        onSelect = { onUpdate(settings.copy(transferBuffer = it)) }
                    )
                }
                SettingsDivider()

                SettingsToggleRow(
                    title = "Open in Grid view by default",
                    icon = SwiftIcons.GridView,
                    iconTint = palette.purple,
                    checked = settings.defaultGridView,
                    onCheckedChange = { onUpdate(settings.copy(defaultGridView = it)) }
                )
                SettingsDivider()

                SettingsToggleRow(
                    title = "Show hidden files",
                    icon = SwiftIcons.FolderOutline,
                    iconTint = palette.gray,
                    checked = settings.showHidden,
                    onCheckedChange = { onUpdate(settings.copy(showHidden = it)) }
                )
                SettingsDivider()

                SettingsToggleRow(
                    title = "Keep folders on top",
                    icon = SwiftIcons.Sort,
                    iconTint = palette.teal,
                    checked = settings.foldersFirst,
                    onCheckedChange = { onUpdate(settings.copy(foldersFirst = it)) }
                )
                SettingsDivider()

                SettingsToggleRow(
                    title = "Global search from anywhere",
                    icon = SwiftIcons.Search,
                    iconTint = palette.accent,
                    checked = settings.globalSearch,
                    onCheckedChange = { onUpdate(settings.copy(globalSearch = it)) }
                )
                SettingsDivider()

                SettingsToggleRow(
                    title = "Confirm before delete",
                    icon = SwiftIcons.Shield,
                    iconTint = palette.red,
                    checked = settings.confirmDelete,
                    onCheckedChange = { onUpdate(settings.copy(confirmDelete = it)) }
                )
            }
        }

        // CACHE & ABOUT SECTION
        item(key = "sec_about") {
            SettingsGroup(title = "CACHE & ABOUT", settings = settings) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onClearCache)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(SwiftIcons.Trash, palette.orange)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Clear thumbnail cache",
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.label,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = FastTransferEngine.formatBytes(cacheBytes.toLong()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.labelSecondary
                    )
                }
                SettingsDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onResetAppearance)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(SwiftIcons.Refresh, palette.accent)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Reset appearance defaults",
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.accentText
                    )
                }
                SettingsDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(SwiftIcons.Info, palette.green)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("SwiftFile", style = MaterialTheme.typography.bodyLarge, color = palette.label)
                        Text(
                            "Zero-copy NIO · Liquid Glass · SHA-256 Tools",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.labelSecondary
                        )
                    }
                    Text("v3.0.0", style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary)
                }
            }
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    settings: AppSettings,
    content: @Composable () -> Unit
) {
    val palette = LocalSwiftPalette.current
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = palette.labelSecondary,
            modifier = Modifier.padding(start = 12.dp, bottom = 6.dp)
        )
        LiquidGlassSurface(
            shape = RoundedCornerShape(palette.cardRadius),
            intensity = settings.glassIntensity,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(content = { content() })
        }
    }
}

@Composable
private fun SettingsBlock(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    content: @Composable () -> Unit
) {
    val palette = LocalSwiftPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SettingsIconBadge(icon, iconTint)
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, color = palette.label)
        }
        content()
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalSwiftPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon, iconTint)
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.label,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = palette.accent)
        )
    }
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun SettingsDivider() {
    val palette = LocalSwiftPalette.current
    HorizontalDivider(
        thickness = 0.5.dp,
        color = palette.separator,
        modifier = Modifier.padding(start = 58.dp)
    )
}

@Composable
private fun <T> SegmentedChips(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    val palette = LocalSwiftPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(palette.bgPill)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val bg by animateColorAsState(
                targetValue = if (isSelected) palette.accent else Color.Transparent,
                animationSpec = tween(160),
                label = "segBg"
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) Color.White else palette.label,
                animationSpec = tween(160),
                label = "segFg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .clickable { onSelect(option) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(option),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1
                )
            }
        }
    }
}
