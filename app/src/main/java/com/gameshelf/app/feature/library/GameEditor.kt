package com.gameshelf.app.feature.library

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameSource
import com.gameshelf.app.core.model.GameStatus
import com.gameshelf.app.core.model.Platform
import com.gameshelf.app.core.settings.Strings
import com.gameshelf.app.feature.common.SectionTitle
import com.gameshelf.app.feature.common.StarRating
import com.gameshelf.app.feature.common.rememberContainer
import java.util.UUID
import kotlinx.coroutines.launch

/**
 * Manual add/edit form. [gameId] null = new game. No technical fields:
 * package names and external ids are preserved silently when editing.
 */
@Composable
fun GameEditorScreen(
    gameId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val container = rememberContainer()
    val scope = rememberCoroutineScope()

    val existingFlow = remember(gameId) {
        if (gameId == null) null else container.repository.game(gameId)
    }
    val existing by (existingFlow?.collectAsState(initial = null)
        ?: remember { mutableStateOf<Game?>(null) })

    var title by remember(gameId) { mutableStateOf("") }
    var coverUrl by remember(gameId) { mutableStateOf("") }
    var description by remember(gameId) { mutableStateOf("") }
    var platform by remember(gameId) { mutableStateOf(Platform.ANDROID) }
    var platformLabel by remember(gameId) { mutableStateOf("") }
    var status by remember(gameId) { mutableStateOf(GameStatus.PLAYING) }
    var releaseYear by remember(gameId) { mutableStateOf("") }
    var rating by remember(gameId) { mutableStateOf<Float?>(null) }
    var notes by remember(gameId) { mutableStateOf("") }
    var manualMinutes by remember(gameId) { mutableStateOf("") }
    var initialized by remember(gameId) { mutableStateOf(gameId == null) }
    var titleError by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(existing) {
        val game = existing
        if (game != null && !initialized) {
            title = game.title
            coverUrl = game.coverUrl ?: ""
            description = game.description ?: ""
            platform = game.platform
            platformLabel = game.platformLabel ?: ""
            status = game.status
            releaseYear = game.releaseYear?.toString() ?: ""
            rating = game.userRating
            notes = game.notes
            manualMinutes = if (game.manualPlaytimeMinutes > 0) {
                game.manualPlaytimeMinutes.toString()
            } else ""
            initialized = true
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
                if (gameId == null) "إضافة لعبة" else "تعديل اللعبة",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black
            )
        }
        Spacer(Modifier.height(16.dp))

        if (coverUrl.isNotBlank()) {
            AsyncImage(
                model = coverUrl.trim(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(Modifier.height(16.dp))
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it; titleError = false },
            label = { Text("اسم اللعبة *") },
            isError = titleError,
            supportingText = if (titleError) {
                { Text("لازم تكتب اسم اللعبة") }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = coverUrl,
            onValueChange = { coverUrl = it },
            label = { Text("رابط صورة الغلاف (اختياري)") },
            placeholder = { Text("https://…") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("نبذة عن اللعبة (اختياري)") },
            minLines = 2,
            maxLines = 5,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        SectionTitle("المنصة")
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Platform.entries.forEach { option ->
                FilterChip(
                    selected = platform == option,
                    onClick = { platform = option },
                    label = { Text(Strings.platformLabel(option)) }
                )
            }
        }
        if (platform == Platform.OTHER) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = platformLabel,
                onValueChange = { platformLabel = it },
                label = { Text("اسم المنصة (مثلًا: PS2 أو Game Boy)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        SectionTitle("الحالة")
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GameStatus.entries.forEach { option ->
                FilterChip(
                    selected = status == option,
                    onClick = { status = option },
                    label = { Text(Strings.statusLabel(option)) }
                )
            }
        }

        SectionTitle("تقييمك")
        StarRating(rating = rating, onRate = { rating = it })

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = releaseYear,
                onValueChange = { releaseYear = it.filter(Char::isDigit).take(4) },
                label = { Text("سنة الإصدار") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = manualMinutes,
                onValueChange = { manualMinutes = it.filter(Char::isDigit).take(7) },
                label = { Text("وقت اللعب (دقائق)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("ملاحظاتك") },
            minLines = 2,
            maxLines = 5,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))

        Button(
            enabled = !saving && initialized,
            onClick = {
                if (title.isBlank()) {
                    titleError = true
                    return@Button
                }
                saving = true
                val now = System.currentTimeMillis()
                val old = existing
                val game = Game(
                    id = old?.id ?: UUID.randomUUID().toString(),
                    title = title.trim(),
                    normalizedTitle = Strings.normalizeTitle(title),
                    status = status,
                    platform = platform,
                    platformLabel = platformLabel.trim().takeIf {
                        it.isNotEmpty() && platform == Platform.OTHER
                    },
                    packageName = old?.packageName,
                    rawgId = old?.rawgId,
                    rawgSlug = old?.rawgSlug,
                    coverUrl = coverUrl.trim().takeIf { it.isNotEmpty() },
                    releaseYear = releaseYear.toIntOrNull(),
                    userRating = rating,
                    notes = notes,
                    manualPlaytimeMinutes = manualMinutes.toLongOrNull() ?: 0L,
                    autoPlaytimeMinutes = old?.autoPlaytimeMinutes ?: 0L,
                    isInstalled = old?.isInstalled ?: false,
                    source = old?.source ?: GameSource.MANUAL,
                    addedAt = old?.addedAt ?: now,
                    updatedAt = now,
                    completedAt = when {
                        status != GameStatus.COMPLETED -> null
                        old?.status == GameStatus.COMPLETED -> old.completedAt ?: now
                        else -> now
                    },
                    description = description.trim().takeIf { it.isNotEmpty() },
                    genres = old?.genres ?: emptyList(),
                    developers = old?.developers ?: emptyList(),
                    publishers = old?.publishers ?: emptyList(),
                    metacritic = old?.metacritic,
                    rawgRating = old?.rawgRating,
                    screenshots = old?.screenshots ?: emptyList(),
                    lastPlayedAt = old?.lastPlayedAt,
                    lastSyncedAt = old?.lastSyncedAt
                )
                scope.launch {
                    container.repository.upsert(game)
                    onSaved()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                if (gameId == null) "ضيفها لمكتبتي" else "احفظ التعديلات",
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}
