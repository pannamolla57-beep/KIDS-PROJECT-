package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOut
import com.example.data.AgeGroup
import com.example.data.FamilyMathRepository
import com.example.data.GameType
import com.example.data.KidProfile
import com.example.data.PreferencesRepository
import com.example.data.ThemeMode
import com.example.ui.AppScreen
import com.example.ui.FamilyMathViewModel
import com.example.ui.MainTab
import com.example.ui.components.KidProfileEditorDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FamilyScreen
import com.example.ui.screens.GamesArcadeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MathLabScreen
import com.example.ui.screens.TrophiesScreen
import com.example.ui.screens.games.BubblePopGameScreen
import com.example.ui.screens.games.CompareScaleGameScreen
import com.example.ui.screens.games.GardenQuizGameScreen
import com.example.ui.screens.games.MathQuestGameScreen
import com.example.ui.screens.games.MemoryMatchGameScreen
import com.example.ui.screens.games.PatternTrainGameScreen
import com.example.ui.theme.MathSproutTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefsRepo = remember { PreferencesRepository(applicationContext) }
            val appSettings by prefsRepo.settingsFlow.collectAsStateWithLifecycle(
                initialValue = com.example.data.AppSettings()
            )
            val useDarkTheme = when (appSettings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            MathSproutTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppContent()
                }
            }
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            MathSproutAuthenticatedApp(
                currentUserId = user.uid,
                parentEmail = user.email
            )
        }
    }
}

