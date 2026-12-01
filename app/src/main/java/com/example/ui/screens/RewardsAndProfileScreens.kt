package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StageProgress
import com.example.data.UserProfile
import com.example.game.AcademyCatalog
import com.example.ui.components.AvatarCharacter
import com.example.ui.components.CurrencyPill
import com.example.ui.components.GradientPillButton
import com.example.ui.components.Soft3DCard
import com.example.ui.components.TopicIconBadge
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.PrimaryVioletLight
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldSoft
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RewardsScreen(
    profile: UserProfile,
    stages: Map<String, StageProgress>,
    onBuyOrToggleAccessory: (String) -> Unit
) {
    val completedStagesCount = stages.values.count { it.completed }
    val weeklyGoal = completedStagesCount.coerceAtMost(10)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Récompenses",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    CurrencyPill(stars = profile.totalStars, coins = profile.coins)
                }
            }

            // Lavender Hero Banner matching Screen 3 of mockup
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(28.dp), ambientColor = PrimaryViolet.copy(alpha = 0.22f))
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(listOf(Color(0xFFDFD8FF), Color(0xFFB9A8FF)))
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
                                text = "Bravo,\ntu es une star !",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Continue d’apprendre pour gagner de super récompenses.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        AvatarCharacter(
                            skinIndex = profile.avatarSkin,
                            hairIndex = profile.avatarHair,
                            shirtIndex = profile.avatarShirt,
                            accessoryId = profile.avatarAccessory,
                            size = 104.dp
                        )
                    }
                }
            }

            // Your Progress 3-column stats card (matching mockup)
            item {
                Text("Ta progression", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatColumn(
                            label = "Étapes\nréussies",
                            value = completedStagesCount.toString(),
                            iconTint = PrimaryViolet,
                            icon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, null, tint = PrimaryViolet, modifier = Modifier.size(24.dp)) }
                        )
                        StatColumn(
                            label = "Série\nactuelle",
                            value = profile.streakDays.toString(),
                            iconTint = CoralOrange,
                            icon = { Icon(Icons.Rounded.LocalFireDepartment, null, tint = CoralOrange, modifier = Modifier.size(24.dp)) }
                        )
                        StatColumn(
                            label = "Badges\ngagnés",
                            value = profile.unlockedBadges.size.toString(),
                            iconTint = StarGold,
                            icon = { Icon(Icons.Rounded.EmojiEvents, null, tint = StarGold, modifier = Modifier.size(24.dp)) }
                        )
                    }
                }
            }

            // Weekly Challenge card (matching mockup)
            item {
                Text("Défi de la semaine", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(StarGoldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, null, tint = CoralOrange, modifier = Modifier.size(30.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Termine 10 étapes cette semaine", style = MaterialTheme.typography.titleSmall)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { (weeklyGoal / 10f).coerceIn(0.05f, 1f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = PrimaryViolet,
                                    trackColor = BorderSoft,
                                    strokeCap = StrokeCap.Round
                                )
                                Text("$weeklyGoal / 10", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Avatar Accessory Shop
            item {
                Text("Boutique d’accessoires", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Utilise tes pièces pour habiller ton personnage !",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AcademyCatalog.accessories.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { acc ->
                                val owned = acc.id in profile.ownedAccessories
                                val worn = profile.avatarAccessory == acc.id
                                val canAfford = profile.coins >= acc.cost
                                Soft3DCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("shop_acc_${acc.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AvatarCharacter(
                                            skinIndex = profile.avatarSkin,
                                            hairIndex = profile.avatarHair,
                                            shirtIndex = profile.avatarShirt,
                                            accessoryId = acc.id,
                                            size = 76.dp
                                        )
                                        Text(
                                            text = acc.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Button(
                                            onClick = { onBuyOrToggleAccessory(acc.id) },
                                            enabled = owned || canAfford,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = when {
                                                    worn -> EmeraldGreen
                                                    owned -> PrimaryViolet
                                                    else -> CoralOrange
                                                }
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)
                                        ) {
                                            if (owned) {
                                                Text(if (worn) "Retirer" else "Porter")
                                            } else {
                                                Icon(Icons.Rounded.MonetizationOn, null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("${acc.cost}")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Badges Collection
            item {
                Text("Mes badges (${profile.unlockedBadges.size}/${AcademyCatalog.badges.size})", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AcademyCatalog.badges.forEach { badge ->
                            val earned = badge.id in profile.unlockedBadges
                            Column(
                                modifier = Modifier
                                    .width(88.dp)
                                    .alpha(if (earned) 1f else 0.42f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TopicIconBadge(
                                    iconKey = badge.iconKey,
                                    accentColor = if (earned) badge.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    softColor = if (earned) badge.accentColor.copy(alpha = 0.16f) else BorderSoft,
                                    size = 56.dp,
                                    iconSize = 28.dp
                                )
                                Text(
                                    text = badge.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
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
private fun StatColumn(
    label: String,
    value: String,
    iconTint: Color,
    icon: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            icon()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    stages: Map<String, StageProgress>,
    userEmail: String?,
    onUpdateName: (String) -> Unit,
    onUpdateAvatar: (skin: Int?, hair: Int?, shirt: Int?) -> Unit,
    onToggleSound: () -> Unit,
    onSelectGrade: (Int) -> Unit,
    onResetProgress: () -> Unit,
    onSignOutConfirmed: () -> Unit
) {
    var editingName by remember(profile.childName) { mutableStateOf(profile.childName) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showParentGate by remember { mutableStateOf(false) }
    var showParentDashboard by remember { mutableStateOf(false) }
    var resetArmed by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Profil & Paramètres",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Avatar & Name editor card
            item {
                Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AvatarCharacter(
                            skinIndex = profile.avatarSkin,
                            hairIndex = profile.avatarHair,
                            shirtIndex = profile.avatarShirt,
                            accessoryId = profile.avatarAccessory,
                            size = 116.dp
                        )
                        if (!userEmail.isNullOrBlank()) {
                            Text(
                                text = "Compte Google : $userEmail",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Prénom de l’enfant", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = editingName,
                            onValueChange = { if (it.length <= 32) editingName = it },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_name_input")
                        )
                        Button(
                            onClick = { onUpdateName(editingName) },
                            enabled = editingName.trim().isNotEmpty() && editingName.trim() != profile.childName,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("profile_save_name_button")
                        ) {
                            Text("OK")
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    ColorSwatchRow("Peau", AcademyCatalog.skinColors, profile.avatarSkin) { onUpdateAvatar(it, null, null) }
                    Spacer(Modifier.height(12.dp))
                    ColorSwatchRow("Cheveux", AcademyCatalog.hairColors, profile.avatarHair) { onUpdateAvatar(null, it, null) }
                    Spacer(Modifier.height(12.dp))
                    ColorSwatchRow("Tenue", AcademyCatalog.shirtColors, profile.avatarShirt) { onUpdateAvatar(null, null, it) }
                }
            }

            // Audio & Stats Card
            item {
                Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sons et voix", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Lecture vocale des consignes et effets sonores",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.soundEnabled,
                            onCheckedChange = { onToggleSound() },
                            modifier = Modifier.testTag("profile_sound_switch")
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = BorderSoft)

                    val completed = stages.values.count { it.completed }
                    Text("Statistiques globales", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "• ${profile.totalStars} étoiles gagnées · ${profile.coins} pièces\n• $completed étapes réussies · ${profile.unlockedBadges.size} badges\n• Niveau scolaire actuel : ${AcademyCatalog.grades.getOrNull(profile.niveauIndex)?.name ?: "CP"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Parent Zone Gate Button
            item {
                Soft3DCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_parent_zone_button"),
                    onClick = { showParentGate = true }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(PrimaryViolet.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Lock, null, tint = PrimaryViolet)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Espace parent", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Régler le niveau scolaire, voir les compétences ou réinitialiser",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.Shield, null, tint = PrimaryViolet)
                    }
                }
            }

            // Sign Out Button
            item {
                OutlinedButton(
                    onClick = { showSignOutDialog = true },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, ErrorRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("profile_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Se déconnecter",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item { Spacer(Modifier.height(10.dp)) }
        }
    }

    // Sign-out Confirmation Dialog
    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Se déconnecter ?") },
            text = { Text("Ta progression est sauvegardée sur ton compte Google. Tu pourras te reconnecter à tout moment.") },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        onSignOutConfirmed()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text("Se déconnecter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Parent Multiplication Gate Dialog
    if (showParentGate) {
        ParentMultiplicationGateDialog(
            onDismiss = { showParentGate = false },
            onPassed = {
                showParentGate = false
                resetArmed = false
                showParentDashboard = true
            }
        )
    }

    // Parent Dashboard Dialog
    if (showParentDashboard) {
        AlertDialog(
            onDismissRequest = { showParentDashboard = false },
            title = { Text("Espace parent") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Niveau scolaire de départ (Espace enfants) : ${AcademyCatalog.grades.getOrNull(profile.niveauIndex)?.name ?: "CP"}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AcademyCatalog.grades.forEachIndexed { idx, grade ->
                            FilterChip(
                                selected = profile.niveauIndex == idx,
                                onClick = { onSelectGrade(idx) },
                                label = { Text(grade.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    HorizontalDivider(color = BorderSoft)

                    val kidsStars = AcademyCatalog.starsForMode("enfants", stages)
                    val adultStars = AcademyCatalog.starsForMode("adultes", stages)
                    Text(
                        text = "Enfants : $kidsStars étoiles · Grandes personnes : $adultStars étoiles",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Compétences acquises (${profile.acquiredSkills.size}) : " +
                            if (profile.acquiredSkills.isEmpty()) "Aucune pour l’instant"
                            else profile.acquiredSkills.take(6).joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = BorderSoft)

                    Button(
                        onClick = {
                            if (!resetArmed) {
                                resetArmed = true
                            } else {
                                resetArmed = false
                                showParentDashboard = false
                                onResetProgress()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (resetArmed) ErrorRed else CoralOrange
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (resetArmed) "Confirmer la remise à zéro" else "Remettre la progression à zéro"
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showParentDashboard = false }) {
                    Text("Fermer")
                }
            }
        )
    }
}

@Composable
private fun ParentMultiplicationGateDialog(
    onDismiss: () -> Unit,
    onPassed: () -> Unit
) {
    val a = remember { Random.nextInt(6, 10) }
    val b = remember { Random.nextInt(3, 10) }
    val ans = a * b
    val options = remember(a, b) {
        val set = linkedSetOf(ans)
        val offsets = listOf(-10, -6, -3, -2, 1, 2, 3, 6, 10).shuffled()
        for (o in offsets) {
            if (set.size >= 4) break
            val candidate = ans + o
            if (candidate > 0) set.add(candidate)
        }
        set.shuffled()
    }
    var wrongMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Vérification parentale") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Zone réservée aux adultes. Combien font $a × $b ?")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    options.forEach { opt ->
                        Button(
                            onClick = {
                                if (opt == ans) onPassed()
                                else wrongMsg = "Pas tout à fait, essaie encore !"
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            Text(opt.toString())
                        }
                    }
                }
                if (wrongMsg.isNotEmpty()) {
                    Text(wrongMsg, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        },
        confirmButton = {}
    )
}
