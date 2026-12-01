package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.alpha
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
import com.example.game.WorldDef
import com.example.ui.components.AvatarCharacter
import com.example.ui.components.Soft3DCard
import com.example.ui.components.StarRatingRow
import com.example.ui.components.TopicIconBadge
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.MintTeal
import com.example.ui.theme.MintTealDark
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.PrimaryVioletLight
import com.example.ui.theme.StarGold

@Composable
fun LearnMapScreen(
    profile: UserProfile,
    stages: Map<String, StageProgress>,
    onSwitchMode: (String) -> Unit,
    onOpenWorld: (String) -> Unit
) {
    val worlds = AcademyCatalog.worldsForMode(profile.activeMode)
    val modeStars = AcademyCatalog.starsForMode(profile.activeMode, stages)
    var selectedFilter by remember { mutableStateOf("Tous") }
    val filters = listOf("Tous", "Débloqués", "Terminés", "Verrouillés")

    val filteredWorlds = worlds.filter { world ->
        val unlocked = AcademyCatalog.isWorldUnlocked(world, stages)
        val completed = world.gameIds.all { stages[it]?.completed == true }
        when (selectedFilter) {
            "Débloqués" -> unlocked && !completed
            "Terminés" -> completed
            "Verrouillés" -> !unlocked
            else -> true
        }
    }

    // Identify active world where avatar stands
    val activeWorldId = worlds.firstOrNull { w ->
        AcademyCatalog.isWorldUnlocked(w, stages) && w.gameIds.any { stages[it]?.completed != true }
    }?.id ?: worlds.first().id

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Carte des mondes",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    SpaceModeToggle(profile.activeMode, onSwitchMode)
                }
            }

            // Mint-teal header banner matching Screen 2 of mockup
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(26.dp), ambientColor = MintTeal.copy(alpha = 0.25f))
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(MintTeal, MintTealDark)))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (profile.activeMode == "enfants") "Apprenons en nous amusant !" else "Développe tes connaissances",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            val gradeName = AcademyCatalog.grades.getOrNull(profile.niveauIndex)?.name ?: "CP"
                            Text(
                                text = if (profile.activeMode == "enfants") {
                                    "Niveau $gradeName · $modeStars étoiles cumulées"
                                } else {
                                    "Espace grandes personnes · $modeStars étoiles"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, null, tint = StarGold, modifier = Modifier.size(32.dp))
                        }
                    }
                }
            }

            // Pill filter tabs (matching mockup)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filters) { filter ->
                        val active = selectedFilter == filter
                        Surface(
                            shape = CircleShape,
                            color = if (active) PrimaryViolet else MaterialTheme.colorScheme.surface,
                            shadowElevation = if (active) 4.dp else 1.dp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedFilter = filter }
                        ) {
                            Text(
                                text = filter,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            if (filteredWorlds.isEmpty()) {
                item {
                    Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Aucun monde dans cette catégorie pour le moment.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                itemsIndexed(filteredWorlds, key = { _, w -> w.id }) { index, world ->
                    val unlocked = AcademyCatalog.isWorldUnlocked(world, stages)
                    val earnedStars = world.gameIds.sumOf { stages[it]?.stars ?: 0 }
                    val maxStars = world.gameIds.size * 3
                    val completedCount = world.gameIds.count { stages[it]?.completed == true }
                    val allDone = completedCount == world.gameIds.size
                    val isAvatarHere = world.id == activeWorldId && unlocked

                    WorldCardItem(
                        stepNumber = index + 1,
                        world = world,
                        unlocked = unlocked,
                        allDone = allDone,
                        completedCount = completedCount,
                        earnedStars = earnedStars,
                        maxStars = maxStars,
                        profile = if (isAvatarHere) profile else null,
                        onClick = { if (unlocked) onOpenWorld(world.id) }
                    )
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun WorldCardItem(
    stepNumber: Int,
    world: WorldDef,
    unlocked: Boolean,
    allDone: Boolean,
    completedCount: Int,
    earnedStars: Int,
    maxStars: Int,
    profile: UserProfile?,
    onClick: () -> Unit
) {
    Soft3DCard(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (unlocked) 1f else 0.62f)
            .testTag("world_card_${world.id}"),
        onClick = if (unlocked) onClick else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TopicIconBadge(
                iconKey = world.iconKey,
                accentColor = if (unlocked) world.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                softColor = if (unlocked) world.softColor else BorderSoft,
                size = 58.dp,
                iconSize = 30.dp
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$stepNumber. ${world.name}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (allDone) {
                        Icon(Icons.Rounded.CheckCircle, "Terminé", tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                    }
                }

                if (!unlocked) {
                    Text(
                        text = "Verrouillé · Il faut ${world.requiredStars} étoiles",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "$completedCount / ${world.gameIds.size} étapes · $earnedStars / $maxStars étoiles",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { (completedCount.toFloat() / world.gameIds.size.coerceAtLeast(1)).coerceIn(0.06f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = if (allDone) EmeraldGreen else PrimaryViolet,
                        trackColor = BorderSoft,
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            if (profile != null) {
                AvatarCharacter(
                    skinIndex = profile.avatarSkin,
                    hairIndex = profile.avatarHair,
                    shirtIndex = profile.avatarShirt,
                    accessoryId = profile.avatarAccessory,
                    size = 44.dp
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) PrimaryViolet else BorderSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) Icons.AutoMirrored.Rounded.KeyboardArrowRight else Icons.Rounded.Lock,
                    contentDescription = if (unlocked) "Ouvrir le monde" else "Verrouillé",
                    tint = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun WorldDetailScreen(
    worldId: String,
    stages: Map<String, StageProgress>,
    onBack: () -> Unit,
    onPlayGame: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val world = AcademyCatalog.allWorlds.find { it.id == worldId } ?: AcademyCatalog.worldsEnfants.first()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 3.dp
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("world_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour à la carte")
                        }
                    }
                    Text(
                        text = world.name,
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(listOf(world.accentColor, world.accentColor.copy(alpha = 0.72f)))
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TopicIconBadge(world.iconKey, world.accentColor, Color.White, size = 60.dp, iconSize = 32.dp)
                        Column {
                            Text(
                                text = "Parcours par étapes",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            val earned = world.gameIds.sumOf { stages[it]?.stars ?: 0 }
                            Text(
                                text = "$earned / ${world.gameIds.size * 3} étoiles gagnées",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            if (!world.note.isNullOrBlank()) {
                item {
                    Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = world.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            itemsIndexed(world.gameIds, key = { _, gid -> gid }) { idx, gameId ->
                val game = AcademyCatalog.games[gameId] ?: return@itemsIndexed
                val progress = stages[gameId]
                val completed = progress?.completed == true
                val stars = progress?.stars ?: 0
                val unlocked = AcademyCatalog.isStageUnlocked(gameId, stages)

                Soft3DCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (unlocked) 1f else 0.58f)
                        .testTag("stage_card_$gameId"),
                    containerColor = if (completed) EmeraldGreenSoft.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                    onClick = if (unlocked) ({ onPlayGame(gameId) }) else null
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        completed -> EmeraldGreen
                                        unlocked -> PrimaryViolet
                                        else -> BorderSoft
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!unlocked) {
                                Icon(Icons.Rounded.Lock, "Verrouillée", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Étape ${idx + 1} · ${game.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (unlocked) game.desc else "Réussis l’étape précédente pour débloquer",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (completed) {
                                StarRatingRow(stars = stars, starSize = 18.dp)
                            } else if (unlocked) {
                                Text(
                                    text = "Prête à être jouée",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PrimaryViolet
                                )
                            }
                        }

                        if (unlocked) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (completed) EmeraldGreen else PrimaryViolet),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Jouer ${game.title}",
                                    tint = Color.White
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
fun GamesHubScreen(
    profile: UserProfile,
    stages: Map<String, StageProgress>,
    onSwitchMode: (String) -> Unit,
    onPlayGame: (String) -> Unit
) {
    val worlds = AcademyCatalog.worldsForMode(profile.activeMode)
    var selectedWorldId by remember(profile.activeMode) { mutableStateOf("all") }

    val gamesList = worlds
        .filter { selectedWorldId == "all" || it.id == selectedWorldId }
        .flatMap { world ->
            world.gameIds.mapNotNull { gid ->
                AcademyCatalog.games[gid]?.let { it to world }
            }
        }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tous les jeux",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    SpaceModeToggle(profile.activeMode, onSwitchMode)
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        val active = selectedWorldId == "all"
                        Surface(
                            shape = CircleShape,
                            color = if (active) PrimaryViolet else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedWorldId = "all" }
                        ) {
                            Text(
                                text = "Tous",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                            )
                        }
                    }
                    items(worlds) { w ->
                        val active = selectedWorldId == w.id
                        Surface(
                            shape = CircleShape,
                            color = if (active) PrimaryViolet else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedWorldId = w.id }
                        ) {
                            Text(
                                text = w.shortTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            items(gamesList, key = { it.first.id }) { (game, world) ->
                val unlocked = AcademyCatalog.isStageUnlocked(game.id, stages)
                val progress = stages[game.id]
                Soft3DCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (unlocked) 1f else 0.56f),
                    onClick = if (unlocked) ({ onPlayGame(game.id) }) else null
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TopicIconBadge(
                            iconKey = game.iconKey,
                            accentColor = world.accentColor,
                            softColor = world.softColor,
                            size = 52.dp,
                            iconSize = 26.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = game.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = game.desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            StarRatingRow(stars = progress?.stars ?: 0, starSize = 16.dp)
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (unlocked) PrimaryViolet else BorderSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Lock,
                                contentDescription = if (unlocked) "Jouer" else "Verrouillé",
                                tint = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}
