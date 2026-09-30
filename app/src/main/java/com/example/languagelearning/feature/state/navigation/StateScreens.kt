package com.example.languagelearning.feature.state.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.state.screens.*

val stateScreens = listOf(
    ScreenEntry("STATE-01", "Đang tải khóa học", "state", true) { LoadingCoursesScreen(it) },
    ScreenEntry("STATE-02", "Chưa có thẻ ôn", "state", true) { EmptyReviewScreen(it) },
    ScreenEntry("STATE-03", "Không tải được dữ liệu", "state", false) { RequestErrorScreen(it, state = FailedRequest.Load) },
    ScreenEntry("STATE-04", "Bạn đang ngoại tuyến", "state", true) { OfflineScreen(it) },
    ScreenEntry("STATE-05", "Chưa gửi được", "state", false) { RequestErrorScreen(it, state = FailedRequest.Send) },
    ScreenEntry("STATE-06", "Thẻ đã thay đổi", "state", false) { ConflictScreen(it, state = ConflictTarget.Card) },
    ScreenEntry("STATE-07", "Kế hoạch đã được sửa", "state", false) { ConflictScreen(it, state = ConflictTarget.Plan) },
)
