package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyRepository
import com.example.data.StageProgress
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.game.AcademyCatalog
import com.example.game.BadgeDef
import com.example.game.GameQuestion
import com.example.game.QuestionEngine
import com.example.game.SoundAndSpeechManager
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VictorySummary(
    val gameId: String,
    val stars: Int,
    val coinsEarned: Int,
    val newStarsDelta: Int,
    val leveledUp: Boolean,
    val newBadges: List<BadgeDef>,
    val nextGameId: String?,
    val saveError: String? = null
)

data class GameSessionState(
    val gameId: String = "",
    val adaptiveLevel: Int = 1,
    val totalQuestions: Int = 5,
    val currentQuestionIndex: Int = 1,
    val errors: Int = 0,
    val firstTryCorrect: Int = 0,
    val currentAttempts: Int = 0,
    val question: GameQuestion? = null,
    val locked: Boolean = false,
    val feedbackMessage: String = "",
    val isFeedbackPositive: Boolean = true,
    val wrongOptionIndex: Int? = null,
    val pickedApples: Set<Int> = emptySet(),
    val filledTileIds: List<Int> = emptyList(),
    val confettiTrigger: Int = 0,
    val victory: VictorySummary? = null
)

class AcademyViewModel(
    private val repository: AcademyRepository,
    private val soundManager: SoundAndSpeechManager
) : ViewModel() {

    private val engine = QuestionEngine()
    private var advanceJob: Job? = null

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile()
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "Impossible de charger le profil."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val stagesState: StateFlow<UiState<Map<String, StageProgress>>> = repository.observeStages()
        .map<Map<String, StageProgress>, UiState<Map<String, StageProgress>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "Impossible de charger la progression."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val _gameState = MutableStateFlow<GameSessionState?>(null)
    val gameState: StateFlow<GameSessionState?> = _gameState.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private fun currentProfile(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    private fun currentStages(): Map<String, StageProgress> =
        (stagesState.value as? UiState.Success)?.data ?: emptyMap()

    private fun isSoundOn(): Boolean = currentProfile()?.soundEnabled ?: true

    fun clearBannerMessage() {
        _bannerMessage.value = null
    }

    fun createInitialProfile(
        childName: String,
        skin: Int,
        hair: Int,
        shirt: Int,
        niveauIndex: Int,
        onComplete: () -> Unit = {}
    ) {
        val clean = childName.trim()
        if (clean.isEmpty()) {
            _bannerMessage.value = "Entre le prénom de l’enfant pour commencer."
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.createInitialProfile(clean, skin, hair, shirt, niveauIndex)
            _isSaving.value = false
            result.onSuccess {
                onComplete()
            }.onFailure {
                _bannerMessage.value = "Impossible d’enregistrer le profil. Réessaie dans un instant."
            }
        }
    }

    fun setActiveMode(mode: String) {
        val safeMode = if (mode == "adultes") "adultes" else "enfants"
        if (currentProfile()?.activeMode == safeMode) return
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("activeMode" to safeMode))
                .onFailure { _bannerMessage.value = "Erreur lors du changement d’espace." }
        }
    }

    fun toggleSound() {
        val next = !isSoundOn()
        if (!next) soundManager.stopSpeaking()
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("soundEnabled" to next))
                .onFailure { _bannerMessage.value = "Impossible de mettre à jour le son." }
        }
    }

    fun updateChildName(newName: String) {
        val clean = newName.trim().take(40)
        if (clean.isEmpty()) {
            _bannerMessage.value = "Le prénom ne peut pas être vide."
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("childName" to clean))
                .onSuccess { _bannerMessage.value = "Prénom mis à jour !" }
                .onFailure { _bannerMessage.value = "Erreur lors de la sauvegarde du prénom." }
        }
    }

    fun updateAvatarColors(skin: Int? = null, hair: Int? = null, shirt: Int? = null) {
        val fields = mutableMapOf<String, Any>()
        skin?.let { fields["avatarSkin"] = it.coerceIn(0, 3) }
        hair?.let { fields["avatarHair"] = it.coerceIn(0, 3) }
        shirt?.let { fields["avatarShirt"] = it.coerceIn(0, 3) }
        if (fields.isEmpty()) return
        viewModelScope.launch {
            repository.updateProfileFields(fields)
                .onFailure { _bannerMessage.value = "Erreur lors de la mise à jour de l’avatar." }
        }
    }

    fun buyOrToggleAccessory(accessoryId: String) {
        val profile = currentProfile() ?: return
        val accessory = AcademyCatalog.accessories.find { it.id == accessoryId } ?: return
        val owned = profile.ownedAccessories
        val fields = mutableMapOf<String, Any>()

        if (accessoryId in owned) {
            val nextAccessory = if (profile.avatarAccessory == accessoryId) "" else accessoryId
            fields["avatarAccessory"] = nextAccessory
        } else {
            if (profile.coins < accessory.cost) {
                _bannerMessage.value = "Il te faut ${accessory.cost} pièces pour débloquer cet accessoire."
                return
            }
            fields["coins"] = (profile.coins - accessory.cost).coerceAtLeast(0)
            fields["ownedAccessories"] = (owned + accessoryId).distinct().take(20)
            fields["avatarAccessory"] = accessoryId
            soundManager.playFeedback("ok", profile.soundEnabled)
        }

        viewModelScope.launch {
            repository.updateProfileFields(fields)
                .onFailure { _bannerMessage.value = "Erreur lors de l’achat de l’accessoire." }
        }
    }

    fun setSchoolGrade(niveauIndex: Int) {
        val safe = niveauIndex.coerceIn(0, AcademyCatalog.grades.lastIndex)
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("niveauIndex" to safe))
                .onSuccess { _bannerMessage.value = "Niveau scolaire mis à jour." }
                .onFailure { _bannerMessage.value = "Erreur lors du changement de niveau." }
        }
    }

    fun markWorldVisited(worldId: String) {
        val profile = currentProfile() ?: return
        if (worldId in profile.visitedWorlds) return
        val updated = (profile.visitedWorlds + worldId).distinct().take(30)
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("visitedWorlds" to updated))
        }
    }

    fun resetAllProgress(onDone: () -> Unit = {}) {
        val existingIds = currentStages().keys.toList()
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.resetAllProgress(existingIds)
            _isSaving.value = false
            result.onSuccess {
                _bannerMessage.value = "La progression a été remise à zéro."
                onDone()
            }.onFailure {
                _bannerMessage.value = "Impossible de réinitialiser la progression."
            }
        }
    }

    // ===== Gameplay Session Logic =====

    fun startGame(gameId: String) {
        advanceJob?.cancel()
        val game = AcademyCatalog.games[gameId] ?: return
        val profile = currentProfile()
        val stages = currentStages()
        val baseLvl = if (game.mode == "adultes") {
            5
        } else {
            val idx = (profile?.niveauIndex ?: 2).coerceIn(0, AcademyCatalog.grades.lastIndex)
            AcademyCatalog.grades[idx].baseLevel
        }
        val adaptiveLvl = stages[gameId]?.adaptiveLevel?.coerceIn(1, 8) ?: baseLvl
        val firstQuestion = engine.nextQuestion(gameId, adaptiveLvl)

        markWorldVisited(game.worldId)

        _gameState.value = GameSessionState(
            gameId = gameId,
            adaptiveLevel = adaptiveLvl,
            totalQuestions = 5,
            currentQuestionIndex = 1,
            question = firstQuestion
        )
        soundManager.speak(firstQuestion.speakText, firstQuestion.speakLang, isSoundOn())
    }

    fun exitGame() {
        advanceJob?.cancel()
        soundManager.stopSpeaking()
        _gameState.value = null
    }

    fun replayPromptAudio() {
        val q = _gameState.value?.question ?: return
        soundManager.speak(q.speakText, q.speakLang, isSoundOn())
    }

    fun selectChoice(optionIndex: Int) {
        val state = _gameState.value ?: return
        if (state.locked) return
        val q = state.question as? GameQuestion.MultipleChoice ?: return
        val option = q.options.getOrNull(optionIndex) ?: return

        if (option.isCorrect) {
            handleCorrectAnswer(q.praise)
        } else {
            val msg = listOf("Essaie encore !", "Presque !", "Tu peux réessayer !").random()
            handleWrongAnswer(msg, optionIndex)
        }
    }

    fun toggleApple(appleIndex: Int) {
        val state = _gameState.value ?: return
        if (state.locked) return
        val picked = state.pickedApples.toMutableSet()
        if (appleIndex in picked) picked.remove(appleIndex) else picked.add(appleIndex)
        soundManager.playFeedback("tap", isSoundOn())
        _gameState.update { it?.copy(pickedApples = picked, feedbackMessage = "") }
    }

    fun validateAppleBasket() {
        val state = _gameState.value ?: return
        if (state.locked) return
        val q = state.question as? GameQuestion.CollectApples ?: return
        val count = state.pickedApples.size
        if (count == q.targetCount) {
            handleCorrectAnswer(q.praise)
        } else {
            val msg = if (count == 0) {
                "Ramasse d’abord des pommes !"
            } else {
                "Tu en as $count. Il en faut ${q.targetCount}."
            }
            handleWrongAnswer(msg, null)
        }
    }

    fun selectLetterTile(tileId: Int) {
        val state = _gameState.value ?: return
        if (state.locked) return
        val q = state.question as? GameQuestion.SpellWord ?: return
        if (tileId in state.filledTileIds) return
        val tile = q.tiles.find { it.id == tileId } ?: return
        val expectedChar = q.word.getOrNull(state.filledTileIds.size) ?: return

        if (tile.ch == expectedChar) {
            val nextFilled = state.filledTileIds + tileId
            if (nextFilled.size == q.word.length) {
                _gameState.update { it?.copy(filledTileIds = nextFilled) }
                handleCorrectAnswer(q.praise)
            } else {
                soundManager.playFeedback("tap", isSoundOn())
                _gameState.update {
                    it?.copy(
                        filledTileIds = nextFilled,
                        feedbackMessage = "",
                        wrongOptionIndex = null
                    )
                }
            }
        } else {
            handleWrongAnswer("Essaie une autre lettre !", tileId)
        }
    }

    private fun handleWrongAnswer(message: String, wrongIdx: Int?) {
        soundManager.playFeedback("no", isSoundOn())
        soundManager.speak(message, "fr-FR", isSoundOn())
        _gameState.update {
            it?.copy(
                errors = it.errors + 1,
                currentAttempts = it.currentAttempts + 1,
                feedbackMessage = message,
                isFeedbackPositive = false,
                wrongOptionIndex = wrongIdx
            )
        }
    }

    private fun handleCorrectAnswer(praise: String) {
        val state = _gameState.value ?: return
        val bonusFirstTry = if (state.currentAttempts == 0) 1 else 0
        soundManager.playFeedback("ok", isSoundOn())
        soundManager.speak(praise, "fr-FR", isSoundOn())

        _gameState.update {
            it?.copy(
                locked = true,
                firstTryCorrect = it.firstTryCorrect + bonusFirstTry,
                feedbackMessage = praise,
                isFeedbackPositive = true,
                wrongOptionIndex = null,
                confettiTrigger = it.confettiTrigger + 1
            )
        }

        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(1300L)
            val latest = _gameState.value ?: return@launch
            if (latest.currentQuestionIndex >= latest.totalQuestions) {
                finishRound(latest)
            } else {
                val nextQ = engine.nextQuestion(latest.gameId, latest.adaptiveLevel)
                _gameState.value = latest.copy(
                    currentQuestionIndex = latest.currentQuestionIndex + 1,
                    currentAttempts = 0,
                    question = nextQ,
                    locked = false,
                    feedbackMessage = "",
                    wrongOptionIndex = null,
                    pickedApples = emptySet(),
                    filledTileIds = emptyList()
                )
                soundManager.speak(nextQ.speakText, nextQ.speakLang, isSoundOn())
            }
        }
    }

    private suspend fun finishRound(session: GameSessionState) {
        val game = AcademyCatalog.games[session.gameId] ?: return
        val profile = currentProfile() ?: return
        val stages = currentStages()
        val prevStage = stages[session.gameId]

        val earnedStars = when {
            session.errors == 0 -> 3
            session.errors <= 3 -> 2
            else -> 1
        }
        val prevBestStars = prevStage?.stars ?: 0
        val newBestStars = maxOf(prevBestStars, earnedStars)
        val deltaStars = (newBestStars - prevBestStars).coerceAtLeast(0)
        val newBestScore = maxOf(prevStage?.bestScore ?: 0, session.firstTryCorrect)
        val newRuns = (prevStage?.runs ?: 0) + 1
        val newPerfect = (prevStage?.perfect == true) || (session.errors == 0)

        val firstTryRate = session.firstTryCorrect.toFloat() / session.totalQuestions.toFloat()
        val nextAdaptive = when {
            firstTryRate >= 0.8f && session.adaptiveLevel < 8 -> session.adaptiveLevel + 1
            firstTryRate < 0.5f && session.adaptiveLevel > 1 -> session.adaptiveLevel - 1
            else -> session.adaptiveLevel
        }

        val coinsEarned = 5 + earnedStars * 2
        val updatedStagesMap = stages.toMutableMap().apply {
            put(
                session.gameId,
                StageProgress(
                    id = session.gameId,
                    userId = profile.userId,
                    mode = game.mode,
                    worldId = game.worldId,
                    completed = true,
                    stars = newBestStars,
                    bestScore = newBestScore,
                    runs = newRuns,
                    perfect = newPerfect,
                    adaptiveLevel = nextAdaptive
                )
            )
        }

        val newTotalStars = updatedStagesMap.values.sumOf { it.stars }.coerceAtMost(10000)
        val newCoins = (profile.coins + coinsEarned).coerceAtMost(1000000)
        val newCompletedStagesCount = updatedStagesMap.values.count { it.completed }
        val newCurrentStage = maxOf(profile.currentStage, newCompletedStagesCount + 1).coerceIn(1, 500)
        val newSkills = if (earnedStars >= 2) {
            (profile.acquiredSkills + game.skill).distinct().take(100)
        } else {
            profile.acquiredSkills
        }
        val newVisited = (profile.visitedWorlds + game.worldId).distinct().take(30)

        val projectedProfile = profile.copy(
            totalStars = newTotalStars,
            coins = newCoins,
            currentStage = newCurrentStage,
            visitedWorlds = newVisited,
            acquiredSkills = newSkills
        )

        val newlyUnlockedBadges = AcademyCatalog.badges.filter { badge ->
            badge.id !in profile.unlockedBadges && badge.check(projectedProfile, updatedStagesMap)
        }
        val allBadgeIds = (profile.unlockedBadges + newlyUnlockedBadges.map { it.id }).distinct().take(50)

        val profileUpdates = mapOf(
            "totalStars" to newTotalStars,
            "coins" to newCoins,
            "currentStage" to newCurrentStage,
            "streakDays" to maxOf(1, profile.streakDays),
            "unlockedBadges" to allBadgeIds,
            "visitedWorlds" to newVisited,
            "acquiredSkills" to newSkills,
            "playSeconds" to (profile.playSeconds + 60).coerceAtMost(100000000),
            "activeMode" to game.mode
        )

        val saveResult = repository.recordStageCompletion(
            stageId = session.gameId,
            mode = game.mode,
            worldId = game.worldId,
            existingStage = prevStage,
            stars = newBestStars,
            bestScore = newBestScore,
            runs = newRuns,
            perfect = newPerfect,
            adaptiveLevel = nextAdaptive,
            profileUpdates = profileUpdates
        )

        val summary = VictorySummary(
            gameId = session.gameId,
            stars = earnedStars,
            coinsEarned = coinsEarned,
            newStarsDelta = deltaStars,
            leveledUp = nextAdaptive > session.adaptiveLevel,
            newBadges = newlyUnlockedBadges,
            nextGameId = AcademyCatalog.nextGameInWorld(session.gameId),
            saveError = saveResult.exceptionOrNull()?.let { "Sauvegarde cloud en attente de réseau." }
        )

        _gameState.update { it?.copy(victory = summary, confettiTrigger = it.confettiTrigger + 1) }
    }

    override fun onCleared() {
        advanceJob?.cancel()
        soundManager.release()
        super.onCleared()
    }
}
