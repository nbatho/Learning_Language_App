package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.grammar.DefaultGrammarRepository
import com.example.languagelearning.data.grammar.GrammarApi
import com.example.languagelearning.data.handwriting.DefaultHandwritingRepository
import com.example.languagelearning.data.handwriting.HandwritingApi
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.data.review.DefaultReviewRepository
import com.example.languagelearning.data.review.ReviewApi
import com.example.languagelearning.data.vocabulary.DefaultVocabularyRepository
import com.example.languagelearning.data.vocabulary.VocabularyApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.model.*
import com.google.gson.JsonParser
import java.net.URLDecoder
import java.time.Instant
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

/** FE-10..13 repositories against MockWebServer, for both learning languages. */
class DictionaryRepositoriesTest {
    private class Repositories(val server: MockWebServer) {
        private val retrofit = createRetrofit(server.url("/api/v2/").toString())
        private val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        }).apply { accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), version) }
        val vocabulary = DefaultVocabularyRepository(retrofit.create(VocabularyApi::class.java), session)
        val reviews = DefaultReviewRepository(retrofit.create(ReviewApi::class.java), session)
        val grammar = DefaultGrammarRepository(retrofit.create(GrammarApi::class.java), session)
        val handwriting = DefaultHandwritingRepository(retrofit.create(HandwritingApi::class.java), session)
    }

    private fun withServer(block: suspend Repositories.() -> Unit) = runBlocking { MockWebServer().use { Repositories(it).block() } }
    private fun ok(data: String) = MockResponse().setHeader("Content-Type", "application/json").setBody("""{"data":$data,"requestId":"req"}""")
    private fun failure(status: Int, code: String) = MockResponse().setResponseCode(status).setHeader("Content-Type", "application/json")
        .setBody("""{"error":{"code":"$code","message":"backend text","details":[]},"requestId":"req-$status"}""")
    private fun MockWebServer.path() = URLDecoder.decode(takeRequest().path!!, "UTF-8")

    private val nihao = """{"id":"lex-1","languageCode":"zh","text":"你好","pronunciation":"nǐ hǎo","pronunciationType":"pinyin",
        "traditional":["你好"],"meanings":[{"senseIndex":2,"locale":"vi","partOfSpeech":null,"gloss":"chào (thân mật)"},
        {"senseIndex":1,"locale":"vi","partOfSpeech":"thán từ","gloss":"xin chào","examples":["你好，老师！"]}],"audioUrl":"/media/nihao.mp3"}"""
    private val library = """{"id":"lex-2","languageCode":"en","text":"library","pronunciation":"/ˈlaɪ.brər.i/","pronunciationType":"ipa",
        "traditional":[],"meanings":[{"senseIndex":1,"locale":"vi","partOfSpeech":"noun","gloss":"thư viện"}],"audioUrl":null}"""

    @Test fun reviewCardsCarryTheirWordAndCanBeAddedListedAndDeleted() = withServer {
        val card = """{"id":"card-1","lexemeId":"lex-1","dueAt":"2026-11-26T08:00:00Z","version":1,"ease":2.5,"intervalDays":0,"lexeme":$nihao}"""
        server.enqueue(ok("[$card]"))
        val due = reviews.listDueCards("zh", null, 20).single()
        server.takeRequest()
        assertEquals("你好", due.lexeme?.text)
        assertEquals(0, due.intervalDays)

        server.enqueue(ok("""{"items":[$card,{"id":"card-2","lexemeId":"lex-9","dueAt":"2026-12-26T08:00:00Z","version":4,"ease":2.7,"intervalDays":30,"lexeme":null}],"nextCursor":"card-2"}"""))
        val page = reviews.listCards("zh", " course-1 ", ReviewCardState.MASTERED, 20, "card-0")
        assertEquals("/api/v2/reviews/cards?languageCode=zh&courseId=course-1&state=mastered&limit=20&cursor=card-0", server.path())
        assertEquals(listOf("card-1", "card-2"), page.items.map { it.id })
        assertEquals("card-2", page.nextCursor)
        assertNull("Từ đã gỡ xuất bản vẫn giữ thẻ", page.items[1].lexeme)
        assertTrue(page.items[1].mastered)

        server.enqueue(ok("""{"card":$card,"created":false}"""))
        val added = reviews.addCard(AddReviewCardCommand(" lex-1 ", "course-1"))
        val post = server.takeRequest()
        assertEquals("POST", post.method)
        assertEquals("/api/v2/reviews/cards", post.path)
        assertEquals(JsonParser.parseString("""{"lexemeId":"lex-1","courseId":"course-1"}"""), JsonParser.parseString(post.body.readUtf8()))
        assertFalse(added.created)
        assertEquals("card-1", added.card.id)

        server.enqueue(ok("""{"success":true}"""))
        reviews.deleteCard("card-1")
        val delete = server.takeRequest()
        assertEquals("DELETE", delete.method)
        assertEquals("/api/v2/reviews/cards/card-1", delete.path)

        server.enqueue(failure(404, "NOT_FOUND"))
        val gone = runCatching { reviews.deleteCard("card-1") }.exceptionOrNull() as AppException
        assertEquals(ErrorKind.NOT_FOUND, gone.kind)
        assertEquals("Thẻ ôn không còn tồn tại.", gone.message)
    }

    @Test fun searchSendsLanguageQueryAndCursorAndMapsBothLanguages() = withServer {
        server.enqueue(ok("""{"items":[$nihao],"nextCursor":"c-2"}"""))
        val zh = vocabulary.searchLexemes("zh", "  nihao ", 20, null)
        assertEquals("/api/v2/vocabulary/search?languageCode=zh&q=nihao&limit=20", server.path())
        assertEquals("c-2", zh.nextCursor)
        val word = zh.items.single()
        assertEquals("nǐ hǎo", word.pronunciation)
        assertEquals(listOf(1, 2), word.meanings.map { it.senseIndex })
        assertEquals(listOf("你好，老师！"), word.meanings.first().examples)

        server.enqueue(ok("""{"items":[$library],"nextCursor":null}"""))
        val en = vocabulary.searchLexemes("en", "library", 20, "c-2")
        assertEquals("/api/v2/vocabulary/search?languageCode=en&q=library&limit=20&cursor=c-2", server.path())
        assertNull(en.nextCursor)
        assertEquals("ipa", en.items.single().pronunciationType)
        assertTrue(en.items.single().traditional.isEmpty())
    }

    @Test fun lexemeTopicAndLessonRoutesMapErrorsByStatus() = withServer {
        server.enqueue(ok(nihao))
        assertEquals("你好", vocabulary.getLexeme(" lex-1 ").text)
        assertEquals("/api/v2/vocabulary/lex-1", server.path())

        server.enqueue(failure(404, "NOT_FOUND"))
        val missing = runCatching { vocabulary.getLexeme("gone") }.exceptionOrNull() as AppException
        assertEquals(ErrorKind.NOT_FOUND, missing.kind)
        assertEquals("Không tìm thấy từ này.", missing.message)
        server.takeRequest()

        server.enqueue(ok("""[{"id":"t1","languageCode":"en","title":"Education"}]"""))
        assertEquals("Education", vocabulary.listTopics("en").single().title)
        assertEquals("/api/v2/vocabulary/topics?languageCode=en", server.path())

        server.enqueue(ok("""{"items":[$library],"nextCursor":null}"""))
        assertEquals("library", vocabulary.listTopicLexemes("t1", 20, null).items.single().text)
        assertEquals("/api/v2/vocabulary/topics/t1/lexemes?limit=20", server.path())

        server.enqueue(failure(403, "FORBIDDEN"))
        val locked = runCatching { vocabulary.listLessonLexemes("lesson") }.exceptionOrNull() as AppException
        assertEquals(ErrorKind.FORBIDDEN, locked.kind)
        assertEquals("/api/v2/vocabulary/lessons/lesson/lexemes", server.path())
    }

    @Test fun incompleteLexemeIsRejectedInsteadOfShownEmpty() = withServer {
        server.enqueue(ok("""{"id":"lex","languageCode":"zh","text":"好","pronunciation":null,"pronunciationType":null,"traditional":[],"audioUrl":null}"""))
        val error = runCatching { vocabulary.getLexeme("lex") }.exceptionOrNull() as AppException
        assertEquals("INVALID_RESPONSE", error.code)
    }

    @Test fun reviewSubmitSendsVersionAndRequestIdAndReportsConflict() = withServer {
        val card = """{"id":"card-1","lexemeId":"lex-1","dueAt":"2026-11-26T08:00:00Z","version":3,"ease":2.5}"""
        server.enqueue(ok("[$card]"))
        val due = reviews.listDueCards("zh", "course-1", 50).single()
        assertEquals("/api/v2/reviews/due?languageCode=zh&courseId=course-1&limit=50", server.path())
        assertEquals(3, due.version)

        server.enqueue(ok("""{"dueCount":1,"nextDueAt":null,"cards":[$card]}"""))
        assertEquals(1, reviews.getReviewSchedule("en", null).dueCount)
        assertEquals("/api/v2/reviews/schedule?languageCode=en", server.path())

        server.enqueue(ok(card.replace("\"version\":3", "\"version\":4")))
        assertEquals(4, reviews.submitReview(SubmitReviewCommand("card-1", 4, 3, "req-1", "course-1")).version)
        val sent = server.takeRequest()
        assertEquals("POST", sent.method)
        assertEquals(JsonParser.parseString("""{"cardId":"card-1","rating":4,"expectedVersion":3,"clientRequestId":"req-1","courseId":"course-1"}"""),
            JsonParser.parseString(sent.body.readUtf8()))

        server.enqueue(failure(409, "CONFLICT"))
        val conflict = runCatching { reviews.submitReview(SubmitReviewCommand("card-1", 4, 3, "req-2")) }.exceptionOrNull() as AppException
        assertEquals(ErrorKind.CONFLICT, conflict.kind)
        server.takeRequest()

        server.enqueue(ok("""{"addedCount":5,"existingCount":2}"""))
        assertEquals(AddCardsResult(5, 2), reviews.addCardsFromTopic("t1", AddCardsFromTopicCommand(null)))
        val add = server.takeRequest()
        assertEquals("/api/v2/reviews/topics/t1/cards", add.path)
        assertEquals("{}", add.body.readUtf8())
    }

    @Test fun grammarPagesAndIncorrectExercisesReuseTheExerciseModel() = withServer {
        val point = """{"id":"g1","languageCode":"en","title":"Present perfect","level":"B1","explanation":"have + V3","examples":["I have lived here."]}"""
        server.enqueue(ok("""{"items":[$point],"nextCursor":"g-next"}"""))
        val page = grammar.listGrammarPoints("en", " B1 ", 20, null)
        assertEquals("/api/v2/grammar?languageCode=en&level=B1&limit=20", server.path())
        assertEquals("g-next", page.nextCursor)
        assertEquals(listOf("I have lived here."), page.items.single().examples)

        val exercise = """{"id":"e1","lessonId":"lesson-1","type":"multiple_choice","skill":"grammar","prompt":"我___学生。",
            "options":[{"id":"o1","text":"是","pinyin":"shì"},{"id":"o2","text":"有"}]}"""
        server.enqueue(ok("""{"items":[$exercise],"nextCursor":null}"""))
        val retry = grammar.listIncorrectGrammarExercises("zh", 20, null).items.single()
        assertEquals("/api/v2/grammar/incorrect-exercises?languageCode=zh&limit=20", server.path())
        assertEquals("lesson-1", retry.lessonId)
        assertEquals("shì", retry.options!!.first().pinyin)

        server.enqueue(ok("[$exercise]"))
        assertEquals("e1", grammar.listGrammarExercises("g1").single().id)
        assertEquals("/api/v2/grammar/g1/exercises", server.path())
    }

    @Test fun radicalGuideKeepsStrokeOrderAndPoints() = withServer {
        server.enqueue(ok("""{"items":[{"guideId":"r85","languageCode":"zh","radicalNumber":85,"character":"水","symbol":"水","strokeCount":4,"variants":["氵"]}],"nextCursor":"85"}"""))
        val list = handwriting.listStrokeGuides("zh", 50, null)
        assertEquals("/api/v2/handwriting/guides?languageCode=zh&limit=50", server.path())
        assertEquals("85", list.nextCursor)
        assertEquals(listOf("氵"), list.items.single().variants)

        val stroke = { order: Int, next: String -> """{"order":$order,"nextOrder":$next,"instruction":"Nét $order","startPoint":[10,800],
            "endPoint":[20,700],"path":"M 10 800 L 20 700 Z","median":[[10,800],[15,750],[20,700]]}""" }
        server.enqueue(ok("""{"guideId":"r85","languageCode":"zh","radicalNumber":85,"character":"水","symbol":"水","strokeCount":2,
            "variants":["氵"],"guidance":["Viết từ trên xuống"],"coordinateSystem":{"viewBox":"0 0 1024 1024","transform":"scale(1, -1) translate(0, -900)"},
            "strokes":[${stroke(2, "null")},${stroke(1, "2")}]}"""))
        val guide = handwriting.getStrokeGuide("氵", "zh")
        assertEquals("/api/v2/handwriting/guides/氵?languageCode=zh", server.path())
        assertEquals(listOf(1, 2), guide.strokes.map { it.order })
        assertEquals(DrawingPoint(10.0, 800.0), guide.strokes.first().startPoint)
        assertEquals(3, guide.strokes.first().median.size)

        server.enqueue(failure(422, "VALIDATION_ERROR"))
        val english = runCatching { handwriting.listStrokeGuides("en", 50, null) }.exceptionOrNull() as AppException
        assertEquals("Hướng dẫn bộ thủ chỉ dành cho tiếng Trung.", english.message)
    }
}
