package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AcademyCatalog
import com.example.game.ChoiceOption
import com.example.game.GameQuestion
import com.example.game.QuestionVisual
import com.example.ui.components.AppleGraphic
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GradientPillButton
import com.example.ui.components.SmilingStarGraphic
import com.example.ui.components.Soft3DCard
import com.example.ui.components.StarRatingRow
import com.example.ui.components.TopicIconBadge
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.PrimaryVioletLight
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldSoft
import com.example.viewmodel.GameSessionState
import com.example.viewmodel.VictorySummary

@Composable
fun GamePlayScreen(
    session: GameSessionState,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onReplayAudio: () -> Unit,
    onSelectChoice: (Int) -> Unit,
    onToggleApple: (Int) -> Unit,
    onValidateApples: () -> Unit,
    onSelectTile: (Int) -> Unit,
    onExitConfirmed: () -> Unit,
    onPlayAgain: () -> Unit,
    onPlayNextStage: (String) -> Unit,
    onBackToMap: () -> Unit
) {
    val victory = session.victory
    if (victory != null) {
        VictoryScreen(
            summary = victory,
            confettiTrigger = session.confettiTrigger,
            onPlayNext = { victory.nextGameId?.let(onPlayNextStage) },
            onReplay = onPlayAgain,
            onBackToMap = onBackToMap
        )
        return
    }

    var showExitDialog by remember { mutableStateOf(false) }
    BackHandler { showExitDialog = true }

    val gameDef = AcademyCatalog.games[session.gameId]
    val q = session.question

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp
                ) {
                    IconButton(
                        onClick = { showExitDialog = true },
                        modifier = Modifier.testTag("game_pause_exit_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Mettre en pause ou quitter")
                    }
                }

                // Progress Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (step in 1..session.totalQuestions) {
                        val color = when {
                            step < session.currentQuestionIndex -> EmeraldGreen
                            step == session.currentQuestionIndex -> StarGold
                            else -> BorderSoft
                        }
                        Box(
                            modifier = Modifier
                                .size(if (step == session.currentQuestionIndex) 16.dp else 12.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp
                ) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("game_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = if (soundEnabled) "Couper le son" else "Activer le son",
                            tint = if (soundEnabled) PrimaryViolet else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Stage subtitle badge
            Surface(
                shape = CircleShape,
                color = PrimaryViolet.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "${gameDef?.title ?: "Jeu"} · Niveau ${session.adaptiveLevel} · Question ${session.currentQuestionIndex}/${session.totalQuestions}",
                    style = MaterialTheme.typography.labelMedium,
                    color = PrimaryViolet,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            if (q != null) {
                // Prompt Card with Speaker button
                Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = q.prompt,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = CircleShape,
                            color = PrimaryViolet.copy(alpha = 0.14f),
                            modifier = Modifier.size(50.dp)
                        ) {
                            IconButton(
                                onClick = onReplayAudio,
                                modifier = Modifier.testTag("game_speak_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Écouter la consigne",
                                    tint = PrimaryViolet
                                )
                            }
                        }
                    }
                }

                // Body by question type
                when (q) {
                    is GameQuestion.MultipleChoice -> {
                        QuestionVisualBlock(q.visual)
                        MultipleChoiceGrid(
                            options = q.options,
                            wide = q.wideLayout,
                            locked = session.locked,
                            wrongOptionIndex = session.wrongOptionIndex,
                            onSelect = onSelectChoice
                        )
                    }
                    is GameQuestion.CollectApples -> {
                        CollectApplesBoard(
                            totalApples = q.totalApples,
                            pickedApples = session.pickedApples,
                            locked = session.locked,
                            onToggleApple = onToggleApple,
                            onValidate = onValidateApples
                        )
                    }
                    is GameQuestion.SpellWord -> {
                        SpellWordBoard(
                            question = q,
                            filledTileIds = session.filledTileIds,
                            wrongTileId = session.wrongOptionIndex,
                            onSelectTile = onSelectTile
                        )
                    }
                }
            }

            // Live Feedback Banner
            if (session.feedbackMessage.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (session.isFeedbackPositive) EmeraldGreenSoft else ErrorSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = session.feedbackMessage,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (session.isFeedbackPositive) EmeraldGreen else ErrorRed,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }

        ConfettiOverlay(trigger = session.confettiTrigger)
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Quitter la partie ?") },
            text = { Text("Si tu quittes maintenant, cette manche ne sera pas encore enregistrée.") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onExitConfirmed()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Quitter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Continuer à jouer")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionVisualBlock(visual: QuestionVisual) {
    when (visual) {
        QuestionVisual.None -> Unit
        is QuestionVisual.Sequence -> {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                visual.items.forEachIndexed { idx, value ->
                    val isMissing = idx == visual.missingIndex
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isMissing) StarGoldSoft else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.5.dp, if (isMissing) StarGold else BorderSoft),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(62.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isMissing) "?" else value,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isMissing) CoralOrange else PrimaryViolet,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        is QuestionVisual.AdditionApples -> {
            Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(visual.left) { AppleGraphic(size = 32.dp) }
                    }
                    Text(" + ", style = MaterialTheme.typography.displayMedium, color = PrimaryViolet)
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(visual.right) { AppleGraphic(size = 32.dp) }
                    }
                }
            }
        }
        is QuestionVisual.SubtractionApples -> {
            Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (i in 0 until visual.total) {
                        AppleGraphic(eaten = i < visual.eaten, size = 36.dp)
                    }
                }
            }
        }
        is QuestionVisual.AppleGroup -> {
            Soft3DCard(modifier = Modifier.fillMaxWidth()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(visual.count) { AppleGraphic(size = 36.dp) }
                }
            }
        }
        is QuestionVisual.BigLetter -> {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(visual.upper, fontSize = 72.sp, fontWeight = FontWeight.Bold, color = PrimaryViolet)
                    Text(visual.lower, fontSize = 42.sp, fontWeight = FontWeight.SemiBold, color = PrimaryVioletLight)
                }
            }
        }
        is QuestionVisual.BigWord -> {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp
            ) {
                Text(
                    text = visual.word,
                    style = MaterialTheme.typography.displayMedium,
                    color = PrimaryViolet,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)
                )
            }
        }
        is QuestionVisual.BigCry -> {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = StarGoldSoft,
                border = BorderStroke(2.dp, StarGold),
                shadowElevation = 4.dp
            ) {
                Text(
                    text = visual.cry,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)
                )
            }
        }
        is QuestionVisual.BigSymbol -> {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.size(110.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(visual.symbol, fontSize = 58.sp)
                }
            }
        }
        is QuestionVisual.DefinitionQuote -> {
            Soft3DCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PrimaryViolet.copy(alpha = 0.08f)
            ) {
                Text(
                    text = "« ${visual.text} »",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MultipleChoiceGrid(
    options: List<ChoiceOption>,
    wide: Boolean,
    locked: Boolean,
    wrongOptionIndex: Int?,
    onSelect: (Int) -> Unit
) {
    val useSingleColumn = options.any { it.label.length > 26 } || wide
    if (useSingleColumn) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.forEachIndexed { idx, opt ->
                ChoiceCardButton(
                    option = opt,
                    isWrong = wrongOptionIndex == idx,
                    isRight = locked && opt.isCorrect,
                    enabled = !locked,
                    onClick = { onSelect(idx) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("choice_option_$idx")
                )
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.chunked(2).forEachIndexed { rowIdx, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEachIndexed { colIdx, opt ->
                        val flatIdx = rowIdx * 2 + colIdx
                        ChoiceCardButton(
                            option = opt,
                            isWrong = wrongOptionIndex == flatIdx,
                            isRight = locked && opt.isCorrect,
                            enabled = !locked,
                            onClick = { onSelect(flatIdx) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("choice_option_$flatIdx")
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceCardButton(
    option: ChoiceOption,
    isWrong: Boolean,
    isRight: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isRight -> EmeraldGreenSoft
        isWrong -> ErrorSoft
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isRight -> EmeraldGreen
        isWrong -> ErrorRed
        else -> BorderSoft
    }

    Surface(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(22.dp), ambientColor = PrimaryViolet.copy(alpha = 0.12f))
            .clip(RoundedCornerShape(22.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = BorderStroke(2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (option.appleCount != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(option.appleCount) { AppleGraphic(size = 34.dp) }
                }
            } else {
                if (option.symbol.isNotEmpty()) {
                    Text(option.symbol, fontSize = 40.sp)
                }
                if (option.label.isNotEmpty()) {
                    Text(
                        text = option.label,
                        style = if (option.label.length <= 6) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CollectApplesBoard(
    totalApples: Int,
    pickedApples: Set<Int>,
    locked: Boolean,
    onToggleApple: (Int) -> Unit,
    onValidate: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Orchard card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmeraldGreenSoft,
            border = BorderStroke(2.dp, EmeraldGreen.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Touche les pommes pour les mettre dans le panier",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldGreen
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (i in 0 until totalApples) {
                        if (i !in pickedApples) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.7f))
                                    .clickable(enabled = !locked) { onToggleApple(i) }
                                    .testTag("tree_apple_$i"),
                                contentAlignment = Alignment.Center
                            ) {
                                AppleGraphic(size = 38.dp)
                            }
                        }
                    }
                }
            }
        }

        // Basket card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StarGoldSoft,
            border = BorderStroke(2.dp, StarGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Ton panier : ${pickedApples.size} pomme${if (pickedApples.size > 1) "s" else ""}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pickedApples.forEach { idx ->
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable(enabled = !locked) { onToggleApple(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            AppleGraphic(size = 36.dp)
                        }
                    }
                }
            }
        }

        GradientPillButton(
            text = "Valider ma récolte",
            enabled = !locked,
            startColor = EmeraldGreen,
            endColor = Color(0xFF39A06C),
            onClick = onValidate,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("validate_apples_button")
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpellWordBoard(
    question: GameQuestion.SpellWord,
    filledTileIds: List<Int>,
    wrongTileId: Int?,
    onSelectTile: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            modifier = Modifier.size(104.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(question.symbol, fontSize = 54.sp)
            }
        }

        // Slots
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (pos in question.word.indices) {
                val tileId = filledTileIds.getOrNull(pos)
                val ch = tileId?.let { id -> question.tiles.find { it.id == id }?.ch?.toString() } ?: ""
                Box(
                    modifier = Modifier
                        .size(width = 50.dp, height = 58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (ch.isNotEmpty()) EmeraldGreenSoft else MaterialTheme.colorScheme.surface)
                        .border(2.5.dp, if (ch.isNotEmpty()) EmeraldGreen else PrimaryVioletLight, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ch.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Letter tiles
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            question.tiles.forEach { tile ->
                val isUsed = tile.id in filledTileIds
                val isWrong = wrongTileId == tile.id
                if (!isUsed) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isWrong) ErrorSoft else StarGold,
                        shadowElevation = 5.dp,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectTile(tile.id) }
                            .testTag("letter_tile_${tile.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tile.ch.uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isWrong) ErrorRed else Color(0xFF4A3300)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VictoryScreen(
    summary: VictorySummary,
    confettiTrigger: Int,
    onPlayNext: () -> Unit,
    onReplay: () -> Unit,
    onBackToMap: () -> Unit
) {
    BackHandler(onBack = onBackToMap)
    val headline = when (summary.stars) {
        3 -> "Parfait, petit génie !"
        2 -> "Très beau travail !"
        else -> "Bravo, étape terminée !"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Soft3DCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 32.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SmilingStarGraphic(size = 94.dp)

                    Text(
                        text = headline,
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    StarRatingRow(stars = summary.stars, starSize = 46.dp)

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = StarGoldSoft) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.MonetizationOn, null, tint = CoralOrange, modifier = Modifier.size(20.dp))
                                Text("+${summary.coinsEarned} pièces", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                        if (summary.newStarsDelta > 0) {
                            Surface(shape = CircleShape, color = EmeraldGreenSoft) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, null, tint = StarGold, modifier = Modifier.size(20.dp))
                                    Text("+${summary.newStarsDelta} nouvelles", style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }

                    if (summary.leveledUp) {
                        Surface(shape = RoundedCornerShape(16.dp), color = PrimaryViolet.copy(alpha = 0.12f)) {
                            Text(
                                text = "Défi supérieur débloqué pour la prochaine partie !",
                                style = MaterialTheme.typography.labelLarge,
                                color = PrimaryViolet,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    summary.newBadges.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = StarGoldSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TopicIconBadge(badge.iconKey, badge.accentColor, Color.White, size = 44.dp, iconSize = 24.dp)
                                Column {
                                    Text("Nouveau badge débloqué !", style = MaterialTheme.typography.labelMedium, color = CoralOrange)
                                    Text(badge.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (summary.saveError != null) {
                        Text(
                            text = summary.saveError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    if (summary.nextGameId != null) {
                        GradientPillButton(
                            text = "Étape suivante",
                            startColor = EmeraldGreen,
                            endColor = Color(0xFF39A06C),
                            onClick = onPlayNext,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("victory_next_stage_button")
                        )
                    }

                    GradientPillButton(
                        text = "Rejouer",
                        onClick = onReplay,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("victory_replay_button")
                    )

                    OutlinedButton(
                        onClick = onBackToMap,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("victory_map_button")
                    ) {
                        Text("Carte des étapes", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        ConfettiOverlay(trigger = confettiTrigger)
    }
}
