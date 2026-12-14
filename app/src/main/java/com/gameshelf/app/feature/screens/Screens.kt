package com.gameshelf.app.feature.screens

import com.gameshelf.app.core.data.GamingWrapped
import com.gameshelf.app.core.data.StatsManager
import com.gameshelf.app.core.model.Game
import com.gameshelf.app.feature.common.EmptyMessage
import com.gameshelf.app.feature.common.GameIcon
import com.gameshelf.app.feature.common.PageTitle
import com.gameshelf.app.feature.common.StatsLine
import com.gameshelf.app.feature.common.SummaryCard
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun HomeScreen(
    games: List<Game>,
    accent: Color,
    surface: Color,
    showRecentlyPlayed: Boolean,
    onOpenLibrary: () -> Unit
) {
    val stats = StatsManager.calculate(games)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        contentPadding = PaddingValues(vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageTitle("GameShelf", "Your personal gaming universe", accent)
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(surface, RoundedCornerShape(22.dp))
                    .padding(20.dp)
            ) {
                Text("YOUR COLLECTION", color = Color.Gray, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    stats.totalGames.toString(),
                    color = accent,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Games in your library", color = Color.White)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onOpenLibrary,
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    Text("Open Library")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryCard(
                    "Playing",
                    stats.playingGames.toString(),
                    accent,
                    surface,
                    Modifier.weight(1f)
                )
                SummaryCard(
                    "Completed",
                    stats.completedGames.toString(),
                    accent,
                    surface,
                    Modifier.weight(1f)
                )
                SummaryCard(
                    "Wishlist",
                    stats.wishlistGames.toString(),
                    accent,
                    surface,
                    Modifier.weight(1f)
                )
            }
        }

        if (showRecentlyPlayed) {
            item {
                Text(
                    "Recently Added",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (games.isEmpty()) {
                item {
                    EmptyMessage(
                        "Your library is empty",
                        "Add your first game to get started",
                        accent
                    )
                }
            } else {
                items(
                    games.sortedByDescending { it.addedAt }.take(5),
                    key = { it.id }
                ) { game ->
                    GameCard(game, accent, surface)
                }
            }
        }
    }
}

@Composable
fun GameCard(
    game: Game,
    accent: Color,
    surface: Color,
    showPlaytime: Boolean = true,
    compact: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(surface, RoundedCornerShape(if (compact) 12.dp else 16.dp))
            .padding(if (compact) 10.dp else 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GameIcon(
            packageName = game.packageName,
            accent = accent,
            size = if (compact) 38.dp else 48.dp
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                game.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 13.sp else 15.sp
            )
            Text(
                "${game.platform} • ${game.status}",
                color = Color.LightGray,
                fontSize = 12.sp
            )
            if (showPlaytime) {
                Text(
                    StatsManager.formatPlaytime(game.playtimeMinutes),
                    color = accent,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun WishlistScreen(
    games: List<Game>,
    accent: Color,
    surface: Color,
    showPlaytime: Boolean,
    compactCards: Boolean
) {
    val wishlist = games.filter {
        it.status.equals("Wishlist", ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        PageTitle("Wishlist", "Games you want to play", accent)

        if (wishlist.isEmpty()) {
            EmptyMessage(
                "Nothing here yet",
                "Games marked as Wishlist will appear here",
                accent
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(wishlist, key = { it.id }) { game ->
                    GameCard(
                        game,
                        accent,
                        surface,
                        showPlaytime,
                        compactCards
                    )
                }
            }
        }
    }
}

@Composable
fun StatsScreen(
    games: List<Game>,
    accent: Color,
    surface: Color
) {
    val stats = StatsManager.calculate(games)
    val report = GamingWrapped.generate(games)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            PageTitle("Gaming Stats", "Your gaming activity", accent)
        }

        item {
            SummaryCard(
                "Total Games",
                stats.totalGames.toString(),
                accent,
                surface,
                Modifier.fillMaxWidth()
            )
        }

        item {
            SummaryCard(
                "Total Playtime",
                StatsManager.formatPlaytime(stats.totalPlaytimeMinutes),
                accent,
                surface,
                Modifier.fillMaxWidth()
            )
        }

        item {
            SummaryCard(
                "Completion",
                "${StatsManager.getCompletionPercentage(stats)}%",
                accent,
                surface,
                Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                "Game Status",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            StatsLine("Playing", stats.playingGames, accent)
            StatsLine("Completed", stats.completedGames, accent)
            StatsLine("Backlog", stats.backlogGames, accent)
            StatsLine("Wishlist", stats.wishlistGames, accent)
            StatsLine("On Hold", stats.onHoldGames, accent)
        }

        item {
            Text(
                "Gaming Wrapped",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(surface, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Text("Most Played Game", color = Color.Gray, fontSize = 12.sp)
                Text(
                    report.mostPlayedGame,
                    color = accent,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Favorite Platform: ${report.favoritePlatform}",
                    color = Color.White
                )
                Spacer(Modifier.height(10.dp))
                report.achievements.forEach {
                    Text("🏆 $it", color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}
