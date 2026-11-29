package com.example.languagelearning

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.app.ActivityOptionsCompat
import androidx.test.platform.app.InstrumentationRegistry
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*
import com.example.languagelearning.feature.lookup.LookupSearchRoute
import com.example.languagelearning.feature.lookup.LookupImageRoute
import com.example.languagelearning.feature.lookup.LookupOcrConfirmationRoute
import com.example.languagelearning.feature.lookup.LookupViewModel
import com.example.languagelearning.feature.lookup.WordDetailsRoute
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes
import com.example.languagelearning.feature.review.FlashcardSessionRoute
import com.example.languagelearning.feature.review.ReviewCardsRoute
import com.example.languagelearning.feature.review.ReviewCardsViewModel
import com.example.languagelearning.feature.review.ReviewViewModel
import com.example.languagelearning.feature.review.navigation.ReviewRoutes
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File

class LiveVocabularyV2UiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun lookupOpensLiveResultsAndDisplaysTheSelectedWordCard() {
        val vm = LookupViewModel(Vocabulary(), History(), debounceMillis = 0)
        var route by mutableStateOf(LookupRoutes.LookupHomeChinese)
        val actions = ScreenActions(navigate = { route = it })
        compose.setContent {
            StudyChineseTheme(darkTheme = false) {
                when (route.substringBefore('?')) {
                    LookupRoutes.LookupResults -> LookupSearchRoute(vm, actions, results = true)
                    LookupRoutes.WordChinese -> WordDetailsRoute(vm, actions, reviewEnabled = true, lexemeId = greeting.id)
                    else -> LookupSearchRoute(vm, actions, results = false)
                }
            }
        }
        compose.onNodeWithText("Chưa có lịch sử tra cứu").performScrollTo().assertIsDisplayed()
        capture("lookup-home")
        compose.onNode(hasSetTextAction()).performTextInput("你好")
        compose.onNodeWithText("Tra từ").performClick()
        compose.onNodeWithText("Kết quả tra cứu").assertIsDisplayed()
        capture("lookup-results")
        compose.onNodeWithText("nǐ hǎo").assertIsDisplayed().performClick()
        compose.onNodeWithText("Từ mới của bạn").assertIsDisplayed()
        compose.onNodeWithText("xin chào").assertIsDisplayed()
        compose.onNodeWithText("Nghe phát âm").assertIsDisplayed()
        capture("lookup-word")
    }

    @Test fun cameraPhotoCanBeScannedAndACandidateCanBeSearched() = scanPhoto(camera = true)

    @Test fun galleryPhotoCanBeScannedAndTheRecognizedTextCanBeCorrected() = scanPhoto(camera = false)

    private fun scanPhoto(camera: Boolean) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val jpeg = java.io.ByteArrayOutputStream().use { output ->
            val bitmap = Bitmap.createBitmap(80, 60, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.WHITE)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
            bitmap.recycle()
            output.toByteArray()
        }
        val pickedFile = File.createTempFile("ocr-test-", ".jpg", context.cacheDir).apply { writeBytes(jpeg) }
        try {
            val registry = object : ActivityResultRegistry() {
                override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I,
                    options: ActivityOptionsCompat?) {
                    when (contract) {
                        is ActivityResultContracts.TakePicture -> {
                            context.contentResolver.openOutputStream(input as Uri)!!.use { it.write(jpeg) }
                            dispatchResult(requestCode, true)
                        }
                        is ActivityResultContracts.PickVisualMedia -> dispatchResult(requestCode, Uri.fromFile(pickedFile))
                        else -> error("Unexpected activity contract")
                    }
                }
            }
            val owner = object : ActivityResultRegistryOwner { override val activityResultRegistry = registry }
            val repo = Vocabulary()
            val vm = LookupViewModel(repo, History(), debounceMillis = 0)
            var route by mutableStateOf(LookupRoutes.LookupHomeChinese)
            val actions = ScreenActions(navigate = { route = it })
            compose.setContent {
                StudyChineseTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) {
                        when (route) {
                            LookupRoutes.CameraScan, LookupRoutes.ChooseImage ->
                                LookupImageRoute(vm, actions, route == LookupRoutes.CameraScan, null, "zh")
                            LookupRoutes.OcrConfirmation -> LookupOcrConfirmationRoute(vm, actions)
                            LookupRoutes.LookupResults -> LookupSearchRoute(vm, actions, results = true)
                            else -> LookupSearchRoute(vm, actions, results = false, ocrEnabled = true)
                        }
                    }
                }
            }
            compose.onNodeWithText(if (camera) "Quét camera" else "Chọn ảnh").performScrollTo().performClick()
            compose.onNodeWithText(if (camera) "Chụp ảnh" else "Chọn ảnh").performClick()
            compose.waitUntil(5_000) { compose.onAllNodesWithContentDescription("Ảnh xem trước").fetchSemanticsNodes().size == 1 }
            compose.onNodeWithText("Nhận dạng ảnh đã chọn").performClick()
            compose.waitUntil(5_000) { compose.onAllNodesWithText("Kiểm tra chữ nhận dạng").fetchSemanticsNodes().size == 1 }
            if (camera) {
                compose.onNodeWithText("你好").performClick()
                compose.onNodeWithText("Tra từ đã chọn").performClick()
            } else {
                compose.onNode(hasSetTextAction()).performTextReplacement("你好")
                compose.onNodeWithText("Tra từ").performClick()
            }
            compose.onNodeWithText("Kết quả tra cứu").assertIsDisplayed()
            compose.onNodeWithText("nǐ hǎo").assertIsDisplayed()
            compose.runOnIdle { assertEquals(1, repo.scans) }
        } finally {
            pickedFile.delete()
        }
    }

    @Test fun cardsShowLiveCountsAndOnlyUnreviewedCardsInTheNewFilter() {
        val repositories = Reviews()
        val vm = ReviewCardsViewModel(repositories)
        val review = ReviewViewModel(repositories, Vocabulary(), Pending())
        compose.runOnUiThread { vm.initialize("learner", "zh", null) }
        compose.setContent { StudyChineseTheme(darkTheme = false) { ReviewCardsRoute(vm, ScreenActions.Preview, review) } }
        compose.onNodeWithText("Tất cả · 3").assertIsDisplayed()
        compose.onNodeWithText("Đến hạn · 2").assertIsDisplayed()
        compose.onNodeWithText("xin chào · Thẻ mới").assertIsDisplayed()
        capture("review-cards")
        compose.onNodeWithText("Mới · 1").performClick()
        compose.onNodeWithText("nǐ hǎo").assertIsDisplayed()
        compose.onNodeWithText("xièxie").assertDoesNotExist()
        compose.onNodeWithText("Thêm từ qua Tra cứu").assertIsDisplayed()
        compose.onNodeWithText("Đến hạn · 2").performClick()
        compose.onNodeWithText("xièxie").assertIsDisplayed()
    }

    @Test fun liveReviewHidesMeaningsUntilFlipAndSubmitsTheChosenRating() {
        val repositories = Reviews()
        val vm = ReviewViewModel(repositories, Vocabulary(), Pending())
        var next: String? = null
        compose.runOnUiThread {
            vm.initialize("learner", "zh", null)
            vm.startSingleCard(cards.first(), greeting)
        }
        compose.setContent {
            StudyChineseTheme(darkTheme = false) {
                FlashcardSessionRoute(vm, ScreenActions(replace = { next = it }))
            }
        }
        compose.onNodeWithText("nǐ hǎo").assertIsDisplayed()
        compose.onNodeWithText("xin chào").assertDoesNotExist()
        capture("review-front")
        compose.onNodeWithText("Lật thẻ").performClick()
        compose.onNodeWithText("xin chào").performScrollTo().assertIsDisplayed()
        listOf("Học lại", "Khó", "Tốt", "Dễ").forEach { compose.onNodeWithText(it).assertIsDisplayed() }
        capture("review-back")
        compose.onNodeWithText("Dễ").performClick()
        compose.runOnIdle {
            assertEquals(5, repositories.rating?.rating)
            assertEquals(ReviewRoutes.ReviewResult, next)
        }
    }

    private fun capture(name: String) {
        if (InstrumentationRegistry.getArguments().getString("captureVocabulary") != "true") return
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.getExternalFilesDir(null), "figma-v2").apply { mkdirs() }
        File(directory, "$name.png").outputStream().use { output ->
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, output)
        }
    }

    private class Vocabulary : VocabularyRepository {
        var scans = 0
        override suspend fun recognizeImage(languageCode: String, courseId: String?, imageBase64: String): OcrRecognition {
            check(imageBase64.startsWith("/9j/") && languageCode == "zh")
            scans++
            return OcrRecognition("你好，世界", listOf("你好，世界"))
        }

        override suspend fun searchLexemes(languageCode: String, q: String, limit: Int?, cursor: String?) =
            Paged(if (q == greeting.text) listOf(greeting) else emptyList(), null)
        override suspend fun listTopics(languageCode: String) = emptyList<Topic>()
        override suspend fun listTopicLexemes(topicId: String, limit: Int?, cursor: String?) = Paged<Lexeme>(emptyList(), null)
        override suspend fun listLessonLexemes(lessonId: String) = emptyList<Lexeme>()
        override suspend fun getLexeme(lexemeId: String) = greeting
    }

    private class History : LookupHistoryStore {
        override suspend fun read(userId: String, languageCode: String) = emptyList<String>()
        override suspend fun write(userId: String, languageCode: String, queries: List<String>) = Unit
    }

    private class Pending : PendingReviewStore {
        override suspend fun read(userId: String) = emptyList<SubmitReviewCommand>()
        override suspend fun add(userId: String, command: SubmitReviewCommand) = Unit
        override suspend fun remove(userId: String, requestId: String) = Unit
    }

    private class Reviews : ReviewRepository {
        var rating: SubmitReviewCommand? = null
        override suspend fun listDueCards(languageCode: String, courseId: String?, limit: Int?, topicId: String?,
            status: ReviewFilterStatus) = cards.take(2)
        override suspend fun getReviewSchedule(languageCode: String, courseId: String?, topicId: String?,
            status: ReviewFilterStatus, summaryOnly: Boolean) = ReviewSchedule(2, cards = cards)
        override suspend fun getFilterOptions(languageCode: String) = ReviewFilterOptions(emptyList(), emptyList())
        override suspend fun listCards(languageCode: String, courseId: String?, state: ReviewCardState?, limit: Int?, cursor: String?) =
            Paged(if (state == ReviewCardState.DUE) cards.take(2) else cards, null)
        override suspend fun submitReview(command: SubmitReviewCommand): ReviewCard {
            rating = command
            return cards.first().copy(version = 2)
        }
        override suspend fun addCardsFromTopic(topicId: String, command: AddCardsFromTopicCommand) = error("Unexpected request")
        override suspend fun addCard(command: AddReviewCardCommand) = error("Unexpected request")
        override suspend fun deleteCard(cardId: String) = Unit
    }

    private companion object {
        val greeting = Lexeme("greeting", "zh", "你好", "nǐ hǎo", traditional = emptyList(),
            meanings = listOf(LexemeMeaning(1, "vi", gloss = "xin chào", examples = listOf("你好，我叫安。"))),
            audioUrl = "https://example.org/greeting.mp3")
        val thanks = greeting.copy(id = "thanks", text = "谢谢", pronunciation = "xièxie",
            meanings = listOf(LexemeMeaning(1, "vi", gloss = "cảm ơn")))
        val study = greeting.copy(id = "study", text = "学习", pronunciation = "xuéxí",
            meanings = listOf(LexemeMeaning(1, "vi", gloss = "học tập")))
        val cards = listOf(
            ReviewCard("1", greeting.id, "2020-01-01T00:00:00Z", 1, 2.5, lexeme = greeting),
            ReviewCard("2", thanks.id, "2020-01-01T00:00:00Z", 2, 2.5, lexeme = thanks),
            ReviewCard("3", study.id, "2099-01-01T00:00:00Z", 2, 2.5, lexeme = study),
        )
    }
}
