package com.example.languagelearning.core.ui.v2.generated

import com.example.languagelearning.R
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2Layout

/** Figma V2: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=287-4820 */
internal fun home_02(): V2Layout =
V2Layout(id = "287:4820", name = "HOME-02 / Một bước gần hơn · IELTS / V2 / 390", width = 390f, height = 844f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Surface, x = 616f, y = 140f, children = listOf(
    V2Layout(id = "287:4822", name = "Content / scroll", width = 390f, height = 700f, horizontal = "FILL", vertical = "FILL", gap = 16f, padding = listOf(24f, 16f, 24f, 24f), y = 44f, children = listOf(
        V2Layout(id = "287:4823", name = "Greeting", kind = "row", width = 342f, height = 48f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 24f, y = 16f, children = listOf(
            V2Layout(id = "287:4824", name = "Avatar", kind = "row", width = 48f, height = 48f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Highlight, radius = 999f, children = listOf(
                V2Layout(id = "287:4825", name = "A", kind = "text", width = 16f, height = 26f, fill = StudyColor.Heading, text = R.string.v2_home_02_001, size = 20f, line = 26f, weight = 800, x = 16f, y = 11f)
            )),
            V2Layout(id = "287:4826", name = "Text", width = 214f, height = 48f, horizontal = "FILL", x = 60f, children = listOf(
                V2Layout(id = "287:4827", name = "Chào buổi sáng, An", kind = "text", width = 214f, height = 30f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_home_02_002, size = 22f, line = 30f, weight = 800),
                V2Layout(id = "287:4828", name = "Course switch", kind = "row", width = 114f, height = 18f, gap = 4f, cross = "CENTER", action = "COURSE-05", y = 30f, children = listOf(
                    V2Layout(id = "287:4829", name = "IELTS Academic", kind = "text", width = 96f, height = 18f, fill = StudyColor.Muted, text = R.string.v2_home_02_003, size = 13f, line = 18f, weight = 700),
                    V2Layout(id = "287:4830", name = "Icon/swap", kind = "asset", width = 14f, height = 14f, horizontal = "FIXED", vertical = "FIXED", asset = "3883e.svg", x = 100f, y = 2f)
                ))
            )),
            V2Layout(id = "287:4831", name = "Streak · 4 ngày", kind = "row", width = 56f, height = 38f, gap = 4f, padding = listOf(10f, 8f, 12f, 8f), cross = "CENTER", fill = StudyColor.WarningTint, radius = 999f, x = 286f, y = 5f, children = listOf(
                V2Layout(id = "287:4832", name = "Icon/flame", kind = "asset", width = 20f, height = 20f, horizontal = "FIXED", vertical = "FIXED", asset = "af13b.svg", x = 10f, y = 9f),
                V2Layout(id = "287:4833", name = "4", kind = "text", width = 10f, height = 22f, fill = StudyColor.Warning, text = R.string.v2_home_02_004, line = 22f, weight = 800, x = 34f, y = 8f)
            ))
        )),
        V2Layout(id = "287:4834", name = "link:LESSON-02 / Hero", width = 342f, height = 181f, horizontal = "FILL", gap = 10f, padding = listOf(16f, 16f, 16f, 16f), fill = StudyColor.Primary, stroke = StudyColor.PrimaryEdge, border = listOf(2f, 2f, 2f, 4f), radius = 16f, action = "LESSON-07", x = 24f, y = 80f, children = listOf(
            V2Layout(id = "287:4835", name = "BÀI HỌC TIẾP THEO", kind = "text", width = 306f, height = 17f, horizontal = "FILL", fill = StudyColor.OnPrimary, text = R.string.v2_home_02_005, size = 12f, line = 17f, weight = 800, x = 18f, y = 18f),
            V2Layout(id = "287:4836", name = "Everyday conversations", kind = "text", width = 306f, height = 32f, horizontal = "FILL", fill = StudyColor.OnPrimary, text = R.string.v2_home_02_006, size = 24f, line = 32f, weight = 800, x = 18f, y = 45f),
            V2Layout(id = "287:4837", name = "Unit 02 · 10 phút · Listening", kind = "text", width = 306f, height = 20f, horizontal = "FILL", fill = StudyColor.OnPrimary, text = R.string.v2_home_02_007, size = 14f, line = 20f, weight = 700, x = 18f, y = 87f),
            V2Layout(id = "287:4838", name = "Start button", kind = "row", width = 306f, height = 44f, horizontal = "FILL", gap = 8f, padding = listOf(0f, 12f, 0f, 12f), main = "CENTER", cross = "CENTER", fill = StudyColor.Surface, radius = 12f, x = 18f, y = 117f, children = listOf(
                V2Layout(id = "287:4839", name = "Icon/play", kind = "asset", width = 20f, height = 20f, horizontal = "FIXED", vertical = "FIXED", asset = "078c8.svg", x = 96.5f, y = 12f),
                V2Layout(id = "287:4840", name = "Bắt đầu học", kind = "text", width = 85f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_home_02_008, size = 15f, line = 20f, weight = 800, x = 124.5f, y = 12f)
            ))
        )),
        V2Layout(id = "287:4841", name = "Section label", kind = "text", width = 342f, height = 24f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_home_02_009, size = 17f, weight = 800, x = 24f, y = 277f),
        V2Layout(id = "287:4842", name = "Stats", kind = "row", width = 342f, height = 70f, horizontal = "FILL", gap = 12f, x = 24f, y = 317f, children = listOf(
            V2Layout(id = "287:4843", name = "V2/StatTile", kind = "row", width = 165f, height = 70f, horizontal = "FILL", gap = 10f, padding = listOf(12f, 12f, 12f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, children = listOf(
                V2Layout(id = "I287:4843;263:2774", name = "Icon/flame", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0ae44.svg", x = 14f, y = 23f),
                V2Layout(id = "I287:4843;263:2776", name = "Text", width = 103f, height = 42f, horizontal = "FILL", x = 48f, y = 14f, children = listOf(
                    V2Layout(id = "I287:4843;263:2777", name = "4 ngày", kind = "text", width = 64f, height = 26f, fill = StudyColor.Heading, text = R.string.v2_home_02_010, size = 20f, line = 26f, weight = 800),
                    V2Layout(id = "I287:4843;263:2778", name = "Chuỗi học", kind = "text", width = 55f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_home_02_011, size = 12f, line = 16f, weight = 700, y = 26f)
                ))
            )),
            V2Layout(id = "287:4844", name = "V2/StatTile", kind = "row", width = 165f, height = 70f, horizontal = "FILL", gap = 10f, padding = listOf(12f, 12f, 12f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 177f, children = listOf(
                V2Layout(id = "I287:4844;263:2774", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "b2137.svg", x = 14f, y = 23f),
                V2Layout(id = "I287:4844;263:2776", name = "Text", width = 103f, height = 42f, horizontal = "FILL", x = 48f, y = 14f, children = listOf(
                    V2Layout(id = "I287:4844;263:2777", name = "4 ngày", kind = "text", width = 105f, height = 26f, fill = StudyColor.Heading, text = R.string.v2_home_02_012, size = 20f, line = 26f, weight = 800),
                    V2Layout(id = "I287:4844;263:2778", name = "Chuỗi học", kind = "text", width = 90f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_home_02_013, size = 12f, line = 16f, weight = 700, y = 26f)
                ))
            ))
        )),
        V2Layout(id = "287:4845", name = "Data/Progress · 16/25 phút = 64%", width = 342f, height = 34f, horizontal = "FILL", gap = 6f, x = 24f, y = 403f, children = listOf(
            V2Layout(id = "287:4846", name = "V2/ProgressBar", kind = "row", width = 342f, height = 10f, horizontal = "FILL", vertical = "FIXED", fill = StudyColor.Track, radius = 999f, children = listOf(
                V2Layout(id = "I287:4846;263:2823", name = "Fill", kind = "box", width = 114f, height = 10f, horizontal = "FIXED", vertical = "FILL", fill = StudyColor.Primary, radius = 999f)
            )),
            V2Layout(id = "287:4847", name = "Còn 20 phút nữa là đạt mục tiêu", kind = "text", width = 342f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_home_02_014, size = 13f, line = 18f, weight = 700, y = 16f)
        )),
        V2Layout(id = "287:4848", name = "Section label", kind = "text", width = 342f, height = 24f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_home_02_015, size = 17f, weight = 800, x = 24f, y = 453f),
        V2Layout(id = "287:4849", name = "Tasks", width = 342f, height = 154f, horizontal = "FILL", gap = 10f, x = 24f, y = 493f, children = listOf(
            V2Layout(id = "287:4850", name = "Row / Ôn 8 từ học thuật", kind = "row", width = 342f, height = 72f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, action = "REVIEW-09", children = listOf(
                V2Layout(id = "I287:4850;263:2764", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Highlight, radius = 12f, x = 16f, y = 14f, children = listOf(
                    V2Layout(id = "I287:4850;263:2764;263:2738", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "24db7.svg", x = 10f, y = 10f)
                )),
                V2Layout(id = "I287:4850;263:2768", name = "Text", width = 218f, height = 42f, horizontal = "FILL", gap = 2f, x = 72f, y = 15f, children = listOf(
                    V2Layout(id = "I287:4850;263:2769", name = "Luyện kỹ năng", kind = "text", width = 218f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_home_02_016, line = 22f, weight = 800),
                    V2Layout(id = "I287:4850;263:2770", name = "Từ vựng · Ngữ pháp · Phát âm", kind = "text", width = 218f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_home_02_017, size = 13f, line = 18f, y = 24f)
                )),
                V2Layout(id = "I287:4850;263:2771", name = "Chevron", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0e1b8.svg", x = 302f, y = 24f)
            )),
            V2Layout(id = "287:4851", name = "Row / 19:00 · Lịch học hôm nay", kind = "row", width = 342f, height = 72f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, action = "PLAN-05", y = 82f, children = listOf(
                V2Layout(id = "I287:4851;263:2764", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.WarningTint, radius = 12f, x = 16f, y = 14f, children = listOf(
                    V2Layout(id = "I287:4851;263:2764;263:2754", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "d6388.svg", x = 10f, y = 10f)
                )),
                V2Layout(id = "I287:4851;263:2768", name = "Text", width = 218f, height = 42f, horizontal = "FILL", gap = 2f, x = 72f, y = 15f, children = listOf(
                    V2Layout(id = "I287:4851;263:2769", name = "Luyện kỹ năng", kind = "text", width = 218f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_home_02_018, line = 22f, weight = 800),
                    V2Layout(id = "I287:4851;263:2770", name = "Từ vựng · Ngữ pháp · Phát âm", kind = "text", width = 218f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_home_02_019, size = 13f, line = 18f, y = 24f)
                )),
                V2Layout(id = "I287:4851;263:2771", name = "Chevron", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0e1b8.svg", x = 302f, y = 24f)
            ))
        ))
    ))
))

/** Figma V2: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=267-2768 */
internal fun home_01(): V2Layout =
V2Layout(id = "267:2768", name = "HOME-01 / Hôm nay · Học tiếp ngay / V2 / 390", width = 390f, height = 844f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Surface, x = 96f, y = 140f, children = listOf(
    V2Layout(id = "267:2772", name = "Content / scroll", width = 390f, height = 700f, horizontal = "FILL", vertical = "FILL", gap = 16f, padding = listOf(24f, 16f, 24f, 24f), y = 44f, children = listOf(
        V2Layout(id = "267:2773", name = "Greeting", kind = "row", width = 342f, height = 48f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 24f, y = 16f, children = listOf(
            V2Layout(id = "267:2774", name = "Avatar", kind = "row", width = 48f, height = 48f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Highlight, radius = 999f, children = listOf(
                V2Layout(id = "267:2775", name = "A", kind = "text", width = 16f, height = 26f, fill = StudyColor.Heading, text = R.string.v2_home_01_001, size = 20f, line = 26f, weight = 800, x = 16f, y = 11f)
            )),
            V2Layout(id = "267:2776", name = "Text", width = 214f, height = 48f, horizontal = "FILL", x = 60f, children = listOf(
                V2Layout(id = "267:2777", name = "Chào buổi sáng, An", kind = "text", width = 214f, height = 30f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_home_01_002, size = 22f, line = 30f, weight = 800),
                V2Layout(id = "267:2778", name = "Course switch", kind = "row", width = 113f, height = 18f, gap = 4f, cross = "CENTER", action = "COURSE-05", y = 30f, children = listOf(
                    V2Layout(id = "267:2779", name = "HSK 3.0 · Cấp 1", kind = "text", width = 95f, height = 18f, fill = StudyColor.Muted, text = R.string.v2_home_01_003, size = 13f, line = 18f, weight = 700),
                    V2Layout(id = "267:2780", name = "Icon/swap", kind = "asset", width = 14f, height = 14f, horizontal = "FIXED", vertical = "FIXED", asset = "3883e.svg", x = 99f, y = 2f)
                ))
            )),
            V2Layout(id = "267:2785", name = "Streak · 4 ngày", kind = "row", width = 56f, height = 38f, gap = 4f, padding = listOf(10f, 8f, 12f, 8f), cross = "CENTER", fill = StudyColor.WarningTint, radius = 999f, x = 286f, y = 5f, children = listOf(
                V2Layout(id = "267:2786", name = "Icon/flame", kind = "asset", width = 20f, height = 20f, horizontal = "FIXED", vertical = "FIXED", asset = "af13b.svg", x = 10f, y = 9f),
                V2Layout(id = "267:2788", name = "4", kind = "text", width = 10f, height = 22f, fill = StudyColor.Warning, text = R.string.v2_home_01_004, line = 22f, weight = 800, x = 34f, y = 8f)
            ))
        )),
        V2Layout(id = "267:2789", name = "link:LESSON-02 / Hero", width = 342f, height = 181f, horizontal = "FILL", gap = 10f, padding = listOf(16f, 16f, 16f, 16f), fill = StudyColor.Primary, stroke = StudyColor.PrimaryEdge, border = listOf(2f, 2f, 2f, 4f), radius = 16f, action = "LESSON-02", x = 24f, y = 80f, children = listOf(
            V2Layout(id = "267:2790", name = "BÀI HỌC TIẾP THEO", kind = "text", width = 306f, height = 17f, horizontal = "FILL", fill = StudyColor.OnPrimary, text = R.string.v2_home_01_005, size = 12f, line = 17f, weight = 800, x = 18f, y = 18f),
            V2Layout(id = "267:2791", name = "Chào hỏi mỗi ngày", kind = "text", width = 306f, height = 32f, horizontal = "FILL", fill = StudyColor.OnPrimary, text = R.string.v2_home_01_006, size = 24f, line = 32f, weight = 800, x = 18f, y = 45f),
            V2Layout(id = "267:2792", name = "Bài 02 · 8 phút · 6 từ mới", kind = "text", width = 306f, height = 20f, horizontal = "FILL", fill = StudyColor.OnPrimary, text = R.string.v2_home_01_007, size = 14f, line = 20f, weight = 700, x = 18f, y = 87f),
            V2Layout(id = "267:2793", name = "Start button", kind = "row", width = 306f, height = 44f, horizontal = "FILL", gap = 8f, padding = listOf(0f, 12f, 0f, 12f), main = "CENTER", cross = "CENTER", fill = StudyColor.Surface, radius = 12f, x = 18f, y = 117f, children = listOf(
                V2Layout(id = "267:2794", name = "Icon/play", kind = "asset", width = 20f, height = 20f, horizontal = "FIXED", vertical = "FIXED", asset = "078c8.svg", x = 96.5f, y = 12f),
                V2Layout(id = "267:2796", name = "Bắt đầu học", kind = "text", width = 85f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_home_01_008, size = 15f, line = 20f, weight = 800, x = 124.5f, y = 12f)
            ))
        )),
        V2Layout(id = "267:2797", name = "Section label", kind = "text", width = 342f, height = 24f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_home_01_009, size = 17f, weight = 800, x = 24f, y = 277f),
        V2Layout(id = "267:2798", name = "Stats", kind = "row", width = 342f, height = 70f, horizontal = "FILL", gap = 12f, x = 24f, y = 317f, children = listOf(
            V2Layout(id = "267:2799", name = "V2/StatTile", kind = "row", width = 165f, height = 70f, horizontal = "FILL", gap = 10f, padding = listOf(12f, 12f, 12f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, children = listOf(
                V2Layout(id = "I267:2799;263:2774", name = "Icon/flame", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0ae44.svg", x = 14f, y = 23f),
                V2Layout(id = "I267:2799;263:2776", name = "Text", width = 103f, height = 42f, horizontal = "FILL", x = 48f, y = 14f, children = listOf(
                    V2Layout(id = "I267:2799;263:2777", name = "4 ngày", kind = "text", width = 64f, height = 26f, fill = StudyColor.Heading, text = R.string.v2_home_01_010, size = 20f, line = 26f, weight = 800),
                    V2Layout(id = "I267:2799;263:2778", name = "Chuỗi học", kind = "text", width = 55f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_home_01_011, size = 12f, line = 16f, weight = 700, y = 26f)
                ))
            )),
            V2Layout(id = "267:2806", name = "V2/StatTile", kind = "row", width = 165f, height = 70f, horizontal = "FILL", gap = 10f, padding = listOf(12f, 12f, 12f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 177f, children = listOf(
                V2Layout(id = "I267:2806;263:2774", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "b2137.svg", x = 14f, y = 23f),
                V2Layout(id = "I267:2806;263:2776", name = "Text", width = 103f, height = 42f, horizontal = "FILL", x = 48f, y = 14f, children = listOf(
                    V2Layout(id = "I267:2806;263:2777", name = "4 ngày", kind = "text", width = 105f, height = 26f, fill = StudyColor.Heading, text = R.string.v2_home_01_012, size = 20f, line = 26f, weight = 800),
                    V2Layout(id = "I267:2806;263:2778", name = "Chuỗi học", kind = "text", width = 90f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_home_01_013, size = 12f, line = 16f, weight = 700, y = 26f)
                ))
            ))
        )),
        V2Layout(id = "267:2814", name = "Data/Progress · 16/25 phút = 64%", width = 342f, height = 34f, horizontal = "FILL", gap = 6f, x = 24f, y = 403f, children = listOf(
            V2Layout(id = "267:2815", name = "V2/ProgressBar", kind = "row", width = 342f, height = 10f, horizontal = "FILL", vertical = "FIXED", fill = StudyColor.Track, radius = 999f, children = listOf(
                V2Layout(id = "I267:2815;263:2823", name = "Fill", kind = "box", width = 218.88f, height = 10f, horizontal = "FIXED", vertical = "FILL", fill = StudyColor.Primary, radius = 999f)
            )),
            V2Layout(id = "267:2817", name = "Còn 9 phút nữa là đạt mục tiêu", kind = "text", width = 342f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_home_01_014, size = 13f, line = 18f, weight = 700, y = 16f)
        )),
        V2Layout(id = "267:2818", name = "Section label", kind = "text", width = 342f, height = 24f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_home_01_015, size = 17f, weight = 800, x = 24f, y = 453f),
        V2Layout(id = "267:2819", name = "Tasks", width = 342f, height = 154f, horizontal = "FILL", gap = 10f, x = 24f, y = 493f, children = listOf(
            V2Layout(id = "267:2820", name = "Row / Ôn 12 từ đến hạn", kind = "row", width = 342f, height = 72f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, action = "REVIEW-01", children = listOf(
                V2Layout(id = "I267:2820;263:2764", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Highlight, radius = 12f, x = 16f, y = 14f, children = listOf(
                    V2Layout(id = "I267:2820;263:2764;263:2738", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "24db7.svg", x = 10f, y = 10f)
                )),
                V2Layout(id = "I267:2820;263:2768", name = "Text", width = 218f, height = 42f, horizontal = "FILL", gap = 2f, x = 72f, y = 15f, children = listOf(
                    V2Layout(id = "I267:2820;263:2769", name = "Luyện kỹ năng", kind = "text", width = 218f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_home_01_016, line = 22f, weight = 800),
                    V2Layout(id = "I267:2820;263:2770", name = "Từ vựng · Ngữ pháp · Phát âm", kind = "text", width = 218f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_home_01_017, size = 13f, line = 18f, y = 24f)
                )),
                V2Layout(id = "I267:2820;263:2771", name = "Chevron", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0e1b8.svg", x = 302f, y = 24f)
            )),
            V2Layout(id = "267:2833", name = "Row / 19:00 · Lịch học hôm nay", kind = "row", width = 342f, height = 72f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, action = "PLAN-05", y = 82f, children = listOf(
                V2Layout(id = "I267:2833;263:2764", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.WarningTint, radius = 12f, x = 16f, y = 14f, children = listOf(
                    V2Layout(id = "I267:2833;263:2764;263:2754", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "d6388.svg", x = 10f, y = 10f)
                )),
                V2Layout(id = "I267:2833;263:2768", name = "Text", width = 218f, height = 42f, horizontal = "FILL", gap = 2f, x = 72f, y = 15f, children = listOf(
                    V2Layout(id = "I267:2833;263:2769", name = "Luyện kỹ năng", kind = "text", width = 218f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_home_01_018, line = 22f, weight = 800),
                    V2Layout(id = "I267:2833;263:2770", name = "Từ vựng · Ngữ pháp · Phát âm", kind = "text", width = 218f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_home_01_019, size = 13f, line = 18f, y = 24f)
                )),
                V2Layout(id = "I267:2833;263:2771", name = "Chevron", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0e1b8.svg", x = 302f, y = 24f)
            ))
        ))
    ))
))