@Composable
private fun MathSproutAuthenticatedApp(
    currentUserId: String,
    parentEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: FamilyMathViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FamilyMathViewModel(
                    repository = FamilyMathRepository(db),
                    preferences = PreferencesRepository(app),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val kidsState by viewModel.kidsState.collectAsStateWithLifecycle()
    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val activeKid by viewModel.activeKid.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    var showAddKidDialog by remember { mutableStateOf(false) }
    var editingKid by remember { mutableStateOf<KidProfile?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (showAddKidDialog || editingKid != null) {
        KidProfileEditorDialog(
            initialKid = editingKid,
            isSaving = isSaving,
            onDismiss = {
                showAddKidDialog = false
                editingKid = null
            },
            onSave = { name, ageGroup, avatarKey, colorKey, dailyGoal ->
                val target = editingKid
                if (target == null) {
                    viewModel.createKid(name, ageGroup, avatarKey, colorKey, dailyGoal) { ok ->
                        if (ok) showAddKidDialog = false
                    }
                } else {
                    viewModel.updateKid(target.id, name, ageGroup, avatarKey, colorKey, dailyGoal) { ok ->
                        if (ok) editingKid = null
                    }
                }
            }
        )
    }

    when (val screen = currentScreen) {
        is AppScreen.MathLab -> {
            BackHandler { viewModel.navigateBackToTabs() }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                MathLabScreen(onBack = { viewModel.navigateBackToTabs() })
            }
        }

        is AppScreen.PlayGame -> {
            BackHandler { viewModel.navigateBackToTabs() }
            val kidAge = activeKid?.parsedAgeGroup ?: AgeGroup.AGE_7_9
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                when (screen.gameType) {
                    GameType.MATH_QUEST -> MathQuestGameScreen(
                        ageGroup = kidAge,
                        topic = screen.topic,
                        hapticsEnabled = settings.hapticsEnabled,
                        showHintsByDefault = settings.showHintsByDefault,
                        onFinish = { c, t, s, sc ->
                            viewModel.recordGameResult(GameType.MATH_QUEST, screen.topic, c, t, s, sc)
                        },
                        onExit = { viewModel.navigateBackToTabs() }
                    )

                    GameType.BUBBLE_POP -> BubblePopGameScreen(
                        ageGroup = kidAge,
                        hapticsEnabled = settings.hapticsEnabled,
                        onFinish = { c, t, s, sc ->
                            viewModel.recordGameResult(GameType.BUBBLE_POP, screen.topic, c, t, s, sc)
                        },
                        onExit = { viewModel.navigateBackToTabs() }
                    )

                    GameType.MEMORY_MATCH -> MemoryMatchGameScreen(
                        ageGroup = kidAge,
                        hapticsEnabled = settings.hapticsEnabled,
                        onFinish = { c, t, s, sc ->
                            viewModel.recordGameResult(GameType.MEMORY_MATCH, screen.topic, c, t, s, sc)
                        },
                        onExit = { viewModel.navigateBackToTabs() }
                    )

                    GameType.COMPARE_SCALE -> CompareScaleGameScreen(
                        ageGroup = kidAge,
                        hapticsEnabled = settings.hapticsEnabled,
                        onFinish = { c, t, s, sc ->
                            viewModel.recordGameResult(GameType.COMPARE_SCALE, screen.topic, c, t, s, sc)
                        },
                        onExit = { viewModel.navigateBackToTabs() }
                    )

                    GameType.PATTERN_TRAIN -> PatternTrainGameScreen(
                        ageGroup = kidAge,
                        hapticsEnabled = settings.hapticsEnabled,
                        onFinish = { c, t, s, sc ->
                            viewModel.recordGameResult(GameType.PATTERN_TRAIN, screen.topic, c, t, s, sc)
                        },
                        onExit = { viewModel.navigateBackToTabs() }
                    )

                    GameType.COUNT_FRACTION -> GardenQuizGameScreen(
                        ageGroup = kidAge,
                        hapticsEnabled = settings.hapticsEnabled,
                        onFinish = { c, t, s, sc ->
                            viewModel.recordGameResult(GameType.COUNT_FRACTION, screen.topic, c, t, s, sc)
                        },
                        onExit = { viewModel.navigateBackToTabs() }
                    )
                }
            }
        }

        is AppScreen.Tabs -> {
            if (selectedTab != MainTab.HOME) {
                BackHandler { viewModel.selectTab(MainTab.HOME) }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                if (useRail) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavigationRail {
                                MainTab.entries.forEach { tab ->
                                    val selected = selectedTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                                    TabBody(
                                        selectedTab = selectedTab,
                                        parentEmail = parentEmail,
                                        kidsState = kidsState,
                                        sessionsState = sessionsState,
                                        activeKid = activeKid,
                                        settings = settings,
                                        viewModel = viewModel,
                                        onAddKidClick = { showAddKidDialog = true },
                                        onEditKidClick = { editingKid = it },
                                        onSignOut = { signOut(credentialManager, scope) },
                                        contentPadding = PaddingValues(0.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = selectedTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        },
                        contentWindowInsets = WindowInsets.safeDrawing
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = innerPadding.calculateTopPadding())
                        ) {
                            TabBody(
                                selectedTab = selectedTab,
                                parentEmail = parentEmail,
                                kidsState = kidsState,
                                sessionsState = sessionsState,
                                activeKid = activeKid,
                                settings = settings,
                                viewModel = viewModel,
                                onAddKidClick = { showAddKidDialog = true },
                                onEditKidClick = { editingKid = it },
                                onSignOut = { signOut(credentialManager, scope) },
                                contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding())
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabBody(
    selectedTab: MainTab,
    parentEmail: String?,
    kidsState: com.example.data.UiState<List<KidProfile>>,
    sessionsState: com.example.data.UiState<List<com.example.data.GameSession>>,
    activeKid: KidProfile?,
    settings: com.example.data.AppSettings,
    viewModel: FamilyMathViewModel,
    onAddKidClick: () -> Unit,
    onEditKidClick: (KidProfile) -> Unit,
    onSignOut: () -> Unit,
    contentPadding: PaddingValues
) {
    when (selectedTab) {
        MainTab.HOME -> HomeScreen(
            kidsState = kidsState,
            activeKid = activeKid,
            onSelectKid = viewModel::selectKid,
            onAddKidClick = onAddKidClick,
            onOpenGame = viewModel::openGame,
            onOpenGamesTab = { viewModel.selectTab(MainTab.GAMES) },
            onOpenMathLab = viewModel::openMathLab,
            contentPadding = contentPadding
        )

        MainTab.GAMES -> GamesArcadeScreen(
            activeKid = activeKid,
            onOpenGame = viewModel::openGame,
            onAddKidClick = onAddKidClick,
            contentPadding = contentPadding
        )

        MainTab.TROPHIES -> TrophiesScreen(
            activeKid = activeKid,
            sessionsState = sessionsState,
            contentPadding = contentPadding
        )

        MainTab.FAMILY -> FamilyScreen(
            parentEmail = parentEmail,
            kidsState = kidsState,
            settings = settings,
            onAddKidClick = onAddKidClick,
            onEditKidClick = onEditKidClick,
            onDeleteKid = { viewModel.deleteKid(it.id, it.name) },
            onSelectKid = viewModel::selectKid,
            onHapticsChanged = viewModel::setHapticsEnabled,
            onHintsChanged = viewModel::setShowHintsByDefault,
            onThemeModeChanged = viewModel::setThemeMode,
            onSignOut = onSignOut,
            contentPadding = contentPadding
        )
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    MainTab.GAMES -> if (selected) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
    MainTab.TROPHIES -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
    MainTab.FAMILY -> if (selected) Icons.Rounded.FamilyRestroom else Icons.Outlined.FamilyRestroom
}
