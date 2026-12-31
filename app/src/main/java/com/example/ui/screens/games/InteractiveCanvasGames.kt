package com.example.ui.screens.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AgeGroup
import com.example.data.GameType
import com.example.games.MathGameEngine
import com.example.games.MemoryCardItem
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.PlumLavender
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SproutTeal
import com.example.ui.theme.SunnyMarigold
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingBubble(
    val id: Int,
    val number: Int,
    val xFraction: Float, // 0.14..0.86
    val yFraction: Float, // 0.0..1.1
    val radiusDp: Float,
    val speed: Float,
    val color: Color,
    val matchesRule: Boolean
)

@Composable
fun BubblePopGameScreen(
    ageGroup: AgeGroup,
    hapticsEnabled: Boolean,
    onFinish: (correct: Int, total: Int, stars: Int, score: Int) -> Unit,
    onExit: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    var roundKey by remember { mutableIntStateOf(0) }
    val rule = remember(roundKey, ageGroup) { MathGameEngine.generateBubbleRule(ageGroup) }
    val bubbles = remember(roundKey) { mutableStateListOf<FloatingBubble>() }
    val rng = remember(roundKey) { Random(System.currentTimeMillis()) }
    val palette = remember { listOf(SkyBlue, SproutTeal, BerryCoral, SunnyMarigold, PlumLavender, LeafGreen) }

    var nextBubbleId by remember(roundKey) { mutableIntStateOf(1) }
    var score by remember(roundKey) { mutableIntStateOf(0) }
    var poppedRight by remember(roundKey) { mutableIntStateOf(0) }
    var totalTapped by remember(roundKey) { mutableIntStateOf(0) }
    var lives by remember(roundKey) { mutableIntStateOf(3) }
    var timeLeft by remember(roundKey) { mutableIntStateOf(30) }
    var feedbackFlash by remember(roundKey) { mutableStateOf<String?>(null) }
    var completed by remember(roundKey) { mutableStateOf(false) }

    fun spawnBubble(yStart: Float = 1.08f) {
        val wantMatch = rng.nextFloat() < 0.55f
        val matchingPool = rule.candidatePool.filter(rule.matcher)
        val nonMatchingPool = rule.candidatePool.filterNot(rule.matcher)
        val num = when {
            wantMatch && matchingPool.isNotEmpty() -> matchingPool[rng.nextInt(matchingPool.size)]
            nonMatchingPool.isNotEmpty() -> nonMatchingPool[rng.nextInt(nonMatchingPool.size)]
            else -> rule.candidatePool[rng.nextInt(rule.candidatePool.size)]
        }
        bubbles.add(
            FloatingBubble(
                id = nextBubbleId++,
                number = num,
                xFraction = 0.16f + rng.nextFloat() * 0.68f,
                yFraction = yStart,
                radiusDp = 31f + rng.nextFloat() * 8f,
                speed = 0.0085f + rng.nextFloat() * 0.006f,
                color = palette[rng.nextInt(palette.size)],
                matchesRule = rule.matcher(num)
            )
        )
    }

    LaunchedEffect(roundKey) {
        bubbles.clear()
        repeat(5) { idx -> spawnBubble(yStart = 0.25f + idx * 0.19f) }
        var tick = 0
        while (!completed && timeLeft > 0 && lives > 0) {
            delay(33L)
            tick++
            if (tick % 30 == 0) {
                timeLeft = (timeLeft - 1).coerceAtLeast(0)
            }
            if (tick % 24 == 0 && bubbles.size < 8) {
                spawnBubble()
            }
            for (i in bubbles.lastIndex downTo 0) {
                val b = bubbles[i]
                val ny = b.yFraction - b.speed
                if (ny < -0.1f) {
                    bubbles.removeAt(i)
                } else {
                    bubbles[i] = b.copy(yFraction = ny)
                }
            }
        }
        if (!completed) {
            val safeTotal = maxOf(1, totalTapped)
            val stars = ((score / 30) + if (poppedRight >= 6) 3 else 1).coerceIn(1, 20)
            onFinish(poppedRight.coerceAtMost(safeTotal), safeTotal, stars, score)
            completed = true
        }
    }

    LaunchedEffect(feedbackFlash) {
        if (feedbackFlash != null) {
            delay(450L)
            feedbackFlash = null
        }
    }

    if (completed) {
        val safeTotal = maxOf(1, totalTapped)
        val stars = ((score / 30) + if (poppedRight >= 6) 3 else 1).coerceIn(1, 20)
        GameResultCelebration(
            gameTitle = GameType.BUBBLE_POP.title,
            correctCount = poppedRight.coerceAtMost(safeTotal),
            totalCount = safeTotal,
            starsEarned = stars,
            score = score,
            extraNote = rule.prompt,
            onPlayAgain = { roundKey++ },
            onDone = onExit
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SkyBlue.copy(alpha = 0.22f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        GameTopHeader(
            title = GameType.BUBBLE_POP.shortTitle,
            progressFraction = timeLeft / 30f,
            scoreText = "$score pts",
            onBack = onExit,
            accentColor = SkyBlue
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                Text(
                    text = rule.prompt,
                    style = MaterialTheme.typography.titleMedium,
                    color = SkyBlue,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) { idx ->
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = if (idx < lives) BerryCoral else MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(roundKey) {
                        detectTapGestures { tapOffset ->
                            val hitIdx = bubbles.indexOfLast { b ->
                                val cx = b.xFraction * size.width
                                val cy = b.yFraction * size.height
                                val r = b.radiusDp.dp.toPx() * 1.15f
                                hypot(tapOffset.x - cx, tapOffset.y - cy) <= r
                            }
                            if (hitIdx >= 0) {
                                val hit = bubbles.removeAt(hitIdx)
                                totalTapped++
                                if (hit.matchesRule) {
                                    poppedRight++
                                    score += 20
                                    feedbackFlash = "+20!"
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                } else {
                                    lives = (lives - 1).coerceAtLeast(0)
                                    feedbackFlash = "Oops!"
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                        }
                    }
            ) {
                bubbles.forEach { b ->
                    val cx = b.xFraction * size.width
                    val cy = b.yFraction * size.height
                    val r = b.radiusDp.dp.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.85f), b.color.copy(alpha = 0.72f)),
                            center = Offset(cx - r * 0.25f, cy - r * 0.3f),
                            radius = r * 1.3f
                        ),
                        radius = r,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.8f),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.7f),
                        radius = r * 0.18f,
                        center = Offset(cx - r * 0.35f, cy - r * 0.35f)
                    )
                    val measured = textMeasurer.measure(
                        text = b.number.toString(),
                        style = TextStyle(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = Color(0xFF1A2822)
                        )
                    )
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(cx - measured.size.width / 2f, cy - measured.size.height / 2f)
                    )
                }
            }

            if (feedbackFlash != null) {
                Surface(
                    shape = CircleShape,
                    color = if (feedbackFlash == "+20!") LeafGreen else BerryCoral,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                ) {
                    Text(
                        text = feedbackFlash.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            Text(
                text = "${timeLeft}s",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            )
        }
    }
}

