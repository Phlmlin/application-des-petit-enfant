package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AcademyRepository
import com.example.data.OnboardingPreferences
import com.example.data.UiState
import com.example.data.attemptAutoSignIn
import com.example.data.signOutUser
import com.example.game.SoundAndSpeechManager
import com.example.ui.components.AcademyBottomBar
import com.example.ui.components.MainTab
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnMapScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WorldDetailScreen
import com.example.ui.theme.PetitsGeniesTheme
import com.example.ui.theme.PrimaryViolet
import com.example.viewmodel.AcademyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PetitsGeniesTheme {
                PetitsGeniesRootApp()
            }
        }
    }
}

@Composable
private fun PetitsGeniesRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val onboardingPrefs = remember(context) { OnboardingPreferences(context) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val onboardingCompleted by onboardingPrefs.onboardingCompletedFlow
        .collectAsStateWithLifecycle(initialValue = null)

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
        delay(900L)
        showSplash = false
    }

    when {
        showSplash || onboardingCompleted == null -> {
            SplashScreen()
        }
        onboardingCompleted == false -> {
            OnboardingScreen(
                onFinished = {
                    scope.launch {
                        onboardingPrefs.setOnboardingCompleted(true)
                    }
                }
            )
        }
        currentUser == null -> {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
        else -> {
            val uid = currentUser!!.uid
            val defaultName = currentUser?.displayName?.substringBefore(" ")?.take(24) ?: ""
            val userEmail = currentUser?.email
            key(uid) {
                AuthenticatedAcademyShell(
                    uid = uid,
                    defaultName = defaultName,
                    userEmail = userEmail,
                    onSignOut = {
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = { currentUser = null }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedAcademyShell(
    uid: String,
    defaultName: String,
    userEmail: String?,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }

    val viewModel: AcademyViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                AcademyViewModel(
                    repository = AcademyRepository(appContext),
                    soundManager = SoundAndSpeechManager(appContext)
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val stagesState by viewModel.stagesState.collectAsStateWithLifecycle()
    val gameSession by viewModel.gameState.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        bannerMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBannerMessage()
        }
    }

    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var selectedWorldId by rememberSaveable { mutableStateOf<String?>(null) }

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = PrimaryViolet, modifier = Modifier.size(42.dp))
                    Text("Chargement de ton univers…", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Oups ! Impossible d’accéder au profil cloud.",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = pState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = onSignOut) {
                        Text("Changer de compte")
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = pState.data
            if (profile == null || !profile.profileCompleted) {
                ProfileSetupScreen(
                    defaultName = defaultName,
                    isSaving = isSaving,
                    errorMessage = bannerMessage,
                    onCreateProfile = { name, skin, hair, shirt, niveauIndex ->
                        viewModel.createInitialProfile(name, skin, hair, shirt, niveauIndex)
                    }
                )
                return
            }

            val stages = (stagesState as? UiState.Success)?.data ?: emptyMap()

            // Fullscreen Game / Victory overlay when a game session is active
            val activeSession = gameSession
            if (activeSession != null) {
                GamePlayScreen(
                    session = activeSession,
                    soundEnabled = profile.soundEnabled,
                    onToggleSound = viewModel::toggleSound,
                    onReplayAudio = viewModel::replayPromptAudio,
                    onSelectChoice = viewModel::selectChoice,
                    onToggleApple = viewModel::toggleApple,
                    onValidateApples = viewModel::validateAppleBasket,
                    onSelectTile = viewModel::selectLetterTile,
                    onExitConfirmed = viewModel::exitGame,
                    onPlayAgain = { viewModel.startGame(activeSession.gameId) },
                    onPlayNextStage = { nextId -> viewModel.startGame(nextId) },
                    onBackToMap = {
                        viewModel.exitGame()
                        currentTab = MainTab.LEARN
                    }
                )
                return
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    AcademyBottomBar(
                        currentTab = currentTab,
                        onSelectTab = { tab ->
                            selectedWorldId = null
                            currentTab = tab
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val openWorldId = selectedWorldId
                    if (openWorldId != null) {
                        WorldDetailScreen(
                            worldId = openWorldId,
                            stages = stages,
                            onBack = { selectedWorldId = null },
                            onPlayGame = { gid -> viewModel.startGame(gid) }
                        )
                    } else {
                        when (currentTab) {
                            MainTab.HOME -> HomeScreen(
                                profile = profile,
                                stages = stages,
                                onSwitchMode = viewModel::setActiveMode,
                                onPlayGame = { gid -> viewModel.startGame(gid) },
                                onOpenWorld = { wid ->
                                    viewModel.markWorldVisited(wid)
                                    selectedWorldId = wid
                                },
                                onOpenLearnTab = { currentTab = MainTab.LEARN },
                                onOpenGamesTab = { currentTab = MainTab.GAMES }
                            )
                            MainTab.LEARN -> LearnMapScreen(
                                profile = profile,
                                stages = stages,
                                onSwitchMode = viewModel::setActiveMode,
                                onOpenWorld = { wid ->
                                    viewModel.markWorldVisited(wid)
                                    selectedWorldId = wid
                                }
                            )
                            MainTab.GAMES -> GamesHubScreen(
                                profile = profile,
                                stages = stages,
                                onSwitchMode = viewModel::setActiveMode,
                                onPlayGame = { gid -> viewModel.startGame(gid) }
                            )
                            MainTab.REWARDS -> RewardsScreen(
                                profile = profile,
                                stages = stages,
                                onBuyOrToggleAccessory = viewModel::buyOrToggleAccessory
                            )
                            MainTab.PROFILE -> ProfileScreen(
                                profile = profile,
                                stages = stages,
                                userEmail = userEmail,
                                onUpdateName = viewModel::updateChildName,
                                onUpdateAvatar = viewModel::updateAvatarColors,
                                onToggleSound = viewModel::toggleSound,
                                onSelectGrade = viewModel::setSchoolGrade,
                                onResetProgress = { viewModel.resetAllProgress() },
                                onSignOutConfirmed = onSignOut
                            )
                        }
                    }
                }
            }
        }
    }
}
