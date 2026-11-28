package com.example.languagelearning

import com.example.languagelearning.app.navigation.studyScreens
import com.example.languagelearning.app.navigation.registeredDestinations
import com.example.languagelearning.core.ui.v2.generated.v2Layouts
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.PlanTask
import com.example.languagelearning.feature.planner.taskOpeningRoute
import org.junit.Assert.*
import org.junit.Test

class FigmaV2CoverageTest {
    @Test fun liveNavigationIncludesOnlyBoundDestinations() {
        val expected = studyScreens.first().copy(destination = { _, _ -> })
        val fixture = studyScreens.first { it.route == "LOOKUP-06" }
        val definitions = listOf(expected, fixture)
        assertEquals(listOf(expected), registeredDestinations(definitions, catalogMode = false))
        assertEquals(definitions, registeredDestinations(definitions, catalogMode = true))
    }


    @Test fun plannedActivitiesKeepTheirBackendResourceIdentifiers() {
        val course = Course("course", "en", "IELTS", "", "published", emptyMap())
        val task = PlanTask("task", "plan", "Bài luyện", "", "", "scheduled", 1, "lesson", "learn", 10)
        assertEquals("LESSON-07?courseId=course&lessonId=learn", taskOpeningRoute(task, course))
        assertEquals("TEST-01?courseId=course&assessmentId=test",
            taskOpeningRoute(task.copy(kind = "assessment", assessmentId = "test"), course))
        assertEquals("PRACTICE-04?courseId=course&pronunciationTaskId=sentence",
            taskOpeningRoute(task.copy(kind = "pronunciation", pronunciationTaskId = "sentence"), course))
        assertNull(taskOpeningRoute(task.copy(kind = "pronunciation"), course))
    }

    @Test fun everyFigmaFrameHasNativeContentAndAllPrototypeTargetsExist() {
        val routes = studyScreens.map { it.route }
        assertEquals(165, routes.size) // Includes native learning preferences, security and self-practice (PROFILE-10, PROFILE-11, PRACTICE-23) in addition to the design frames.
        assertEquals(routes.size, routes.distinct().size)
        assertEquals(160, v2Layouts.size) // PROFILE-01 has its own state-bound native implementation.
        v2Layouts.forEach { (route, factory) ->
            assertTrue(route, route in routes)
            val root = factory()
            assertTrue(route, root.children.any { it.name.startsWith("Content") && it.children.isNotEmpty() })
            fun check(node: com.example.languagelearning.core.ui.v2.V2Layout) {
                if (node.action.isNotEmpty() && node.action != "back" && !node.action.startsWith("operation:")) {
                    assertTrue("$route → ${node.action}", node.action in routes)
                }
                node.children.forEach(::check)
            }
            check(root)
        }
    }
}
