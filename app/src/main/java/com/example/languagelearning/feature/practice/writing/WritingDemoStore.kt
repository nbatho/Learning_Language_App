package com.example.languagelearning.feature.practice.writing

import android.content.Context
import com.example.languagelearning.LearningApplication
import org.json.JSONArray
import org.json.JSONObject

/** Isolated device demo state, not authenticated progress. */
class WritingDemoStore(context: Context, language: WritingLanguage, mode: WritingMode) {
    private val owner = (context.applicationContext as? LearningApplication)?.container?.session?.state?.value?.user?.id
    private val prefs = context.getSharedPreferences(owner?.let { "writing_ui_$it" } ?: "writing_ui_demo_v1", Context.MODE_PRIVATE)
    private val key = "${language.name}_${mode.name}"
    fun load(): WritingSession = runCatching {
        val json = JSONObject(prefs.getString(key, null) ?: return WritingSession())
        fun ints(name: String) = json.getJSONArray(name).let { a -> List(a.length()) { a.getInt(it) } }
        val results = json.getJSONArray("results").let { a -> List(a.length()) { a.getBoolean(it) } }
        WritingSession(json.getInt("index"), ints("selected"), results, json.getBoolean("checked"),
            json.getBoolean("correct"), ints("queue"), json.getBoolean("reviewing"),
            json.getBoolean("finished"), json.getBoolean("pinyin"))
    }.getOrDefault(WritingSession())
    fun save(state: WritingSession) {
        val json = JSONObject().put("index", state.index).put("selected", JSONArray(state.selected))
            .put("results", JSONArray(state.firstResults)).put("checked", state.checked)
            .put("correct", state.correct).put("queue", JSONArray(state.reviewQueue))
            .put("reviewing", state.reviewing).put("finished", state.finished).put("pinyin", state.pinyin)
        prefs.edit().putString(key, json.toString()).apply()
    }
}
