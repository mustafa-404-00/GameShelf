package com.gameshelf.app.feature.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gameshelf.app.core.data.StatsManager
import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameStatus
import com.gameshelf.app.core.settings.Strings
import com.gameshelf.app.core.settings.rememberReduceMotion
import com.gameshelf.app.feature.common.ConfirmDialog
import com.gameshelf.app.feature.common.CoverFallback
import com.gameshelf.app.feature.common.EmptyState
import com.gameshelf.app.feature.common.GameCover
import com.gameshelf.app.feature.common.GlassCard
import com.gameshelf.app.feature.common.InfoChip
import com.gameshelf.app.feature.common.SectionTitle
import com.gameshelf.app.feature.common.StarRating
import com.gameshelf.app.feature.common.StatusChip
import com.gameshelf.app.feature.common.rememberContainer
import com.gameshelf.app.feature.common.rememberDominantColor
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Game details — the heart of the product. Shows everything stored on the
 * model (synopsis, genres, ratings, screenshots when present, e.g. from an
 * import) plus the user's own data: status, rating, notes, manual playtime.
 */
@Composable
fun GameDetailsScreen(
    gameId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onDeleted: () -> Unit
) {
    val container = rememberContainer()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val game by container.repository.game(gameId).collectAsState(initial = null)
    val sessions by container.repository.sessions(gameId).collectAsState(initial = emptyList())
    val confirmBeforeDelete by container.settingsStore.confirmBeforeDelete
        .collectAsState(initial = true)

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var celebrate by remember { mutableStateOf(false) }

    val current = game
    if (current == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyState("بنحمّل اللعبة…", "لو ما ظهرتش، ارجع وحاول تاني.")
        }
        return
    }

    val dominant by rememberDominantColor(current.coverUrl)
    val accent = dominant ?: MaterialTheme.colorScheme.primary

    var notesDraft by remember(current.id) { mutableStateOf(current.notes) }
    var notesTouched by remember(current.id) { mutableStateOf(false) }
    LaunchedEffect(current.notes) {
        if (!notesTouched) notesDraft = current.notes
    }
    var addMinutes by remember(current.id) { mutableStateOf("") }

    val todayEpoch = remember { LocalDate.now().toEpochDay() }
    val todayMinutes = sessions.filter { it.dayEpoch == todayEpoch }.sumOf { it.minutes }
    val weekMinutes = sessions.filter { it.dayEpoch >= todayEpoch - 6 }.sumOf { it.minutes }

    val launchIntent = remember(current.packageName) {
        current.packageName?.takeIf { it.isNotBlank() }?.let { pkg ->
            runCatching { context.packageManager.getLaunchIntentForPackage(pkg) }.getOrNull()
        }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                ) {
                    if (!current.coverUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = current.coverUrl,
                            contentDescription = current.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CoverFallback(current.title, Modifier.fillMaxSize())
                    }
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.35f),
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(
                            onClick = { onEdit(current.id) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = Color.White)
                        }
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (confirmBeforeDelete) showDeleteConfirm = true
                                else scope.launch {
                                    container.repository.delete(current.id)
                                    onDeleted()
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = Color.White)
                        }
                    }
                    Column(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Text(
                            current.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            StatusChip(current.status)
                            InfoChip(Strings.platformLabel(current), accent = accent)
                            current.releaseYear?.let { InfoChip(it.toString(), accent = accent) }
                            if (current.isInstalled) InfoChip("مثبتة على الجهاز", accent = accent)
                        }
                    }
                }
            }

            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    if (launchIntent != null) {
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { runCatching { context.startActivity(launchIntent) } },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("افتح اللعبة", fontWeight = FontWeight.Bold)
                        }
                    }

                    current.description?.takeIf { it.isNotBlank() }?.let { description ->
                        SectionTitle("نبذة عن اللعبة")
                        Text(description, style = MaterialTheme.typography.bodyLarge)
                    }

                    if (current.genres.isNotEmpty()) {
                        SectionTitle("النوع")
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            current.genres.forEach { genre -> InfoChip(genre, accent = accent) }
                        }
                    }

                    if (current.developers.isNotEmpty() || current.publishers.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        if (current.developers.isNotEmpty()) {
                            Text(
                                "المطوّر: ${current.developers.joinToString("، ")}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (current.publishers.isNotEmpty()) {
                            Text(
                                "الناشر: ${current.publishers.joinToString("، ")}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    if (current.metacritic != null || current.rawgRating != null) {
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            current.metacritic?.let { score ->
                                GlassCard(Modifier.weight(1f)) {
                                    Text("Metacritic", style = MaterialTheme.typography.labelMedium)
                                    Text(
                                        score.toString(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Black,
                                        color = accent
                                    )
                                }
                            }
                            current.rawgRating?.let { rating ->
                                GlassCard(Modifier.weight(1f)) {
                                    Text("تقييم RAWG", style = MaterialTheme.typography.labelMedium)
                                    Text(
                                        String.format("%.1f", rating),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Black,
                                        color = accent
                                    )
                                }
                            }
                        }
                    }

                    if (current.screenshots.isNotEmpty()) {
                        SectionTitle("صور من اللعبة")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(current.screenshots) { url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(240.dp)
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }
                        }
                    }

                    SectionTitle("بياناتي")
                    GlassCard {
                        Text("حالتي", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GameStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = current.status == status,
                                    onClick = {
                                        if (status != current.status) {
                                            if (status == GameStatus.COMPLETED) celebrate = true
                                            scope.launch {
                                                container.repository.setStatus(current.id, status)
                                            }
                                        }
                                    },
                                    label = { Text(Strings.statusLabel(status)) }
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text("تقييمي", style = MaterialTheme.typography.labelLarge)
                        StarRating(
                            rating = current.userRating,
                            onRate = { newRating ->
                                scope.launch {
                                    container.repository.upsert(
                                        current.copy(
                                            userRating = newRating,
                                            updatedAt = System.currentTimeMillis()
                                        )
                                    )
                                }
                            }
                        )

                        Spacer(Modifier.height(16.dp))
                        Text("وقت اللعب", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "الإجمالي: ${Strings.formatPlaytime(current.totalPlaytimeMinutes)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        if (sessions.isNotEmpty()) {
                            Text(
                                "النهارده: ${Strings.formatPlaytime(todayMinutes)} • الأسبوع: ${Strings.formatPlaytime(weekMinutes)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "آخر مرة لعبت: ${Strings.formatDate(current.lastPlayedAt)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = addMinutes,
                                onValueChange = { addMinutes = it.filter(Char::isDigit).take(5) },
                                label = { Text("ضيف وقت (دقائق)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                enabled = (addMinutes.toLongOrNull() ?: 0L) > 0L,
                                onClick = {
                                    val extra = addMinutes.toLongOrNull() ?: 0L
                                    if (extra > 0) {
                                        addMinutes = ""
                                        scope.launch {
                                            container.repository.upsert(
                                                current.copy(
                                                    manualPlaytimeMinutes =
                                                        current.manualPlaytimeMinutes + extra,
                                                    lastPlayedAt = System.currentTimeMillis(),
                                                    updatedAt = System.currentTimeMillis()
                                                )
                                            )
                                        }
                                    }
                                }
                            ) { Text("ضيف") }
                        }

                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = notesDraft,
                            onValueChange = { notesDraft = it; notesTouched = true },
                            label = { Text("ملاحظاتي") },
                            minLines = 2,
                            maxLines = 5,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (notesTouched && notesDraft != current.notes) {
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    notesTouched = false
                                    scope.launch {
                                        container.repository.upsert(
                                            current.copy(
                                                notes = notesDraft,
                                                updatedAt = System.currentTimeMillis()
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("احفظ الملاحظات") }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text(
                            "اتضافت: ${Strings.formatDate(current.addedAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        current.completedAt?.let { completedAt ->
                            Text(
                                "خلّصتها: ${Strings.formatDate(completedAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { onEdit(current.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("عدّل")
                        }
                        OutlinedButton(
                            onClick = {
                                if (confirmBeforeDelete) showDeleteConfirm = true
                                else scope.launch {
                                    container.repository.delete(current.id)
                                    onDeleted()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("احذف", color = MaterialTheme.colorScheme.error)
                        }
                    }

                    current.rawgSlug?.takeIf { it.isNotBlank() }?.let { slug ->
                        Spacer(Modifier.height(20.dp))
                        Text(
                            "بيانات اللعبة من RAWG — rawg.io/games/$slug",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://rawg.io/games/$slug"))
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }

        if (celebrate) {
            CelebrationOverlay(accent = accent) { celebrate = false }
        }
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "تحذف اللعبة؟",
            message = "«${current.title}» هتتشال من مكتبتك نهائيًا.",
            confirmLabel = "احذف",
            onConfirm = {
                showDeleteConfirm = false
                scope.launch {
                    container.repository.delete(current.id)
                    onDeleted()
                }
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

/** Short star/confetti burst when a game is completed. */
@Composable
private fun CelebrationOverlay(accent: Color, onFinished: () -> Unit) {
    val reduceMotion = rememberReduceMotion()
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (reduceMotion) {
            delay(600)
        } else {
            progress.animateTo(1f, tween(durationMillis = 1600))
        }
        onFinished()
    }
    if (!reduceMotion) {
        Canvas(Modifier.fillMaxSize()) {
            val t = progress.value
            val center = Offset(size.width / 2f, size.height * 0.38f)
            val colors = listOf(accent, Color(0xFFFFC400), Color.White, Color(0xFF35D07F))
            repeat(48) { i ->
                val angle = (i / 48f) * 2f * PI.toFloat() + (i % 5) * 0.13f
                val distance = t * (120f + (i % 7) * 55f)
                val gravity = t * t * 260f
                val pos = Offset(
                    center.x + cos(angle) * distance,
                    center.y + sin(angle) * distance + gravity
                )
                val alpha = (1f - t).coerceIn(0f, 1f)
                if (i % 3 == 0) {
                    drawRect(
                        color = colors[i % colors.size],
                        topLeft = pos,
                        size = Size(10f, 16f),
                        alpha = alpha
                    )
                } else {
                    drawCircle(colors[i % colors.size], radius = 5f, center = pos, alpha = alpha)
                }
            }
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            "🎉 خلّصتها! مبروك",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = accent,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                .padding(horizontal = 24.dp, vertical = 14.dp)
        )
    }
}

@Composable
fun StatsScreen(onGameClick: (String) -> Unit) {
    val container = rememberContainer()
    val games by container.repository.games.collectAsState(initial = emptyList())
    val stats = remember(games) { StatsManager.compute(games) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "إحصائياتي",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )
            Text(
                "أرقامك من مكتبتك انت بس",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
        }

        if (games.isEmpty()) {
            item {
                EmptyState(
                    "لسه مفيش أرقام 📊",
                    "ضيف ألعاب لمكتبتك وارجع هنا تشوف إحصائياتك."
                )
            }
            return@LazyColumn
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassCard(Modifier.weight(1f)) {
                    Text("إجمالي الألعاب", style = MaterialTheme.typography.labelMedium)
                    Text(
                        stats.total.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                GlassCard(Modifier.weight(1f)) {
                    Text("إجمالي وقت اللعب", style = MaterialTheme.typography.labelMedium)
                    Text(
                        Strings.formatPlaytime(stats.totalPlaytimeMinutes),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        item {
            GlassCard {
                Text("متوسط تقييمك", style = MaterialTheme.typography.labelMedium)
                val average = stats.averageRating
                if (average != null) {
                    StarRating(rating = average)
                } else {
                    Text("لسه ما قيّمتش أي لعبة", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item { SectionTitle("حسب الحالة") }
        item {
            GlassCard {
                GameStatus.entries.forEach { status ->
                    val count = stats.byStatus[status] ?: 0
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusChip(status)
                        Spacer(Modifier.weight(1f))
                        Text(count.toString(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { SectionTitle("حسب المنصة") }
        item {
            GlassCard {
                val entries = stats.byPlatform.entries
                    .filter { it.value > 0 }
                    .sortedByDescending { it.value }
                if (entries.isEmpty()) {
                    Text("—")
                } else {
                    entries.forEach { (platform, count) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(Strings.platformLabel(platform))
                            Spacer(Modifier.weight(1f))
                            Text(count.toString(), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (stats.topRated.isNotEmpty()) {
            item { SectionTitle("أعلى ألعابك تقييمًا ⭐") }
            items(stats.topRated, key = { "top-${it.id}" }) { game ->
                StatGameRow(game, "تقييمك ${game.userRating}") { onGameClick(game.id) }
            }
        }

        if (stats.mostPlayed.isNotEmpty()) {
            item { SectionTitle("الأكتر لعبًا 🕹️") }
            items(stats.mostPlayed, key = { "played-${it.id}" }) { game ->
                StatGameRow(game, Strings.formatPlaytime(game.totalPlaytimeMinutes)) {
                    onGameClick(game.id)
                }
            }
        }
    }
}

@Composable
private fun StatGameRow(game: Game, subtitle: String, onClick: () -> Unit) {
    GlassCard(
        Modifier.clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameCover(game, Modifier.size(56.dp), cornerRadius = 10)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    game.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusChip(game.status)
        }
    }
}
