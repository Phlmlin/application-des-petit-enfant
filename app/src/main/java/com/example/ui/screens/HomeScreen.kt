package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StageProgress
import com.example.data.UserProfile
import com.example.game.AcademyCatalog
import com.example.ui.components.AvatarCharacter
import com.example.ui.components.CurrencyPill
import com.example.ui.components.SmilingStarGraphic
import com.example.ui.components.Soft3DCard
import com.example.ui.components.TopicIconBadge
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.PrimaryVioletLight
import com.example.ui.theme.StarGold

@Composable
fun HomeScreen(
    profile: UserProfile,
    stages: Map<String, StageProgress>,
    onSwitchMode: (String) -> Unit,
    onPlayGame: (String) -> Unit,
    onOpenWorld: (String) -> Unit,
    onOpenLearnTab: () -> Unit,
    onOpenGamesTab: () -> Unit
) {
    val activeMode = profile.activeMode
    val worlds = AcademyCatalog.worldsForMode(activeMode)
    val modeStars = AcademyCatalog.starsForMode(activeMode, stages)
    val playerLevel = 1 + (modeStars / 8)
    val recommendedGameId = AcademyCatalog.nextRecommendedGameId(activeMode, stages)
    val recommendedGame = AcademyCatalog.games[recommendedGameId]
    val recommendedWorld = worlds.find { it.id == recommendedGame?.worldId } ?: worlds.first()

    val completedTodayGoal = stages.values.count { it.completed && it.mode == activeMode }.coerceAtMost(5)
    val goalProgress = completedTodayGoal / 5f

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top bar: Space switcher + Stars & Coins pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpaceModeToggle(
                        activeMode = activeMode,
                        onSelectMode = onSwitchMode
                    )
                    CurrencyPill(stars = profile.totalStars, coins = profile.coins)
                }
            }

            // Greeting hero row matching mockup
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Bonjour, ${profile.childName.ifBlank { "Champion" }} !",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Prêt à apprendre quelque chose de génial ?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = CircleShape,
                            color = PrimaryViolet.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "Niveau $playerLevel · Étape ${profile.currentStage}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PrimaryViolet,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    AvatarCharacter(
                        skinIndex = profile.avatarSkin,
                        hairIndex = profile.avatarHair,
                        shirtIndex = profile.avatarShirt,
                        accessoryId = profile.avatarAccessory,
                        size = 104.dp
                    )
                }
            }

            // 4 Quick Subject Icons Card (matching mockup)
            item {
                Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        worlds.take(4).forEach { world ->
                            val unlocked = AcademyCatalog.isWorldUnlocked(world, stages)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (unlocked) onOpenWorld(world.id) else onOpenLearnTab()
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    TopicIconBadge(
                                        iconKey = world.iconKey,
                                        accentColor = if (unlocked) world.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                        softColor = if (unlocked) world.softColor else BorderSoft,
                                        size = 54.dp,
                                        iconSize = 28.dp
                                    )
                                    if (!unlocked) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                                Text(
                                    text = world.shortTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Purple Gradient Daily Goal Banner (matching mockup)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, RoundedCornerShape(26.dp), ambientColor = PrimaryViolet.copy(alpha = 0.28f))
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(listOf(PrimaryViolet, PrimaryVioletLight))
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Objectif du jour",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (completedTodayGoal >= 5) "Bravo, objectif atteint !" else "Continue comme ça, tu progresses super vite !",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { goalProgress.coerceIn(0.08f, 1f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = StarGold,
                                    trackColor = Color.White.copy(alpha = 0.28f),
                                    strokeCap = StrokeCap.Round
                                )
                                Text(
                                    text = "$completedTodayGoal / 5 étapes",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        SmilingStarGraphic(size = 70.dp)
                    }
                }
            }

            // Continue Learning / Main Play Card
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Continuer l’aventure",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = onOpenLearnTab) {
                        Text("Voir la carte", color = PrimaryViolet)
                    }
                }

                Soft3DCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_play_button"),
                    onClick = { onPlayGame(recommendedGameId) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        TopicIconBadge(
                            iconKey = recommendedGame?.iconKey ?: recommendedWorld.iconKey,
                            accentColor = recommendedWorld.accentColor,
                            softColor = recommendedWorld.softColor,
                            size = 62.dp,
                            iconSize = 32.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = recommendedGame?.title ?: "Jouer",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = recommendedWorld.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            val worldTotal = recommendedWorld.gameIds.size.coerceAtLeast(1)
                            val worldDone = recommendedWorld.gameIds.count { stages[it]?.completed == true }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { (worldDone.toFloat() / worldTotal).coerceIn(0.05f, 1f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(7.dp)
                                        .clip(CircleShape),
                                    color = PrimaryViolet,
                                    trackColor = BorderSoft,
                                    strokeCap = StrokeCap.Round
                                )
                                Text(
                                    text = "${(worldDone * 100 / worldTotal)}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .shadow(6.dp, CircleShape, ambientColor = PrimaryViolet.copy(alpha = 0.35f))
                                .clip(CircleShape)
                                .background(PrimaryViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Jouer l’étape en cours",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }

            // Recommended Worlds Grid (2 cards side by side matching mockup)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mondes recommandés",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = onOpenGamesTab) {
                        Text("Tous les jeux", color = PrimaryViolet)
                    }
                }

                val highlighted = worlds.take(2)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    highlighted.forEach { world ->
                        val earned = world.gameIds.sumOf { stages[it]?.stars ?: 0 }
                        val maxStars = world.gameIds.size * 3
                        Soft3DCard(
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenWorld(world.id) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(86.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(world.softColor, world.accentColor.copy(alpha = 0.35f))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                TopicIconBadge(
                                    iconKey = world.iconKey,
                                    accentColor = world.accentColor,
                                    softColor = Color.White,
                                    size = 54.dp,
                                    iconSize = 30.dp
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = world.shortTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${world.gameIds.size} étapes",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Star, null, tint = StarGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "$earned / $maxStars",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
fun SpaceModeToggle(
    activeMode: String,
    onSelectMode: (String) -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, BorderSoft),
        shadowElevation = 2.dp
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            val modes = listOf("enfants" to "Enfants", "adultes" to "Adultes")
            modes.forEach { (id, label) ->
                val selected = activeMode == id
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) PrimaryViolet else Color.Transparent)
                        .clickable { onSelectMode(id) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("mode_toggle_$id"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
