package com.example.languagelearning

import com.example.languagelearning.core.network.BackendRoles
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.data.health.HealthApi
import com.example.languagelearning.data.assessment.AssessmentApi
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.course.CourseApi
import com.example.languagelearning.data.exercise.ExerciseApi
import com.example.languagelearning.data.features.FeatureApi
import com.example.languagelearning.data.game.GameApi
import com.example.languagelearning.data.grammar.GrammarApi
import com.example.languagelearning.data.handwriting.HandwritingApi
import com.example.languagelearning.data.lesson.LessonApi
import com.example.languagelearning.data.notification.NotificationApi
import com.example.languagelearning.data.planner.PlannerApi
import com.example.languagelearning.data.practice.PracticeApi
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.data.progress.ProgressApi
import com.example.languagelearning.data.pronunciation.PronunciationApi
import com.example.languagelearning.data.review.ReviewApi
import com.example.languagelearning.data.vocabulary.VocabularyApi
import com.google.gson.*
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import java.lang.reflect.WildcardType
import org.junit.Assert.*
import org.junit.Test
import retrofit2.http.*

/** Tests the Kotlin declarations against the backend snapshot, including inactive scaffolds. */
class BackendContractCoverageTest {
    private val gson = GsonBuilder().serializeNulls().create()
    private val snapshot = JsonParser.parseString(javaClass.getResource("/backend-contracts.json")!!.readText()).asJsonObject
    private val schemas = snapshot.getAsJsonObject("schemas")
    private val apis = mapOf(
        "auth" to AuthApi::class.java,
        "users" to UserApi::class.java,
        "courses" to CourseApi::class.java,
        "features" to FeatureApi::class.java,
        "lessons" to LessonApi::class.java,
        "exercises" to ExerciseApi::class.java,
        "vocabulary" to VocabularyApi::class.java,
        "reviews" to ReviewApi::class.java,
        "grammar" to GrammarApi::class.java,
        "handwriting" to HandwritingApi::class.java,
        "practice" to PracticeApi::class.java,
        "pronunciation" to PronunciationApi::class.java,
        "assessments" to AssessmentApi::class.java,
        "games" to GameApi::class.java,
        "planner" to PlannerApi::class.java,
        "notifications" to NotificationApi::class.java,
        "progress" to ProgressApi::class.java,
        "health" to HealthApi::class.java,
    )

    private fun sample(schema: JsonObject): JsonElement {
        schema.get("\$ref")?.let { return sample(schemas.getAsJsonObject(it.asString.substringAfterLast('/'))) }
        schema.getAsJsonArray("anyOf")?.let { return JsonNull.INSTANCE }
        schema.getAsJsonArray("oneOf")?.let { return sample(it.first().asJsonObject) }
        schema.getAsJsonArray("enum")?.let { return it.first().deepCopy() }
        return when (schema.get("type")?.asString) {
            "object" -> JsonObject().apply {
                schema.getAsJsonObject("properties").entrySet().forEach { (key, value) -> add(key, sample(value.asJsonObject)) }
            }
            "array" -> JsonArray().apply {
                repeat(schema.get("minItems")?.asInt ?: 1) { add(sample(schema.getAsJsonObject("items"))) }
            }
            "boolean" -> JsonPrimitive(false)
            "integer", "number" -> JsonPrimitive(schema.get("minimum")?.asNumber ?: 1)
            else -> JsonPrimitive(when (schema.get("format")?.asString) {
                "date-time" -> "2026-10-26T00:00:00Z"
                "date" -> "2026-10-26"
                "uuid" -> "11111111-1111-4111-8111-111111111111"
                "email" -> "an@example.com"
                else -> "value"
            })
        }
    }

    private fun unwrap(type: Type): Type = if (type is WildcardType) type.lowerBounds.firstOrNull() ?: type.upperBounds.first() else type

    @Test fun all98RoutesHaveMatchingHttpParametersRolesAndWireTypes() {
        val retrofit = createRetrofit("https://contract.invalid/api/v2/")
        var count = 0
        for ((module, api) in apis) {
            // Retrofit eagerly validates declarations without issuing any HTTP requests.
            retrofit.newBuilder().validateEagerly(true).build().create(api)
            val methods = api.declaredMethods.filter { method ->
                method.annotations.any { it is GET || it is POST || it is PUT || it is PATCH || it is DELETE }
            }.associateBy { it.name }
            val routes = snapshot.getAsJsonObject("contracts").getAsJsonArray(module)
            assertEquals(module, routes.size(), methods.size)
            for (element in routes) {
                val route = element.asJsonObject
                val handler = route.get("handler").asString
                val method = methods.getValue(handler)
                val expectedVerb = route.get("method").asString.uppercase()
                val http = method.annotations.single { it.annotationClass.simpleName in listOf("GET", "POST", "PUT", "PATCH", "DELETE") }
                assertEquals(handler, expectedVerb, http.annotationClass.simpleName)
                val actualPath = http.javaClass.getMethod("value").invoke(http) as String
                val routePath = route.get("path").asString
                val expectedPath = if (module == "health") routePath else module + (if (routePath == "/") "" else routePath.replace(Regex(":([A-Za-z0-9_]+)"), "{$1}"))
                assertEquals(handler, expectedPath, actualPath)

                val parameters = method.parameterAnnotations
                val headers = parameters.flatMap { it.filterIsInstance<Header>() }.map { it.value }
                assertEquals(handler, if (route.get("public")?.asBoolean == true) emptyList<String>() else listOf("Authorization"), headers)
                val expectedPaths = Regex(":([A-Za-z0-9_]+)").findAll(routePath).map { it.groupValues[1] }.toSet()
                assertEquals(handler, expectedPaths, parameters.flatMap { it.filterIsInstance<Path>() }.map { it.value }.toSet())
                val expectedQuery = route.getAsJsonObject("query")?.getAsJsonObject("properties")?.keySet().orEmpty()
                assertEquals(handler, expectedQuery, parameters.flatMap { it.filterIsInstance<Query>() }.map { it.value }.toSet())
                val roles = route.getAsJsonArray("roles")?.map { it.asString }.orEmpty()
                assertEquals(handler, roles, method.getAnnotation(BackendRoles::class.java)?.value?.toList().orEmpty())

                val bodyIndex = parameters.indexOfFirst { it.any { annotation -> annotation is Body } }
                assertEquals(handler, route.has("body"), bodyIndex >= 0)
                if (bodyIndex >= 0) {
                    val example = sample(route.getAsJsonObject("body"))
                    val type = method.genericParameterTypes[bodyIndex]
                    assertFalse(type.typeName.contains("domain.model"))
                    assertEquals(handler, example, gson.toJsonTree(gson.fromJson<Any>(example, type), type))
                }
                val continuation = method.genericParameterTypes.last() as ParameterizedType
                val resultType = unwrap(continuation.actualTypeArguments.single()) as ParameterizedType
                if (route.get("redirect")?.asBoolean == true) {
                    assertEquals("retrofit2.Response", (resultType.rawType as Class<*>).name)
                } else {
                    assertEquals("com.example.languagelearning.core.network.ApiResponse", (resultType.rawType as Class<*>).name)
                    val dataType = resultType.actualTypeArguments.single()
                    assertFalse(dataType.typeName.contains("domain.model"))
                    val example = sample(route.getAsJsonObject("data"))
                    assertEquals(handler, example, gson.toJsonTree(gson.fromJson<Any>(example, dataType), dataType))
                }
                count++
            }
        }
        assertEquals(98, count)
    }
}
