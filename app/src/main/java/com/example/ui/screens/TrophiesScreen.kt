package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameSession
import com.example.data.KidCatalog
import com.example.data.KidProfile
import com.example.data.MathTopic
import com.example.data.StickerBadge
import com.example.data.StickerEvaluator
import com.example.data.UiState
import com.example.ui.components.KidAvatarBadge
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.SproutTeal
import com.example.ui.theme.SunnyMarigold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TrophiesScreen(
    activeKid: KidProfile?,
    sessionsState: UiState<List<GameSession>>,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val allSessions = (sessionsState as? UiState.Success)?.data.orEmpty()
    val kidSessions = if (activeKid != null) allSessions.filter { it.kidId == activeKid.id } else emptyList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                text = "Trophies & Stickers",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (activeKid == null) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = SunnyMarigold,
                            modifier = Modifier.size(54.dp)
                        )
                        Text("No Explorer Selected", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Add a child profile on Home to start collecting stickers and tracking math mastery.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // Kid summary banner
            item {
                val palette = KidCatalog.colorFor(activeKid.colorKey)
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = palette.container,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            KidAvatarBadge(activeKid.avatarKey, activeKid.colorKey, size = 58.dp, selected = true)
                            Column {
                                Text(activeKid.name, style = MaterialTheme.typography.headlineSmall, color = palette.onContainer)
                                Text(
                                    "${activeKid.parsedAgeGroup.title} · ${activeKid.gamesPlayed} games played",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.onContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiniStat("Stars", activeKid.totalStars.toString(), SunnyMarigold)
                            MiniStat("Best Streak", "${activeKid.bestStreak}d", BerryCoral)
                            MiniStat("Accuracy", "${activeKid.accuracyPercent}%", LeafGreen)
                            MiniStat("Solved", activeKid.totalSolved.toString(), SproutTeal)
                        }
                    }
                }
            }

            // Stickers Grid
            item {
                val stickers = StickerEvaluator.evaluate(activeKid, allSessions)
                val unlockedCount = stickers.count { it.unlocked }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sticker Book", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "$unlockedCount/${stickers.size} unlocked",
                            style = MaterialTheme.typography.labelLarge,
                            color = SproutTeal
                        )
                    }

                    stickers.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { badge ->
                                StickerCard(badge = badge, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Topic Mastery
            if (kidSessions.isNotEmpty()) {
                item {
                    val byTopic = kidSessions.groupBy { it.parsedTopic }
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text("Topic Mastery", style = MaterialTheme.typography.titleLarge)
                            byTopic.entries.take(6).forEach { (topic, topicSessions) ->
                                val right = topicSessions.sumOf { it.correctCount }.toFloat()
                                val total = topicSessions.sumOf { it.totalCount }.coerceAtLeast(1L).toFloat()
                                val pct = (right / total).coerceIn(0f, 1f)
                                TopicBarRow(topic = topic, fraction = pct)
                            }
                        }
                    }
                }
            }

            // Recent Activity
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = SproutTeal)
                        Text("Recent Games", style = MaterialTheme.typography.headlineSmall)
                    }

                    if (kidSessions.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Finish a game to see ${activeKid.name}'s activity log here!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    } else {
                        val dateFmt = SimpleDateFormat("MMM d · h:mm a", Locale.getDefault())
                        kidSessions.take(8).forEach { session ->
                            val dateStr = session.createdAt?.toDate()?.let { dateFmt.format(it) }
                                ?: dateFmt.format(Date())
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = SunnyMarigold,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = session.parsedGameType.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${session.parsedTopic.label} · ${session.correctCount}/${session.totalCount} right · $dateStr",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "+${session.starsEarned} ★",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SunnyMarigold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = tint)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StickerCard(badge: StickerBadge, modifier: Modifier = Modifier) {
    val palette = KidCatalog.colorFor(badge.colorKey)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (badge.unlocked) palette.container else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (badge.unlocked) 2.dp else 1.dp,
            color = if (badge.unlocked) palette.main else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (badge.unlocked) palette.main else MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (badge.unlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                        contentDescription = if (badge.unlocked) "Unlocked" else "Locked",
                        tint = if (badge.unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (badge.unlocked) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = palette.main,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (badge.unlocked) palette.onContainer else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            Text(
                text = badge.progressText,
                style = MaterialTheme.typography.labelSmall,
                color = if (badge.unlocked) palette.main else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TopicBarRow(topic: MathTopic, fraction: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("${topic.symbol} ${topic.label}", style = MaterialTheme.typography.titleSmall)
            Text(
                "${(fraction * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = if (fraction >= 0.8f) LeafGreen else SproutTeal
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            color = if (fraction >= 0.8f) LeafGreen else SproutTeal,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
        )
    }
}
