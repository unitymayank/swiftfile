package com.swiftfile.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.swiftfile.app.data.AppSettings
import com.swiftfile.app.data.FastTransferEngine
import com.swiftfile.app.data.FileCategory
import com.swiftfile.app.data.StorageBreakdown
import com.swiftfile.app.ui.icons.SwiftIcons
import com.swiftfile.app.ui.theme.LiquidGlassSurface
import com.swiftfile.app.ui.theme.LocalSwiftPalette

@Composable
fun StorageScreenV3(
    breakdown: StorageBreakdown,
    settings: AppSettings,
    onRefresh: () -> Unit,
    onOpenCategory: (FileCategory) -> Unit,
    onOpenDuplicates: () -> Unit,
    onOpenLargeFiles: () -> Unit,
    onSweepEmptyFolders: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    val cardShape = RoundedCornerShape(palette.cardRadius)
    val total = breakdown.snapshot.totalBytes.coerceAtLeast(1L)
    val used = breakdown.snapshot.usedBytes
    val free = breakdown.snapshot.freeBytes

    val rows = remember(breakdown, palette) {
        listOf(
            Triple(FileCategory.IMAGES, breakdown.imagesBytes, palette.green),
            Triple(FileCategory.VIDEO, breakdown.videoBytes, palette.purple),
            Triple(FileCategory.AUDIO, breakdown.audioBytes, palette.pink),
            Triple(FileCategory.DOCS, breakdown.docsBytes, palette.accent),
            Triple(FileCategory.APKS, breakdown.apksBytes, palette.teal)
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(key = "hdr") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Storage",
                    style = MaterialTheme.typography.displaySmall,
                    color = palette.label,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRefresh) {
                    Icon(
                        SwiftIcons.Refresh,
                        contentDescription = "Rescan storage",
                        tint = palette.accent,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        // Liquid Glass Segmented Overview Card
        item(key = "overview") {
            LiquidGlassSurface(
                shape = cardShape,
                intensity = settings.glassIntensity,
                elevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("On My Device", style = MaterialTheme.typography.titleMedium, color = palette.label)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${FastTransferEngine.formatBytes(used)} of ${FastTransferEngine.formatBytes(total)} used",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.labelSecondary
                            )
                        }
                        Text(
                            text = "${FastTransferEngine.formatBytes(free)} free",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.accentText
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.bgPill),
                        horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                    ) {
                        rows.forEach { (_, bytes, color) ->
                            val frac = (bytes.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
                            if (frac > 0.008f) {
                                Box(Modifier.weight(frac).fillMaxHeight().background(color))
                            }
                        }
                        val otherFrac = (breakdown.otherBytes.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
                        if (otherFrac > 0.008f) {
                            Box(Modifier.weight(otherFrac).fillMaxHeight().background(palette.gray))
                        }
                        val freeFrac = (free.toDouble() / total.toDouble()).toFloat().coerceIn(0.01f, 1f)
                        Spacer(modifier = Modifier.weight(freeFrac))
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (breakdown.scanning) "Scanning files… (${breakdown.fileCount} indexed)"
                        else "${breakdown.fileCount} files scanned in shared storage",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.labelSecondary
                    )
                }
            }
        }

        // SMART TOOLS (Unique Advanced Features)
        item(key = "tools") {
            Column {
                Text(
                    text = "SMART TOOLS",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.labelSecondary,
                    modifier = Modifier.padding(start = 12.dp, bottom = 6.dp)
                )
                LiquidGlassSurface(
                    shape = cardShape,
                    intensity = settings.glassIntensity,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ToolRow(
                            icon = SwiftIcons.Copy,
                            tint = palette.purple,
                            title = "Duplicate Finder",
                            subtitle = "3-stage SHA-256 scan to reclaim space",
                            onClick = onOpenDuplicates
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 66.dp))
                        ToolRow(
                            icon = SwiftIcons.Sparkles,
                            tint = palette.orange,
                            title = "Large File Cleaner",
                            subtitle = "Find files taking 10 MB or more",
                            onClick = onOpenLargeFiles
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 66.dp))
                        ToolRow(
                            icon = SwiftIcons.Trash,
                            tint = palette.red,
                            title = "Empty Folder Sweeper",
                            subtitle = "Clean up leftover empty directories",
                            onClick = onSweepEmptyFolders
                        )
                    }
                }
            }
        }

        // Category breakdown grouped glass list
        item(key = "categories") {
            Column {
                Text(
                    text = "CATEGORIES",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.labelSecondary,
                    modifier = Modifier.padding(start = 12.dp, bottom = 6.dp)
                )
                LiquidGlassSurface(
                    shape = cardShape,
                    intensity = settings.glassIntensity,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        rows.forEachIndexed { idx, (cat, bytes, color) ->
                            val icon = when (cat) {
                                FileCategory.IMAGES -> SwiftIcons.Image
                                FileCategory.VIDEO -> SwiftIcons.Video
                                FileCategory.AUDIO -> SwiftIcons.Audio
                                FileCategory.DOCS -> SwiftIcons.Document
                                FileCategory.ARCHIVES -> SwiftIcons.Archive
                                FileCategory.APKS -> SwiftIcons.PackageApk
                                FileCategory.ALL -> SwiftIcons.FolderFilled
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenCategory(cat) }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(palette.iconRadius))
                                        .background(color.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Text(cat.label, style = MaterialTheme.typography.bodyLarge, color = palette.label, modifier = Modifier.weight(1f))
                                Text(
                                    FastTransferEngine.formatBytes(bytes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.labelSecondary
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(SwiftIcons.ChevronRight, contentDescription = null, tint = palette.labelTertiary, modifier = Modifier.size(16.dp))
                            }
                            if (idx < rows.lastIndex) {
                                HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 66.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(palette.iconRadius))
                .background(tint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = palette.label)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = palette.labelSecondary)
        }
        Icon(SwiftIcons.ChevronRight, contentDescription = null, tint = palette.labelTertiary, modifier = Modifier.size(16.dp))
    }
}
