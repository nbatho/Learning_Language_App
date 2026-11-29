package com.example.languagelearning

import android.graphics.Bitmap
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.languagelearning.app.di.DefaultAppContainer
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PlannerRepository
import com.example.languagelearning.feature.planner.PlannerRoute
import java.io.File
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PlannerV2UiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun previewsBeforeConfirmationAndKeepsProgressWhenPaused() {
        val user = User("planner-test", "An", null, timezone = "Asia/Ho_Chi_Minh")
        val course = Course("planner-course", "zh", "HSK 3.0", "Nền tảng", "published", emptyMap())
        var planned: StudyPlan? = null
        var generated = 0
        var previews = 0
        var rescheduled = 0
        val start = Instant.now().plusSeconds(86_400).toString()
        var taskStartsAt = start
        var taskEndsAt = Instant.parse(start).plusSeconds(1_200).toString()
        val title = "Bài nghe chào hỏi"
        compose.setContent {
            val context = LocalContext.current
            val repository = remember {
                val fallback = DefaultAppContainer(context).planner
                object : PlannerRepository by fallback {
                    override suspend fun getPlan(courseId: String) = planned ?: throw AppException("NOT_FOUND", "No plan", status = 404)
                    override suspend fun listTasks(courseId: String, from: String, to: String): List<PlanTask> =
                        if (generated == 0) emptyList() else listOf(PlanTask("one", "plan", title, taskStartsAt, taskEndsAt,
                            "scheduled", 1 + rescheduled, "lesson", "lesson", 20))
                    override suspend fun saveGoals(courseId: String, command: SaveGoalsCommand) =
                        StudyPlan("plan", courseId, "draft", user.timezone, command.weeklyMinutes, emptyList(),
                            requireNotNull(command.targetDate), 0, 0, 1, command.assessmentCycle).also { planned = it }
                    override suspend fun updateAvailability(courseId: String, command: UpdateAvailabilityCommand) =
                        getPlan(courseId).copy(availability = command.windows, version = 2).also { planned = it }
                    override suspend fun previewTasks(courseId: String, command: GenerateTasksCommand): List<SuggestedPlanTask> {
                        previews++
                        return listOf(SuggestedPlanTask("lesson", title, 20, start))
                    }
                    override suspend fun generateTasks(courseId: String, command: GenerateTasksCommand): List<PlanTask> {
                        generated++
                        planned = getPlan(courseId).copy(status = "active", totalTasks = 1, version = 3)
                        return listTasks(courseId, command.from, command.to)
                    }
                    override suspend fun rescheduleTask(taskId: String, command: RescheduleTaskCommand): PlanTask {
                        taskStartsAt = command.startsAt
                        taskEndsAt = command.endsAt
                        assertEquals(1, command.expectedVersion)
                        rescheduled++
                        return listTasks(course.id, "", "").single()
                    }
                    override suspend fun pausePlan(courseId: String) = getPlan(courseId).copy(status = "paused").also { planned = it }
                    override suspend fun resumePlan(courseId: String) = getPlan(courseId).copy(status = "active").also { planned = it }
                }
            }
            StudyChineseTheme { PlannerRoute(ScreenActions.Preview, repository, user, course, null, null) }
        }

        capture("planner-intro")
        click("Tạo kế hoạch")
        compose.onNode(hasSetTextAction()).performTextInput("60")
        click("Mỗi tuần")
        capture("planner-goal")
        click("Chọn thời gian rảnh")
        click("Thêm khung giờ")
        click("Thêm vào lịch")
        capture("planner-availability")
        click("Xem lịch đề xuất")
        compose.onNodeWithText("Lịch hiện tại chưa đủ").assertExists()
        capture("planner-insufficient")
        click("Xem lịch trong thời gian hiện có")
        compose.onNodeWithText("Lịch dành cho bạn").assertExists()
        compose.onNodeWithText(title).assertExists()
        compose.runOnIdle {
            assertEquals("weekly", planned?.assessmentCycle)
            assertEquals(1, previews)
            assertEquals(0, generated)
        }
        capture("planner-preview")
        click("Xác nhận kế hoạch")
        compose.onNodeWithText("Kế hoạch của bạn").assertExists()
        compose.runOnIdle { assertEquals(1, generated) }
        click(title)
        click("Dời buổi học")
        compose.onNodeWithText("Chọn giờ rảnh mới").assertExists()
        capture("planner-reschedule")
        click("Xác nhận dời buổi")
        compose.runOnIdle { assertEquals(1, rescheduled) }
        capture("planner-active")
        click("Tạm dừng kế hoạch")
        capture("planner-pause-confirm")
        click("Xác nhận tạm dừng")
        compose.onNodeWithText("Kế hoạch đã tạm dừng").assertExists()
        compose.onNodeWithText("0 / 1").assertExists()
        capture("planner-paused")
        click("Tiếp tục kế hoạch")
        compose.onNodeWithText("Kế hoạch của bạn").assertExists()
    }

    private fun capture(name: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val folder = File(requireNotNull(context.getExternalFilesDir(null)), "learning-api-qa").apply { mkdirs() }
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(folder, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun click(label: String) {
        compose.waitUntil(10_000) { compose.onAllNodes(hasText(label) and hasClickAction()).fetchSemanticsNodes().size == 1 }
        val node = compose.onNode(hasText(label) and hasClickAction())
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
    }
}
