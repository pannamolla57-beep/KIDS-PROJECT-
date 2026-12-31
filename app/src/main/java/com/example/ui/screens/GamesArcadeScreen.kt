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
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameType
import com.example.data.KidCatalog
import com.example.data.KidProfile
import com.example.data.MathTopic
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SproutTeal
import com.example.ui.theme.SunnyMarigold
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GamesArcadeScreen(
    activeKid: KidProfile?,
    onOpenGame: (GameType, MathTopic) -> Unit,
    onAddKidClick: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    var selectedQuestTopic by remember { mutableStateOf(MathTopic.MIXED) }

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
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Game Arcade",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (activeKid != null) {
                        "Tuned for ${activeKid.name} (${activeKid.parsedAgeGroup.rangeLabel})"
                    } else {
                        "Add a child profile to start earning stars!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (activeKid == null) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Create a profile first to save stars!",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = onAddKidClick, shape = RoundedCornerShape(14.dp)) {
                            Text("Add Child")
                        }
                    }
                }
            }
        }

        // 1. Featured Quick Math Quest with Topic Selector
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_game_math_quest)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_game_math_quest,
                        contentDescription = stringResource(R.string.game_math_quest_desc),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    )

                    Column(
                        modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = GameType.MATH_QUEST.title,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = GameType.MATH_QUEST.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                MathTopic.MIXED,
                                MathTopic.ADDITION,
                                MathTopic.SUBTRACTION,
                                MathTopic.MULTIPLICATION,
                                MathTopic.DIVISION
                            ).forEach { topic ->
                                FilterChip(
                                    selected = selectedQuestTopic == topic,
                                    onClick = { selectedQuestTopic = topic },
                                    label = { Text("${topic.symbol} ${topic.label}") }
                                )
                            }
                        }

                        Button(
                            onClick = { onOpenGame(GameType.MATH_QUEST, selectedQuestTopic) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SproutTeal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("launch_math_quest_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Start ${selectedQuestTopic.label}")
                        }
                    }
                }
            }
        }

        // 2. Number Bubble Pop (illustrated)
        item {
            IllustratedGameCard(
                gameType = GameType.BUBBLE_POP,
                imageRes = R.drawable.img_game_bubble_pop,
                imageDesc = stringResource(R.string.game_bubble_pop_desc),
                badgeText = if (activeKid != null && activeKid.bestBubbleScore > 0) {
                    "Best: ${activeKid.bestBubbleScore} pts"
                } else "Action Game",
                onClick = { onOpenGame(GameType.BUBBLE_POP, MathTopic.LOGIC) }
            )
        }

        // 3. Equation Memory Match (illustrated)
        item {
            IllustratedGameCard(
                gameType = GameType.MEMORY_MATCH,
                imageRes = R.drawable.img_game_memory_match,
                imageDesc = stringResource(R.string.game_memory_match_desc),
                badgeText = "Memory Boost",
                onClick = { onOpenGame(GameType.MEMORY_MATCH, MathTopic.MIXED) }
            )
        }

        // 4. Compare Scale (custom Canvas art)
        item {
            CanvasGameCard(
                gameType = GameType.COMPARE_SCALE,
                icon = Icons.Rounded.Balance,
                badgeText = "Number Sense",
                onClick = { onOpenGame(GameType.COMPARE_SCALE, MathTopic.LOGIC) }
            ) { color ->
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val baseY = size.height * 0.78f
                    // Base triangle pillar
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(cx - 10.dp.toPx(), size.height * 0.36f),
                        size = Size(20.dp.toPx(), baseY - size.height * 0.36f),
                        cornerRadius = CornerRadius(10.dp.toPx())
                    )
                    // Crossbeam tilted playfully
                    drawLine(
                        color = color,
                        start = Offset(size.width * 0.2f, size.height * 0.44f),
                        end = Offset(size.width * 0.8f, size.height * 0.32f),
                        strokeWidth = 9.dp.toPx()
                    )
                    // Hanging pans
                    drawCircle(color = SunnyMarigold, radius = 22.dp.toPx(), center = Offset(size.width * 0.24f, size.height * 0.54f))
                    drawCircle(color = SkyBlue, radius = 18.dp.toPx(), center = Offset(size.width * 0.76f, size.height * 0.42f))
                    drawRoundRect(
                        color = color.copy(alpha = 0.85f),
                        topLeft = Offset(cx - 56.dp.toPx(), baseY - 6.dp.toPx()),
                        size = Size(112.dp.toPx(), 14.dp.toPx()),
                        cornerRadius = CornerRadius(7.dp.toPx())
                    )
                }
            }
        }

        // 5. Pattern Train (custom Canvas art)
        item {
            CanvasGameCard(
                gameType = GameType.PATTERN_TRAIN,
                icon = Icons.Rounded.Train,
                badgeText = "Skip Counting",
                onClick = { onOpenGame(GameType.PATTERN_TRAIN, MathTopic.LOGIC) }
            ) { color ->
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val carColors = listOf(BerryCoral, SunnyMarigold, SproutTeal, SkyBlue)
                    val carW = size.width * 0.17f
                    val carH = size.height * 0.42f
                    val startX = size.width * 0.10f
                    val y = size.height * 0.32f
                    carColors.forEachIndexed { idx, c ->
                        val x = startX + idx * (carW + 10.dp.toPx())
                        drawRoundRect(
                            color = c,
                            topLeft = Offset(x, y),
                            size = Size(carW, carH),
                            cornerRadius = CornerRadius(12.dp.toPx())
                        )
                        drawCircle(Color(0xFF2B3A35), 9.dp.toPx(), Offset(x + carW * 0.28f, y + carH + 4.dp.toPx()))
                        drawCircle(Color(0xFF2B3A35), 9.dp.toPx(), Offset(x + carW * 0.72f, y + carH + 4.dp.toPx()))
                    }
                    drawLine(
                        color = color.copy(alpha = 0.35f),
                        start = Offset(0f, y + carH + 14.dp.toPx()),
                        end = Offset(size.width, y + carH + 14.dp.toPx()),
                        strokeWidth = 5.dp.toPx()
                    )
                }
            }
        }

        // 6. Garden Lab Quiz (counting flowers / slicing fractions)
        item {
            CanvasGameCard(
                gameType = GameType.COUNT_FRACTION,
                icon = Icons.Rounded.LocalFlorist,
                badgeText = "Visual Math",
                onClick = {
                    val topic = if (activeKid?.ageGroup == "AGE_4_6") MathTopic.COUNTING else MathTopic.FRACTIONS
                    onOpenGame(GameType.COUNT_FRACTION, topic)
                }
            ) { _ ->
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.35f
                    val cy = size.height * 0.5f
                    val r = size.height * 0.32f
                    // Pie chart slices
                    drawArc(SunnyMarigold, -90f, 180f, true, Offset(cx - r, cy - r), Size(r * 2, r * 2))
                    drawArc(BerryCoral, 90f, 90f, true, Offset(cx - r, cy - r), Size(r * 2, r * 2))
                    drawArc(LeafGreen.copy(alpha = 0.28f), 180f, 90f, true, Offset(cx - r, cy - r), Size(r * 2, r * 2))
                    drawCircle(Color.White, r, Offset(cx, cy), style = Stroke(4.dp.toPx()))

                    // Little flower next to pie
                    val fx = size.width * 0.72f
                    val fy = size.height * 0.5f
                    for (i in 0 until 6) {
                        val angle = i * Math.PI / 3.0
                        drawCircle(
                            color = BerryCoral,
                            radius = 12.dp.toPx(),
                            center = Offset(
                                fx + (cos(angle) * 20.dp.toPx()).toFloat(),
                                fy + (sin(angle) * 20.dp.toPx()).toFloat()
                            )
                        )
                    }
                    drawCircle(SunnyMarigold, 11.dp.toPx(), Offset(fx, fy))
                }
            }
        }
    }
}

@Composable
private fun IllustratedGameCard(
    gameType: GameType,
    imageRes: Int,
    imageDesc: String,
    badgeText: String,
    onClick: () -> Unit
) {
    val accent = KidCatalog.colorFor(gameType.accentKey)
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable { onClick() }
            .testTag("launch_${gameType.name.lowercase()}_button")
    ) {
        Column {
            Box {
                AsyncImage(
                    model = imageRes,
                    contentDescription = imageDesc,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Surface(
                    shape = CircleShape,
                    color = accent.main,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(text = gameType.title, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = gameType.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = accent.container,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play ${gameType.title}",
                            tint = accent.main
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CanvasGameCard(
    gameType: GameType,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeText: String,
    onClick: () -> Unit,
    artContent: @Composable (Color) -> Unit
) {
    val accent = KidCatalog.colorFor(gameType.accentKey)

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable { onClick() }
            .testTag("launch_${gameType.name.lowercase()}_button")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(accent.container.copy(alpha = 0.65f))
            ) {
                artContent(accent.main)
                Surface(
                    shape = CircleShape,
                    color = accent.main,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.container),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent.main)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(text = gameType.title, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = gameType.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = accent.main)
            }
        }
    }
}
