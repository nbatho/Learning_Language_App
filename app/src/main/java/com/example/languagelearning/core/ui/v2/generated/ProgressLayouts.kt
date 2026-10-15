package com.example.languagelearning.core.ui.v2.generated

import com.example.languagelearning.R
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2Layout

/** Figma V2: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5915 */
internal fun progress_01(): V2Layout =
V2Layout(id = "290:5915", name = "PROGRESS-01 / Nhìn lại một tuần / V2 / 390", width = 390f, height = 844f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Surface, x = 96f, y = 140f, children = listOf(
    V2Layout(id = "290:5919", name = "Content / scroll", width = 390f, height = 700f, horizontal = "FILL", vertical = "FILL", gap = 14f, padding = listOf(24f, 16f, 24f, 24f), y = 44f, children = listOf(
        V2Layout(id = "290:5920", name = "Header", width = 342f, height = 83f, horizontal = "FILL", gap = 4f, x = 24f, y = 16f, children = listOf(
            V2Layout(id = "290:5921", name = "Tiến độ học tập", kind = "text", width = 342f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_progress_01_001, size = 13f, line = 18f, weight = 700),
            V2Layout(id = "290:5922", name = "Nhìn lại một tuần", kind = "text", width = 342f, height = 36f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_progress_01_002, size = 28f, line = 36f, weight = 800, y = 22f),
            V2Layout(id = "290:5923", name = "HSK 3.0 · 14–20/09 · Phút học", kind = "text", width = 342f, height = 21f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_progress_01_003, size = 15f, line = 21f, y = 62f)
        )),
        V2Layout(id = "290:5924", name = "Segmented", kind = "row", width = 342f, height = 44f, horizontal = "FILL", gap = 4f, padding = listOf(4f, 4f, 4f, 4f), fill = StudyColor.Track, radius = 14f, x = 24f, y = 113f, children = listOf(
            V2Layout(id = "290:5925", name = "Seg / Tuần", kind = "row", width = 165f, height = 36f, horizontal = "FILL", padding = listOf(0f, 8f, 0f, 8f), main = "CENTER", fill = StudyColor.Surface, radius = 10f, x = 4f, y = 4f, children = listOf(
                V2Layout(id = "290:5926", name = "Tuần", kind = "text", width = 33f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_progress_01_004, size = 14f, line = 20f, weight = 800, x = 66f, y = 8f)
            )),
            V2Layout(id = "290:5927", name = "Seg / Tháng", kind = "row", width = 165f, height = 36f, horizontal = "FILL", padding = listOf(0f, 8f, 0f, 8f), main = "CENTER", radius = 10f, action = "PROGRESS-02", x = 173f, y = 4f, children = listOf(
                V2Layout(id = "290:5928", name = "Tháng", kind = "text", width = 42f, height = 20f, fill = StudyColor.Muted, text = R.string.v2_progress_01_005, size = 14f, line = 20f, weight = 700, x = 61.5f, y = 8f)
            ))
        )),
        V2Layout(id = "290:5929", name = "Stats", kind = "row", width = 342f, height = 70f, horizontal = "FILL", gap = 12f, x = 24f, y = 171f, children = listOf(
            V2Layout(id = "290:5930", name = "V2/StatTile", kind = "row", width = 165f, height = 70f, horizontal = "FILL", gap = 10f, padding = listOf(12f, 12f, 12f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, children = listOf(
                V2Layout(id = "I290:5930;263:2774", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "76bb3.svg", x = 14f, y = 23f),
                V2Layout(id = "I290:5930;263:2776", name = "Text", width = 103f, height = 42f, horizontal = "FILL", x = 48f, y = 14f, children = listOf(
                    V2Layout(id = "I290:5930;263:2777", name = "4 ngày", kind = "text", width = 86f, height = 26f, fill = StudyColor.Heading, text = R.string.v2_progress_01_006, size = 20f, line = 26f, weight = 800),
                    V2Layout(id = "I290:5930;263:2778", name = "Chuỗi học", kind = "text", width = 44f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_progress_01_007, size = 12f, line = 16f, weight = 700, y = 26f)
                ))
            )),
            V2Layout(id = "290:5938", name = "V2/StatTile", kind = "row", width = 165f, height = 70f, horizontal = "FILL", gap = 10f, padding = listOf(12f, 12f, 12f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 177f, children = listOf(
                V2Layout(id = "I290:5938;263:2774", name = "Icon/flame", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0ae44.svg", x = 14f, y = 23f),
                V2Layout(id = "I290:5938;263:2776", name = "Text", width = 103f, height = 42f, horizontal = "FILL", x = 48f, y = 14f, children = listOf(
                    V2Layout(id = "I290:5938;263:2777", name = "4 ngày", kind = "text", width = 64f, height = 26f, fill = StudyColor.Heading, text = R.string.v2_progress_01_008, size = 20f, line = 26f, weight = 800),
                    V2Layout(id = "I290:5938;263:2778", name = "Chuỗi học", kind = "text", width = 55f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_progress_01_009, size = 12f, line = 16f, weight = 700, y = 26f)
                ))
            ))
        )),
        V2Layout(id = "290:5945", name = "Chart", width = 342f, height = 202f, horizontal = "FILL", gap = 10f, padding = listOf(16f, 16f, 16f, 16f), fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 24f, y = 255f, children = listOf(
            V2Layout(id = "290:5946", name = "Phút học mỗi ngày · trục bắt đầu từ 0", kind = "text", width = 306f, height = 20f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_progress_01_010, size = 14f, line = 20f, weight = 800, x = 18f, y = 18f),
            V2Layout(id = "290:5947", name = "Bars", kind = "row", width = 306f, height = 136f, horizontal = "FILL", gap = 6f, cross = "MAX", x = 18f, y = 48f, children = listOf(
                V2Layout(id = "290:5948", name = "Bar T2", width = 38.57f, height = 82f, horizontal = "FILL", gap = 4f, cross = "CENTER", y = 54f, children = listOf(
                    V2Layout(id = "290:5949", name = "12", kind = "text", width = 14f, height = 14f, fill = StudyColor.Heading, text = R.string.v2_progress_01_011, size = 11f, line = 14f, weight = 800, x = 12.29f),
                    V2Layout(id = "290:5950", name = "Rectangle", kind = "box", width = 22f, height = 46f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Outline, radius = 6f, x = 8.29f, y = 18f),
                    V2Layout(id = "290:5951", name = "T2", kind = "text", width = 14f, height = 14f, fill = StudyColor.Muted, text = R.string.v2_progress_01_012, size = 11f, line = 14f, weight = 700, x = 12.29f, y = 68f)
                )),
                V2Layout(id = "290:5952", name = "Bar T3", width = 38.57f, height = 105f, horizontal = "FILL", gap = 4f, cross = "CENTER", x = 44.57f, y = 31f, children = listOf(
                    V2Layout(id = "290:5953", name = "18", kind = "text", width = 14f, height = 14f, fill = StudyColor.Heading, text = R.string.v2_progress_01_013, size = 11f, line = 14f, weight = 800, x = 12.29f),
                    V2Layout(id = "290:5954", name = "Rectangle", kind = "box", width = 22f, height = 69f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Outline, radius = 6f, x = 8.29f, y = 18f),
                    V2Layout(id = "290:5955", name = "T3", kind = "text", width = 14f, height = 14f, fill = StudyColor.Muted, text = R.string.v2_progress_01_014, size = 11f, line = 14f, weight = 700, x = 12.29f, y = 91f)
                )),
                V2Layout(id = "290:5956", name = "Bar T4", width = 38.57f, height = 71f, horizontal = "FILL", gap = 4f, cross = "CENTER", x = 89.14f, y = 65f, children = listOf(
                    V2Layout(id = "290:5957", name = "9", kind = "text", width = 7f, height = 14f, fill = StudyColor.Heading, text = R.string.v2_progress_01_015, size = 11f, line = 14f, weight = 800, x = 15.79f),
                    V2Layout(id = "290:5958", name = "Rectangle", kind = "box", width = 22f, height = 35f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Outline, radius = 6f, x = 8.29f, y = 18f),
                    V2Layout(id = "290:5959", name = "T4", kind = "text", width = 14f, height = 14f, fill = StudyColor.Muted, text = R.string.v2_progress_01_016, size = 11f, line = 14f, weight = 700, x = 12.29f, y = 57f)
                )),
                V2Layout(id = "290:5960", name = "Bar T5", width = 38.57f, height = 136f, horizontal = "FILL", gap = 4f, cross = "CENTER", x = 133.71f, children = listOf(
                    V2Layout(id = "290:5961", name = "26", kind = "text", width = 14f, height = 14f, fill = StudyColor.Heading, text = R.string.v2_progress_01_017, size = 11f, line = 14f, weight = 800, x = 12.29f),
                    V2Layout(id = "290:5962", name = "Rectangle", kind = "box", width = 22f, height = 100f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Primary, radius = 6f, x = 8.29f, y = 18f),
                    V2Layout(id = "290:5963", name = "T5", kind = "text", width = 14f, height = 14f, fill = StudyColor.Muted, text = R.string.v2_progress_01_018, size = 11f, line = 14f, weight = 700, x = 12.29f, y = 122f)
                )),
                V2Layout(id = "290:5964", name = "Bar T6", width = 38.57f, height = 98f, horizontal = "FILL", gap = 4f, cross = "CENTER", x = 178.29f, y = 38f, children = listOf(
                    V2Layout(id = "290:5965", name = "16", kind = "text", width = 14f, height = 14f, fill = StudyColor.Heading, text = R.string.v2_progress_01_019, size = 11f, line = 14f, weight = 800, x = 12.29f),
                    V2Layout(id = "290:5966", name = "Rectangle", kind = "box", width = 22f, height = 62f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Outline, radius = 6f, x = 8.29f, y = 18f),
                    V2Layout(id = "290:5967", name = "T6", kind = "text", width = 14f, height = 14f, fill = StudyColor.Muted, text = R.string.v2_progress_01_020, size = 11f, line = 14f, weight = 700, x = 12.29f, y = 84f)
                )),
                V2Layout(id = "290:5968", name = "Bar T7", width = 38.57f, height = 121f, horizontal = "FILL", gap = 4f, cross = "CENTER", x = 222.86f, y = 15f, children = listOf(
                    V2Layout(id = "290:5969", name = "22", kind = "text", width = 14f, height = 14f, fill = StudyColor.Heading, text = R.string.v2_progress_01_021, size = 11f, line = 14f, weight = 800, x = 12.29f),
                    V2Layout(id = "290:5970", name = "Rectangle", kind = "box", width = 22f, height = 85f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Outline, radius = 6f, x = 8.29f, y = 18f),
                    V2Layout(id = "290:5971", name = "T7", kind = "text", width = 14f, height = 14f, fill = StudyColor.Muted, text = R.string.v2_progress_01_022, size = 11f, line = 14f, weight = 700, x = 12.29f, y = 107f)
                )),
                V2Layout(id = "290:5972", name = "Bar CN", width = 38.57f, height = 90f, horizontal = "FILL", gap = 4f, cross = "CENTER", x = 267.43f, y = 46f, children = listOf(
                    V2Layout(id = "290:5973", name = "14", kind = "text", width = 14f, height = 14f, fill = StudyColor.Heading, text = R.string.v2_progress_01_023, size = 11f, line = 14f, weight = 800, x = 12.29f),
                    V2Layout(id = "290:5974", name = "Rectangle", kind = "box", width = 22f, height = 54f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Outline, radius = 6f, x = 8.29f, y = 18f),
                    V2Layout(id = "290:5975", name = "CN", kind = "text", width = 16f, height = 14f, fill = StudyColor.Muted, text = R.string.v2_progress_01_024, size = 11f, line = 14f, weight = 700, x = 11.29f, y = 76f)
                ))
            ))
        )),
        V2Layout(id = "290:5976", name = "List / Tổng quan tuần", width = 342f, height = 175f, horizontal = "FILL", padding = listOf(16f, 4f, 16f, 4f), fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 24f, y = 471f, children = listOf(
            V2Layout(id = "290:5977", name = "Head", kind = "row", width = 306f, height = 34f, horizontal = "FILL", padding = listOf(0f, 10f, 0f, 6f), x = 18f, y = 6f, children = listOf(
                V2Layout(id = "290:5978", name = "Tổng quan tuần", kind = "text", width = 306f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_progress_01_025, size = 13f, line = 18f, weight = 800, y = 10f)
            )),
            V2Layout(id = "290:5979", name = "Rectangle", kind = "box", width = 306f, height = 1f, horizontal = "FILL", vertical = "FIXED", fill = StudyColor.Border, x = 18f, y = 40f),
            V2Layout(id = "290:5980", name = "Row / Từ duy nhất đã ôn", kind = "row", width = 306f, height = 42f, horizontal = "FILL", gap = 8f, padding = listOf(0f, 11f, 0f, 11f), cross = "CENTER", x = 18f, y = 41f, children = listOf(
                V2Layout(id = "290:5981", name = "Từ duy nhất đã ôn", kind = "text", width = 281f, height = 20f, horizontal = "FILL", fill = StudyColor.Text, text = R.string.v2_progress_01_026, size = 14f, line = 20f, y = 11f),
                V2Layout(id = "290:5982", name = "18", kind = "text", width = 17f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_progress_01_027, size = 14f, line = 20f, weight = 800, align = "RIGHT", x = 289f, y = 11f)
            )),
            V2Layout(id = "290:5983", name = "Rectangle", kind = "box", width = 306f, height = 1f, horizontal = "FILL", vertical = "FIXED", fill = StudyColor.Border, x = 18f, y = 83f),
            V2Layout(id = "290:5984", name = "Row / Bài hoàn thành", kind = "row", width = 306f, height = 42f, horizontal = "FILL", gap = 8f, padding = listOf(0f, 11f, 0f, 11f), cross = "CENTER", x = 18f, y = 84f, children = listOf(
                V2Layout(id = "290:5985", name = "Bài hoàn thành", kind = "text", width = 289f, height = 20f, horizontal = "FILL", fill = StudyColor.Text, text = R.string.v2_progress_01_028, size = 14f, line = 20f, y = 11f),
                V2Layout(id = "290:5986", name = "2", kind = "text", width = 9f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_progress_01_029, size = 14f, line = 20f, weight = 800, align = "RIGHT", x = 297f, y = 11f)
            )),
            V2Layout(id = "290:5987", name = "Rectangle", kind = "box", width = 306f, height = 1f, horizontal = "FILL", vertical = "FIXED", fill = StudyColor.Border, x = 18f, y = 126f),
            V2Layout(id = "290:5988", name = "Row / Độ chính xác", kind = "row", width = 306f, height = 42f, horizontal = "FILL", gap = 8f, padding = listOf(0f, 11f, 0f, 11f), cross = "CENTER", x = 18f, y = 127f, children = listOf(
                V2Layout(id = "290:5989", name = "Độ chính xác", kind = "text", width = 267f, height = 20f, horizontal = "FILL", fill = StudyColor.Text, text = R.string.v2_progress_01_030, size = 14f, line = 20f, y = 11f),
                V2Layout(id = "290:5990", name = "82%", kind = "text", width = 31f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_progress_01_031, size = 14f, line = 20f, weight = 800, align = "RIGHT", x = 275f, y = 11f)
            ))
        )),
        V2Layout(id = "290:5991", name = "Row / Đổi khóa xem tiến độ", kind = "row", width = 342f, height = 72f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, action = "COURSE-05", x = 24f, y = 660f, children = listOf(
            V2Layout(id = "I290:5991;263:2764", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Track, radius = 12f, x = 16f, y = 14f, children = listOf(
                V2Layout(id = "I290:5991;263:2764;263:2746", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "1ff7c.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I290:5991;263:2768", name = "Text", width = 218f, height = 42f, horizontal = "FILL", gap = 2f, x = 72f, y = 15f, children = listOf(
                V2Layout(id = "I290:5991;263:2769", name = "Luyện kỹ năng", kind = "text", width = 218f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_progress_01_032, line = 22f, weight = 800),
                V2Layout(id = "I290:5991;263:2770", name = "Từ vựng · Ngữ pháp · Phát âm", kind = "text", width = 218f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_progress_01_033, size = 13f, line = 18f, y = 24f)
            )),
            V2Layout(id = "I290:5991;263:2771", name = "Chevron", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "0e1b8.svg", x = 302f, y = 24f)
        ))
    ))
))

/** Figma V2: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-6033 */
internal fun progress_02(): V2Layout =
V2Layout(id = "290:6033", name = "PROGRESS-02 / Nhìn lại tháng này / V2 / 390", width = 390f, height = 844f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Surface, x = 616f, y = 140f, children = listOf(
    V2Layout(id = "290:6037", name = "Content / scroll", width = 390f, height = 700f, horizontal = "FILL", vertical = "FILL", gap = 14f, padding = listOf(24f, 16f, 24f, 24f), y = 44f, children = listOf(
        V2Layout(id = "290:6038", name = "Header", width = 342f, height = 83f, horizontal = "FILL", gap = 4f, x = 24f, y = 16f, children = listOf(
            V2Layout(id = "290:6039", name = "Tiến độ học tập", kind = "text", width = 342f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_progress_02_001, size = 13f, line = 18f, weight = 700),
            V2Layout(id = "290:6040", name = "Nhìn lại tháng này", kind = "text", width = 342f, height = 36f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_progress_02_002, size = 28f, line = 36f, weight = 800, y = 22f),
            V2Layout(id = "290:6041", name = "HSK 3.0 · Tháng 09/2026", kind = "text", width = 342f, height = 21f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_progress_02_003, size = 15f, line = 21f, y = 62f)
        )),
        V2Layout(id = "290:6042", name = "Segmented", kind = "row", width = 342f, height = 44f, horizontal = "FILL", gap = 4f, padding = listOf(4f, 4f, 4f, 4f), fill = StudyColor.Track, radius = 14f, x = 24f, y = 113f, children = listOf(
            V2Layout(id = "290:6043", name = "Seg / Tuần", kind = "row", width = 165f, height = 36f, horizontal = "FILL", padding = listOf(0f, 8f, 0f, 8f), main = "CENTER", radius = 10f, action = "PROGRESS-01", x = 4f, y = 4f, children = listOf(
                V2Layout(id = "290:6044", name = "Tuần", kind = "text", width = 32f, height = 20f, fill = StudyColor.Muted, text = R.string.v2_progress_02_004, size = 14f, line = 20f, weight = 700, x = 66.5f, y = 8f)
            )),
            V2Layout(id = "290:6045", name = "Seg / Tháng", kind = "row", width = 165f, height = 36f, horizontal = "FILL", padding = listOf(0f, 8f, 0f, 8f), main = "CENTER", fill = StudyColor.Surface, radius = 10f, x = 173f, y = 4f, children = listOf(
                V2Layout(id = "290:6046", name = "Tháng", kind = "text", width = 43f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_progress_02_005, size = 14f, line = 20f, weight = 800, x = 61f, y = 8f)
            ))
        )),
        V2Layout(id = "290:6047", name = "Stats", kind = "row", width = 342f, height = 70f, horizontal = "FILL", gap = 12f, x = 24f, y = 171f, children = listOf(
            V2Layout(id = "290:6048", name = "V2/StatTile", kind = "row", width = 165f, height = 70f, horizontal = "FILL", gap = 10f, padding = listOf(12f, 12f, 12f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, children = listOf(
                V2Layout(id = "I290:6048;263:2774", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "76bb3.svg", x = 14f, y = 23f),
                V2Layout(id = "I290:6048;263:2776", name = "Text", width = 103f, height = 42f, horizontal = "FILL", x = 48f, y = 14f, children = listOf(
                    V2Layout(id = "I290:6048;263:2777", name = "4 ngày", kind = "text", width = 86f, height = 26f, fill = StudyColor.Heading, text = R.string.v2_progress_02_006, size = 20f, line = 26f, weight = 800),
                    V2Layout(id = "I290:6048;263:2778", name = "Chuỗi học", kind = "text", width = 54f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_progress_02_007, size = 12f, line = 16f, weight = 700, y = 26f)
                ))
            )),
            V2Layout(id = "290:6056", name = "V2/StatTile", kind = "row", width = 165f, height = 70f, horizontal = "FILL", gap = 10f, padding = listOf(12f, 12f, 12f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 177f, children = listOf(
                V2Layout(id = "I290:6056;263:2774", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "24db7.svg", x = 14f, y = 23f),
                V2Layout(id = "I290:6056;263:2776", name = "Text", width = 103f, height = 42f, horizontal = "FILL", x = 48f, y = 14f, children = listOf(
                    V2Layout(id = "I290:6056;263:2777", name = "4 ngày", kind = "text", width = 50f, height = 26f, fill = StudyColor.Heading, text = R.string.v2_progress_02_008, size = 20f, line = 26f, weight = 800),
                    V2Layout(id = "I290:6056;263:2778", name = "Chuỗi học", kind = "text", width = 66f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_progress_02_009, size = 12f, line = 16f, weight = 700, y = 26f)
                ))
            ))
        )),
        V2Layout(id = "290:6065", name = "Chart", width = 342f, height = 202f, horizontal = "FILL", gap = 10f, padding = listOf(16f, 16f, 16f, 16f), fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 24f, y = 255f, children = listOf(
            V2Layout(id = "290:6066", name = "Phút học theo tuần", kind = "text", width = 306f, height = 20f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_progress_02_010, size = 14f, line = 20f, weight = 800, x = 18f, y = 18f),
            V2Layout(id = "290:6067", name = "Bars", kind = "row", width = 306f, height = 136f, horizontal = "FILL", gap = 6f, cross = "MAX", x = 18f, y = 48f, children = listOf(
                V2Layout(id = "290:6068", name = "Bar Tuần 1", width = 72f, height = 130f, horizontal = "FILL", gap = 4f, cross = "CENTER", y = 6f, children = listOf(
                    V2Layout(id = "290:6069", name = "110", kind = "text", width = 20f, height = 14f, fill = StudyColor.Heading, text = R.string.v2_progress_02_011, size = 11f, line = 14f, weight = 800, x = 26f),
                    V2Layout(id = "290:6070", name = "Rectangle", kind = "box", width = 22f, height = 94f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Outline, radius = 6f, x = 25f, y = 18f),
                    V2Layout(id = "290:6071", name = "Tuần 1", kind = "text", width = 35f, height = 14f, fill = StudyColor.Muted, text = R.string.v2_progress_02_012, size = 11f, line = 14f, weight = 700, x = 18.5f, y = 116f)
                )),
                V2Layout(id = "290:6072", name = "Bar Tuần 2", width = 72f, height = 136f, horizontal = "FILL", gap = 4f, cross = "CENTER", x = 78f, children = listOf(
                    V2Layout(id = "290:6073", name = "117", kind = "text", width = 20f, height = 14f, fill = StudyColor.Heading, text = R.string.v2_progress_02_013, size = 11f, line = 14f, weight = 800, x = 26f),
                    V2Layout(id = "290:6074", name = "Rectangle", kind = "box", width = 22f, height = 100f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Primary, radius = 6f, x = 25f, y = 18f),
                    V2Layout(id = "290:6075", name = "Tuần 2", kind = "text", width = 35f, height = 14f, fill = StudyColor.Muted, text = R.string.v2_progress_02_014, size = 11f, line = 14f, weight = 700, x = 18.5f, y = 122f)
                )),
                V2Layout(id = "290:6076", name = "Bar Tuần 3", width = 72f, height = 120f, horizontal = "FILL", gap = 4f, cross = "CENTER", x = 156f, y = 16f, children = listOf(
                    V2Layout(id = "290:6077", name = "98", kind = "text", width = 14f, height = 14f, fill = StudyColor.Heading, text = R.string.v2_progress_02_015, size = 11f, line = 14f, weight = 800, x = 29f),
                    V2Layout(id = "290:6078", name = "Rectangle", kind = "box", width = 22f, height = 84f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Outline, radius = 6f, x = 25f, y = 18f),
                    V2Layout(id = "290:6079", name = "Tuần 3", kind = "text", width = 35f, height = 14f, fill = StudyColor.Muted, text = R.string.v2_progress_02_016, size = 11f, line = 14f, weight = 700, x = 18.5f, y = 106f)
                )),
                V2Layout(id = "290:6080", name = "Bar Tuần 4", width = 72f, height = 117f, horizontal = "FILL", gap = 4f, cross = "CENTER", x = 234f, y = 19f, children = listOf(
                    V2Layout(id = "290:6081", name = "95", kind = "text", width = 14f, height = 14f, fill = StudyColor.Heading, text = R.string.v2_progress_02_017, size = 11f, line = 14f, weight = 800, x = 29f),
                    V2Layout(id = "290:6082", name = "Rectangle", kind = "box", width = 22f, height = 81f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Outline, radius = 6f, x = 25f, y = 18f),
                    V2Layout(id = "290:6083", name = "Tuần 4", kind = "text", width = 35f, height = 14f, fill = StudyColor.Muted, text = R.string.v2_progress_02_018, size = 11f, line = 14f, weight = 700, x = 18.5f, y = 103f)
                ))
            ))
        )),
        V2Layout(id = "290:6084", name = "List / Tổng quan tháng", width = 342f, height = 132f, horizontal = "FILL", padding = listOf(16f, 4f, 16f, 4f), fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 24f, y = 471f, children = listOf(
            V2Layout(id = "290:6085", name = "Head", kind = "row", width = 306f, height = 34f, horizontal = "FILL", padding = listOf(0f, 10f, 0f, 6f), x = 18f, y = 6f, children = listOf(
                V2Layout(id = "290:6086", name = "Tổng quan tháng", kind = "text", width = 306f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_progress_02_019, size = 13f, line = 18f, weight = 800, y = 10f)
            )),
            V2Layout(id = "290:6087", name = "Rectangle", kind = "box", width = 306f, height = 1f, horizontal = "FILL", vertical = "FIXED", fill = StudyColor.Border, x = 18f, y = 40f),
            V2Layout(id = "290:6088", name = "Row / Bài hoàn thành", kind = "row", width = 306f, height = 42f, horizontal = "FILL", gap = 8f, padding = listOf(0f, 11f, 0f, 11f), cross = "CENTER", x = 18f, y = 41f, children = listOf(
                V2Layout(id = "290:6089", name = "Bài hoàn thành", kind = "text", width = 289f, height = 20f, horizontal = "FILL", fill = StudyColor.Text, text = R.string.v2_progress_02_020, size = 14f, line = 20f, y = 11f),
                V2Layout(id = "290:6090", name = "8", kind = "text", width = 9f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_progress_02_021, size = 14f, line = 20f, weight = 800, align = "RIGHT", x = 297f, y = 11f)
            )),
            V2Layout(id = "290:6091", name = "Rectangle", kind = "box", width = 306f, height = 1f, horizontal = "FILL", vertical = "FIXED", fill = StudyColor.Border, x = 18f, y = 83f),
            V2Layout(id = "290:6092", name = "Row / Kỳ kiểm tra", kind = "row", width = 306f, height = 42f, horizontal = "FILL", gap = 8f, padding = listOf(0f, 11f, 0f, 11f), cross = "CENTER", x = 18f, y = 84f, children = listOf(
                V2Layout(id = "290:6093", name = "Kỳ kiểm tra", kind = "text", width = 231f, height = 20f, horizontal = "FILL", fill = StudyColor.Text, text = R.string.v2_progress_02_022, size = 14f, line = 20f, y = 11f),
                V2Layout(id = "290:6094", name = "2 · 80/100", kind = "text", width = 67f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_progress_02_023, size = 14f, line = 20f, weight = 800, align = "RIGHT", x = 239f, y = 11f)
            ))
        )),
        V2Layout(id = "290:6095", name = "V2/Banner", kind = "row", width = 342f, height = 94f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 14f, 14f, 14f), fill = StudyColor.BlueTint, stroke = StudyColor.Blue, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 24f, y = 617f, children = listOf(
            V2Layout(id = "I290:6095;282:4200", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.BlueTint, radius = 12f, x = 16f, y = 16f, children = listOf(
                V2Layout(id = "I290:6095;282:4200;263:2742", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "20772.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I290:6095;282:4204", name = "Text", width = 254f, height = 62f, horizontal = "FILL", gap = 2f, x = 72f, y = 16f, children = listOf(
                V2Layout(id = "I290:6095;282:4205", name = "Tiêu đề trạng thái", kind = "text", width = 254f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_progress_02_024, line = 22f, weight = 800),
                V2Layout(id = "I290:6095;282:4206", name = "Mô tả ngắn điều đã xảy ra và việc nên làm tiếp.", kind = "text", width = 254f, height = 38f, horizontal = "FILL", fill = StudyColor.Text, text = R.string.v2_progress_02_025, size = 13f, line = 19f, y = 24f)
            ))
        ))
    ))
))
