package com.gameshelf.app.feature.settings

import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.settings.AppSettings
import com.gameshelf.app.core.settings.ThemeManager
import com.gameshelf.app.feature.common.PageTitle
import com.gameshelf.app.feature.common.SettingSwitch
import com.gameshelf.app.feature.common.SettingsSection
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(
    settings: AppSettings,
    themeId: String,
    accent: Color,
    surface: Color,
    usageEnabled: Boolean,
    onThemeChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onSettingChange: (String, Boolean) -> Unit,
    onUsageAccess: () -> Unit,
    onSyncUsage: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PageTitle("Settings", "Customize your GameShelf", accent)
        }

        item {
            SettingsSection("Appearance")

            Text("Accent Theme", color = Color.White, fontWeight = FontWeight.Bold)

            ThemeManager.getAllThemes().forEach { theme ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onThemeChange(theme.id) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(24.dp)
                            .background(theme.primary, RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        theme.name,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    if (themeId == theme.id) {
                        Icon(Icons.Default.Check, null, tint = theme.primary)
                    }
                }
            }
        }

        item {
            SettingsSection("Language")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onLanguageChange("en") },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (settings.languageCode == "en") accent else surface
                    )
                ) {
                    Text("English")
                }

                Button(
                    onClick = { onLanguageChange("ar") },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (settings.languageCode == "ar") accent else surface
                    )
                ) {
                    Text("العربية")
                }
            }
        }

        item {
            SettingsSection("Preferences")

            SettingSwitch("Auto Track Playtime", settings.autoTrackPlaytime, accent) {
                onSettingChange("auto_track_playtime", it)
            }
            SettingSwitch("Notifications", settings.notificationsEnabled, accent) {
                onSettingChange("notifications_enabled", it)
            }
            SettingSwitch("Confirm Before Delete", settings.confirmBeforeDelete, accent) {
                onSettingChange("confirm_before_delete", it)
            }
            SettingSwitch("Show Recently Played", settings.showRecentlyPlayed, accent) {
                onSettingChange("show_recently_played", it)
            }
            SettingSwitch("Compact Game Cards", settings.compactGameCards, accent) {
                onSettingChange("compact_game_cards", it)
            }
            SettingSwitch("Show Playtime", settings.showPlaytime, accent) {
                onSettingChange("show_playtime", it)
            }
        }

        item {
            SettingsSection("Playtime Tracking")

            Text(
                if (usageEnabled) "Usage Access is enabled"
                else "Usage Access permission is required",
                color = if (usageEnabled) accent else Color(0xFFFFB45C)
            )

            Button(
                onClick = onUsageAccess,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = surface)
            ) {
                Text("Open Usage Access Settings")
            }

            Button(
                onClick = onSyncUsage,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Icon(Icons.Default.Sync, null)
                Spacer(Modifier.width(8.dp))
                Text("Sync Playtime")
            }
        }

        item {
            SettingsSection("Backup & Restore")

            Button(
                onClick = onExport,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Icon(Icons.Default.FileUpload, null)
                Spacer(Modifier.width(8.dp))
                Text("Export Backup")
            }

            Button(
                onClick = onImport,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = surface)
            ) {
                Icon(Icons.Default.FileDownload, null)
                Spacer(Modifier.width(8.dp))
                Text("Import Backup")
            }
        }
    }
}
