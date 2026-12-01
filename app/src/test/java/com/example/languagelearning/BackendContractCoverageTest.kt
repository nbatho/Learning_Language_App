package com.example.languagelearning

import com.example.languagelearning.core.network.BackendRoles
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.data.health.HealthApi
import com.example.languagelearning.data.assessment.AssessmentApi
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.chat.ChatApi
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
import com.example.languagelearning.data.vocabulary.VocabularyOcrApi
import com.google.gson.*
import java.lang.reflect.Method
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import java.lang.reflect.WildcardType
import org.junit.Assert.*
import org.junit.Test
import retrofit2.http.*

/**
 * Tests the Kotlin declarations against the backend snapshot, including inactive scaffolds.
 * Routes are matched in both directions by HTTP verb and path, so no route count is kept here: refresh the
 * snapshot with `node scripts/export-backend-contracts.mjs <backend>` and the test follows it. The only
 * exclusions are routes the app must never call, listed with their reason in [notForAndroid].
 */
class BackendContractCoverageTest {
    private val gson = GsonBuilder().serializeNulls().create()
    private val snapshot = JsonParser.parseString(javaClass.getResource("/backend-contracts.json")!!.readText()).asJsonObject
    private val schemas = snapshot.getAsJsonObject("schemas")
    private val contracts = snapshot.getAsJsonObject("contracts")
    private val apis = listOf(
        "auth" to AuthApi::class.java,
        "users" to UserApi::class.java,
        "courses" to CourseApi::class.java,
        "features" to FeatureApi::class.java,
        "lessons" to LessonApi::class.java,
        "exercises" to ExerciseApi::class.java,
        "vocabulary" to VocabularyApi::class.java,
        "vocabulary" to VocabularyOcrApi::class.java,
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
        "chat" to ChatApi::class.java,
        "health" to HealthApi::class.java,
    )
    private val httpVerbs = listOf("GET", "POST", "PUT", "PATCH", "DELETE")
    private val pathParam = Regex(":([A-Za-z0-9_]+)")

    private data class Endpoint(val verb: String, val path: String) {
        override fun toString() = "$verb $path"
    }

    private class BackendRoute(val module: String, val json: JsonObject) {
        val handler: String = json.get("handler").asString
        val path: String = json.get("path").asString
    }

    private class RetrofitMethod(val module: String, val api: Class<*>, val method: Method) {
        override fun toString() = "${api.simpleName}.${method.name}"
    }

    /** Retrofit paths are relative to /api/v2/ except health, which is mounted at the server root. */
    private fun retrofitPath(module: String, routePath: String): String =
        if (module == "health") routePath
        else module + (if (routePath == "/") "" else routePath.replace(pathParam, "{$1}"))

    private val backendRoutes: Map<Endpoint, BackendRoute> by lazy {
        contracts.entrySet().flatMap { (module, routes) ->
            routes.asJsonArray.map { element ->
                val route = BackendRoute(module, element.asJsonObject)
                Endpoint(route.json.get("method").asString.uppercase(), retrofitPath(module, route.path)) to route
            }
        }.toMap()
    }

    /** Verb and path of a Retrofit method; @HTTP covers verbs that need a body Retrofit's own annotation forbids (DELETE). */
    private fun endpointOf(method: Method): Endpoint? {
        method.getAnnotation(HTTP::class.java)?.let { return Endpoint(it.method.uppercase(), it.path) }
        val http = method.annotations.singleOrNull { it.annotationClass.simpleName in httpVerbs } ?: return null
        return Endpoint(http.annotationClass.simpleName!!, http.javaClass.getMethod("value").invoke(http) as String)
    }

    private val retrofitMethods: List<Pair<Endpoint, RetrofitMethod>> by lazy {
        val retrofit = createRetrofit("https://contract.invalid/api/v2/").newBuilder().validateEagerly(true).build()
        apis.flatMap { (module, api) ->
            // Retrofit eagerly validates declarations without issuing any HTTP requests.
            retrofit.create(api)
            api.declaredMethods.mapNotNull { method ->
                endpointOf(method)?.let { it to RetrofitMethod(module, api, method) }
            }
        }
    }

    @Test fun everyBackendModuleHasARetrofitApi() {
        assertEquals(
            "Module trong snapshot và trong bảng apis phải trùng nhau",
            contracts.keySet().sorted(),
            apis.map { it.first }.distinct().sorted(),
        )
    }

