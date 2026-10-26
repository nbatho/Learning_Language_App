package com.example.languagelearning

import com.example.languagelearning.core.notification.*
import com.example.languagelearning.core.preferences.ReminderSettings
import com.example.languagelearning.app.navigation.guestDestination
import org.junit.Assert.*
import org.junit.Test
import java.time.*

class ReminderTest {
    @Test fun quietHoursCrossMidnightAndRespectEndpoints() {
        val start = LocalTime.of(22, 0); val end = LocalTime.of(7, 0)
        assertTrue(inQuietHours(LocalTime.of(23, 0), start, end))
        assertTrue(inQuietHours(LocalTime.of(6, 0), start, end))
        assertFalse(inQuietHours(end, start, end))
        assertFalse(inQuietHours(LocalTime.NOON, start, end))
    }
    @Test fun quietReminderMovesToNextMorningAndUsesDeviceZone() {
        val now = ZonedDateTime.of(2026, 10, 3, 12, 0, 0, 0, ZoneId.of("Asia/Ho_Chi_Minh"))
        assertEquals(now.plusDays(1).withHour(7), nextReminder(now, ReminderSettings(time = "23:00")))
        assertEquals(now.withHour(19), nextReminder(now, ReminderSettings()))
        val later = now.withHour(20)
        assertEquals(now.plusDays(1).withHour(19), nextReminder(later, ReminderSettings()))
    }
    @Test fun guestsCanExploreButCannotReachPrivateTabs() {
        assertEquals("AUTH-02", guestDestination("AUTH-02", false))
        assertEquals("AUTH-05", guestDestination("COURSE-02", false))
        assertEquals("AUTH-09", guestDestination("AUTH-09", false))
        listOf("HOME-01", "PROFILE-01", "LESSON-01", "REVIEW-01", "LOOKUP-01").forEach {
            assertEquals("AUTH-05", guestDestination(it, false))
            assertEquals(it, guestDestination(it, true))
        }
    }
}
