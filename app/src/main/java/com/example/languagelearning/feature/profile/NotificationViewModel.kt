package com.example.languagelearning.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.NotificationRepository
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class NotificationState(
    val preferences: NotificationPreferences? = null,
    val events: List<NotificationEvent> = emptyList(),
    val cursor: String? = null,
    val loading: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,
)

internal class NotificationViewModel(private val repository: NotificationRepository) : ViewModel() {
    private val mutable = MutableStateFlow(NotificationState())
    val state = mutable.asStateFlow()

    init { reload() }

    fun reload() = run {
        val preferences = repository.getPreferences()
        mutable.value = state.value.copy(preferences = preferences)
        val events = repository.listEvents(20, null)
        mutable.value = state.value.copy(events = events.items, cursor = events.nextCursor)
    }

    fun loadMore() {
        val cursor = state.value.cursor ?: return
        run {
            val page = repository.listEvents(20, cursor)
            mutable.value = state.value.copy(events = (state.value.events + page.items).distinctBy { it.id },
                cursor = page.nextCursor?.takeUnless { it == cursor })
        }
    }

    fun save(value: UpdateNotificationPreferencesCommand) {
        val timezone = value.timezone.trim()
        val time = Regex("(?:[01][0-9]|2[0-3]):[0-5][0-9]")
        if (timezone !in ZoneId.getAvailableZoneIds() || !time.matches(value.quietStart) || !time.matches(value.quietEnd)) {
            mutable.value = state.value.copy(error = "Nhập múi giờ IANA và giờ yên lặng theo dạng HH:mm.", saved = false)
            return
        }
        run {
            val saved = repository.updatePreferences(value.copy(timezone = timezone))
            mutable.value = state.value.copy(preferences = saved, saved = true)
        }
    }

    private fun run(block: suspend () -> Unit) {
        if (state.value.loading) return
        mutable.value = state.value.copy(loading = true, saved = false, error = null)
        viewModelScope.launch {
            try { block() }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) { mutable.value = state.value.copy(error = errorMessage(error)) }
            finally { mutable.value = state.value.copy(loading = false) }
        }
    }
}
