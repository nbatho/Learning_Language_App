package com.example.languagelearning.core.ui.v2.generated

import com.example.languagelearning.R
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2Layout

/** Chatbot học tập */
internal fun chat_01(): V2Layout =
V2Layout(id = "298:8742", name = "CHAT-01 / Chatbot học tập / V2 / 390", width = 390f, height = 844f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Surface, x = 96f, y = 140f, children = listOf(
    V2Layout(id = "298:8746", name = "Content / scroll", width = 390f, height = 703f, horizontal = "FILL", vertical = "FILL", gap = 16f, padding = listOf(24f, 12f, 24f, 24f), y = 44f, children = listOf(
        V2Layout(id = "298:8747", name = "V2/TopBar", kind = "row", width = 342f, height = 44f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 24f, y = 12f, children = listOf(
            V2Layout(id = "I298:8747;263:2809", name = "Back", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 12f, action = "back", children = listOf(
                V2Layout(id = "I298:8747;263:2810", name = "Icon/arrow-left", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "4459f.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I298:8747;263:2813", name = "Text", width = 286f, height = 38f, horizontal = "FILL", x = 56f, y = 3f, children = listOf(
                V2Layout(id = "I298:8747;263:2814", name = "Ôn tập HSK", kind = "text", width = 55f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_chat_01_001, size = 12f, line = 16f, weight = 700),
                V2Layout(id = "I298:8747;263:2815", name = "Thẻ 3 / 12", kind = "text", width = 123f, height = 22f, fill = StudyColor.Heading, text = R.string.v2_chat_01_002, line = 22f, weight = 800, y = 16f)
            ))
        )),
        V2Layout(id = "298:8761", name = "V2/Hero", width = 342f, height = 196f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 24f, y = 72f, children = listOf(
            V2Layout(id = "I298:8761;282:4245", name = "Circle", kind = "row", width = 96f, height = 96f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.BlueTint, radius = 999f, x = 123f, children = listOf(
                V2Layout(id = "I298:8761;282:4246", name = "Icon", kind = "asset", width = 48f, height = 48f, horizontal = "FIXED", vertical = "FIXED", asset = "50b38.svg", x = 24f, y = 24f)
            )),
            V2Layout(id = "I298:8761;282:4249", name = "Tiêu đề rõ ràng", kind = "text", width = 342f, height = 32f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_chat_01_003, size = 24f, line = 32f, weight = 800, align = "CENTER", y = 108f),
            V2Layout(id = "I298:8761;282:4250", name = "Một câu giải thích ngắn gọn điều đang diễn ra.", kind = "text", width = 342f, height = 44f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_chat_01_004, size = 15f, line = 22f, align = "CENTER", y = 152f)
        )),
        V2Layout(id = "298:8773", name = "Row / Chào hỏi bằng tiếng Trung", kind = "row", width = 342f, height = 72f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, action = "CHAT-02", x = 24f, y = 284f, children = listOf(
            V2Layout(id = "I298:8773;263:2764", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Highlight, radius = 12f, x = 16f, y = 14f, children = listOf(
                V2Layout(id = "I298:8773;263:2764;263:2738", name = "Icon/book", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "87bd7.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I298:8773;263:2768", name = "Text", width = 218f, height = 42f, horizontal = "FILL", gap = 2f, x = 72f, y = 15f, children = listOf(
                V2Layout(id = "I298:8773;263:2769", name = "Luyện kỹ năng", kind = "text", width = 218f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_chat_01_005, line = 22f, weight = 800),
                V2Layout(id = "I298:8773;263:2770", name = "Từ vựng · Ngữ pháp · Phát âm", kind = "text", width = 218f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_chat_01_006, size = 13f, line = 18f, y = 24f)
            )),
            V2Layout(id = "I298:8773;263:2771", name = "Chevron", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0e1b8.svg", x = 302f, y = 24f)
        )),
        V2Layout(id = "298:8785", name = "Row / Luyện hội thoại tiếng Anh", kind = "row", width = 342f, height = 72f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, action = "CHAT-03", x = 24f, y = 372f, children = listOf(
            V2Layout(id = "I298:8785;263:2764", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.WarningTint, radius = 12f, x = 16f, y = 14f, children = listOf(
                V2Layout(id = "I298:8785;263:2764;263:2754", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "da9f5.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I298:8785;263:2768", name = "Text", width = 218f, height = 42f, horizontal = "FILL", gap = 2f, x = 72f, y = 15f, children = listOf(
                V2Layout(id = "I298:8785;263:2769", name = "Luyện kỹ năng", kind = "text", width = 218f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_chat_01_007, line = 22f, weight = 800),
                V2Layout(id = "I298:8785;263:2770", name = "Từ vựng · Ngữ pháp · Phát âm", kind = "text", width = 218f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_chat_01_008, size = 13f, line = 18f, y = 24f)
            )),
            V2Layout(id = "I298:8785;263:2771", name = "Chevron", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0e1b8.svg", x = 302f, y = 24f)
        )),
        V2Layout(id = "298:8801", name = "Row / Giải thích một điểm ngữ pháp", kind = "row", width = 342f, height = 92f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 24f, y = 460f, children = listOf(
            V2Layout(id = "I298:8801;263:2764", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Track, radius = 12f, x = 16f, y = 24f, children = listOf(
                V2Layout(id = "I298:8801;263:2764;263:2746", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "38df2.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I298:8801;263:2768", name = "Text", width = 218f, height = 64f, horizontal = "FILL", gap = 2f, x = 72f, y = 14f, children = listOf(
                V2Layout(id = "I298:8801;263:2769", name = "Luyện kỹ năng", kind = "text", width = 218f, height = 44f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_chat_01_009, line = 22f, weight = 800),
                V2Layout(id = "I298:8801;263:2770", name = "Từ vựng · Ngữ pháp · Phát âm", kind = "text", width = 218f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_chat_01_010, size = 13f, line = 18f, y = 46f)
            )),
            V2Layout(id = "I298:8801;263:2771", name = "Chevron", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0e1b8.svg", x = 302f, y = 34f)
        )),
        V2Layout(id = "298:8817", name = "Row / Lịch sử trò chuyện", kind = "row", width = 342f, height = 72f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, action = "CHAT-06", x = 24f, y = 568f, children = listOf(
            V2Layout(id = "I298:8817;263:2764", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Track, radius = 12f, x = 16f, y = 14f, children = listOf(
                V2Layout(id = "I298:8817;263:2764;263:2746", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "117d6.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I298:8817;263:2768", name = "Text", width = 218f, height = 42f, horizontal = "FILL", gap = 2f, x = 72f, y = 15f, children = listOf(
                V2Layout(id = "I298:8817;263:2769", name = "Luyện kỹ năng", kind = "text", width = 218f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_chat_01_011, line = 22f, weight = 800),
                V2Layout(id = "I298:8817;263:2770", name = "Từ vựng · Ngữ pháp · Phát âm", kind = "text", width = 218f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_chat_01_012, size = 13f, line = 18f, y = 24f)
            )),
            V2Layout(id = "I298:8817;263:2771", name = "Chevron", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0e1b8.svg", x = 302f, y = 24f)
        ))
    )),
    V2Layout(id = "298:8833", name = "Composer", kind = "row", width = 390f, height = 73f, horizontal = "FILL", gap = 10f, padding = listOf(16f, 12f, 16f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(0f, 1f, 0f, 0f), y = 747f, children = listOf(
        V2Layout(id = "298:8834", name = "Input", kind = "row", width = 300f, height = 48f, horizontal = "FILL", padding = listOf(16f, 14f, 16f, 14f), fill = StudyColor.Track, radius = 999f, x = 16f, y = 13f, children = listOf(
            V2Layout(id = "298:8835", name = "Nhắn tin cho chatbot…", kind = "text", width = 268f, height = 20f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_chat_01_013, size = 15f, line = 20f, x = 16f, y = 14f)
        )),
        V2Layout(id = "298:8836", name = "Send", kind = "row", width = 48f, height = 48f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Primary, radius = 999f, x = 326f, y = 13f, children = listOf(
            V2Layout(id = "298:8837", name = "Icon/play", kind = "asset", width = 20f, height = 20f, horizontal = "FIXED", vertical = "FIXED", asset = "6a248.svg", x = 14f, y = 14f)
        ))
    ))
))
/** Luyện chào hỏi */
internal fun chat_02(): V2Layout =
V2Layout(id = "298:8840", name = "CHAT-02 / Luyện chào hỏi / V2 / 390", width = 390f, height = 844f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Surface, x = 616f, y = 140f, children = listOf(
    V2Layout(id = "298:8844", name = "Content / scroll", width = 390f, height = 703f, horizontal = "FILL", vertical = "FILL", gap = 12f, padding = listOf(24f, 12f, 24f, 24f), y = 44f, children = listOf(
        V2Layout(id = "298:8845", name = "V2/TopBar", kind = "row", width = 342f, height = 44f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 24f, y = 12f, children = listOf(
            V2Layout(id = "I298:8845;263:2809", name = "Back", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 12f, action = "back", children = listOf(
                V2Layout(id = "I298:8845;263:2810", name = "Icon/arrow-left", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "4459f.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I298:8845;263:2813", name = "Text", width = 184f, height = 38f, horizontal = "FILL", x = 56f, y = 3f, children = listOf(
                V2Layout(id = "I298:8845;263:2814", name = "Ôn tập HSK", kind = "text", width = 55f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_chat_02_001, size = 12f, line = 16f, weight = 700),
                V2Layout(id = "I298:8845;263:2815", name = "Thẻ 3 / 12", kind = "text", width = 113f, height = 22f, fill = StudyColor.Heading, text = R.string.v2_chat_02_002, line = 22f, weight = 800, y = 16f)
            )),
            V2Layout(id = "I298:8845;263:2816", name = "Right", kind = "row", width = 90f, height = 36f, gap = 6f, padding = listOf(12f, 8f, 12f, 8f), cross = "CENTER", fill = StudyColor.Track, radius = 999f, x = 252f, y = 4f, children = listOf(
                V2Layout(id = "I298:8845;263:2817", name = "Icon/sparkle", kind = "asset", width = 18f, height = 18f, horizontal = "FIXED", vertical = "FIXED", asset = "f7fa0.svg", x = 12f, y = 9f),
                V2Layout(id = "I298:8845;263:2821", name = "00:48", kind = "text", width = 42f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_chat_02_003, size = 14f, line = 20f, weight = 800, x = 36f, y = 8f)
            ))
        )),
    )),
    V2Layout(id = "298:8897", name = "Composer", kind = "row", width = 390f, height = 73f, horizontal = "FILL", gap = 10f, padding = listOf(16f, 12f, 16f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(0f, 1f, 0f, 0f), y = 747f, children = listOf(
        V2Layout(id = "298:8898", name = "Input", kind = "row", width = 300f, height = 48f, horizontal = "FILL", padding = listOf(16f, 14f, 16f, 14f), fill = StudyColor.Track, radius = 999f, x = 16f, y = 13f, children = listOf(
            V2Layout(id = "298:8899", name = "Nhắn tin cho chatbot…", kind = "text", width = 268f, height = 20f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_chat_02_014, size = 15f, line = 20f, x = 16f, y = 14f)
        )),
        V2Layout(id = "298:8900", name = "Send", kind = "row", width = 48f, height = 48f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Primary, radius = 999f, x = 326f, y = 13f, children = listOf(
            V2Layout(id = "298:8901", name = "Icon/play", kind = "asset", width = 20f, height = 20f, horizontal = "FIXED", vertical = "FIXED", asset = "6a248.svg", x = 14f, y = 14f)
        ))
    ))
))
/** Everyday English */
internal fun chat_03(): V2Layout =
V2Layout(id = "298:8904", name = "CHAT-03 / Everyday English / V2 / 390", width = 390f, height = 844f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Surface, x = 1136f, y = 140f, children = listOf(
    V2Layout(id = "298:8908", name = "Content / scroll", width = 390f, height = 703f, horizontal = "FILL", vertical = "FILL", gap = 12f, padding = listOf(24f, 12f, 24f, 24f), y = 44f, children = listOf(
        V2Layout(id = "298:8909", name = "V2/TopBar", kind = "row", width = 342f, height = 44f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 24f, y = 12f, children = listOf(
            V2Layout(id = "I298:8909;263:2809", name = "Back", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 12f, action = "back", children = listOf(
                V2Layout(id = "I298:8909;263:2810", name = "Icon/arrow-left", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "4459f.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I298:8909;263:2813", name = "Text", width = 189f, height = 38f, horizontal = "FILL", x = 56f, y = 3f, children = listOf(
                V2Layout(id = "I298:8909;263:2814", name = "Ôn tập HSK", kind = "text", width = 55f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_chat_03_001, size = 12f, line = 16f, weight = 700),
                V2Layout(id = "I298:8909;263:2815", name = "Thẻ 3 / 12", kind = "text", width = 130f, height = 22f, fill = StudyColor.Heading, text = R.string.v2_chat_03_002, line = 22f, weight = 800, y = 16f)
            )),
            V2Layout(id = "I298:8909;263:2816", name = "Right", kind = "row", width = 85f, height = 36f, gap = 6f, padding = listOf(12f, 8f, 12f, 8f), cross = "CENTER", fill = StudyColor.Track, radius = 999f, x = 257f, y = 4f, children = listOf(
                V2Layout(id = "I298:8909;263:2817", name = "Icon/sparkle", kind = "asset", width = 18f, height = 18f, horizontal = "FIXED", vertical = "FIXED", asset = "f7fa0.svg", x = 12f, y = 9f),
                V2Layout(id = "I298:8909;263:2821", name = "00:48", kind = "text", width = 37f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_chat_03_003, size = 14f, line = 20f, weight = 800, x = 36f, y = 8f)
            ))
        )),
    )),
    V2Layout(id = "298:8957", name = "Composer", kind = "row", width = 390f, height = 73f, horizontal = "FILL", gap = 10f, padding = listOf(16f, 12f, 16f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(0f, 1f, 0f, 0f), y = 747f, children = listOf(
        V2Layout(id = "298:8958", name = "Input", kind = "row", width = 300f, height = 48f, horizontal = "FILL", padding = listOf(16f, 14f, 16f, 14f), fill = StudyColor.Track, radius = 999f, x = 16f, y = 13f, children = listOf(
            V2Layout(id = "298:8959", name = "Nhắn tin cho chatbot…", kind = "text", width = 268f, height = 20f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_chat_03_011, size = 15f, line = 20f, x = 16f, y = 14f)
        )),
        V2Layout(id = "298:8960", name = "Send", kind = "row", width = 48f, height = 48f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Primary, radius = 999f, x = 326f, y = 13f, children = listOf(
            V2Layout(id = "298:8961", name = "Icon/play", kind = "asset", width = 20f, height = 20f, horizontal = "FIXED", vertical = "FIXED", asset = "6a248.svg", x = 14f, y = 14f)
        ))
    ))
))