    /**
     * Routes the backend serves for another client and Android deliberately leaves undeclared, each with
     * its reason. Not a to-do list: a route belongs here only when the app must never call it.
     */
    private val notForAndroid = mapOf(
        // Browser redirect flow; Android signs in with POST auth/google (decisions-pending.md §14).
        Endpoint("GET", "auth/google/authorize") to "Google OAuth cho bản web",
        Endpoint("GET", "auth/google/callback") to "Google OAuth cho bản web",
        // Grading tools for content admins and reviewers; the learner app only reads results (FE-21).
        Endpoint("GET", "assessments/attempts/{attemptId}/review") to "Công cụ chấm: đọc bài viết và bản ghi âm cho người chấm",
        Endpoint("POST", "assessments/attempts/{attemptId}/reviewer") to "Công cụ chấm: phân công người chấm",
        Endpoint("POST", "assessments/attempts/{attemptId}/rubric") to "Công cụ chấm: chấm rubric",
        Endpoint("GET", "users/roles") to "Công cụ quản trị: đọc vai trò",
        Endpoint("POST", "users/roles") to "Công cụ quản trị: gán vai trò",
        Endpoint("DELETE", "users/roles/{role}") to "Công cụ quản trị: thu hồi vai trò",
        Endpoint("PATCH", "features/languages/{languageCode}") to "Công cụ quản trị: thiết lập tính năng theo ngôn ngữ",
        Endpoint("PATCH", "features/courses/{courseId}") to "Công cụ quản trị: thiết lập tính năng theo khóa học",
    )

    @Test fun routesExcludedFromAndroidStillExistAndStayUndeclared() {
        val declared = retrofitMethods.map { it.first }.toSet()
        // Once the backend drops a route, its entry must go too, so the list never outlives its reason.
        assertEquals("Route trong notForAndroid đã bị gỡ khỏi backend", emptySet<Endpoint>(), notForAndroid.keys - backendRoutes.keys)
        assertEquals("Route trong notForAndroid lại được khai báo Retrofit", emptySet<Endpoint>(), notForAndroid.keys intersect declared)
    }

    @Test fun everyBackendRouteIsDeclaredInRetrofit() {
        val declared = retrofitMethods.map { it.first }.toSet()
        val missing = backendRoutes.filterKeys { it !in declared && it !in notForAndroid }
            .map { (endpoint, route) -> "$endpoint (${route.module}.${route.handler})" }
        assertTrue(
            "${missing.size}/${backendRoutes.size} route backend chưa có method Retrofit:\n" + missing.joinToString("\n"),
            missing.isEmpty(),
        )
    }

    @Test fun everyRetrofitMethodTargetsAnExistingBackendRoute() {
        val problems = mutableListOf<String>()
        retrofitMethods.groupBy({ it.first }, { it.second }).forEach { (endpoint, methods) ->
            val route = backendRoutes[endpoint]
            when {
                route == null -> problems += "$endpoint ($methods) không tồn tại trên backend"
                methods.size > 1 -> problems += "$endpoint được khai báo nhiều lần: $methods"
                methods.single().module != route.module ->
                    problems += "$endpoint thuộc module ${route.module} nhưng nằm trong ${methods.single()}"
            }
        }
        assertTrue(
            "${problems.size} method Retrofit lệch backend:\n" + problems.joinToString("\n"),
            problems.isEmpty(),
        )
    }

    @Test fun declaredRoutesMatchBackendParametersRolesAndWireTypes() {
        val problems = mutableListOf<String>()
        var checked = 0
        for ((endpoint, declared) in retrofitMethods) {
            val route = backendRoutes[endpoint] ?: continue
            val label = "$endpoint ($declared)"
            fun check(what: String, expected: Any?, actual: Any?) {
                if (expected != actual) problems += "$label · $what: cần $expected, đang là $actual"
            }
            runCatching { checkRoute(route, declared.method, ::check) }
                .onFailure { problems += "$label · ${it.javaClass.simpleName}: ${it.message}" }
            checked++
        }
        assertTrue("Không có route nào được đối chiếu", checked > 0)
        assertTrue(
            "${problems.size} sai lệch trên $checked route đã khai báo:\n" + problems.joinToString("\n"),
            problems.isEmpty(),
        )
    }