@Composable
fun MemoryMatchGameScreen(
    ageGroup: AgeGroup,
    hapticsEnabled: Boolean,
    onFinish: (correct: Int, total: Int, stars: Int, score: Int) -> Unit,
    onExit: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var roundKey by remember { mutableIntStateOf(0) }
    var cards by remember(roundKey, ageGroup) { mutableStateOf(MathGameEngine.generateMemoryDeck(ageGroup)) }
    var firstFlippedId by remember(roundKey) { mutableStateOf<Int?>(null) }
    var secondFlippedId by remember(roundKey) { mutableStateOf<Int?>(null) }
    var moves by remember(roundKey) { mutableIntStateOf(0) }
    var isBusy by remember(roundKey) { mutableStateOf(false) }
    var completed by remember(roundKey) { mutableStateOf(false) }

    val pairCount = cards.size / 2
    val matchedPairs = cards.count { it.isMatched } / 2

    LaunchedEffect(firstFlippedId, secondFlippedId) {
        val fId = firstFlippedId
        val sId = secondFlippedId
        if (fId != null && sId != null) {
            isBusy = true
            moves++
            val c1 = cards.firstOrNull { it.id == fId }
            val c2 = cards.firstOrNull { it.id == sId }
            delay(720L)
            if (c1 != null && c2 != null && c1.pairId == c2.pairId) {
                cards = cards.map {
                    if (it.id == fId || it.id == sId) it.copy(isMatched = true, isFlipped = true) else it
                }
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            } else {
                cards = cards.map {
                    if (it.id == fId || it.id == sId) it.copy(isFlipped = false) else it
                }
            }
            firstFlippedId = null
            secondFlippedId = null
            isBusy = false

            if (cards.all { it.isMatched }) {
                val stars = (pairCount + maxOf(1, pairCount + 4 - moves)).coerceIn(2, 18)
                val score = maxOf(100, pairCount * 150 - (moves - pairCount) * 20)
                onFinish(pairCount, maxOf(pairCount, moves), stars, score)
                completed = true
            }
        }
    }

    if (completed) {
        val stars = (pairCount + maxOf(1, pairCount + 4 - moves)).coerceIn(2, 18)
        val score = maxOf(100, pairCount * 150 - (moves - pairCount) * 20)
        GameResultCelebration(
            gameTitle = GameType.MEMORY_MATCH.title,
            correctCount = pairCount,
            totalCount = maxOf(pairCount, moves),
            starsEarned = stars,
            score = score,
            extraNote = "Matched all $pairCount pairs in $moves moves!",
            onPlayAgain = { roundKey++ },
            onDone = onExit
        )
        return
    }

    val columns = if (cards.size <= 8) 2 else 3

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTopHeader(
            title = GameType.MEMORY_MATCH.shortTitle,
            progressFraction = matchedPairs.toFloat() / pairCount.coerceAtLeast(1).toFloat(),
            scoreText = "$moves moves",
            onBack = onExit,
            accentColor = PlumLavender
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .weight(1f)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Match each math problem with its answer!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            cards.chunked(columns).forEach { rowCards ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowCards.forEach { card ->
                        FlipMemoryCard(
                            card = card,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.92f),
                            onClick = {
                                if (!isBusy && !card.isFlipped && !card.isMatched) {
                                    cards = cards.map {
                                        if (it.id == card.id) it.copy(isFlipped = true) else it
                                    }
                                    if (firstFlippedId == null) firstFlippedId = card.id
                                    else secondFlippedId = card.id
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlipMemoryCard(
    card: MemoryCardItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (card.isFlipped || card.isMatched) 180f else 0f,
        animationSpec = tween(durationMillis = 280),
        label = "card_flip"
    )
    val showFront = rotation >= 90f

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = when {
            card.isMatched -> LeafGreen.copy(alpha = 0.2f)
            showFront -> MaterialTheme.colorScheme.surface
            else -> PlumLavender
        },
        border = BorderStroke(
            width = if (card.isMatched) 2.5.dp else 1.5.dp,
            color = when {
                card.isMatched -> LeafGreen
                showFront -> PlumLavender.copy(alpha = 0.4f)
                else -> Color.Transparent
            }
        ),
        shadowElevation = if (card.isMatched) 0.dp else 3.dp,
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .testTag("memory_card_${card.id}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.graphicsLayer {
                if (showFront) rotationY = 180f
            }
        ) {
            if (showFront) {
                Text(
                    text = card.text,
                    style = if (card.isEquation) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.headlineLarge
                    },
                    color = if (card.isMatched) LeafGreen else PlumLavender,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(8.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.HelpOutline,
                    contentDescription = "Face down card",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}

@Composable
fun GardenQuizGameScreen(
    ageGroup: AgeGroup,
    hapticsEnabled: Boolean,
    onFinish: (correct: Int, total: Int, stars: Int, score: Int) -> Unit,
    onExit: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var roundKey by remember { mutableIntStateOf(0) }
    val questions = remember(roundKey, ageGroup) { MathGameEngine.generateGardenQuizRound(ageGroup, count = 6) }
    var index by remember(roundKey) { mutableIntStateOf(0) }
    var correctCount by remember(roundKey) { mutableIntStateOf(0) }
    var selected by remember(roundKey) { mutableStateOf<String?>(null) }
    var completed by remember(roundKey) { mutableStateOf(false) }

    LaunchedEffect(selected) {
        if (selected != null) {
            delay(900L)
            if (index + 1 >= questions.size) {
                val stars = (correctCount * 2 + 1).coerceAtLeast(1)
                onFinish(correctCount, questions.size, stars, correctCount * 100)
                completed = true
            } else {
                index++
                selected = null
            }
        }
    }

    if (completed) {
        val stars = (correctCount * 2 + 1).coerceAtLeast(1)
        GameResultCelebration(
            gameTitle = GameType.COUNT_FRACTION.title,
            correctCount = correctCount,
            totalCount = questions.size,
            starsEarned = stars,
            score = correctCount * 100,
            onPlayAgain = { roundKey++ },
            onDone = onExit
        )
        return
    }

    val q = questions[index]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTopHeader(
            title = GameType.COUNT_FRACTION.shortTitle,
            progressFraction = index.toFloat() / questions.size.toFloat(),
            scoreText = "${index + 1}/${questions.size}",
            onBack = onExit,
            accentColor = LeafGreen
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .weight(1f)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = q.prompt,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    if (q.isFractionMode) {
                        val r = minOf(size.width, size.height) * 0.44f
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val sweep = 360f / q.targetDenominator
                        for (i in 0 until q.targetDenominator) {
                            val isShaded = i < q.targetNumerator
                            drawArc(
                                color = if (isShaded) SunnyMarigold else Color(0xFFE8ECE6),
                                startAngle = -90f + i * sweep,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset(cx - r, cy - r),
                                size = Size(r * 2, r * 2)
                            )
                            drawArc(
                                color = Color.White,
                                startAngle = -90f + i * sweep,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset(cx - r, cy - r),
                                size = Size(r * 2, r * 2),
                                style = Stroke(width = 4.dp.toPx())
                            )
                        }
                        drawCircle(
                            color = SproutTeal,
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 4.dp.toPx())
                        )
                    } else {
                        val total = q.targetNumerator
                        val cols = if (total <= 6) 3 else 4
                        val rows = (total + cols - 1) / cols
                        val cellW = size.width / cols
                        val cellH = size.height / rows
                        val petalColors = listOf(BerryCoral, SunnyMarigold, PlumLavender, SkyBlue)
                        for (i in 0 until total) {
                            val row = i / cols
                            val col = i % cols
                            val fx = cellW * (col + 0.5f)
                            val fy = cellH * (row + 0.5f)
                            val pColor = petalColors[i % petalColors.size]
                            val pRadius = minOf(cellW, cellH) * 0.17f
                            for (p in 0 until 5) {
                                val angle = p * 2.0 * Math.PI / 5.0
                                drawCircle(
                                    color = pColor,
                                    radius = pRadius,
                                    center = Offset(
                                        fx + (cos(angle) * pRadius * 1.15f).toFloat(),
                                        fy + (sin(angle) * pRadius * 1.15f).toFloat()
                                    )
                                )
                            }
                            drawCircle(Color(0xFFFFF3B0), pRadius * 0.85f, Offset(fx, fy))
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                q.options.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pair.forEach { opt ->
                            val revealed = selected != null
                            val isCorrect = opt == q.correctOption
                            val isPicked = opt == selected
                            val bg = when {
                                revealed && isCorrect -> LeafGreen
                                revealed && isPicked -> BerryCoral
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val fg = if (revealed && (isCorrect || isPicked)) Color.White else MaterialTheme.colorScheme.onSurface
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = bg,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable(enabled = selected == null) {
                                        selected = opt
                                        if (opt == q.correctOption) {
                                            correctCount++
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        } else {
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                    }
                                    .testTag("garden_option_$opt")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(opt, style = MaterialTheme.typography.headlineLarge, color = fg)
                                }
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SunnyMarigold, modifier = Modifier.size(18.dp))
                Text(
                    text = if (q.isFractionMode) "Top number = shaded slices, bottom = total slices" else "Tap each flower as you count!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
