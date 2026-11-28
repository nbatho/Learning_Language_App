package com.example.languagelearning

import com.example.languagelearning.app.navigation.studyScreens
import com.example.languagelearning.app.navigation.liveStudyScreens
import com.example.languagelearning.core.ui.v2.generated.v2Layouts
import org.junit.Assert.*
import org.junit.Test

class FigmaV2CoverageTest {
    @Test fun everyFigmaFrameHasNativeContentAndAllPrototypeTargetsExist() {
        val routes = studyScreens.map { it.route }
        assertEquals(165, routes.size) // Includes native learning preferences, security and self-practice (PROFILE-10, PROFILE-11, PRACTICE-23) in addition to the design frames.
        assertEquals(routes.size, routes.distinct().size)
        assertEquals(160, v2Layouts.size) // PROFILE-01 has its own state-bound native implementation.
        val liveRoutes = liveStudyScreens.map { it.route }.toSet()
        assertTrue(liveRoutes.intersect(setOf("HANZI-05", "HANZI-05B", "HANZI-07", "LOOKUP-04",
            "LOOKUP-05", "LOOKUP-06", "LOOKUP-07", "TEST-11", "TEST-16", "TEST-17")).isEmpty())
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
