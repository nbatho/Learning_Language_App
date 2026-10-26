package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.data.vocabulary.DefaultVocabularyRepository
import com.example.languagelearning.data.vocabulary.TopicDto
import com.example.languagelearning.data.vocabulary.VocabularyApi
import com.example.languagelearning.data.vocabulary.toDomain
import com.example.languagelearning.domain.error.AppException
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

class PendingScaffoldsTest {
    @Test fun repositoryAndMapperStubsFailExplicitlyWithoutCallingHttp() = runBlocking {
        MockWebServer().use { server ->
            val retrofit = createRetrofit(server.url("/api/v2/").toString())
            val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
                override fun read(): StoredToken? = null
                override fun write(token: StoredToken) = Unit
                override fun clear() = Unit
            })
            val repo = DefaultVocabularyRepository(retrofit.create(VocabularyApi::class.java), session)
            val repositoryError = runCatching { repo.getLexeme("lexeme") }.exceptionOrNull() as AppException
            val mapperError = runCatching { TopicDto("topic", "zh", "Topic").toDomain() }.exceptionOrNull() as AppException
            for (error in listOf(repositoryError, mapperError)) {
                assertEquals("API_NOT_INTEGRATED", error.code)
                assertNull(error.status)
            }
            assertEquals(0, server.requestCount)
        }
    }
}
