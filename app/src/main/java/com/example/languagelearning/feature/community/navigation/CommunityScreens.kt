package com.example.languagelearning.feature.community.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.community.screens.*

val communityScreens = listOf(
    ScreenEntry("COMMUNITY-01", "Học cùng nhau", "community", true) { CommunityHomeScreen(it) },
    ScreenEntry("COMMUNITY-02", "HSK · Những bước đầu", "community", false) { GroupScreen(it, state = GroupLanguage.Chinese) },
    ScreenEntry("COMMUNITY-03", "Chào mừng bạn vào nhóm", "community", false) { JoinedGroupScreen(it) },
    ScreenEntry("COMMUNITY-04", "Chia sẻ với nhóm", "community", false) { CreatePostScreen(it) },
    ScreenEntry("COMMUNITY-05", "Cùng trao đổi", "community", false) { DiscussionScreen(it) },
    ScreenEntry("COMMUNITY-06", "Bài viết của bạn", "community", false) { MyPostScreen(it) },
    ScreenEntry("COMMUNITY-07", "Xóa bài viết này?", "community", false) { DeleteContentScreen(it, state = DeleteContentTarget.Post) },
    ScreenEntry("COMMUNITY-08", "Báo cáo nội dung", "community", false) { ReportContentScreen(it) },
    ScreenEntry("COMMUNITY-09", "Bình luận đã gửi", "community", false) { SubmissionResultScreen(it, state = CommunitySubmission.Comment) },
    ScreenEntry("COMMUNITY-10", "Đã nhận báo cáo", "community", false) { SubmissionResultScreen(it, state = CommunitySubmission.Report) },
    ScreenEntry("COMMUNITY-11", "IELTS · Study together", "community", false) { GroupScreen(it, state = GroupLanguage.English) },
    ScreenEntry("COMMUNITY-12", "Xóa bình luận này?", "community", false) { DeleteContentScreen(it, state = DeleteContentTarget.Comment) },
)
