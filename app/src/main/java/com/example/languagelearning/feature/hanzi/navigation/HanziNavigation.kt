package com.example.languagelearning.feature.hanzi.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.core.ui.v2.V2Bindings
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.hanzi.RadicalGuideRoute
import com.example.languagelearning.feature.hanzi.RadicalGuideViewModel
import com.example.languagelearning.feature.hanzi.RadicalListRoute
import com.example.languagelearning.feature.hanzi.RadicalWritingRoute
import com.example.languagelearning.feature.hanzi.HanziStudyRoute
import com.example.languagelearning.feature.hanzi.screens.PinyinToneQuizScreen


object HanziRoutes {
    const val Library = "HANZI-01"
    const val CharacterDetails = "HANZI-02"
    const val StrokeOrder = "HANZI-03"
    const val Trace = "HANZI-04"
    const val WriteFromMemory = "HANZI-06"
    const val Radicals = "HANZI-08"
    const val FemaleRadical = "HANZI-09"
    const val BasicStrokes = "HANZI-10"
    const val PinyinTones = "HANZI-11"
    const val PinyinToneQuiz = "HANZI-12"
}

val hanziScreens = listOf(
    ScreenDefinition(route = HanziRoutes.Library, feature = "hanzi", showBottomBar = false),
    ScreenDefinition(route = HanziRoutes.CharacterDetails, feature = "hanzi", showBottomBar = false),
    ScreenDefinition(route = HanziRoutes.StrokeOrder, feature = "hanzi", showBottomBar = false),
    ScreenDefinition(route = HanziRoutes.Trace, feature = "hanzi", showBottomBar = false),
    ScreenDefinition(route = HanziRoutes.WriteFromMemory, feature = "hanzi", showBottomBar = false),
    ScreenDefinition(route = HanziRoutes.Radicals, feature = "hanzi", showBottomBar = false),
    ScreenDefinition(route = HanziRoutes.FemaleRadical, feature = "hanzi", showBottomBar = false),
    ScreenDefinition(route = HanziRoutes.BasicStrokes, feature = "hanzi", showBottomBar = false),
    ScreenDefinition(route = HanziRoutes.PinyinTones, feature = "hanzi", showBottomBar = false),
    ScreenDefinition(route = HanziRoutes.PinyinToneQuiz, feature = "hanzi", showBottomBar = false),
)

fun hanziDestinations(viewModel: RadicalGuideViewModel, chinese: Boolean) = hanziScreens.map { screen ->
    when (screen.route) {
        HanziRoutes.BasicStrokes ->
            screen.copy(destination = { actions, _ -> V2Screen(screen.route, actions, V2Bindings(preserveGeometry = true)) })
        HanziRoutes.PinyinTones ->
            screen.copy(destination = { actions, _ ->
                V2Screen(screen.route, actions, V2Bindings(
                    preserveGeometry = true,
                    handlers = mapOf("310:7272" to { actions.navigate(HanziRoutes.PinyinToneQuiz) }),
                ))
            })
        HanziRoutes.PinyinToneQuiz ->
            screen.copy(destination = { actions, _ -> PinyinToneQuizScreen(actions) })
        HanziRoutes.Radicals ->
            screen.copy(destination = { actions, _ -> RadicalListRoute(viewModel, chinese, actions) })
        HanziRoutes.FemaleRadical ->
            screen.copy(destination = { actions, arguments -> RadicalGuideRoute(viewModel, chinese, actions, arguments.character) })
        HanziRoutes.Library, HanziRoutes.CharacterDetails, HanziRoutes.StrokeOrder ->
            screen.copy(destination = { actions, arguments -> HanziStudyRoute(viewModel, screen.route, actions, arguments.character) })
        HanziRoutes.Trace, HanziRoutes.WriteFromMemory ->
            screen.copy(destination = { actions, arguments ->
                val character = arguments.character
                if (character?.startsWith(RadicalWritingPrefix) == true) {
                    RadicalWritingRoute(viewModel, actions, character.removePrefix(RadicalWritingPrefix),
                        trace = screen.route == HanziRoutes.Trace)
                } else {
                    HanziStudyRoute(viewModel, screen.route, actions, character)
                }
            })
        else -> screen
    }
}

internal fun hanziRoute(route: String, character: String) = "$route?character=${android.net.Uri.encode(character)}"

private const val RadicalWritingPrefix = "radical:"

internal fun radicalWritingRoute(route: String, character: String) = hanziRoute(route, "$RadicalWritingPrefix$character")
