package com.example.languagelearning

import com.example.languagelearning.feature.exercise.*
import com.example.languagelearning.domain.error.AppException
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExerciseViewModelTest {
    private fun model(server: TestExerciseServer, drafts: TestExerciseDrafts) = ExerciseViewModel(server, server, server, drafts).apply { initialize("user") }
    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }
    @Test fun lostResponseAndProcessRecreationReplaySameDurableRequest() = run {
        val server = TestExerciseServer().apply { loseResponse = true }
        val drafts = TestExerciseDrafts()
        val first = model(server, drafts)
        first.open("lesson"); advanceUntilIdle()
        first.select("a"); first.submit(); first.submit(); advanceUntilIdle()
        assertEquals(1, server.submissions.size)
        assertTrue(first.state.value.pending)
        val saved = drafts.values["user" to "lesson"]?.pending
        assertEquals(server.submissions.single(), saved)
        first.select("b")
        assertEquals(listOf("a"), first.state.value.selectedIds)
        val restored = model(server, drafts)
        restored.open("lesson"); advanceUntilIdle()
        assertEquals("e1", restored.state.value.exercise?.id)
        assertTrue(restored.state.value.pending)
        restored.submit(); advanceUntilIdle()
        assertEquals(saved, server.submissions.last())
        assertFalse(restored.state.value.feedback!!.correct)
        assertNull(drafts.values["user" to "lesson"]?.pending)
        assertEquals(1, restored.state.value.session!!.answeredExerciseIds.size)
    }
    @Test fun explicitQuestionRetryHasNewIdAndParentButNeverChangesFirstScore() = run {
        val server = TestExerciseServer()
        val vm = model(server, TestExerciseDrafts())
        vm.open("lesson"); advanceUntilIdle()
        vm.select("a"); vm.submit(); advanceUntilIdle()
        val firstAnswer = vm.state.value.feedback!!
        val firstRequest = server.submissions.single().clientRequestId
        vm.retryQuestion(); vm.select("b"); vm.submit(); advanceUntilIdle()
        val retry = server.submissions.last()
        assertEquals(firstAnswer.answerId, retry.retryOfAnswerId)
        assertNotEquals(firstRequest, retry.clientRequestId)
        assertTrue(vm.state.value.feedback!!.correct)
        assertEquals(0, vm.state.value.session!!.correctCount)
        vm.next(); advanceUntilIdle()
        assertEquals("e2", vm.state.value.exercise!!.id)
        vm.select("t1"); vm.select("t2")
        assertTrue(canSubmit(vm.state.value))
        vm.submit(); advanceUntilIdle(); vm.next(); advanceUntilIdle()
        assertTrue(vm.state.value.finished)
        assertEquals(1, vm.state.value.session!!.correctCount)
        assertEquals(2, vm.state.value.session!!.totalCount)
    }
    @Test fun resumedSessionSkipsAnsweredQuestionsWithoutInventingFeedback() = run {
        val server = TestExerciseServer()
        server.startPracticeSession("lesson", 1, "other-device")
        server.session = server.session!!.copy(answeredExerciseIds = listOf("e1"), correctCount = 1)
        val vm = model(server, TestExerciseDrafts())
        vm.open("lesson"); advanceUntilIdle()
        assertEquals("e2", vm.state.value.exercise?.id)
        assertNull(vm.state.value.feedback)
        assertEquals(1, vm.state.value.session?.correctCount)
    }
    @Test fun aTargetedQuestionReopensTheLatestAnswerWithoutTakingTheNextQuestion() = run {
        val server = TestExerciseServer()
        val drafts = TestExerciseDrafts()
        val vm = model(server, drafts)
        vm.open("lesson"); advanceUntilIdle()
        vm.select("a"); vm.submit(); advanceUntilIdle()
        val first = vm.state.value.feedback!!
        vm.next(); advanceUntilIdle()
        server.session = server.session!!.copy(latestAnswerIds = mapOf("e1" to first.answerId))

        vm.open("lesson", force = true, exerciseId = "e1"); advanceUntilIdle()
        assertEquals("e1", vm.state.value.exercise?.id)
        vm.select("b"); vm.submit(); advanceUntilIdle()
        assertEquals(first.answerId, server.submissions.last().retryOfAnswerId)
        assertEquals(0, vm.state.value.session!!.correctCount)
    }

    @Test fun writingEntrySelectsAnExerciseOfTheRequestedType() = run {
        val vm = model(TestExerciseServer(), TestExerciseDrafts())
        vm.open("lesson", exerciseType = "ordering"); advanceUntilIdle()
        assertEquals("e2", vm.state.value.exercise?.id)
    }

    @Test fun selectionUsesIdsEvenWhenWordsAreIdenticalAndSurvivesReopening() = run {
        val server = TestExerciseServer()
        val drafts = TestExerciseDrafts()
        val vm = model(server, drafts)
        vm.open("lesson"); advanceUntilIdle()
        vm.select("b"); advanceUntilIdle()
        val restored = model(server, drafts)
        restored.open("lesson"); advanceUntilIdle()
        assertEquals(listOf("b"), restored.state.value.selectedIds)
        restored.submit(); advanceUntilIdle()
        assertTrue(restored.state.value.feedback!!.correct)
    }
    @Test fun failedDiskWritePreventsMutationAndUnsupportedQuestionCannotBeSubmitted() = run {
        val server = TestExerciseServer()
        val drafts = TestExerciseDrafts().apply { rejectPending = true }
        val vm = model(server, drafts)
        vm.open("lesson"); advanceUntilIdle()
        vm.select("b"); vm.submit(); advanceUntilIdle()
        assertTrue(server.submissions.isEmpty()); assertNotNull(vm.state.value.error)
        server.questions = server.questions.map { it.copy(type = "other") }
        vm.open("lesson", true); advanceUntilIdle()
        assertFalse(canSubmit(vm.state.value))
        vm.submit(); advanceUntilIdle()
        assertTrue(server.submissions.isEmpty())
    }
    @Test fun failedProgressReadKeepsFeedbackAndNextRetriesReadWithoutSubmittingAgain() = run {
        val server = TestExerciseServer()
        val vm = model(server, TestExerciseDrafts())
        vm.open("lesson"); advanceUntilIdle()
        server.failSessionRead = true
        vm.select("b"); vm.submit(); advanceUntilIdle()
        assertNotNull(vm.state.value.feedback); assertFalse(vm.state.value.sessionFresh)
        assertFalse(vm.state.value.pending)
        server.failSessionRead = false
        vm.next(); advanceUntilIdle()
        assertEquals("e2", vm.state.value.exercise?.id)
        assertEquals(1, server.submissions.size)
    }
    @Test fun versionChangeRequiresConfirmedAbandonmentBeforeNewSession() = run {
        val server = TestExerciseServer()
        val vm = model(server, TestExerciseDrafts())
        vm.open("lesson"); advanceUntilIdle()
        server.lesson = server.lesson.copy(contentVersion = 2)
        vm.open("lesson", true); advanceUntilIdle()
        assertEquals(409, vm.state.value.errorStatus)
        assertNull(vm.state.value.exercise)
        server.failAbandon = true
        vm.restart(); advanceUntilIdle()
        assertEquals(1, server.starts)
        assertNotNull(vm.state.value.error)
        server.failAbandon = false
        vm.restart(); advanceUntilIdle()
        assertEquals(2, server.starts)
        assertEquals(2, vm.state.value.session?.contentVersion)
        assertEquals("e1", vm.state.value.exercise?.id)
    }
    @Test fun logoutCancelsOldLoadAndEmptyLessonsDoNotCreateSessions() = run {
        val server = TestExerciseServer()
        val gate = CompletableDeferred<Unit>()
        server.waitForQuestion = gate
        val vm = model(server, TestExerciseDrafts())
        vm.open("lesson"); runCurrent()
        vm.initialize(null); gate.complete(Unit); advanceUntilIdle()
        assertNull(vm.state.value.session); assertNull(vm.state.value.exercise)
        server.questions = emptyList(); server.session = null; server.waitForQuestion = null
        val starts = server.starts
        vm.initialize("other-user"); vm.open("lesson"); advanceUntilIdle()
        assertTrue(vm.state.value.empty); assertEquals(starts, server.starts)
    }
    @Test fun restartReadsLatestServerStatusInsteadOfAbandoningAnAlreadyCompletedSession() = run {
        val server = TestExerciseServer()
        val vm = model(server, TestExerciseDrafts())
        vm.open("lesson"); advanceUntilIdle()
        server.session = server.session!!.copy(status = "completed", answeredExerciseIds = listOf("e1", "e2"), correctCount = 1)
        assertEquals("in_progress", vm.state.value.session?.status)
        vm.restart(); advanceUntilIdle()
        assertEquals(0, server.abandonCalls)
        assertEquals(2, server.starts)
        assertNull(vm.state.value.error)
    }

    @Test fun returningToExerciseReconcilesAnswersAcceptedOnAnotherDevice() = run {
        val server = TestExerciseServer()
        val vm = model(server, TestExerciseDrafts())
        vm.open("lesson"); advanceUntilIdle()
        server.session = server.session!!.copy(answeredExerciseIds = listOf("e1"), correctCount = 1)
        vm.resume("lesson"); advanceUntilIdle()
        assertEquals("e2", vm.state.value.exercise?.id)
        assertEquals(1, server.starts)
        assertNull(vm.state.value.feedback)
    }

    @Test fun selfPracticeOnlyLessonDoesNotCreateAnObjectiveSession() = run {
        val server = TestExerciseServer().apply { questions = questions.map { it.copy(type = "speaking") } }
        val vm = model(server, TestExerciseDrafts())
        vm.open("lesson"); advanceUntilIdle()
        assertTrue(vm.state.value.empty)
        assertEquals(0, server.starts)
        assertNull(vm.state.value.error)
    }

    @Test fun resumingBeforeSelectionIsWrittenKeepsTheLatestAnswer() = run {
        val drafts = TestExerciseDrafts()
        val vm = model(TestExerciseServer(), drafts)
        vm.open("lesson"); advanceUntilIdle()
        vm.select("b")
        vm.resume("lesson"); advanceUntilIdle()
        assertEquals(listOf("b"), vm.state.value.selectedIds)
        assertEquals(listOf("b"), drafts.values["user" to "lesson"]?.selectedIds)
    }

    @Test fun failedOpeningAnotherLessonCannotRestartThePreviousLessonDraft() = run {
        val server = TestExerciseServer()
        val vm = model(server, TestExerciseDrafts())
        vm.open("lesson"); advanceUntilIdle()
        server.lessonError = AppException("CHANGED", "Bài học đã thay đổi", status = 409)
        vm.open("other"); advanceUntilIdle()
        vm.restart(); advanceUntilIdle()
        assertEquals(0, server.abandonCalls)
        assertEquals(1, server.starts)
        assertNull(vm.state.value.lesson)
        assertEquals(409, vm.state.value.errorStatus)
    }
}
