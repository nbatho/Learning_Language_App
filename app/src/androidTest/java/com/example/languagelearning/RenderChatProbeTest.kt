package com.example.languagelearning

import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.data.auth.SessionManager
import com.google.gson.JsonObject
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface RenderChatProbeApi {
    @POST("chat/sessions")
    suspend fun create(@Header("Authorization") auth: String, @Body body: JsonObject): Response<JsonObject>

    @POST("chat/sessions/{id}/messages")
    suspend fun send(@Header("Authorization") auth: String, @Path("id") id: String, @Body body: JsonObject): Response<JsonObject>
}

@RunWith(AndroidJUnit4::class)
class RenderChatProbeTest {
    @Test fun sendOneMessage() = runBlocking {
        val runner = InstrumentationRegistry.getInstrumentation()
        fun report(message: String) = runner.sendStatus(0, Bundle().apply { putString("stream", "\n$message\n") })
        val app = runner.targetContext.applicationContext as LearningApplication
        val session = app.container.session as SessionManager
        val render = "https://learning-language-backend-m2u7.onrender.com/api/v2/"
        // A manual probe against the live backend: it needs a device that is configured for Render
        // and already signed in. Other UI tests clear app data, so assume rather than fail here —
        // otherwise this probe's result depends on the order the suite happens to run in.
        assumeTrue("The installed app is not configured for Render.", BuildConfig.API_BASE_URL == render)
        assumeTrue("No account is signed in on this device.", session.currentAccountId != null)
        val api = createRetrofit(render, readTimeoutSeconds = 55).create(RenderChatProbeApi::class.java)
        val created = session.authorized { auth ->
            api.create(auth, JsonObject().apply {
                addProperty("languageCode", "en")
                addProperty("title", "Kiểm thử Gemini trên Render")
            })
        }
        report("Create chat HTTP ${created.code()}")
        if (!created.isSuccessful) {
            report(created.errorBody()?.string().orEmpty())
            return@runBlocking
        }
        val id = created.body()!!.getAsJsonObject("data").get("id").asString
        val reply = session.authorized { auth ->
            api.send(auth, id, JsonObject().apply {
                addProperty("content", "Give me one short English sentence using the present simple tense.")
                addProperty("clientRequestId", UUID.randomUUID().toString())
            })
        }
        report("Send message HTTP ${reply.code()}")
        report(if (reply.isSuccessful) {
            val assistant = reply.body()!!.getAsJsonObject("data").getAsJsonObject("assistantMessage")
            "${assistant.get("role").asString}: ${assistant.get("content").asString}"
        } else reply.errorBody()?.string().orEmpty())
    }
}
