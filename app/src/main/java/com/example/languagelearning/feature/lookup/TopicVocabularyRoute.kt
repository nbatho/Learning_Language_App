package com.example.languagelearning.feature.lookup

import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*

/** PRACTICE-02: topics → their words, with "add the whole topic to review" (POST /reviews/topics/:id/cards). */
@Composable
internal fun TopicVocabularyRoute(viewModel: LookupViewModel, courseId: String?, reviewEnabled: Boolean, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel, state.languageCode) { viewModel.loadTopics() }
    val topic = state.topic
    StudyScreen(footer = if (topic == null || !reviewEnabled) null else ({
        StudyButton(stringResource(if (state.addingTopic) R.string.dict_topic_adding else R.string.dict_topic_add),
            { viewModel.addTopicToReview(courseId) }, enabled = !state.addingTopic)
    })) {
        V2TopBar(stringResource(R.string.dict_title), topic?.title ?: stringResource(R.string.dict_topics_title),
            { if (topic != null) viewModel.closeTopic() else actions.back() })
        if (topic == null) {
            RequestStatus(state.topicsLoading, state.topicsError, stringResource(R.string.remote_retry), { viewModel.loadTopics(force = true) },
                loadingMessage = stringResource(R.string.dict_topics_loading))
            if (state.topicsLoaded && state.topics.isEmpty() && state.topicsError == null) {
                StudyText(stringResource(R.string.dict_topics_empty), color = StudyColor.Muted)
            }
            state.topics.forEach { item -> V2ActionRow(item.title, "", "87bd7.svg", { viewModel.openTopic(item) }) }
        } else {
            OperationStatus(null, state.topicMessage)
            StudyText(stringResource(R.string.dict_topic_words), size = 18, weight = FontWeight.ExtraBold)
            if (!state.topicLoading && state.topicError == null && state.topicLexemes.isEmpty()) {
                StudyText(stringResource(R.string.dict_topic_empty), color = StudyColor.Muted)
            }
            state.topicLexemes.forEach { lexeme ->
                LexemeRow(lexeme) { viewModel.open(lexeme); actions.navigate(wordRoute(state.languageCode)) }
            }
            RequestStatus(state.topicLoading, state.topicError, stringResource(R.string.remote_retry), viewModel::loadMoreTopic)
            LoadMoreOnVisible(state.topicCursor != null && !state.topicLoading && state.topicError == null, viewModel::loadMoreTopic)
            StudyButton(stringResource(R.string.dict_topic_back), viewModel::closeTopic, background = StudyColor.Surface, foreground = StudyColor.Heading)
        }
    }
}
