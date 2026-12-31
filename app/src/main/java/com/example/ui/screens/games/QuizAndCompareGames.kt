package com.example.ui.screens.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AgeGroup
import com.example.data.GameType
import com.example.data.MathTopic
import com.example.games.MathGameEngine
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SproutTeal
import com.example.ui.theme.SunnyMarigold
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathQuestGameScreen(
    ageGroup: AgeGroup,
    topic: MathTopic,
    hapticsEnabled: Boolean,
    showHintsByDefault: Boolean,
    onFinish: (correct: Int, total: Int, stars: Int, score: Int) -> Unit,
    onExit: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var roundKey by remember { mutableIntStateOf(0) }
    val questions = remember(roundKey, ageGroup, topic) {
        MathGameEngine.generateMathQuestRound(ageGroup, topic, count = 8)
    }
    var index by remember(roundKey) { mutableIntStateOf(0) }
    var correctCount by remember(roundKey) { mutableIntStateOf(0) }
    var streak by remember(roundKey) { mutableIntStateOf(0) }
    var selectedOption by remember(roundKey) { mutableStateOf<Int?>(null) }
    var showHint by remember(roundKey) { mutableStateOf(showHintsByDefault) }
    var completed by remember(roundKey) { mutableStateOf(false) }

    LaunchedEffect(selectedOption) {
        if (selectedOption != null) {
            delay(850L)
            if (index + 1 >= questions.size) {
                val stars = (correctCount + if (correctCount >= 7) 4 else if (correctCount >= 5) 2 else 1).coerceAtLeast(1)
                val score = correctCount * 100 + streak * 25
                onFinish(correctCount, questions.size, stars, score)
                completed = true
            } else {
                index++
                selectedOption = null
                showHint = showHintsByDefault
            }
        }
    }

    if (completed) {
        val stars = (correctCount + if (correctCount >= 7) 4 else if (correctCount >= 5) 2 else 1).coerceAtLeast(1)
        GameResultCelebration(
            gameTitle = GameType.MATH_QUEST.title,
            correctCount = correctCount,
            totalCount = questions.size,
            starsEarned = stars,
            score = correctCount * 100 + streak * 25,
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
            title = "${topic.symbol} ${topic.label}",
            progressFraction = (index.toFloat() / questions.size.toFloat()),
            scoreText = "${index + 1}/${questions.size}",
            onBack = onExit,
            accentColor = SproutTeal
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (streak >= 2) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        text = "$streak in a row!",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 28.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "${q.left} ${q.symbol} ${q.right} = ?",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    AnimatedVisibility(visible = showHint) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (q.topic == MathTopic.ADDITION && q.left <= 10 && q.right <= 10) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    repeat(q.left) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(SproutTeal)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    repeat(q.right) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(SunnyMarigold)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = q.helperHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    TextButton(onClick = { showHint = !showHint }) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = SunnyMarigold)
                        Spacer(Modifier.width(6.dp))
                        Text(if (showHint) "Hide Helper" else "Show Helper")
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                q.options.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pair.forEach { option ->
                            val isSelected = selectedOption == option
                            val isCorrect = option == q.answer
                            val revealed = selectedOption != null
                            val bgColor by animateColorAsState(
                                targetValue = when {
                                    revealed && isCorrect -> LeafGreen
                                    revealed && isSelected && !isCorrect -> BerryCoral
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                label = "opt_bg"
                            )
                            val fgColor = if (revealed && (isCorrect || isSelected)) {
                                Color.White
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }

                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = bgColor,
                                border = BorderStroke(
                                    width = if (revealed && (isCorrect || isSelected)) 0.dp else 2.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                ),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(78.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable(enabled = selectedOption == null) {
                                        selectedOption = option
                                        if (option == q.answer) {
                                            correctCount++
                                            streak++
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        } else {
                                            streak = 0
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                    }
                                    .testTag("math_option_$option")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = option.toString(),
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = fgColor
                                        )
                                        if (revealed && isCorrect) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = Color.White)
                                        } else if (revealed && isSelected) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Try again", tint = Color.White)
                                        }
                                    }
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
fun CompareScaleGameScreen(
    ageGroup: AgeGroup,
    hapticsEnabled: Boolean,
    onFinish: (correct: Int, total: Int, stars: Int, score: Int) -> Unit,
    onExit: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var roundKey by remember { mutableIntStateOf(0) }
    val questions = remember(roundKey, ageGroup) { MathGameEngine.generateCompareRound(ageGroup, count = 8) }
    var index by remember(roundKey) { mutableIntStateOf(0) }
    var correctCount by remember(roundKey) { mutableIntStateOf(0) }
    var selectedSymbol by remember(roundKey) { mutableStateOf<String?>(null) }
    var completed by remember(roundKey) { mutableStateOf(false) }

    LaunchedEffect(selectedSymbol) {
        if (selectedSymbol != null) {
            delay(950L)
            if (index + 1 >= questions.size) {
                val stars = (correctCount + if (correctCount >= 7) 3 else 1).coerceAtLeast(1)
                onFinish(correctCount, questions.size, stars, correctCount * 90)
                completed = true
            } else {
                index++
                selectedSymbol = null
            }
        }
    }

    if (completed) {
        val stars = (correctCount + if (correctCount >= 7) 3 else 1).coerceAtLeast(1)
        GameResultCelebration(
            gameTitle = GameType.COMPARE_SCALE.title,
            correctCount = correctCount,
            totalCount = questions.size,
            starsEarned = stars,
            score = correctCount * 90,
            onPlayAgain = { roundKey++ },
            onDone = onExit
        )
        return
    }

    val q = questions[index]
    val targetTilt = if (selectedSymbol != null) {
        when {
            q.leftValue > q.rightValue -> -12f
            q.leftValue < q.rightValue -> 12f
            else -> 0f
        }
    } else 0f
    val tilt by animateFloatAsState(
        targetValue = targetTilt,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale_tilt"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTopHeader(
            title = GameType.COMPARE_SCALE.shortTitle,
            progressFraction = index.toFloat() / questions.size.toFloat(),
            scoreText = "${index + 1}/${questions.size}",
            onBack = onExit,
            accentColor = SunnyMarigold
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .weight(1f)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Which symbol belongs between them?",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(q.leftLabel, style = MaterialTheme.typography.displaySmall, color = SproutTeal)
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(58.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = selectedSymbol ?: "?",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        Text(q.rightLabel, style = MaterialTheme.typography.displaySmall, color = SkyBlue)
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val cx = size.width / 2f
                        val pivotY = size.height * 0.42f
                        drawRoundRect(
                            color = SunnyMarigold,
                            topLeft = Offset(cx - 10.dp.toPx(), pivotY),
                            size = Size(20.dp.toPx(), size.height * 0.48f),
                            cornerRadius = CornerRadius(10.dp.toPx())
                        )
                        drawRoundRect(
                            color = SunnyMarigold,
                            topLeft = Offset(cx - 64.dp.toPx(), size.height * 0.84f),
                            size = Size(128.dp.toPx(), 16.dp.toPx()),
                            cornerRadius = CornerRadius(8.dp.toPx())
                        )
                        rotate(degrees = tilt, pivot = Offset(cx, pivotY)) {
                            drawLine(
                                color = Color(0xFF795548),
                                start = Offset(size.width * 0.16f, pivotY),
                                end = Offset(size.width * 0.84f, pivotY),
                                strokeWidth = 10.dp.toPx()
                            )
                            drawCircle(SproutTeal, 22.dp.toPx(), Offset(size.width * 0.18f, pivotY - 22.dp.toPx()))
                            drawCircle(SkyBlue, 22.dp.toPx(), Offset(size.width * 0.82f, pivotY - 22.dp.toPx()))
                        }
                        drawCircle(Color(0xFF4E342E), 10.dp.toPx(), Offset(cx, pivotY))
                    }

                    if (selectedSymbol != null) {
                        Text(
                            text = "${q.leftValue} ${q.answerSymbol} ${q.rightValue}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selectedSymbol == q.answerSymbol) LeafGreen else BerryCoral
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                listOf("<" to "Less", "=" to "Equal", ">" to "Greater").forEach { (sym, label) ->
                    val revealed = selectedSymbol != null
                    val isRight = sym == q.answerSymbol
                    val isPicked = sym == selectedSymbol
                    val bg = when {
                        revealed && isRight -> LeafGreen
                        revealed && isPicked -> BerryCoral
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val fg = if (revealed && (isRight || isPicked)) Color.White else MaterialTheme.colorScheme.onSurface

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = bg,
                        border = BorderStroke(2.dp, if (revealed && (isRight || isPicked)) Color.Transparent else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .height(92.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(enabled = selectedSymbol == null) {
                                selectedSymbol = sym
                                if (sym == q.answerSymbol) {
                                    correctCount++
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                } else {
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                            .testTag("compare_$label")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(sym, style = MaterialTheme.typography.displaySmall, color = fg)
                            Text(label, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PatternTrainGameScreen(
    ageGroup: AgeGroup,
    hapticsEnabled: Boolean,
    onFinish: (correct: Int, total: Int, stars: Int, score: Int) -> Unit,
    onExit: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var roundKey by remember { mutableIntStateOf(0) }
    val questions = remember(roundKey, ageGroup) { MathGameEngine.generatePatternRound(ageGroup, count = 6) }
    var index by remember(roundKey) { mutableIntStateOf(0) }
    var correctCount by remember(roundKey) { mutableIntStateOf(0) }
    var selected by remember(roundKey) { mutableStateOf<Int?>(null) }
    var showHint by remember(roundKey) { mutableStateOf(false) }
    var completed by remember(roundKey) { mutableStateOf(false) }

    LaunchedEffect(selected) {
        if (selected != null) {
            delay(950L)
            if (index + 1 >= questions.size) {
                val stars = (correctCount * 2 + if (correctCount >= 5) 2 else 1).coerceAtLeast(1)
                onFinish(correctCount, questions.size, stars, correctCount * 110)
                completed = true
            } else {
                index++
                selected = null
                showHint = false
            }
        }
    }

    if (completed) {
        val stars = (correctCount * 2 + if (correctCount >= 5) 2 else 1).coerceAtLeast(1)
        GameResultCelebration(
            gameTitle = GameType.PATTERN_TRAIN.title,
            correctCount = correctCount,
            totalCount = questions.size,
            starsEarned = stars,
            score = correctCount * 110,
            onPlayAgain = { roundKey++ },
            onDone = onExit
        )
        return
    }

    val q = questions[index]
    val carPalette = listOf(BerryCoral, SunnyMarigold, SproutTeal, SkyBlue, Color(0xFF7B5CFA))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTopHeader(
            title = GameType.PATTERN_TRAIN.shortTitle,
            progressFraction = index.toFloat() / questions.size.toFloat(),
            scoreText = "${index + 1}/${questions.size}",
            onBack = onExit,
            accentColor = BerryCoral
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .weight(1f)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Text(
                text = "Which number goes in the mystery car?",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        q.sequence.forEachIndexed { idx, value ->
                            val isMystery = value == null
                            val display = if (isMystery) (selected?.toString() ?: "?") else value.toString()
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isMystery && selected == null) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        carPalette[idx % carPalette.size]
                                    },
                                    border = if (isMystery && selected == null) {
                                        BorderStroke(2.dp, SunnyMarigold)
                                    } else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(66.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = display,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = if (isMystery && selected == null) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else Color.White
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF33423D)))
                                    Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF33423D)))
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outline)
                    )

                    TextButton(onClick = { showHint = !showHint }) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = SunnyMarigold)
                        Spacer(Modifier.width(6.dp))
                        Text(if (showHint) q.ruleHint else "Need a clue?")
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
                            val isCorrect = opt == q.missingValue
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
                                        if (opt == q.missingValue) {
                                            correctCount++
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        } else {
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                    }
                                    .testTag("pattern_option_$opt")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(opt.toString(), style = MaterialTheme.typography.headlineLarge, color = fg)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
