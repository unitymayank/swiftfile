package com.swiftfile.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.swiftfile.app.data.AppSettings
import com.swiftfile.app.data.FastTransferEngine
import com.swiftfile.app.data.TrashItem
import com.swiftfile.app.ui.icons.SwiftIcons
import com.swiftfile.app.ui.theme.LiquidGlassSurface
import com.swiftfile.app.ui.theme.LocalSwiftPalette

@Composable
fun TrashScreen(
    items: List<TrashItem>,
    settings: AppSettings,
    onRestore: (TrashItem) -> Unit,
    onDeleteForever: (TrashItem) -> Unit,
    onEmptyAll: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    val cardRadius = palette.cardRadius

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Trash", style = MaterialTheme.typography.displaySmall, color = palette.label)
                Text(
                    "Auto-deletes after ${settings.trashRetention.days} days",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.labelSecondary
                )
            }
            if (items.isNotEmpty()) {
                Button(
                    onClick = onEmptyAll,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.redFill),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text("Empty", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(36.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(palette.bgPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(SwiftIcons.Trash, contentDescription = null, tint = palette.labelSecondary, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Trash is Empty", style = MaterialTheme.typography.titleMedium, color = palette.label)
                    Spacer(Modifier.height(6.dp))
                    Text("Deleted items appear here for ${settings.trashRetention.days} days before permanent removal.", style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(items, key = { _, it -> it.id }) { _, item ->
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(cardRadius),
                        intensity = settings.glassIntensity,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(palette.iconRadius))
                                    .background(palette.red.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (item.isDirectory) SwiftIcons.FolderFilled else SwiftIcons.Document,
                                    contentDescription = null,
                                    tint = palette.red,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.originalName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    if (item.isDirectory) "Folder" else FastTransferEngine.formatBytes(item.sizeBytes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.labelSecondary
                                )
                            }
                            IconButton(onClick = { onRestore(item) }) {
                                Icon(SwiftIcons.Restore, contentDescription = "Restore", tint = palette.accent, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { onDeleteForever(item) }) {
                                Icon(SwiftIcons.Trash, contentDescription = "Delete forever", tint = palette.red, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
