package com.example.languagelearning.core.ui.components

import android.content.res.Configuration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.theme.StudyColor
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormat = DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", Locale.forLanguageTag("vi"))
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

internal fun displayScheduleDate(date: LocalDate): String =
    date.format(dateFormat).replaceFirstChar { it.titlecase(Locale.forLanguageTag("vi")) }

private fun LocalDate.utcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScheduleDateField(label: String, date: LocalDate?, onChange: (LocalDate) -> Unit, enabled: Boolean) {
    var open by rememberSaveable { mutableStateOf(false) }
    Column {
        StudyText(label, size = 13)
        StudyButton(date?.let(::displayScheduleDate) ?: stringResource(R.string.schedule_pick_date),
            { open = true }, background = StudyColor.Surface, enabled = enabled)
    }
    if (open) {
        val state = rememberDatePickerState(initialSelectedDateMillis = date?.utcMillis())
        DatePickerDialog(onDismissRequest = { open = false }, confirmButton = {
            TextButton({
                state.selectedDateMillis?.let { onChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }
                open = false
            }, enabled = state.selectedDateMillis != null) { Text(stringResource(R.string.schedule_select)) }
        }, dismissButton = {
            TextButton({ open = false }) { Text(stringResource(android.R.string.cancel)) }
        }) { DatePicker(state) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScheduleTimeField(label: String, time: String, onChange: (String) -> Unit,
    enabled: Boolean, modifier: Modifier = Modifier, allowEndOfDay: Boolean = false) {
    var open by rememberSaveable { mutableStateOf(false) }
    Column(modifier) {
        StudyText(label, size = 13)
        StudyButton(time, { open = true }, background = StudyColor.Surface, enabled = enabled)
    }
    if (open) {
        val initial = runCatching { LocalTime.parse(time) }.getOrDefault(LocalTime.MIDNIGHT)
        val state = rememberTimePickerState(initial.hour, initial.minute, is24Hour = true)
        AlertDialog(onDismissRequest = { open = false },
            title = { Text(label) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val configuration = LocalConfiguration.current
                    if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE || configuration.screenWidthDp < 380)
                        TimeInput(state)
                    else TimePicker(state)
                    if (allowEndOfDay) TextButton({ onChange("24:00"); open = false }) {
                        Text(stringResource(R.string.schedule_end_of_day))
                    }
                }
            },
            confirmButton = { TextButton({
                onChange(LocalTime.of(state.hour, state.minute).format(timeFormat))
                open = false
            }) { Text(stringResource(R.string.schedule_select)) } },
            dismissButton = { TextButton({ open = false }) { Text(stringResource(android.R.string.cancel)) } },
        )
    }
}

@Composable
internal fun ScheduleTimezoneField(value: String, onChange: (String) -> Unit, enabled: Boolean) {
    var open by rememberSaveable { mutableStateOf(false) }
    StudyText(stringResource(R.string.personal_timezone), size = 13)
    StudyButton(value.ifBlank { ZoneId.systemDefault().id }.replace('_', ' '),
        { open = true }, background = StudyColor.Surface, enabled = enabled)
    if (open) {
        var query by rememberSaveable { mutableStateOf("") }
        val zones = remember { ZoneId.getAvailableZoneIds().sorted() }
        val device = ZoneId.systemDefault().id
        AlertDialog(onDismissRequest = { open = false },
            title = { Text(stringResource(R.string.personal_timezone)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyField(stringResource(R.string.schedule_timezone_search), "", "", query, { query = it })
                    LazyColumn(Modifier.heightIn(max = 250.dp)) {
                        if (device in zones && query.isBlank()) item {
                            TextButton({ onChange(device); open = false }) {
                                Text(stringResource(R.string.schedule_timezone_device, device.replace('_', ' ')))
                            }
                        }
                        items(zones.filter { it.replace('_', ' ').contains(query.trim(), ignoreCase = true) }) { zone ->
                            TextButton({ onChange(zone); open = false }) { Text(zone.replace('_', ' ')) }
                        }
                    }
                }
            },
            confirmButton = { TextButton({ open = false }) { Text(stringResource(android.R.string.cancel)) } },
        )
    }
}