    private fun checkRoute(route: BackendRoute, method: Method, check: (String, Any?, Any?) -> Unit) {
        val json = route.json
        check("tên handler", route.handler, method.name)

        val parameters = method.parameterAnnotations
        val headers = parameters.flatMap { it.filterIsInstance<Header>() }.map { it.value }
        check("header", if (json.get("public")?.asBoolean == true) emptyList<String>() else listOf("Authorization"), headers)
        val expectedPaths = pathParam.findAll(route.path).map { it.groupValues[1] }.toSet()
        check("path param", expectedPaths, parameters.flatMap { it.filterIsInstance<Path>() }.map { it.value }.toSet())
        val expectedQuery = json.getAsJsonObject("query")?.getAsJsonObject("properties")?.keySet().orEmpty()
        check("query", expectedQuery, parameters.flatMap { it.filterIsInstance<Query>() }.map { it.value }.toSet())
        val roles = json.getAsJsonArray("roles")?.map { it.asString }.orEmpty()
        check("roles", roles, method.getAnnotation(BackendRoles::class.java)?.value?.toList().orEmpty())

        val bodyIndex = parameters.indexOfFirst { it.any { annotation -> annotation is Body } }
        check("có body", json.has("body"), bodyIndex >= 0)
        if (json.has("body") && bodyIndex >= 0) {
            val type = method.genericParameterTypes[bodyIndex]
            check("body dùng domain model", false, type.typeName.contains("domain.model"))
            checkRoundTrip("body", json.getAsJsonObject("body"), type, check)
        }

        val continuation = method.genericParameterTypes.last() as ParameterizedType
        val resultType = unwrap(continuation.actualTypeArguments.single()) as ParameterizedType
        if (json.get("redirect")?.asBoolean == true) {
            check("kiểu trả về", "retrofit2.Response", (resultType.rawType as Class<*>).name)
        } else {
            check("kiểu trả về", "com.example.languagelearning.core.network.ApiResponse", (resultType.rawType as Class<*>).name)
            val dataType = resultType.actualTypeArguments.single()
            check("data dùng domain model", false, dataType.typeName.contains("domain.model"))
            checkRoundTrip("data", json.getAsJsonObject("data"), dataType, check)
        }
    }

    /**
     * Round-trips one sample per oneOf/anyOf branch through [type]: variant i takes the i-th non-null branch
     * everywhere (or the last one when a union has fewer), so e.g. both the string and the array form of an
     * answer `value` must survive the DTO.
     */
    private fun checkRoundTrip(what: String, schema: JsonObject, type: Type, check: (String, Any?, Any?) -> Unit) {
        val variants = branchCount(schema)
        for (variant in 0 until variants) {
            val example = sample(schema, variant)
            val label = if (variants > 1) "$what JSON (nhánh $variant)" else "$what JSON"
            check(label, example, gson.toJsonTree(gson.fromJson<Any>(example, type), type))
        }
    }

    private fun resolve(schema: JsonObject): JsonObject =
        schema.get("\$ref")?.let { resolve(schemas.getAsJsonObject(it.asString.substringAfterLast('/'))) } ?: schema

    private fun nonNullBranches(schema: JsonObject): List<JsonObject>? =
        (schema.getAsJsonArray("anyOf") ?: schema.getAsJsonArray("oneOf"))
            ?.map { it.asJsonObject }?.filter { it.get("type")?.asString != "null" }

    /** Largest number of non-null branches in any union reachable from [schema]; at least 1. */
    private fun branchCount(schema: JsonObject, refs: Set<String> = emptySet()): Int {
        schema.get("\$ref")?.asString?.let { ref ->
            return if (ref in refs) 1 else branchCount(resolve(schema), refs + ref)
        }
        val nested = buildList {
            nonNullBranches(schema)?.let { branches ->
                add(branches.size)
                branches.forEach { add(branchCount(it, refs)) }
            }
            schema.getAsJsonObject("properties")?.entrySet()?.forEach { (_, value) -> add(branchCount(value.asJsonObject, refs)) }
            schema.getAsJsonObject("items")?.let { add(branchCount(it, refs)) }
        }
        return maxOf(1, nested.maxOrNull() ?: 1)
    }

    private fun sample(schema: JsonObject, variant: Int = 0): JsonElement {
        schema.get("\$ref")?.let { return sample(resolve(schema), variant) }
        // Nullable fields use a non-null branch so nested DTOs are exercised too; null round-trips trivially.
        nonNullBranches(schema)?.let { branches ->
            return if (branches.isEmpty()) JsonNull.INSTANCE
            else sample(branches[minOf(variant, branches.lastIndex)], variant)
        }
        schema.getAsJsonArray("enum")?.let { return it.first().deepCopy() }
        return when (schema.get("type")?.asString) {
            "object" -> JsonObject().apply {
                // A map (e.g. matching answers { promptId: optionId }) has no fixed properties: sample one entry.
                val properties = schema.getAsJsonObject("properties")
                val entries = schema.get("additionalProperties")?.takeIf { it.isJsonObject }?.asJsonObject
                if (properties != null) properties.entrySet().forEach { (key, value) -> add(key, sample(value.asJsonObject, variant)) }
                else if (entries != null) add("key", sample(entries, variant))
            }
            "array" -> JsonArray().apply {
                repeat(schema.get("minItems")?.asInt ?: 1) { add(sample(schema.getAsJsonObject("items"), variant)) }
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
}
