package com.example.languagelearning.app.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.hanzi.screens.HanziScreen

/** Additional V2 states retain their original prototype routes for the screen catalog. */
internal val figmaV2Screens = listOf(
    ScreenEntry("PRACTICE-11A", "Ghép cặp · Cách chơi", "practice", false) { V2Screen("PRACTICE-11A", it) },
    ScreenEntry("GAME-NOT-ENOUGH", "Bộ từ chưa đủ", "practice", false) { V2Screen("GAME-NOT-ENOUGH", it) },
    ScreenEntry("GAME-TIME-UP", "Ghép cặp · Hết giờ", "practice", false) { V2Screen("GAME-TIME-UP", it) },
    ScreenEntry("GAME-INTERRUPTED", "Lượt bị gián đoạn", "practice", false) { V2Screen("GAME-INTERRUPTED", it) },
    ScreenEntry("WRITING-EN-ARRANGED", "EN · Đã xếp câu", "practice", false) { V2Screen("WRITING-EN-ARRANGED", it) },
    ScreenEntry("WRITING-CHECKING", "EN · Đang kiểm tra", "practice", false) { V2Screen("WRITING-CHECKING", it) },
    ScreenEntry("WRITING-EN-CORRECT", "EN · Chính xác", "practice", false) { V2Screen("WRITING-EN-CORRECT", it) },
    ScreenEntry("WRITING-EN-SELECTED", "EN · Đã chọn từ", "practice", false) { V2Screen("WRITING-EN-SELECTED", it) },
    ScreenEntry("WRITING-EN-WRONG", "EN · Chưa đúng", "practice", false) { V2Screen("WRITING-EN-WRONG", it) },
    ScreenEntry("WRITING-EN-Q3", "EN · Câu 3", "practice", false) { V2Screen("WRITING-EN-Q3", it) },
    ScreenEntry("WRITING-RESULT-EN", "EN · Kết quả · 2/3", "practice", false) { V2Screen("WRITING-RESULT-EN", it) },
    ScreenEntry("WRITING-RETRY-EN", "EN · Luyện lại câu sai", "practice", false) { V2Screen("WRITING-RETRY-EN", it) },
    ScreenEntry("WRITING-EN-RETRY-CORRECT", "EN · Luyện lại đúng", "practice", false) { V2Screen("WRITING-EN-RETRY-CORRECT", it) },
    ScreenEntry("WRITING-ZH-PINYIN-OFF", "ZH · Tắt pinyin", "practice", false) { V2Screen("WRITING-ZH-PINYIN-OFF", it) },
    ScreenEntry("WRITING-ZH-ARRANGED", "ZH · Đã xếp câu", "practice", false) { V2Screen("WRITING-ZH-ARRANGED", it) },
    ScreenEntry("WRITING-OFFLINE", "ZH · Mất kết nối", "practice", false) { V2Screen("WRITING-OFFLINE", it) },
    ScreenEntry("WRITING-ZH-CORRECT", "ZH · Chính xác", "practice", false) { V2Screen("WRITING-ZH-CORRECT", it) },
    ScreenEntry("WRITING-ZH-SELECTED", "ZH · Đã chọn từ", "practice", false) { V2Screen("WRITING-ZH-SELECTED", it) },
    ScreenEntry("WRITING-ZH-WRONG", "ZH · Chưa đúng", "practice", false) { V2Screen("WRITING-ZH-WRONG", it) },
    ScreenEntry("WRITING-ZH-Q3", "ZH · Câu 3", "practice", false) { V2Screen("WRITING-ZH-Q3", it) },
    ScreenEntry("WRITING-RESULT-ZH", "ZH · Kết quả · 2/3", "practice", false) { V2Screen("WRITING-RESULT-ZH", it) },
    ScreenEntry("WRITING-RETRY-ZH-CORRECT", "ZH · Luyện lại câu sai", "practice", false) { V2Screen("WRITING-RETRY-ZH-CORRECT", it) },
    ScreenEntry("WRITING-RESUME", "Tiếp tục lượt đang làm", "practice", false) { V2Screen("WRITING-RESUME", it) },
    ScreenEntry("HANZI-01", "Luyện viết chữ Hán", "hanzi", false) { HanziScreen("HANZI-01", it) },
    ScreenEntry("HANZI-02", "Chi tiết chữ 好", "hanzi", false) { HanziScreen("HANZI-02", it) },
    ScreenEntry("HANZI-03", "Thứ tự nét 好", "hanzi", false) { HanziScreen("HANZI-03", it) },
    ScreenEntry("HANZI-04", "Tô theo mẫu", "hanzi", false) { HanziScreen("HANZI-04", it) },
    ScreenEntry("HANZI-05", "Viết đúng", "hanzi", false) { HanziScreen("HANZI-05", it) },
    ScreenEntry("HANZI-05B", "Sai hướng nét", "hanzi", false) { HanziScreen("HANZI-05B", it) },
    ScreenEntry("HANZI-06", "Viết theo trí nhớ", "hanzi", false) { HanziScreen("HANZI-06", it) },
    ScreenEntry("HANZI-07", "Kết quả luyện viết", "hanzi", false) { HanziScreen("HANZI-07", it) },
    ScreenEntry("HANZI-08", "Bộ thủ thường gặp", "hanzi", false) { HanziScreen("HANZI-08", it) },
    ScreenEntry("HANZI-09", "Bộ Nữ", "hanzi", false) { HanziScreen("HANZI-09", it) },
    ScreenEntry("HANZI-10", "Các nét cơ bản", "hanzi", false) { HanziScreen("HANZI-10", it) },
    ScreenEntry("HANZI-11", "Dấu thanh pinyin", "hanzi", false) { HanziScreen("HANZI-11", it) },
    ScreenEntry("HANZI-12", "Chọn dấu thanh", "hanzi", false) { HanziScreen("HANZI-12", it) },
)
