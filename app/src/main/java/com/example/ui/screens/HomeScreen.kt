package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameType
import com.example.data.KidCatalog
import com.example.data.KidProfile
import com.example.data.MathTopic
import com.example.data.UiState
import com.example.ui.components.DailyGoalRing
import com.example.ui.components.KidAvatarBadge
import com.example.ui.components.StarPill
import com.example.ui.components.StreakPill
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.PlumLavender
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SproutTeal
import com.example.ui.theme.SunnyMarigold

@Composable
fun HomeScreen(
    kidsState: UiState<List<KidProfile>>,
    activeKid: KidProfile?,
    onSelectKid: (String) -> Unit,
    onAddKidClick: () -> Unit,
    onOpenGame: (GameType, MathTopic) -> Unit,
    onOpenGamesTab: () -> Unit,
    onOpenMathLab: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (activeKid != null) "Hi, ${activeKid.name}!" else "Welcome to",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (activeKid != null) {
                            "${activeKid.parsedAgeGroup.title} · ${activeKid.parsedAgeGroup.rangeLabel}"
                        } else {
                            stringResource(R.string.app_name)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (activeKid != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StreakPill(streak = activeKid.currentStreak)
                        StarPill(stars = activeKid.totalStars)
                    }
                }
            }
        }

        when (kidsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = SproutTeal)
                    }
                }
            }

            is UiState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = kidsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            }

            is UiState.Success -> {
                val kids = kidsState.data
                if (kids.isEmpty()) {
                    item {
                        FirstKidOnboardingCard(onAddKidClick = onAddKidClick)
                    }
                } else {
                    item {
                        KidSwitcherRow(
                            kids = kids,
                            activeKidId = activeKid?.id,
                            onSelectKid = onSelectKid,
                            onAddKidClick = onAddKidClick
                        )
                    }

                    if (activeKid != null) {
                        item {
                            HeroPlayCard(
                                kid = activeKid,
                                onPlayQuest = { onOpenGame(GameType.MATH_QUEST, MathTopic.MIXED) }
                            )
                        }

                        item {
                            DailyGoalCard(
                                kid = activeKid,
                                onPracticeClick = onOpenGamesTab
                            )
                        }
                    }

                    item {
                        QuickPlaySection(
                            onOpenGame = onOpenGame,
                            onOpenGamesTab = onOpenGamesTab
                        )
                    }

                    item {
                        MathLabBannerCard(onOpenMathLab = onOpenMathLab)
                    }
                }
            }
        }
    }
}

@Composable
private fun FirstKidOnboardingCard(onAddKidClick: () -> Unit) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_garden)
    } else null

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = R.drawable.img_hero_garden,
                contentDescription = stringResource(R.string.hero_banner_desc),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(22.dp))
            )
            Text(
                text = "Create your first young explorer!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Add a profile for each child in your family so everyone gets age-matched math games, stars, and sticker books.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onAddKidClick,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SproutTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("create_first_kid_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add Child Profile", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun KidSwitcherRow(
    kids: List<KidProfile>,
    activeKidId: String?,
    onSelectKid: (String) -> Unit,
    onAddKidClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        kids.forEach { kid ->
            val isSelected = kid.id == activeKidId
            val palette = KidCatalog.colorFor(kid.colorKey)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) palette.container else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) palette.main else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onSelectKid(kid.id) }
                    .testTag("kid_chip_${kid.id}")
            ) {
                Row(
                    modifier = Modifier.padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KidAvatarBadge(
                        avatarKey = kid.avatarKey,
                        colorKey = kid.colorKey,
                        size = 40.dp,
                        selected = isSelected
                    )
                    Column {
                        Text(
                            text = kid.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSelected) palette.onContainer else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = "${kid.totalStars} ★",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .clickable { onAddKidClick() }
                .testTag("add_kid_home_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add Child",
                    tint = SproutTeal,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Add",
                    style = MaterialTheme.typography.labelLarge,
                    color = SproutTeal
                )
            }
        }
    }
}

@Composable
private fun HeroPlayCard(
    kid: KidProfile,
    onPlayQuest: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_garden)
    } else null

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = SproutTeal,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = R.drawable.img_hero_garden,
                contentDescription = stringResource(R.string.hero_banner_desc),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF0A5E48).copy(alpha = 0.9f),
                                Color(0xFF0F9D78).copy(alpha = 0.52f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(22.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = SunnyMarigold
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RocketLaunch,
                            contentDescription = null,
                            tint = Color(0xFF3E2900),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Daily Adventure",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF3E2900)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Ready to\ngrow today?",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Level: ${kid.parsedAgeGroup.rangeLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }

                Button(
                    onClick = onPlayQuest,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = SproutTeal
                    ),
                    modifier = Modifier.testTag("hero_play_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Play Math Quest", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun DailyGoalCard(
    kid: KidProfile,
    onPracticeClick: () -> Unit
) {
    val earned = kid.effectiveDailyStars()
    val goal = kid.dailyGoalStars.toInt().coerceAtLeast(1)
    val goalReached = earned >= goal

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            DailyGoalRing(earned = earned, goal = goal)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (goalReached) LeafGreen else SunnyMarigold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (goalReached) "Goal Complete!" else "Daily Star Goal",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = if (goalReached) {
                        "Amazing work! Keep playing for bonus trophies."
                    } else {
                        "${goal - earned} more stars to reach today's goal."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilledTonalButton(
                    onClick = onPracticeClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("daily_goal_play_button")
                ) {
                    Text("Pick a Game")
                }
            }
        }
    }
}

@Composable
private fun QuickPlaySection(
    onOpenGame: (GameType, MathTopic) -> Unit,
    onOpenGamesTab: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Jump Into a Game",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "See all",
                style = MaterialTheme.typography.labelLarge,
                color = SproutTeal,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenGamesTab() }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }

        val quickItems = listOf(
            Triple(GameType.BUBBLE_POP, SkyBlue, Icons.Rounded.BubbleChart),
            Triple(GameType.MEMORY_MATCH, PlumLavender, Icons.Rounded.Psychology),
            Triple(GameType.COMPARE_SCALE, SunnyMarigold, Icons.Rounded.Balance),
            Triple(GameType.PATTERN_TRAIN, BerryCoral, Icons.Rounded.Train)
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            quickItems.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { (type, accent, icon) ->
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { onOpenGame(type, type.defaultTopic) }
                                .testTag("quick_game_${type.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = type.shortTitle,
                                        tint = accent,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Text(
                                    text = type.shortTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = type.defaultTopic.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MathLabBannerCard(onOpenMathLab: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, LeafGreen.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable { onOpenMathLab() }
            .testTag("open_math_lab_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = LeafGreen.copy(alpha = 0.08f),
                    radius = size.height * 0.85f,
                    center = Offset(size.width * 0.92f, size.height * 0.5f)
                )
                drawCircle(
                    color = SunnyMarigold.copy(alpha = 0.09f),
                    radius = size.height * 0.45f,
                    center = Offset(size.width * 0.78f, size.height * 0.85f)
                )
            }
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(LeafGreen.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = LeafGreen,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Visual Math Lab",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SunnyMarigold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "Explore dot grids, times tables, and fraction pies interactively.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Yard,
                    contentDescription = "Open Math Lab",
                    tint = LeafGreen
                )
            }
        }
    }
}
