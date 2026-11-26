package com.example.languagelearning

import androidx.work.Data
import androidx.work.WorkInfo
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.network.createUploadClient
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.data.pronunciation.*
import com.example.languagelearning.data.pronunciation.WorkManagerMediaUploads.Companion.toStatus
import com.example.languagelearning.domain.model.AuthSession
import com.example.languagelearning.domain.model.MediaPurpose
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.domain.repository.MediaUploadFailure
import com.example.languagelearning.domain.repository.MediaUploadStatus
import com.google.gson.JsonParser
import java.io.File
import java.nio.file.Files
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class MediaUploaderTest {
    private val dir: File = Files.createTempDirectory("upload-test").toFile()
    private val clip = File(dir, "take.wav").apply { writeBytes(ByteArray(44 + 32_000) { (it % 7).toByte() }) }
    @After fun cleanUp() { dir.deleteRecursively() }

    private fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(body)
    private fun media(server: MockWebServer, status: String = "pending", token: String? = "t1") =
        """{"data":{"id":"m1","purpose":"pronunciation","status":"$status","contentType":"audio/wav","sizeBytes":${clip.length()},"durationMs":1000,""" +
            """"uploadUrl":${token?.let { "\"${server.url("/storage/upload?token=$it")}\"" } ?: "null"},"expiresAt":"2026-11-27T00:00:00Z"}}"""
    private fun failure(status: Int, code: String) = json("""{"error":{"code":"$code","message":"x","details":[]}}""", status)

    private fun uploader(server: MockWebServer): MediaUploader {
        val retrofit = createRetrofit(server.url("/api/v2/").toString())
        val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        })
        session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), session.version)
        return MediaUploader(DefaultPronunciationRepository(retrofit.create(PronunciationApi::class.java), session), createUploadClient())
    }

    private fun upload(server: MockWebServer, id: String = "req-1") = runBlocking { uploader(server).upload(clip, 1000, MediaPurpose.PRONUNCIATION, id) }

    @Test fun createPutCompleteWithoutTheApiTokenOnTheStorageRequest() {
        MockWebServer().use { server ->
            server.enqueue(json(media(server)))
            server.enqueue(MockResponse().setResponseCode(200))
            server.enqueue(json(media(server, "ready", null)))
            assertEquals("m1", (upload(server) as UploadOutcome.Ready).media.id)

            val create = server.takeRequest()
            assertEquals("/api/v2/pronunciation/media", create.path)
            assertEquals(JsonParser.parseString("""{"contentType":"audio/wav","sizeBytes":${clip.length()},"durationMs":1000,"consent":true,"clientRequestId":"req-1","purpose":"pronunciation"}"""),
                JsonParser.parseString(create.body.readUtf8()))
            val put = server.takeRequest()
            assertEquals("PUT", put.method)
            assertEquals("/storage/upload?token=t1", put.path)
            assertNull("Không gửi Bearer token lên storage", put.getHeader("Authorization"))
            assertEquals("audio/wav", put.getHeader("Content-Type"))
            assertArrayEquals(clip.readBytes(), put.body.readByteArray())
            val complete = server.takeRequest()
            assertEquals("/api/v2/pronunciation/media/m1/complete", complete.path)
            assertEquals("Bearer access", complete.getHeader("Authorization"))
        }
    }

    @Test fun aFileNotYetStoredIsRetriedWithTheSameIdAndAFreshUrl() {
        MockWebServer().use { server ->
            server.enqueue(json(media(server, token = "t1")))
            server.enqueue(MockResponse().setResponseCode(200))
            server.enqueue(failure(409, "CONFLICT"))
            assertEquals(UploadOutcome.Retry, upload(server))
            // Next pass: same clientRequestId, new signed URL; the object already exists so storage refuses the PUT.
            server.enqueue(json(media(server, token = "t2")))
            server.enqueue(MockResponse().setResponseCode(400).setBody("""{"error":"Duplicate"}"""))
            server.enqueue(json(media(server, "ready", null)))
            assertTrue(upload(server) is UploadOutcome.Ready)
            val paths = List(6) { server.takeRequest() }
            assertEquals(listOf("req-1", "req-1"), listOf(paths[0], paths[3]).map {
                JsonParser.parseString(it.body.readUtf8()).asJsonObject["clientRequestId"].asString })
            assertEquals(listOf("/storage/upload?token=t1", "/storage/upload?token=t2"), listOf(paths[1].path, paths[4].path))
        }
    }

    @Test fun finalAnswersStopTheUpload() {
        MockWebServer().use { server ->
            server.enqueue(json(media(server, "ready", null)))
            assertTrue("Đã xong từ lượt trước thì không PUT lại", upload(server) is UploadOutcome.Ready)
            assertEquals(1, server.requestCount)

            server.enqueue(json(media(server)))
            server.enqueue(MockResponse().setResponseCode(200))
            server.enqueue(json(media(server, "rejected", null)))
            assertEquals(UploadOutcome.Failed(MediaUploadFailure.REJECTED), upload(server))

            server.enqueue(json(media(server, token = null)))
            assertEquals("Media pending không còn URL là đã hết hạn", UploadOutcome.Failed(MediaUploadFailure.EXPIRED), upload(server))

            server.enqueue(failure(422, "VALIDATION_ERROR"))
            assertEquals(UploadOutcome.Failed(MediaUploadFailure.REFUSED), upload(server))
            server.enqueue(failure(409, "CONFLICT"))
            assertEquals("Trùng clientRequestId với payload khác", UploadOutcome.Failed(MediaUploadFailure.REFUSED), upload(server))
        }
    }

    @Test fun temporaryFailuresAreRetried() {
        MockWebServer().use { server ->
            server.enqueue(failure(429, "TOO_MANY_REQUESTS"))
            assertEquals("Đã có 10 media pending", UploadOutcome.Retry, upload(server))
            server.enqueue(failure(503, "SERVICE_UNAVAILABLE"))
            assertEquals(UploadOutcome.Retry, upload(server))
            server.enqueue(json(media(server)))
            server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
            assertEquals(UploadOutcome.Retry, upload(server))
            assertEquals("Mất kết nối khi PUT thì chưa gọi complete", 4, server.requestCount)
        }
    }

    @Test fun localProblemsFailWithoutAnyRequest() {
        MockWebServer().use { server ->
            assertEquals(UploadOutcome.Failed(MediaUploadFailure.FILE_MISSING),
                runBlocking { uploader(server).upload(File(dir, "gone.wav"), 1000, MediaPurpose.PRONUNCIATION, "r") })
            val huge = File(dir, "huge.wav").apply { writeBytes(ByteArray((MediaUploader.MAX_BYTES + 1).toInt())) }
            assertEquals(UploadOutcome.Failed(MediaUploadFailure.REFUSED),
                runBlocking { uploader(server).upload(huge, 1000, MediaPurpose.ASSESSMENT, "r") })
            assertEquals(0, server.requestCount)
        }
    }

    @Test fun workStatesMapToUploadStatus() {
        fun info(state: WorkInfo.State, output: Data = Data.EMPTY) = WorkInfo(UUID.randomUUID(), state, emptySet(), output)
        assertEquals(MediaUploadStatus.Pending, info(WorkInfo.State.ENQUEUED).toStatus())
        assertEquals(MediaUploadStatus.Pending, info(WorkInfo.State.RUNNING).toStatus())
        assertEquals(MediaUploadStatus.Ready("m1"), info(WorkInfo.State.SUCCEEDED, Data.Builder().putString("mediaId", "m1").build()).toStatus())
        assertEquals(MediaUploadStatus.Failed(MediaUploadFailure.EXPIRED),
            info(WorkInfo.State.FAILED, Data.Builder().putString("failure", "EXPIRED").build()).toStatus())
        assertEquals(MediaUploadStatus.Failed(MediaUploadFailure.FILE_MISSING), info(WorkInfo.State.CANCELLED).toStatus())
    }
}
