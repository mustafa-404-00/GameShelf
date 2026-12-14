package com.gameshelf.app.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gameshelf.app.core.data.BackupManager
import com.gameshelf.app.core.settings.Strings
import com.gameshelf.app.core.settings.ThemeManager
import com.gameshelf.app.feature.common.GlassCard
import com.gameshelf.app.feature.common.SectionTitle
import com.gameshelf.app.feature.common.rememberContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Settings: theme worlds, JSON backup export/import, and about/attribution.
 */
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val container = rememberContainer()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val themeId by container.settingsStore.themeId.collectAsState(initial = "purple")
    var message by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = runCatching {
                val games = container.repository.allGamesOnce()
                val sessions = container.repository.allSessionsOnce()
                val json = BackupManager.exportJson(games, sessions)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("تعذّر فتح الملف")
                }
                games.size
            }
            message = result.fold(
                onSuccess = { "اتصدّرت نسخة احتياطية فيها $it لعبة ✅" },
                onFailure = { "حصلت مشكلة في التصدير، جرّب تاني." }
            )
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = runCatching {
                val json = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.readBytes().toString(Charsets.UTF_8)
                    } ?: error("تعذّر قراءة الملف")
                }
                if (json.length > 10 * 1024 * 1024) {
                    error("الملف أكبر من الحد المسموح")
                }
                val bundle = BackupManager.parseImportBundle(json)
                    ?: error("الملف مش نسخة احتياطية صالحة")
                val applied = container.repository.importGames(bundle.games)
                container.repository.importSessions(bundle.sessions)
                applied
            }
            message = result.fold(
                onSuccess = { count -> "اتستوردت $count لعبة لمكتبتك ✅" },
                onFailure = { "الملف ده مش نسخة احتياطية صالحة من GameShelf." }
            )
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
            }
            Text(
                "الإعدادات",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black
            )
        }

        SectionTitle("عالم الثيم 🎨")
        Text(
            "كل ثيم عالم كامل بخلفية متحركة، مش مجرد ألوان.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        ThemeManager.getAllThemes().chunked(2).forEach { rowThemes ->
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowThemes.forEach { theme ->
                val selected = theme.id == themeId
                Box(
                    Modifier
                        .weight(1f)
                        .aspectRatio(1.5f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(theme.gradient))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) theme.primary
                            else Color.White.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { container.settingsStore.setThemeId(theme.id) }
                        .padding(14.dp)
                ) {
                    Column(Modifier.align(Alignment.BottomStart)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(theme.primary)
                            )
                            Box(
                                Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(theme.secondary)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            Strings.themeArabicName(theme.id),
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            theme.name,
                            color = Color.White.copy(alpha = 0.65f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    if (selected) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(theme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "الثيم الحالي",
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            if (rowThemes.size == 1) Spacer(Modifier.weight(1f))
          }
          Spacer(Modifier.height(12.dp))
        }

        SectionTitle("النسخة الاحتياطية")
        GlassCard {
            Text(
                "صدّر مكتبتك كلها في ملف JSON، أو استورد نسخة قديمة. بياناتك على جهازك انت بس.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { exportLauncher.launch("gameshelf-backup.json") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Download, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text("تصدير نسخة احتياطية")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Upload, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text("استيراد نسخة احتياطية")
            }
            message?.let { text ->
                Spacer(Modifier.height(12.dp))
                Text(
                    text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        SectionTitle("حول التطبيق")
        GlassCard {
            Text(
                "GameShelf — مكتبة ألعابك الشخصية",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "اجمع ألعابك من كل المنصات في مكان واحد: الغلاف، الحالة، تقييمك، ملاحظاتك، ووقت لعبك.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "بيانات الألعاب والأغلفة المستوردة قد تأتي من RAWG (rawg.io).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://rawg.io"))
                        )
                    }
                }
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}
