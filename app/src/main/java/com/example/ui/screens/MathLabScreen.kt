package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SproutTeal
import com.example.ui.theme.SunnyMarigold

private enum class LabMode(val label: String) {
    MULTIPLY("Times Grid"),
    ADD("Number Bonds"),
    FRACTION("Fraction Pie")
}

@Composable
fun MathLabScreen(onBack: () -> Unit) {
    var mode by remember { mutableStateOf(LabMode.MULTIPLY) }
    var aValue by remember { mutableFloatStateOf(3f) }
    var bValue by remember { mutableFloatStateOf(4f) }

    val a = aValue.toInt()
    val b = bValue.toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("math_lab_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("Visual Math Lab", style = MaterialTheme.typography.headlineSmall)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LabMode.entries.forEach { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = {
                            mode = m
                            when (m) {
                                LabMode.MULTIPLY -> { aValue = 3f; bValue = 4f }
                                LabMode.ADD -> { aValue = 6f; bValue = 4f }
                                LabMode.FRACTION -> { aValue = 3f; bValue = 4f }
                            }
                        },
                        label = { Text(m.label) }
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val safeDen = b.coerceAtLeast(2)
                    val safeNum = a.coerceIn(1, safeDen)
                    val headline = when (mode) {
                        LabMode.MULTIPLY -> "$a × $b = ${a * b}"
                        LabMode.ADD -> "$a + $b = ${a + b}"
                        LabMode.FRACTION -> "$safeNum / $safeDen = ${(safeNum * 100) / safeDen}%"
                    }
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.displaySmall,
                        color = SproutTeal
                    )

                    when (mode) {
                        LabMode.MULTIPLY -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                repeat(a) { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        repeat(b) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(if (row % 2 == 0) SproutTeal else SunnyMarigold)
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "$a rows with $b dots in each row makes ${a * b} dots altogether!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LabMode.ADD -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    repeat(a) {
                                        Box(Modifier.size(20.dp).clip(CircleShape).background(SproutTeal))
                                    }
                                }
                                Text("plus", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    repeat(b) {
                                        Box(Modifier.size(20.dp).clip(CircleShape).background(BerryCoral))
                                    }
                                }
                            }
                            Text(
                                text = "Group $a green dots with $b coral dots to make ${a + b} total.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LabMode.FRACTION -> {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                            ) {
                                val r = minOf(size.width, size.height) * 0.44f
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val sweep = 360f / safeDen
                                for (i in 0 until safeDen) {
                                    drawArc(
                                        color = if (i < safeNum) SkyBlue else Color(0xFFE8ECE6),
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
                                drawCircle(LeafGreen, r, Offset(cx, cy), style = Stroke(width = 4.dp.toPx()))
                            }
                            Text(
                                text = "$safeNum out of $safeDen equal slices are colored.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = when (mode) {
                                    LabMode.MULTIPLY -> "Rows"
                                    LabMode.ADD -> "First Number"
                                    LabMode.FRACTION -> "Shaded Slices"
                                },
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (mode == LabMode.FRACTION) a.coerceIn(1, b.coerceAtLeast(2)).toString() else a.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = SproutTeal
                            )
                        }
                        Slider(
                            value = aValue,
                            onValueChange = { aValue = it },
                            valueRange = 1f..(if (mode == LabMode.FRACTION) b.coerceAtLeast(2).toFloat() else 10f),
                            steps = if (mode == LabMode.FRACTION) (b.coerceAtLeast(2) - 2).coerceAtLeast(0) else 8
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = when (mode) {
                                    LabMode.MULTIPLY -> "Dots per Row"
                                    LabMode.ADD -> "Second Number"
                                    LabMode.FRACTION -> "Total Slices"
                                },
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = b.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = SunnyMarigold
                            )
                        }
                        Slider(
                            value = bValue,
                            onValueChange = {
                                bValue = it
                                if (mode == LabMode.FRACTION && aValue > it) {
                                    aValue = it
                                }
                            },
                            valueRange = if (mode == LabMode.FRACTION) 2f..10f else 1f..10f,
                            steps = if (mode == LabMode.FRACTION) 7 else 8
                        )
                    }
                }
            }
        }
    }
}
