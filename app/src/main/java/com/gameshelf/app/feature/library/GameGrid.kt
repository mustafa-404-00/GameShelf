package com.gameshelf.app.feature.library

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameStatus
import com.gameshelf.app.core.model.Platform
import com.gameshelf.app.core.settings.Strings
import com.gameshelf.app.feature.common.EmptyState
import com.gameshelf.app.feature.common.GameCover
import com.gameshelf.app.feature.common.SectionTitle
import com.gameshelf.app.feature.common.StatusChip
import com.gameshelf.app.feature.common.rememberContainer
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(
    onGameClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val container = rememberContainer()
    val games by container.repository.games.collectAsState(initial = emptyList())

    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<GameStatus?>(null) }
    var platformFilter by remember { mutableStateOf<Platform?>(null) }

    val continuePlaying = remember(games) {
        games.filter { it.status == GameStatus.PLAYING }
            .sortedByDescending { it.updatedAt }
    }
    val filtered = remember(games, query, statusFilter, platformFilter) {
        val q = Strings.normalizeTitle(query)
        games.filter { game ->
            (statusFilter == null || game.status == statusFilter) &&
                (platformFilter == null || game.platform == platformFilter) &&
                (q.isBlank() || game.normalizedTitle.contains(q) ||
                    game.title.contains(query.trim(), ignoreCase = true))
        }.sortedByDescending { it.updatedAt }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "مكتبتي",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        if (games.isEmpty()) "لسه فاضية… ضيف أول لعبة"
                        else "${games.size} لعبة في مجموعتك",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Filled.Settings, contentDescription = "الإعدادات")
                }
            }

            if (continuePlaying.isNotEmpty()) {
                SectionTitle("كمّل لعب ▶", Modifier.padding(start = 20.dp, top = 8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(continuePlaying, key = { it.id }) { game ->
                        Column(
                            Modifier
                                .width(150.dp)
                                .clickable { onGameClick(game.id) }
                        ) {
                            GameCover(
                                game,
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 10f)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                game.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                Strings.formatPlaytime(game.totalPlaytimeMinutes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("دوّر في ألعابك…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            )

            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = statusFilter == null,
                    onClick = { statusFilter = null },
                    label = { Text("الكل") }
                )
                GameStatus.entries.forEach { status ->
                    FilterChip(
                        selected = statusFilter == status,
                        onClick = { statusFilter = if (statusFilter == status) null else status },
                        label = { Text(Strings.statusLabel(status)) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = platformFilter == null,
                    onClick = { platformFilter = null },
                    label = { Text("كل المنصات") }
                )
                Platform.entries.forEach { platform ->
                    FilterChip(
                        selected = platformFilter == platform,
                        onClick = { platformFilter = if (platformFilter == platform) null else platform },
                        label = { Text(Strings.platformLabel(platform)) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyState(
                    title = if (games.isEmpty()) "مكتبتك فاضية لسه 🎮" else "مفيش ألعاب مطابقة",
                    subtitle = if (games.isEmpty())
                        "دوس + وضيف أول لعبة، وهتلاقيها هنا بغلافها وحالتها."
                    else "جرّب بحث تاني أو غيّر الفلاتر.",
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(112.dp),
                    contentPadding = PaddingValues(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filtered, key = { it.id }) { game ->
                        GameCard(game) { onGameClick(game.id) }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "إضافة لعبة")
        }
    }
}

@Composable
fun WishlistScreen(
    onGameClick: (String) -> Unit,
    onAddClick: () -> Unit
) {
    val container = rememberContainer()
    val games by container.repository.games.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val wishlist = remember(games) {
        games.filter { it.status == GameStatus.WISHLIST }
            .sortedByDescending { it.addedAt }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp)) {
                Text(
                    "عايز ألعبها",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
                Text(
                    if (wishlist.isEmpty()) "قايمتك فاضية"
                    else "${wishlist.size} لعبة مستنياك",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (wishlist.isEmpty()) {
                EmptyState(
                    title = "مفيش حاجة هنا لسه ✨",
                    subtitle = "الألعاب اللي حالتها «عايز ألعبها» هتظهر هنا، ودوس «بدأتها» لما تبدأ أي واحدة.",
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(112.dp),
                    contentPadding = PaddingValues(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(wishlist, key = { it.id }) { game ->
                        Column {
                            GameCard(game) { onGameClick(game.id) }
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    scope.launch {
                                        container.repository.setStatus(game.id, GameStatus.PLAYING)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("بدأتها")
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "إضافة لعبة")
        }
    }
}

@Composable
fun GameCard(game: Game, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)
        )
    ) {
        Column {
            GameCover(
                game,
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f),
                cornerRadius = 0
            )
            Column(Modifier.padding(10.dp)) {
                Text(
                    game.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusChip(game.status)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        Strings.platformLabel(game),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (game.totalPlaytimeMinutes > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        Strings.formatPlaytime(game.totalPlaytimeMinutes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
