package com.example.languagelearning

import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*
import com.example.languagelearning.feature.grammar.GrammarViewModel
import com.example.languagelearning.feature.hanzi.RadicalGuideViewModel
import com.example.languagelearning.feature.lookup.LookupViewModel
import com.example.languagelearning.feature.review.ReviewCardsViewModel
import com.example.languagelearning.feature.review.ReviewViewModel
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DictionaryViewModelsTest {
    @Before fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun lexeme(id: String, text: String = id, language: String = "zh") =
        Lexeme(id, language, text, null, null, emptyList(), listOf(LexemeMeaning(1, "vi", null, "nghÄ©a $text")))

    private class Vocabulary : VocabularyRepository {
        val searches = mutableListOf<Pair<String, String?>>()
        val lookups = mutableListOf<String>()
        var concurrent = 0
        var maxConcurrent = 0
        var gate: CompletableDeferred<Unit>? = null
        var pages: (String, String?) -> Paged<Lexeme> = { q, _ -> Paged(listOf(Lexeme("id-$q", "zh", q, null, null, emptyList(), emptyList())), null) }
        override suspend fun searchLexemes(languageCode: String, q: String, limit: Int?, cursor: String?): Paged<Lexeme> {
            searches += q to cursor
            return pages(q, cursor)
        }
        override suspend fun listTopics(languageCode: String) = listOf(Topic("t1", languageCode, "ChÃ o há»i"))
        override suspend fun listTopicLexemes(topicId: String, limit: Int?, cursor: String?) = Paged(emptyList<Lexeme>(), null)
        override suspend fun listLessonLexemes(lessonId: String) = emptyList<Lexeme>()
        override suspend fun getLexeme(lexemeId: String): Lexeme {
            lookups += lexemeId
            concurrent++; maxConcurrent = maxOf(maxConcurrent, concurrent)
            try { gate?.await() } finally { concurrent-- }
            return Lexeme(lexemeId, "zh", "å­—$lexemeId", null, null, emptyList(), emptyList())
        }
    }

    private class History : LookupHistoryStore {
        val saved = mutableMapOf<String, List<String>>()
        override suspend fun read(userId: String, languageCode: String) = saved["$userId/$languageCode"].orEmpty()
        override suspend fun write(userId: String, languageCode: String, queries: List<String>) { saved["$userId/$languageCode"] = queries }
    }

    @Test fun typingSearchesOnceAfterThePauseAndKeepsOnlyTheLatestQuery() = runTest {
        val vocabulary = Vocabulary()
        val vm = LookupViewModel(vocabulary, History(), debounceMillis = 300)
        vm.initialize("user", "zh"); advanceUntilIdle()
        vm.changeQuery("n"); advanceTimeBy(100)
        vm.changeQuery("ni"); advanceTimeBy(100)
        vm.changeQuery("nihao"); advanceTimeBy(299)
        assertTrue(vocabulary.searches.isEmpty())
        advanceUntilIdle()
        assertEquals(listOf("nihao" to null), vocabulary.searches)
        assertEquals("nihao", vm.state.value.results.single().text)
        vm.changeQuery(""); advanceUntilIdle()
        assertTrue(vm.state.value.results.isEmpty())
        assertEquals(1, vocabulary.searches.size)
    }

    @Test fun pagingAppendsWithoutDuplicatesAndEmptyResultMeansNotFound() = runTest {
        val vocabulary = Vocabulary().apply {
            pages = { q, cursor ->
                when {
                    q == "zzz" -> Paged(emptyList(), null)
                    cursor == null -> Paged(listOf(lexeme("a"), lexeme("b")), "next")
                    else -> Paged(listOf(lexeme("b"), lexeme("c")), null)
                }
            }
        }
        val vm = LookupViewModel(vocabulary, History(), debounceMillis = 0)
        vm.initialize("user", "zh")
        vm.changeQuery("xue"); advanceUntilIdle()
        vm.loadMore(); advanceUntilIdle()
        assertEquals(listOf("a", "b", "c"), vm.state.value.results.map { it.id })
        assertNull(vm.state.value.nextCursor)
        vm.loadMore(); advanceUntilIdle()
        assertEquals(2, vocabulary.searches.size)
        vm.changeQuery("zzz"); advanceUntilIdle()
        assertTrue(vm.state.value.notFound)
    }

    @Test fun openingAResultRemembersTheQueryPerAccountAndLanguage() = runTest {
        val history = History()
        val vm = LookupViewModel(Vocabulary(), history, debounceMillis = 0)
        vm.initialize("user", "en")
        vm.changeQuery("library"); advanceUntilIdle()
        vm.open(vm.state.value.results.single()); advanceUntilIdle()
        vm.changeQuery("Library"); advanceUntilIdle()
        vm.open(vm.state.value.results.single()); advanceUntilIdle()
        assertEquals(listOf("Library"), history.saved["user/en"])
        assertNull(history.saved["user/zh"])
        vm.initialize("user", "zh"); advanceUntilIdle()
        assertTrue(vm.state.value.history.isEmpty())
        vm.initialize("user", "en"); advanceUntilIdle()
        assertEquals(listOf("Library"), vm.state.value.history)
        vm.clearHistory(); advanceUntilIdle()
        assertEquals(emptyList<String>(), history.saved["user/en"])
    }

    private class Reviews(cards: List<ReviewCard>) : ReviewRepository {
        var due = cards
        val submitted = mutableListOf<SubmitReviewCommand>()
        var offline = false
        var conflictFor: String? = null
        override suspend fun getFilterOptions(languageCode: String) = ReviewFilterOptions(emptyList(), emptyList())
        override suspend fun listDueCards(languageCode: String, courseId: String?, limit: Int?, topicId: String?, status: ReviewFilterStatus) = due
        override suspend fun getReviewSchedule(languageCode: String, courseId: String?, topicId: String?, status: ReviewFilterStatus, summaryOnly: Boolean) = ReviewSchedule(due.size, null, due)
        override suspend fun submitReview(command: SubmitReviewCommand): ReviewCard {
            if (offline) throw IOException("offline")
            if (command.cardId == conflictFor) throw AppException("CONFLICT", "conflict", status = 409)
            submitted += command
            due = due.filterNot { it.id == command.cardId }
            return ReviewCard(command.cardId, "lex", "2026-11-27T00:00:00Z", command.expectedVersion + 1, 2.5)
        }
        override suspend fun addCardsFromTopic(topicId: String, command: AddCardsFromTopicCommand) = AddCardsResult(0, 0)
        val added = mutableListOf<AddReviewCardCommand>()
        override suspend fun listCards(languageCode: String, courseId: String?, state: ReviewCardState?, limit: Int?, cursor: String?) =
            Paged(due, null)
        override suspend fun addCard(command: AddReviewCardCommand): AddReviewCardResult {
            val created = added.none { it.lexemeId == command.lexemeId }
            added += command
            return AddReviewCardResult(ReviewCard("card-${command.lexemeId}", command.lexemeId, "2026-11-26T00:00:00Z", 1, 2.5), created)
        }
        override suspend fun deleteCard(cardId: String) { due = due.filterNot { it.id == cardId } }
    }

    private class Pending : PendingReviewStore {
        val saved = mutableMapOf<String, List<SubmitReviewCommand>>()
        override suspend fun read(userId: String) = saved[userId].orEmpty()
        override suspend fun add(userId: String, command: SubmitReviewCommand) { saved[userId] = read(userId) + command }
        override suspend fun remove(userId: String, requestId: String) {
            saved[userId] = read(userId).filterNot { it.clientRequestId == requestId }
        }
    }

    private fun card(id: String, version: Int = 1) = ReviewCard(id, "lex-$id", "2026-11-26T00:00:00Z", version, 2.5)

    @Test fun ratingsSurviveAnOfflineGapAndAreSentOnceWithTheirOriginalRequestIds() = runTest {
        val reviews = Reviews(listOf(card("c1"), card("c2"), card("c3")))
        val store = Pending()
        var ids = 0
        val vm = ReviewViewModel(reviews, Vocabulary(), store, newRequestId = { "req-${++ids}" })
        vm.initialize("user", "zh", null)
        vm.load(); advanceUntilIdle()
        assertEquals(3, vm.state.value.queue.size)

        vm.flip(); vm.rate(4); advanceUntilIdle()
        reviews.offline = true
        vm.flip(); vm.rate(1); advanceUntilIdle()
        vm.flip(); vm.rate(5); advanceUntilIdle()
        assertTrue(vm.state.value.finished)
        assertEquals(2, vm.state.value.pending)
        assertEquals(listOf("req-2", "req-3"), store.saved["user"]!!.map { it.clientRequestId })
        assertNotNull(vm.state.value.syncError)

        // The app restarts while offline: the saved ratings come back from disk.
        val restarted = ReviewViewModel(reviews, Vocabulary(), store, newRequestId = { "req-${++ids}" })
        restarted.initialize("user", "zh", null); advanceUntilIdle()
        assertEquals(2, restarted.state.value.pending)
        reviews.offline = false
        restarted.load(); advanceUntilIdle()
        restarted.sync(); advanceUntilIdle()

        assertEquals(listOf("req-1", "req-2", "req-3"), reviews.submitted.map { it.clientRequestId })
        assertEquals(listOf("c1", "c2", "c3"), reviews.submitted.map { it.cardId })
        assertEquals(listOf(1, 4, 5).sorted(), reviews.submitted.map { it.rating }.sorted())
        assertEquals(0, restarted.state.value.pending)
        assertTrue(store.saved["user"].isNullOrEmpty())
        assertTrue(restarted.state.value.empty)
    }

    @Test fun aConflictDropsTheStaleRatingAndReloadsTheCard() = runTest {
        val reviews = Reviews(listOf(card("c1", version = 1)))
        val vm = ReviewViewModel(reviews, Vocabulary(), Pending())
        vm.initialize("user", "en", "course")
        vm.load(); advanceUntilIdle()
        reviews.conflictFor = "c1"
        reviews.due = listOf(card("c1", version = 2))
        vm.flip(); vm.rate(3); advanceUntilIdle()
        assertEquals(0, vm.state.value.pending)
        assertTrue(reviews.submitted.isEmpty())
        assertNotNull(vm.state.value.message)
        // The card returns with the server's current version, so the next rating can succeed.
        assertEquals(2, vm.state.value.current?.version)
        reviews.conflictFor = null
        vm.flip(); vm.rate(4); advanceUntilIdle()
        assertEquals(2, reviews.submitted.single().expectedVersion)
        assertEquals("course", reviews.submitted.single().courseId)
    }

    @Test fun cardContentLoadsWithAtMostFourRequestsInFlightAndIsCached() = runTest {
        val vocabulary = Vocabulary().apply { gate = CompletableDeferred() }
        val reviews = Reviews((1..10).map { card("c$it") })
        val vm = ReviewViewModel(reviews, vocabulary, Pending())
        vm.initialize("user", "zh", null)
        vm.load(); advanceUntilIdle()
        assertEquals(4, vocabulary.maxConcurrent)
        vocabulary.gate!!.complete(Unit); advanceUntilIdle()
        assertEquals(10, vm.state.value.contents.size)
        vm.flip(); advanceUntilIdle()
        assertEquals(10, vocabulary.lookups.size)
    }

    @Test fun cardsThatCarryTheirWordNeedNoVocabularyRequest() = runTest {
        val vocabulary = Vocabulary()
        val reviews = Reviews(listOf(card("c1").copy(lexeme = lexeme("lex-c1", "å¦ˆå¦ˆ")), card("c2")))
        val vm = ReviewViewModel(reviews, vocabulary, Pending())
        vm.initialize("user", "zh", null)
        vm.load(); advanceUntilIdle()
        assertEquals("å¦ˆå¦ˆ", vm.state.value.contents["lex-c1"]?.text)
        assertEquals("Chá»‰ tháº» thiáº¿u ná»™i dung má»›i gá»i GET /vocabulary/:id", listOf("lex-c2"), vocabulary.lookups)
    }

    @Test fun aWordOnScreenIsAddedToReviewOnceAndTheMessageSaysWhetherItWasNew() = runTest {
        val reviews = Reviews(emptyList())
        val vm = LookupViewModel(Vocabulary(), History(), reviews)
        vm.initialize("user", "zh"); advanceUntilIdle()
        vm.open(lexeme("lex-1", "ä½ å¥½")); vm.addWordToReview("course"); advanceUntilIdle()
        assertEquals(LookupViewModel.WORD_ADDED, vm.state.value.wordMessage)
        assertEquals(AddReviewCardCommand("lex-1", "course"), reviews.added.single())
        vm.addWordToReview("course"); advanceUntilIdle()
        assertEquals(LookupViewModel.WORD_EXISTS, vm.state.value.wordMessage)
        vm.open(lexeme("lex-2")); advanceUntilIdle()
        assertNull("Tá»« khÃ¡c khÃ´ng mang thÃ´ng bÃ¡o cá»§a tá»« trÆ°á»›c", vm.state.value.wordMessage)
    }

    @Test fun cardManagementFiltersPagesAndDeletesOnlyAfterConfirmation() = runTest {
        val all = (1..3).map { card("c$it") }
        val requests = mutableListOf<Pair<ReviewCardState?, String?>>()
        val deleted = mutableListOf<String>()
        var goneOnServer = false
        val reviews = object : ReviewRepository by Reviews(all) {
            override suspend fun listCards(languageCode: String, courseId: String?, state: ReviewCardState?, limit: Int?, cursor: String?): Paged<ReviewCard> {
                requests += state to cursor
                return if (state == ReviewCardState.MASTERED) Paged(emptyList(), null)
                else if (cursor == null) Paged(all.take(2), "c2") else Paged(all.drop(1), null)
            }
            override suspend fun deleteCard(cardId: String) {
                if (goneOnServer) throw AppException("NOT_FOUND", "gone", status = 404)
                deleted += cardId
            }
        }
        val vm = ReviewCardsViewModel(reviews)
        vm.initialize("user", "zh", null)
        vm.load(); advanceUntilIdle()
        vm.loadMore(); advanceUntilIdle()
        assertEquals("Trang sau khÃ´ng láº·p tháº» Ä‘Ã£ cÃ³", listOf("c1", "c2", "c3"), vm.state.value.cards.map { it.id })
        assertNull(vm.state.value.nextCursor)

        vm.askDelete(all[0]); vm.cancelDelete(); advanceUntilIdle()
        assertTrue("Há»§y há»™p thoáº¡i thÃ¬ khÃ´ng xÃ³a", deleted.isEmpty())
        vm.askDelete(all[0]); vm.confirmDelete(); advanceUntilIdle()
        assertEquals(listOf("c1"), deleted)
        assertEquals(listOf("c2", "c3"), vm.state.value.cards.map { it.id })
        goneOnServer = true
        vm.askDelete(all[1]); vm.confirmDelete(); advanceUntilIdle()
        assertEquals("Tháº» Ä‘Ã£ xÃ³a á»Ÿ mÃ¡y khÃ¡c cÅ©ng rá»i danh sÃ¡ch", listOf("c3"), vm.state.value.cards.map { it.id })
        assertNull(vm.state.value.error)

        vm.select(ReviewCardState.MASTERED); advanceUntilIdle()
        assertEquals(ReviewCardState.MASTERED to null, requests.last())
        assertTrue(vm.state.value.empty)
    }

    @Test fun grammarRetryListPagesOnceAndSurvivesAnErrorRetry() = runTest {
        val cursors = mutableListOf<String?>()
        var fail = true
        val grammar = object : GrammarRepository {
            override suspend fun listIncorrectGrammarExercises(languageCode: String, limit: Int?, cursor: String?): Paged<Exercise> {
                cursors += cursor
                if (fail) { fail = false; throw IllegalStateException("network") }
                val id = if (cursor == null) "e1" else "e2"
                return Paged(listOf(Exercise(id, "lesson-$id", "multiple_choice", "grammar", "Chon", null, null)),
                    if (cursor == null) "next" else null)
            }
            override suspend fun listGrammarPoints(languageCode: String, level: String?, limit: Int?, cursor: String?) =
                Paged(emptyList<GrammarPoint>(), null)
            override suspend fun listGrammarExercises(grammarPointId: String) = emptyList<Exercise>()
            override suspend fun getGrammarPoint(grammarPointId: String) = error("The list already carries the point")
        }
        val vm = GrammarViewModel(grammar)
        vm.initialize("user", "zh")
        vm.loadRetry(); advanceUntilIdle()
        assertNotNull(vm.state.value.retryError)
        assertTrue(vm.state.value.retry.isEmpty())

        vm.loadRetry(force = true); advanceUntilIdle()
        assertEquals(listOf("e1"), vm.state.value.retry.map { it.id })
        assertEquals("next", vm.state.value.retryCursor)
        vm.loadMoreRetry(); advanceUntilIdle()
        assertEquals(listOf("e1", "e2"), vm.state.value.retry.map { it.id })
        assertNull(vm.state.value.retryCursor)
        // Loading the screen again must not refetch, and there is no third page to ask for.
        vm.loadRetry(); vm.loadMoreRetry(); advanceUntilIdle()
        assertEquals(listOf(null, null, "next"), cursors)
    }

    @Test fun grammarFilterKeepsKnownLevelsAndRadicalStepsStayInRange() = runTest {
        val grammar = object : GrammarRepository {
            val levels = mutableListOf<String?>()
            override suspend fun listIncorrectGrammarExercises(languageCode: String, limit: Int?, cursor: String?) = Paged(emptyList<Exercise>(), null)
            override suspend fun listGrammarPoints(languageCode: String, level: String?, limit: Int?, cursor: String?): Paged<GrammarPoint> {
                levels += level
                val all = listOf(GrammarPoint("g1", languageCode, "æ˜¯", "HSK 1", "â€¦", emptyList()), GrammarPoint("g2", languageCode, "äº†", "HSK 2", "â€¦", emptyList()))
                return Paged(all.filter { level == null || it.level == level }, null)
            }
            override suspend fun listGrammarExercises(grammarPointId: String) = emptyList<Exercise>()
            override suspend fun getGrammarPoint(grammarPointId: String) = error("unused")
        }
        val vm = GrammarViewModel(grammar)
        vm.initialize("user", "zh"); vm.load(); advanceUntilIdle()
        vm.filter("HSK 2"); advanceUntilIdle()
        assertEquals(listOf(null, "HSK 2"), grammar.levels)
        assertEquals(listOf("g2"), vm.state.value.points.map { it.id })
        assertEquals(listOf("HSK 1", "HSK 2"), vm.levels)

        val strokes = (1..3).map { RadicalStroke(it, if (it < 3) it + 1 else null, "NÃ©t $it", DrawingPoint(0.0, 0.0), DrawingPoint(1.0, 1.0), "M0 0", listOf(DrawingPoint(0.0, 0.0))) }
        val handwriting = object : HandwritingRepository {
            var guides = 0
            override suspend fun getStudyContent(languageCode: String): HanziStudyContent = error("This test opens a radical guide")
            override suspend fun listStrokeGuides(languageCode: String, limit: Int?, cursor: String?) = Paged(emptyList<RadicalSummary>(), null)
            override suspend fun getStrokeGuide(character: String, languageCode: String?): RadicalGuide {
                guides++
                return RadicalGuide("r", "zh", 85, "æ°´", "æ°´", 3, listOf("æ°µ"), emptyList(), CoordinateSystem("0 0 1024 1024", ""), strokes)
            }
        }
        val radicals = RadicalGuideViewModel(handwriting)
        radicals.initialize("user"); radicals.open("æ°´"); advanceUntilIdle()
        radicals.previousStroke(); assertEquals(0, radicals.state.value.step)
        repeat(5) { radicals.nextStroke() }; assertEquals(3, radicals.state.value.step)
        radicals.open("æ°´"); advanceUntilIdle()
        assertEquals(0, radicals.state.value.step)
        assertEquals(1, handwriting.guides)
    }

    @Test fun savedDueCountShowsBeforeTheCardsArrive() = runTest {
        val cache = com.example.languagelearning.core.cache.FileSnapshotCache(java.nio.file.Files.createTempDirectory("reviews").toFile(), "1")
        val io = StandardTestDispatcher(testScheduler)
        ReviewViewModel(Reviews(listOf(card("c1"), card("c2"))), Vocabulary(), Pending(), snapshots = cache, io = io)
            .apply { initialize("user", "zh", null); load() }
        advanceUntilIdle()

        val slow = CompletableDeferred<List<ReviewCard>>()
        val reviews = object : ReviewRepository by Reviews(emptyList()) {
            override suspend fun listDueCards(languageCode: String, courseId: String?, limit: Int?, topicId: String?, status: ReviewFilterStatus) = slow.await()
            override suspend fun getReviewSchedule(languageCode: String, courseId: String?, topicId: String?, status: ReviewFilterStatus, summaryOnly: Boolean) = ReviewSchedule(slow.await().size, null, emptyList())
        }
        val vm = ReviewViewModel(reviews, Vocabulary(), Pending(), snapshots = cache, io = io)
        vm.initialize("user", "zh", null); vm.load(); runCurrent()
        assertTrue(vm.state.value.savedSummary)
        assertFalse(vm.state.value.loaded)
        assertEquals(2, vm.state.value.dueCount)
        assertTrue("No card can be rated from a saved count", vm.state.value.queue.isEmpty())
        slow.complete(listOf(card("c3"))); advanceUntilIdle()
        assertFalse(vm.state.value.savedSummary)
        assertEquals(1, vm.state.value.dueCount)

        // The English tab never shows the Chinese count.
        val english = ReviewViewModel(reviews, Vocabulary(), Pending(), snapshots = cache, io = io)
        english.initialize("user", "en", null); english.load(); runCurrent()
        assertFalse(english.state.value.savedSummary)
        advanceUntilIdle()
    }
}
