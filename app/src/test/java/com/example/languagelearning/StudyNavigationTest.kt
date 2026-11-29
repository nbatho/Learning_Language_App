package com.example.languagelearning

import com.example.languagelearning.app.navigation.*
import org.junit.Assert.*
import org.junit.Test

class StudyNavigationTest {
    @Test fun courseSelectionMapsAllFourLearningTabs() {
        val tabs = listOf("HOME-01", "COURSE-04", "REVIEW-01", "LOOKUP-01", "PROFILE-01")
        assertEquals(listOf("HOME-02", "COURSE-06", "REVIEW-09", "LOOKUP-11", "PROFILE-01"),
            tabs.map { tabRoute(it, StudyCourse.IELTS) })
        assertEquals(tabs, tabs.map { tabRoute(it, StudyCourse.HSK) })
    }

    @Test fun sharedDestinationsDoNotResetTheChosenCourse() {
        listOf("PROFILE-01", "PLAN-05", "PROGRESS-01", "TEST-01", "CHAT-01", "COURSE-05")
            .forEach { assertNull(courseForRoute(it)) }
        assertEquals(StudyCourse.IELTS, courseForRoute("HOME-02"))
        assertEquals(StudyCourse.HSK, courseForRoute("HOME-01"))
    }

    @Test fun savedLanguageMapsOldTabLinksInBothDirections() {
        val chinese = listOf("HOME-01", "COURSE-04", "REVIEW-01", "LOOKUP-01")
        val english = listOf("HOME-02", "COURSE-06", "REVIEW-09", "LOOKUP-11")
        assertEquals(english, chinese.map { tabRoute(it, studyCourseForLanguage("en")) })
        assertEquals(chinese, english.map { tabRoute(it, studyCourseForLanguage("zh")) })
        assertEquals(StudyCourse.HSK, studyCourseForLanguage(null))
    }

    @Test fun learningAndPersonalToolsHighlightTheirOwningTab() {
        listOf("practice", "assessment", "chat").forEach { assertEquals("COURSE-04", selectedTabForFeature(it)) }
        assertEquals("PROFILE-01", selectedTabForFeature("progress"))
        assertEquals("HOME-01", selectedTabForFeature("planner"))
    }
}
