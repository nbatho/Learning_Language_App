package com.example.languagelearning.feature.course.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.course.screens.*

val courseScreens = listOf(
    ScreenEntry("COURSE-01", "Bạn muốn học gì?", "course", false) { ChooseCourseScreen(it) },
    ScreenEntry("COURSE-02", "HSK 3.0 Nền tảng cấp 1", "course", false) { HskCourseDetailScreen(it) },
    ScreenEntry("COURSE-03", "IELTS Academic", "course", false) { IeltsCourseDetailScreen(it) },
    ScreenEntry("COURSE-04", "Khóa học của bạn", "course", true) { MyCoursesScreen(it) },
    ScreenEntry("COURSE-05", "Chuyển khóa học", "course", false) { SwitchCourseScreen(it) },
    ScreenEntry("COURSE-06", "Khóa học của bạn", "course", true) { MyCoursesScreen(it, ielts = true) },
    ScreenEntry("COURSE-07", "Lộ trình IELTS", "course", false) { IeltsRoadmapScreen(it) },
)
