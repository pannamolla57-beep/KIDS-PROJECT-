package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppSettings
import com.example.data.KidProfile
import com.example.data.ThemeMode
import com.example.data.UiState
import com.example.ui.components.KidAvatarBadge
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.SproutTeal
import com.example.ui.theme.SunnyMarigold

@Composable
fun FamilyScreen(
    parentEmail: String?,
    kidsState: UiState<List<KidProfile>>,
    settings: AppSettings,
    onAddKidClick: () -> Unit,
    onEditKidClick: (KidProfile) -> Unit,
    onDeleteKid: (KidProfile) -> Unit,
    onSelectKid: (String) -> Unit,
    onHapticsChanged: (Boolean) -> Unit,
    onHintsChanged: (Boolean) -> Unit,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onSignOut: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val kids = (kidsState as? UiState.Success)?.data.orEmpty()
    var pendingDeleteKid by remember { mutableStateOf<KidProfile?>(null) }

    if (pendingDeleteKid != null) {
        val target = pendingDeleteKid!!
        AlertDialog(
            onDismissRequest = { pendingDeleteKid = null },
            title = { Text("Remove ${target.name}?") },
            text = { Text("This removes ${target.name}'s profile, stars, and game history from your family account.") },
            dismissButton = {
                TextButton(onClick = { pendingDeleteKid = null }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteKid(target)
                        pendingDeleteKid = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BerryCoral)
                ) {
                    Text("Remove")
                }
            }
        )
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Family Hub", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        text = parentEmail ?: "Signed-in Parent Account",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onAddKidClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SproutTeal),
                    modifier = Modifier.testTag("family_add_kid_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Learners (${kids.size})", style = MaterialTheme.typography.titleLarge)
                if (kids.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No kids added yet. Tap Add to create your first learner profile!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    kids.forEach { kid ->
                        val isActive = kid.id == settings.activeKidId || (settings.activeKidId.isEmpty() && kids.first().id == kid.id)
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isActive) 2.dp else 1.dp,
                                color = if (isActive) SproutTeal else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                KidAvatarBadge(kid.avatarKey, kid.colorKey, size = 50.dp, selected = isActive)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(kid.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${kid.parsedAgeGroup.rangeLabel} · Goal ${kid.dailyGoalStars}★/day",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = SunnyMarigold, modifier = Modifier.size(14.dp))
                                        Text(
                                            "${kid.totalStars} stars · ${kid.accuracyPercent}% accuracy",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onEditKidClick(kid) },
                                    modifier = Modifier.testTag("edit_kid_${kid.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit ${kid.name}", tint = SproutTeal)
                                }
                                IconButton(
                                    onClick = { pendingDeleteKid = kid },
                                    modifier = Modifier.testTag("delete_kid_${kid.id}")
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove ${kid.name}", tint = BerryCoral)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Parent Preferences
        item {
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
                    Text("Parent Settings", style = MaterialTheme.typography.titleLarge)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Touch Feedback", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Gentle vibration on pops and answers",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = settings.hapticsEnabled, onCheckedChange = onHapticsChanged)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show Visual Helpers", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Display counting dots automatically in Math Quest",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = settings.showHintsByDefault, onCheckedChange = onHintsChanged)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Appearance", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { onThemeModeChanged(mode) },
                                    label = {
                                        Text(
                                            when (mode) {
                                                ThemeMode.SYSTEM -> "Auto"
                                                ThemeMode.LIGHT -> "Sunny"
                                                ThemeMode.DARK -> "Twilight"
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = BerryCoral)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = BerryCoral, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
