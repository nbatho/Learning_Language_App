package com.example.languagelearning

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.languagelearning.core.files.LocalUserData
import com.example.languagelearning.data.exercise.FileExerciseDraftStore
import com.example.languagelearning.domain.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ExerciseStorageTest {
    @Test fun pendingPayloadSurvivesNewStoreAndLogoutPreventsLateWrites() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val owner = "exercise-storage-test"
        val local = LocalUserData(context)
        val store = FileExerciseDraftStore(context)
        val pending = AnswerSubmission("session", 2, ExerciseAnswer("exercise", "ordering", listOf("token-2", "token-1")), "fixed-request")
        val draft = ExerciseDraft("lesson", 2, "fixed-start", "session", "exercise", listOf("token-2", "token-1"), pending = pending)
        try {
            store.useAccount(owner); store.write(owner, draft)
            val restored = FileExerciseDraftStore(context).apply { useAccount(owner) }
            assertEquals(draft, restored.read(owner, "lesson"))
            assertTrue(local.info(owner).files > 0)
            store.useAccount(null); local.clear(owner)
            assertTrue(runCatching { store.write(owner, draft) }.exceptionOrNull() is CancellationException)
            store.useAccount(owner)
            assertNull(store.read(owner, "lesson"))
            store.useAccount("exercise-other-user")
            assertNull(store.read("exercise-other-user", "lesson"))
        } finally { local.clear(owner); local.clear("exercise-other-user") }
    }
}
