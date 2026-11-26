package com.example.languagelearning.feature.practice.games

import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.domain.model.GameMode
import com.example.languagelearning.feature.practice.GameViewModel
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes
import kotlinx.coroutines.delay

val vocabularyGameRoutes = setOf(PracticeRoutes.VocabularyGames, PracticeRoutes.MatchingInstructions,
    PracticeRoutes.MatchingGame, PracticeRoutes.QuickChoiceGame, PracticeRoutes.GameResult,
    PracticeRoutes.GameNotEnough, PracticeRoutes.GameTimeUp, PracticeRoutes.GameInterrupted)

/** Catalog screens retain their fixtures; app destinations always use server state. */
@Composable
fun GameRoute(route: String, actions: ScreenActions, model: GameViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val owner = LocalLifecycleOwner.current
    var remaining by remember { mutableLongStateOf(model.remainingMillis()) }
    LaunchedEffect(owner, model) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            model.refresh()
            while (true) {
                remaining = model.remainingMillis()
                model.tick()
                delay(250)
            }
        }
    }
    GameScreen(state, actions, remaining,
        hub = route in setOf(PracticeRoutes.VocabularyGames, PracticeRoutes.MatchingInstructions),
        onStart = { mode ->
            model.start(mode)
            actions.navigate(if (mode == GameMode.MATCHING) PracticeRoutes.MatchingGame else PracticeRoutes.QuickChoiceGame)
        },
        onResume = {
            model.refresh()
            actions.navigate(if (state.session?.mode == GameMode.MATCHING.code) PracticeRoutes.MatchingGame else PracticeRoutes.QuickChoiceGame)
        },
        onAnswer = model::answer, onRetryAnswer = model::retryAnswer,
        onRefresh = model::refresh, onFinish = model::finish,
        onNewRound = { model.reset(); actions.replace(PracticeRoutes.VocabularyGames) })
}
