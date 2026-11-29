package com.example.languagelearning.feature.hanzi.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.core.ui.v2.V2Bindings
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.hanzi.RadicalGuideRoute
import com.example.languagelearning.feature.hanzi.RadicalGuideViewModel
import com.example.languagelearning.feature.hanzi.RadicalListRoute
import com.example.languagelearning.feature.hanzi.RadicalWritingRoute
import com.example.languagelearning.feature.hanzi.HanziStudyRoute
import com.example.languagelearning.feature.hanzi.screens.HanziScreen


object HanziRoutes {
    const val Library = "HANZI-01"
    const val CharacterDetails = "HANZI-02"
    const val StrokeOrder = "HANZI-03"
    const val Trace = "HANZI-04"
    const val Correct = "HANZI-05"
    const val WrongDirection = "HANZI-05B"
    const val WriteFromMemory = "HANZI-06"
    const val Result = "HANZI-07"
    const val Radicals = "HANZI-08"
    const val FemaleRadical = "HANZI-09"
    const val BasicStrokes = "HANZI-10"
    const val PinyinTones = "HANZI-11"
    const val TonePractice = "HANZI-12"
}

val hanziScreens = listOf(
    ScreenDefinition(route = HanziRoutes.Library, title = "Luyện viết chữ Hán", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.Library, it) },
    ScreenDefinition(route = HanziRoutes.CharacterDetails, title = "Chi tiết chữ 好", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.CharacterDetails, it) },
    ScreenDefinition(route = HanziRoutes.StrokeOrder, title = "Thứ tự nét", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.StrokeOrder, it) },
    ScreenDefinition(route = HanziRoutes.Trace, title = "Tô theo mẫu", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.Trace, it) },
    ScreenDefinition(route = HanziRoutes.Correct, title = "Viết đúng", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.Correct, it) },
    ScreenDefinition(route = HanziRoutes.WrongDirection, title = "Sai hướng nét", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.WrongDirection, it) },
    ScreenDefinition(route = HanziRoutes.WriteFromMemory, title = "Viết theo trí nhớ", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.WriteFromMemory, it) },
    ScreenDefinition(route = HanziRoutes.Result, title = "Kết quả luyện viết", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.Result, it) },
    ScreenDefinition(route = HanziRoutes.Radicals, title = "Bộ thủ thường gặp", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.Radicals, it) },
    ScreenDefinition(route = HanziRoutes.FemaleRadical, title = "Bộ Nữ", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.FemaleRadical, it) },
    ScreenDefinition(route = HanziRoutes.BasicStrokes, title = "Các nét cơ bản", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.BasicStrokes, it) },
    ScreenDefinition(route = HanziRoutes.PinyinTones, title = "Dấu thanh pinyin", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.PinyinTones, it) },
    ScreenDefinition(route = HanziRoutes.TonePractice, title = "Chọn dấu thanh", feature = "hanzi", showBottomBar = false) { HanziScreen(HanziRoutes.TonePractice, it) },
)

fun hanziDestinations(viewModel: RadicalGuideViewModel, chinese: Boolean) = hanziScreens.map { screen ->
    when (screen.route) {
        HanziRoutes.BasicStrokes ->
            screen.copy(destination = { actions, _ -> HanziScreen(screen.route, actions) })
        HanziRoutes.PinyinTones ->
            screen.copy(destination = { actions, _ ->
                V2Screen(screen.route, actions, V2Bindings(
                    preserveGeometry = true,
                    slots = mapOf("Primary action" to {}),
                ))
            })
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
