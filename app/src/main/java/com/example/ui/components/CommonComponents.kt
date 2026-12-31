package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CrueltyFree
import androidx.compose.material.icons.rounded.EmojiNature
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AgeGroup
import com.example.data.KidCatalog
import com.example.data.KidProfile
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.PlumLavender
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SproutTeal
import com.example.ui.theme.SunnyMarigold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

fun avatarIconFor(key: String): ImageVector = when (key) {
    "fox" -> Icons.Rounded.Pets
    "owl" -> Icons.Rounded.School
    "panda" -> Icons.Rounded.Face
    "bunny" -> Icons.Rounded.CrueltyFree
    "turtle" -> Icons.Rounded.Spa
    "frog" -> Icons.Rounded.EmojiNature
    "cat" -> Icons.Rounded.Favorite
    "rocket" -> Icons.Rounded.RocketLaunch
    else -> Icons.Rounded.Pets
}

@Composable
fun KidAvatarBadge(
    avatarKey: String,
    colorKey: String,
    size: Dp = 52.dp,
    selected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = KidCatalog.colorFor(colorKey)
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.main else Color.Transparent,
        label = "avatar_border"
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.container)
            .border(
                width = if (selected) 3.dp else 1.5.dp,
                color = if (selected) borderColor else palette.main.copy(alpha = 0.25f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = avatarIconFor(avatarKey),
            contentDescription = KidCatalog.avatarLabel(avatarKey),
            tint = palette.main,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

@Composable
fun StarPill(stars: Long, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Stars",
                tint = SunnyMarigold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stars.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
fun StreakPill(streak: Long, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Daily streak",
                tint = BerryCoral,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "${streak}d",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
fun DailyGoalRing(
    earned: Int,
    goal: Int,
    modifier: Modifier = Modifier
) {
    val safeGoal = goal.coerceAtLeast(1)
    val targetFraction = (earned.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "goal_ring"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val fillColor = if (earned >= safeGoal) LeafGreen else SunnyMarigold

    Box(modifier = modifier.size(84.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = fillColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedFraction,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$earned",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "/$safeGoal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ConfettiCelebrationCanvas(modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    val particles = remember {
        val rng = Random(42)
        val palette = listOf(SproutTeal, SunnyMarigold, BerryCoral, SkyBlue, PlumLavender, LeafGreen)
        List(44) { idx ->
            Triple(
                rng.nextFloat(), // startX fraction
                rng.nextFloat() * 0.45f, // speed offset
                Pair(palette[idx % palette.size], rng.nextFloat() * 2f * PI.toFloat())
            )
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = spring(stiffness = 28f))
    }

    Canvas(modifier = modifier) {
        val p = progress.value
        particles.forEach { (startX, speedOffset, colorPhase) ->
            val (color, phase) = colorPhase
            val x = (startX * size.width) + sin((p * 6f) + phase) * 28.dp.toPx()
            val y = (-20.dp.toPx()) + p * (size.height * (0.85f + speedOffset))
            val radius = (5.dp + (phase % 4f).dp).toPx()
            val alpha = (1f - (p * 0.45f)).coerceIn(0f, 1f)
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KidProfileEditorDialog(
    initialKid: KidProfile? = null,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, ageGroup: AgeGroup, avatarKey: String, colorKey: String, dailyGoal: Int) -> Unit
) {
    var name by remember(initialKid?.id) { mutableStateOf(initialKid?.name ?: "") }
    var ageGroup by remember(initialKid?.id) { mutableStateOf(initialKid?.parsedAgeGroup ?: AgeGroup.AGE_7_9) }
    var avatarKey by remember(initialKid?.id) { mutableStateOf(initialKid?.avatarKey ?: "fox") }
    var colorKey by remember(initialKid?.id) { mutableStateOf(initialKid?.colorKey ?: "teal") }
    var dailyGoal by remember(initialKid?.id) {
        mutableFloatStateOf((initialKid?.dailyGoalStars ?: 15L).toFloat().coerceIn(5f, 50f))
    }

    val nameValid = name.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = SproutTeal
                )
                Text(
                    text = if (initialKid == null) "New Explorer" else "Edit Profile",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    KidAvatarBadge(avatarKey = avatarKey, colorKey = colorKey, size = 76.dp, selected = true)
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 30) name = it },
                    label = { Text("Child's Name") },
                    placeholder = { Text("e.g., Maya or Leo") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kid_name_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Learning Level", style = MaterialTheme.typography.titleSmall)
                    AgeGroup.entries.forEach { group ->
                        val selected = group == ageGroup
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { ageGroup = group }
                                .testTag("age_group_${group.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${group.title} (${group.rangeLabel})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = group.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pick a Buddy", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KidCatalog.avatars.forEach { option ->
                            val isSelected = option.key == avatarKey
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable { avatarKey = option.key }
                                    .padding(2.dp)
                            ) {
                                KidAvatarBadge(
                                    avatarKey = option.key,
                                    colorKey = if (isSelected) colorKey else "teal",
                                    size = 44.dp,
                                    selected = isSelected
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pick a Color", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KidCatalog.colors.forEach { option ->
                            val selected = option.key == colorKey
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(option.main)
                                    .border(
                                        width = if (selected) 3.dp else 0.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { colorKey = option.key },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = option.label,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daily Star Goal", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${dailyGoal.toInt()} stars",
                            style = MaterialTheme.typography.labelLarge,
                            color = SunnyMarigold
                        )
                    }
                    Slider(
                        value = dailyGoal,
                        onValueChange = { dailyGoal = it },
                        valueRange = 5f..50f,
                        steps = 8
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name.trim(), ageGroup, avatarKey, colorKey, dailyGoal.toInt())
                },
                enabled = nameValid && !isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SproutTeal),
                modifier = Modifier.testTag("save_kid_button")
            ) {
                Text(if (isSaving) "Saving..." else "Save")
            }
        }
    )
}
