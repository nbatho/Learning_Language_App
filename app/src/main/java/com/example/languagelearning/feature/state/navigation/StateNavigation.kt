package com.example.languagelearning.feature.state.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.feature.state.screens.*

/** Stable Figma IDs, named by destination meaning. */
object StateRoutes {
    const val LoadingCourses = "STATE-01"
    const val EmptyReview = "STATE-02"
    const val RequestErrorLoad = "STATE-03"
    const val Offline = "STATE-04"
    const val RequestErrorSend = "STATE-05"
    const val ConflictCard = "STATE-06"
    const val ConflictPlan = "STATE-07"
}

val stateScreens = listOf(
    ScreenDefinition(route = StateRoutes.LoadingCourses, title = "Đang tải khóa học", feature = "state", showBottomBar = true) { LoadingCoursesScreen(it) },
    ScreenDefinition(route = StateRoutes.EmptyReview, title = "Chưa có thẻ ôn", feature = "state", showBottomBar = true) { EmptyReviewScreen(it) },
    ScreenDefinition(route = StateRoutes.RequestErrorLoad, title = "Không tải được dữ liệu", feature = "state", showBottomBar = false) { RequestErrorScreen(it, state = FailedRequest.Load) },
    ScreenDefinition(route = StateRoutes.Offline, title = "Bạn đang ngoại tuyến", feature = "state", showBottomBar = true) { OfflineScreen(it) },
    ScreenDefinition(route = StateRoutes.RequestErrorSend, title = "Chưa gửi được", feature = "state", showBottomBar = false) { RequestErrorScreen(it, state = FailedRequest.Send) },
    ScreenDefinition(route = StateRoutes.ConflictCard, title = "Thẻ đã thay đổi", feature = "state", showBottomBar = false) { ConflictScreen(it, state = ConflictTarget.Card) },
    ScreenDefinition(route = StateRoutes.ConflictPlan, title = "Kế hoạch đã được sửa", feature = "state", showBottomBar = false) { ConflictScreen(it, state = ConflictTarget.Plan) },
)
