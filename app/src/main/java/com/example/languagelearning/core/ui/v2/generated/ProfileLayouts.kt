package com.example.languagelearning.core.ui.v2.generated

import com.example.languagelearning.R
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2Layout

/** Thông tin cá nhân */
internal fun profile_02(): V2Layout =
V2Layout(id = "297:8779", name = "PROFILE-02 / Thông tin cá nhân / V2 / 390", width = 390f, height = 844f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Surface, x = 616f, y = 140f, children = listOf(
    V2Layout(id = "297:8783", name = "Content / scroll", width = 390f, height = 694f, horizontal = "FILL", vertical = "FILL", gap = 16f, padding = listOf(24f, 12f, 24f, 24f), y = 44f, children = listOf(
        V2Layout(id = "297:8784", name = "V2/TopBar", kind = "row", width = 342f, height = 44f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 24f, y = 12f, children = listOf(
            V2Layout(id = "I297:8784;263:2809", name = "Back", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 12f, action = "back", children = listOf(
                V2Layout(id = "I297:8784;263:2810", name = "Icon/arrow-left", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "4459f.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I297:8784;263:2813", name = "Text", width = 286f, height = 38f, horizontal = "FILL", x = 56f, y = 3f, children = listOf(
                V2Layout(id = "I297:8784;263:2814", name = "Ôn tập HSK", kind = "text", width = 33f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_profile_02_001, size = 12f, line = 16f, weight = 700),
                V2Layout(id = "I297:8784;263:2815", name = "Thẻ 3 / 12", kind = "text", width = 138f, height = 22f, fill = StudyColor.Heading, text = R.string.v2_profile_02_002, line = 22f, weight = 800, y = 16f)
            ))
        )),
        V2Layout(id = "297:8798", name = "V2/Field", width = 342f, height = 101f, horizontal = "FILL", gap = 6f, x = 24f, y = 72f, children = listOf(
            V2Layout(id = "I297:8798;282:4146", name = "Email", kind = "text", width = 342f, height = 18f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_profile_02_003, size = 13f, line = 18f, weight = 800),
            V2Layout(id = "I297:8798;282:4147", name = "Box", kind = "row", width = 342f, height = 54f, horizontal = "FILL", gap = 8f, padding = listOf(14f, 13f, 14f, 13f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.PrimaryEdge, border = listOf(2f, 2f, 2f, 2f), radius = 14f, y = 24f, children = listOf(
                V2Layout(id = "I297:8798;282:4148", name = "an@example.com", kind = "text", width = 310f, height = 24f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_profile_02_004, size = 17f, weight = 700, x = 16f, y = 15f)
            )),
            V2Layout(id = "I297:8798;282:4149", name = "Mã OTP sẽ gửi đến địa chỉ này", kind = "text", width = 342f, height = 17f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_profile_02_005, size = 12f, line = 17f, y = 84f)
        )),
        V2Layout(id = "297:8803", name = "V2/InfoCard", width = 342f, height = 110f, horizontal = "FILL", gap = 10f, padding = listOf(16f, 16f, 16f, 16f), fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 24f, y = 189f, children = listOf(
            V2Layout(id = "I297:8803;282:4227", name = "Top", kind = "row", width = 306f, height = 44f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 18f, y = 18f, children = listOf(
                V2Layout(id = "I297:8803;282:4228", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Highlight, radius = 12f, children = listOf(
                    V2Layout(id = "I297:8803;282:4228;263:2738", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "b7cee.svg", x = 10f, y = 10f)
                )),
                V2Layout(id = "I297:8803;282:4232", name = "Text", width = 250f, height = 40f, horizontal = "FILL", x = 56f, y = 2f, children = listOf(
                    V2Layout(id = "I297:8803;282:4233", name = "Mô-đun 1", kind = "text", width = 250f, height = 17f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_profile_02_006, size = 12f, line = 17f, weight = 700),
                    V2Layout(id = "I297:8803;282:4234", name = "Làm quen & chào hỏi", kind = "text", width = 250f, height = 23f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_profile_02_007, size = 17f, line = 23f, weight = 800, y = 17f)
                ))
            )),
            V2Layout(id = "I297:8803;282:4235", name = "ZH01–04 · Pinyin, chào hỏi, giới thiệu, thông tin cá nhân", kind = "text", width = 306f, height = 20f, horizontal = "FILL", fill = StudyColor.Text, text = R.string.v2_profile_02_008, size = 14f, line = 20f, x = 18f, y = 72f)
        ))
    )),
    V2Layout(id = "297:8814", name = "Primary action", width = 390f, height = 82f, horizontal = "FILL", gap = 8f, padding = listOf(24f, 12f, 24f, 12f), fill = StudyColor.Surface, y = 738f, children = listOf(
        V2Layout(id = "297:8815", name = "CTA / Lưu thay đổi", width = 342f, height = 58f, horizontal = "FILL", gap = 8f, padding = listOf(16f, 16f, 16f, 16f), fill = StudyColor.Primary, stroke = StudyColor.PrimaryEdge, border = listOf(2f, 2f, 2f, 4f), radius = 12f, action = "PROFILE-01", x = 24f, y = 12f, children = listOf(
            V2Layout(id = "I297:8815;5:28", name = "Label", kind = "text", width = 306f, height = 20f, horizontal = "FILL", fill = StudyColor.OnPrimary, text = R.string.v2_profile_02_009, size = 14f, line = 20f, weight = 700, align = "CENTER", x = 18f, y = 18f)
        ))
    ))
))
/** Quyền chưa bật */
internal fun profile_04(): V2Layout =
V2Layout(id = "297:8887", name = "PROFILE-04 / Quyền chưa bật / V2 / 390", width = 390f, height = 844f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Surface, x = 1656f, y = 140f, children = listOf(
    V2Layout(id = "297:8891", name = "Content / scroll", width = 390f, height = 694f, horizontal = "FILL", vertical = "FILL", gap = 16f, padding = listOf(24f, 16f, 24f, 24f), main = "CENTER", cross = "CENTER", y = 44f, children = listOf(
        V2Layout(id = "297:8892", name = "V2/Hero", width = 342f, height = 174f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 24f, y = 157.5f, children = listOf(
            V2Layout(id = "I297:8892;282:4252", name = "Circle", kind = "row", width = 96f, height = 96f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.WarningTint, radius = 999f, x = 123f, children = listOf(
                V2Layout(id = "I297:8892;282:4253", name = "Icon", kind = "asset", width = 48f, height = 48f, horizontal = "FIXED", vertical = "FIXED", asset = "a976c.svg", x = 24f, y = 24f)
            )),
            V2Layout(id = "I297:8892;282:4256", name = "Tiêu đề rõ ràng", kind = "text", width = 342f, height = 32f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_profile_04_001, size = 24f, line = 32f, weight = 800, align = "CENTER", y = 108f),
            V2Layout(id = "I297:8892;282:4257", name = "Một câu giải thích ngắn gọn điều đang diễn ra.", kind = "text", width = 342f, height = 22f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_profile_04_002, size = 15f, line = 22f, align = "CENTER", y = 152f)
        )),
        V2Layout(id = "297:8901", name = "List / Mở Cài đặt thiết bị", width = 342f, height = 89f, horizontal = "FILL", padding = listOf(16f, 4f, 16f, 4f), fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 24f, y = 347.5f, children = listOf(
            V2Layout(id = "297:8902", name = "Head", kind = "row", width = 306f, height = 34f, horizontal = "FILL", padding = listOf(0f, 10f, 0f, 6f), x = 18f, y = 6f, children = listOf(
                V2Layout(id = "297:8903", name = "Mở Cài đặt thiết bị", kind = "text", width = 306f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_profile_04_003, size = 13f, line = 18f, weight = 800, y = 10f)
            )),
            V2Layout(id = "297:8904", name = "Rectangle", kind = "box", width = 306f, height = 1f, horizontal = "FILL", vertical = "FIXED", fill = StudyColor.Border, x = 18f, y = 40f),
            V2Layout(id = "297:8905", name = "Row / Study Chinese", kind = "row", width = 306f, height = 42f, horizontal = "FILL", gap = 8f, padding = listOf(0f, 11f, 0f, 11f), cross = "CENTER", x = 18f, y = 41f, children = listOf(
                V2Layout(id = "297:8906", name = "Study Chinese", kind = "text", width = 116f, height = 20f, horizontal = "FILL", fill = StudyColor.Text, text = R.string.v2_profile_04_004, size = 14f, line = 20f, y = 11f),
                V2Layout(id = "297:8907", name = "Thông báo · Camera · Micro", kind = "text", width = 182f, height = 20f, fill = StudyColor.Heading, text = R.string.v2_profile_04_005, size = 14f, line = 20f, weight = 800, align = "RIGHT", x = 124f, y = 11f)
            ))
        )),
        V2Layout(id = "297:8908", name = "V2/Banner", kind = "row", width = 342f, height = 76f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 14f, 14f, 14f), fill = StudyColor.BlueTint, stroke = StudyColor.Blue, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 24f, y = 452.5f, children = listOf(
            V2Layout(id = "I297:8908;282:4200", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.BlueTint, radius = 12f, x = 16f, y = 16f, children = listOf(
                V2Layout(id = "I297:8908;282:4200;263:2742", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "ca6d1.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I297:8908;282:4204", name = "Text", width = 254f, height = 43f, horizontal = "FILL", gap = 2f, x = 72f, y = 16f, children = listOf(
                V2Layout(id = "I297:8908;282:4205", name = "Tiêu đề trạng thái", kind = "text", width = 254f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_profile_04_006, line = 22f, weight = 800),
                V2Layout(id = "I297:8908;282:4206", name = "Mô tả ngắn điều đã xảy ra và việc nên làm tiếp.", kind = "text", width = 254f, height = 19f, horizontal = "FILL", fill = StudyColor.Text, text = R.string.v2_profile_04_007, size = 13f, line = 19f, y = 24f)
            ))
        ))
    )),
    V2Layout(id = "297:8918", name = "Primary action", width = 390f, height = 82f, horizontal = "FILL", gap = 8f, padding = listOf(24f, 12f, 24f, 12f), fill = StudyColor.Surface, y = 738f, children = listOf(
        V2Layout(id = "297:8919", name = "CTA / Về cài đặt", width = 342f, height = 58f, horizontal = "FILL", gap = 8f, padding = listOf(16f, 16f, 16f, 16f), fill = StudyColor.Primary, stroke = StudyColor.PrimaryEdge, border = listOf(2f, 2f, 2f, 4f), radius = 12f, action = "PROFILE-01", x = 24f, y = 12f, children = listOf(
            V2Layout(id = "I297:8919;5:28", name = "Label", kind = "text", width = 306f, height = 20f, horizontal = "FILL", fill = StudyColor.OnPrimary, text = R.string.v2_profile_04_008, size = 14f, line = 20f, weight = 700, align = "CENTER", x = 18f, y = 18f)
        ))
    ))
))
/** Giao diện của bạn */
internal fun profile_06(): V2Layout =
V2Layout(id = "297:8992", name = "PROFILE-06 / Giao diện của bạn / V2 / 390", width = 390f, height = 844f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Surface, x = 96f, y = 1200f, children = listOf(
    V2Layout(id = "297:8996", name = "Content / scroll", width = 390f, height = 694f, horizontal = "FILL", vertical = "FILL", gap = 12f, padding = listOf(24f, 12f, 24f, 24f), y = 44f, children = listOf(
        V2Layout(id = "297:8997", name = "V2/TopBar", kind = "row", width = 342f, height = 44f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 24f, y = 12f, children = listOf(
            V2Layout(id = "I297:8997;263:2809", name = "Back", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 12f, action = "back", children = listOf(
                V2Layout(id = "I297:8997;263:2810", name = "Icon/arrow-left", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "4459f.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I297:8997;263:2813", name = "Text", width = 286f, height = 38f, horizontal = "FILL", x = 56f, y = 3f, children = listOf(
                V2Layout(id = "I297:8997;263:2814", name = "Ôn tập HSK", kind = "text", width = 53f, height = 16f, fill = StudyColor.Muted, text = R.string.v2_profile_06_001, size = 12f, line = 16f, weight = 700),
                V2Layout(id = "I297:8997;263:2815", name = "Thẻ 3 / 12", kind = "text", width = 135f, height = 22f, fill = StudyColor.Heading, text = R.string.v2_profile_06_002, line = 22f, weight = 800, y = 16f)
            ))
        )),
        V2Layout(id = "297:9011", name = "Đổi màu, giữ nguyên hành trình học.", kind = "text", width = 342f, height = 20f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_profile_06_003, size = 14f, line = 20f, x = 24f, y = 68f),
        V2Layout(id = "297:9012", name = "Option / Theo hệ thống", kind = "row", width = 342f, height = 70f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.BlueTint, stroke = StudyColor.Blue, border = listOf(2f, 2f, 2f, 4f), radius = 16f, x = 24f, y = 100f, children = listOf(
            V2Layout(id = "I297:9012;282:4051", name = "Text", width = 310f, height = 40f, horizontal = "FILL", x = 16f, y = 14f, children = listOf(
                V2Layout(id = "I297:9012;282:4052", name = "Xin chào", kind = "text", width = 310f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_profile_06_004, line = 22f, weight = 800),
                V2Layout(id = "I297:9012;282:4053", name = "Mô tả ngắn", kind = "text", width = 310f, height = 18f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_profile_06_005, size = 13f, line = 18f, y = 22f)
            ))
        )),
        V2Layout(id = "297:9020", name = "Option / Sáng", kind = "row", width = 342f, height = 52f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 4f), radius = 16f, x = 24f, y = 182f, children = listOf(
            V2Layout(id = "I297:9020;282:4043", name = "Text", width = 310f, height = 22f, horizontal = "FILL", x = 16f, y = 14f, children = listOf(
                V2Layout(id = "I297:9020;282:4044", name = "Xin chào", kind = "text", width = 310f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_profile_06_006, line = 22f, weight = 800)
            ))
        )),
        V2Layout(id = "297:9028", name = "Option / Tối", kind = "row", width = 342f, height = 52f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 12f, 14f, 12f), cross = "CENTER", fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 4f), radius = 16f, x = 24f, y = 246f, children = listOf(
            V2Layout(id = "I297:9028;282:4043", name = "Text", width = 310f, height = 22f, horizontal = "FILL", x = 16f, y = 14f, children = listOf(
                V2Layout(id = "I297:9028;282:4044", name = "Xin chào", kind = "text", width = 310f, height = 22f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_profile_06_007, line = 22f, weight = 800)
            ))
        )),
        V2Layout(id = "297:9036", name = "V2/InfoCard", width = 342f, height = 110f, horizontal = "FILL", gap = 10f, padding = listOf(16f, 16f, 16f, 16f), fill = StudyColor.Surface, stroke = StudyColor.Border, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 24f, y = 310f, children = listOf(
            V2Layout(id = "I297:9036;282:4227", name = "Top", kind = "row", width = 306f, height = 44f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 18f, y = 18f, children = listOf(
                V2Layout(id = "I297:9036;282:4228", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.Highlight, radius = 12f, children = listOf(
                    V2Layout(id = "I297:9036;282:4228;263:2738", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "b7cee.svg", x = 10f, y = 10f)
                )),
                V2Layout(id = "I297:9036;282:4232", name = "Text", width = 250f, height = 40f, horizontal = "FILL", x = 56f, y = 2f, children = listOf(
                    V2Layout(id = "I297:9036;282:4233", name = "Mô-đun 1", kind = "text", width = 250f, height = 17f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_profile_06_008, size = 12f, line = 17f, weight = 700),
                    V2Layout(id = "I297:9036;282:4234", name = "Làm quen & chào hỏi", kind = "text", width = 250f, height = 23f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_profile_06_009, size = 17f, line = 23f, weight = 800, y = 17f)
                ))
            )),
            V2Layout(id = "I297:9036;282:4235", name = "ZH01–04 · Pinyin, chào hỏi, giới thiệu, thông tin cá nhân", kind = "text", width = 306f, height = 20f, horizontal = "FILL", fill = StudyColor.Text, text = R.string.v2_profile_06_010, size = 14f, line = 20f, x = 18f, y = 72f)
        ))
    )),
    V2Layout(id = "297:9047", name = "Primary action", width = 390f, height = 82f, horizontal = "FILL", gap = 8f, padding = listOf(24f, 12f, 24f, 12f), fill = StudyColor.Surface, y = 738f, children = listOf(
        V2Layout(id = "297:9048", name = "CTA / Áp dụng", width = 342f, height = 58f, horizontal = "FILL", gap = 8f, padding = listOf(16f, 16f, 16f, 16f), fill = StudyColor.Primary, stroke = StudyColor.PrimaryEdge, border = listOf(2f, 2f, 2f, 4f), radius = 12f, action = "PROFILE-01", x = 24f, y = 12f, children = listOf(
            V2Layout(id = "I297:9048;5:28", name = "Label", kind = "text", width = 306f, height = 20f, horizontal = "FILL", fill = StudyColor.OnPrimary, text = R.string.v2_profile_06_011, size = 14f, line = 20f, weight = 700, align = "CENTER", x = 18f, y = 18f)
        ))
    ))
))
/** Đăng xuất tài khoản? */
internal fun profile_07(): V2Layout =
V2Layout(id = "297:9051", name = "PROFILE-07 / Đăng xuất tài khoản? / V2 / 390", width = 390f, height = 844f, horizontal = "FIXED", vertical = "FIXED", fill = StudyColor.Surface, x = 616f, y = 1200f, children = listOf(
    V2Layout(id = "297:9055", name = "Content / scroll", width = 390f, height = 630f, horizontal = "FILL", vertical = "FILL", gap = 16f, padding = listOf(24f, 16f, 24f, 24f), main = "CENTER", cross = "CENTER", y = 44f, children = listOf(
        V2Layout(id = "297:9056", name = "V2/Hero", width = 342f, height = 174f, horizontal = "FILL", gap = 12f, cross = "CENTER", x = 24f, y = 169f, children = listOf(
            V2Layout(id = "I297:9056;282:4259", name = "Circle", kind = "row", width = 96f, height = 96f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.DangerTint, radius = 999f, x = 123f, children = listOf(
                V2Layout(id = "I297:9056;282:4260", name = "Icon", kind = "asset", width = 48f, height = 48f, horizontal = "FIXED", vertical = "FIXED", asset = "c71cf.svg", x = 24f, y = 24f)
            )),
            V2Layout(id = "I297:9056;282:4263", name = "Tiêu đề rõ ràng", kind = "text", width = 342f, height = 32f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_profile_07_001, size = 24f, line = 32f, weight = 800, align = "CENTER", y = 108f),
            V2Layout(id = "I297:9056;282:4264", name = "Một câu giải thích ngắn gọn điều đang diễn ra.", kind = "text", width = 342f, height = 22f, horizontal = "FILL", fill = StudyColor.Muted, text = R.string.v2_profile_07_002, size = 15f, line = 22f, align = "CENTER", y = 152f)
        )),
        V2Layout(id = "297:9066", name = "V2/Banner", kind = "row", width = 342f, height = 94f, horizontal = "FILL", gap = 12f, padding = listOf(14f, 14f, 14f, 14f), fill = StudyColor.WarningTint, stroke = StudyColor.Warning, border = listOf(2f, 2f, 2f, 2f), radius = 16f, x = 24f, y = 359f, children = listOf(
            V2Layout(id = "I297:9066;282:4184", name = "Badge", kind = "row", width = 44f, height = 44f, horizontal = "FIXED", vertical = "FIXED", main = "CENTER", cross = "CENTER", fill = StudyColor.WarningTint, radius = 12f, x = 16f, y = 16f, children = listOf(
                V2Layout(id = "I297:9066;282:4184;263:2754", name = "Icon", kind = "asset", width = 24f, height = 24f, horizontal = "FIXED", vertical = "FIXED", asset = "9b81c.svg", x = 10f, y = 10f)
            )),
            V2Layout(id = "I297:9066;282:4188", name = "Text", width = 254f, height = 62f, horizontal = "FILL", gap = 2f, x = 72f, y = 16f, children = listOf(
                V2Layout(id = "I297:9066;282:4189", name = "Tiêu đề trạng thái", kind = "text", width = 254f, height = 22f, horizontal = "FILL", fill = StudyColor.Warning, text = R.string.v2_profile_07_003, line = 22f, weight = 800),
                V2Layout(id = "I297:9066;282:4190", name = "Mô tả ngắn điều đã xảy ra và việc nên làm tiếp.", kind = "text", width = 254f, height = 38f, horizontal = "FILL", fill = StudyColor.Text, text = R.string.v2_profile_07_004, size = 13f, line = 19f, y = 24f)
            ))
        ))
    )),
    V2Layout(id = "297:9078", name = "Primary action", width = 390f, height = 146f, horizontal = "FILL", gap = 8f, padding = listOf(24f, 12f, 24f, 12f), fill = StudyColor.Surface, y = 674f, children = listOf(
        V2Layout(id = "297:9079", name = "CTA / Đăng xuất", width = 342f, height = 58f, horizontal = "FILL", gap = 8f, padding = listOf(16f, 16f, 16f, 16f), fill = StudyColor.Error, stroke = StudyColor.PrimaryEdge, border = listOf(2f, 2f, 2f, 4f), radius = 12f, action = "AUTH-01", x = 24f, y = 12f, children = listOf(
            V2Layout(id = "I297:9079;7:11", name = "Label", kind = "text", width = 306f, height = 20f, horizontal = "FILL", fill = StudyColor.Surface, text = R.string.v2_profile_07_005, size = 14f, line = 20f, weight = 700, align = "CENTER", x = 18f, y = 18f)
        )),
        V2Layout(id = "297:9082", name = "Secondary / Quay lại", width = 342f, height = 56f, horizontal = "FILL", gap = 8f, padding = listOf(16f, 16f, 16f, 16f), fill = StudyColor.Surface, stroke = StudyColor.Outline, border = listOf(2f, 2f, 2f, 2f), radius = 12f, action = "PROFILE-01", x = 24f, y = 78f, children = listOf(
            V2Layout(id = "I297:9082;7:13", name = "Label", kind = "text", width = 306f, height = 20f, horizontal = "FILL", fill = StudyColor.Heading, text = R.string.v2_profile_07_006, size = 14f, line = 20f, weight = 700, align = "CENTER", x = 18f, y = 18f)
        ))
    ))
))
