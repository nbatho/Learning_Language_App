package com.example.languagelearning.data.review

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.ReviewRepository

private const val NO_ACCESS = "Hãy ghi danh khóa học và bật ôn tập thẻ để dùng chức năng này."
private const val NO_COURSE = "Không tìm thấy khóa học cho ngôn ngữ này."

class DefaultReviewRepository(
    private val api: ReviewApi,
    private val session: SessionManager,
) : ReviewRepository {
    override suspend fun listDueCards(
        languageCode: String, courseId: String?, limit: Int?, topicId: String?, status: ReviewFilterStatus,
    ): List<ReviewCard> = apiCall(403 to NO_ACCESS, 404 to filterNotFound(topicId)) {
        session.authorized {
            api.listDueCards(it, languageCode, courseId?.trim(), limit, topicId?.trim(), status.queryValue())
                .mapData { list -> list.mapRequired { dto -> dto.toDomain() } }
        }
    }

    override suspend fun getReviewSchedule(
        languageCode: String, courseId: String?, topicId: String?, status: ReviewFilterStatus, summaryOnly: Boolean,
    ): ReviewSchedule = apiCall(403 to NO_ACCESS, 404 to filterNotFound(topicId)) {
        session.authorized {
            api.getReviewSchedule(it, languageCode, courseId?.trim(), topicId?.trim(), status.queryValue(),
                true.takeIf { summaryOnly }).mapData { dto -> dto.toDomain() }
        }
    }

    override suspend fun getFilterOptions(languageCode: String): ReviewFilterOptions = apiCall(403 to NO_ACCESS) {
        session.authorized { api.getFilterOptions(it, languageCode).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun submitReview(command: SubmitReviewCommand): ReviewCard = sendReview(command.toRequest())

    internal suspend fun sendReview(body: SubmitReviewRequest) = apiCall(403 to NO_ACCESS, 404 to "Thẻ ôn không còn tồn tại.", 409 to "Thẻ đã được ôn ở nơi khác. Hãy tải lại thẻ.") {
            session.authorized { api.submitReview(it, body).mapData { dto -> dto.toDomain() } }
        }

    override suspend fun addCardsFromTopic(topicId: String, command: AddCardsFromTopicCommand): AddCardsResult =
        apiCall(403 to NO_ACCESS, 404 to "Không tìm thấy chủ đề này.") {
            session.authorized { api.addCardsFromTopic(it, topicId.trim(), command.toRequest()).mapData { dto -> dto.toDomain() } }
        }

    override suspend fun listCards(languageCode: String, courseId: String?, state: ReviewCardState?, limit: Int?, cursor: String?): Paged<ReviewCard> =
        apiCall(403 to NO_ACCESS, 404 to NO_COURSE) {
            session.authorized { api.listCards(it, languageCode, courseId?.trim(), state?.wire, limit, cursor).mapData { page -> page.toCards() } }
        }

    override suspend fun addCard(command: AddReviewCardCommand): AddReviewCardResult =
        apiCall(403 to NO_ACCESS, 404 to "Không tìm thấy từ hoặc khóa học này.") {
            session.authorized { api.addCard(it, command.toRequest()).mapData { dto -> dto.toDomain() } }
        }

    override suspend fun deleteCard(cardId: String) =
        apiCall(403 to NO_ACCESS, 404 to "Thẻ ôn không còn tồn tại.") {
            session.authorized { api.deleteCard(it, cardId.trim()).requireConfirmation() }
        }
}

private fun ReviewFilterStatus.queryValue() = wire.takeUnless { this == ReviewFilterStatus.DUE }

private fun filterNotFound(topicId: String?) =
    if (topicId == null) NO_COURSE else "Không tìm thấy khóa học hoặc chủ đề này."
