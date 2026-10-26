package com.example.languagelearning.feature.practice.writing

import com.example.languagelearning.R

data class WritingSample(
    val prompt: Int, val sentence: String, val pinyin: String,
    val tokens: List<String>, val tokenPinyin: List<String>, val order: List<Int>,
    val gap: String, val options: List<String>, val optionPinyin: List<String>, val answer: Int,
    val explanation: Int,
)

/** Bundled UI examples, never uploaded as learning results. */
fun writingSamples(language: WritingLanguage): List<WritingSample> = if (language == WritingLanguage.EN) listOf(
    WritingSample(R.string.writing_en_prompt_1, "I study English every day.", "",
        listOf("every day", "I", "English", "study"), emptyList(), listOf(1, 3, 2, 0),
        "I ___ English every day.", listOf("studies", "study", "studying"), emptyList(), 1, R.string.writing_en_explain_1),
    WritingSample(R.string.writing_en_prompt_2, "She goes to school every day.", "",
        listOf("to school", "every day", "She", "goes"), emptyList(), listOf(2, 3, 0, 1),
        "She ___ to school every day.", listOf("go", "goes", "going"), emptyList(), 1, R.string.writing_en_explain_2),
    WritingSample(R.string.writing_en_prompt_3, "We like learning together.", "",
        listOf("together", "learning", "We", "like"), emptyList(), listOf(2, 3, 1, 0),
        "We ___ learning together.", listOf("likes", "liking", "like"), emptyList(), 2, R.string.writing_en_explain_3),
) else listOf(
    WritingSample(R.string.writing_zh_prompt_1, "我是学生。", "Wǒ shì xuésheng.",
        listOf("学生", "我", "是"), listOf("xuésheng", "wǒ", "shì"), listOf(1, 2, 0),
        "我 ___ 学生。", listOf("是", "在", "有"), listOf("shì", "zài", "yǒu"), 0, R.string.writing_zh_explain_1),
    WritingSample(R.string.writing_zh_prompt_2, "我每天学习中文。", "Wǒ měitiān xuéxí Zhōngwén.",
        listOf("中文", "学习", "我", "每天"), listOf("Zhōngwén", "xuéxí", "wǒ", "měitiān"), listOf(2, 3, 1, 0),
        "我每天 ___ 中文。", listOf("学生", "学习", "学校"), listOf("xuésheng", "xuéxí", "xuéxiào"), 1, R.string.writing_zh_explain_2),
    WritingSample(R.string.writing_zh_prompt_3, "她喜欢喝茶。", "Tā xǐhuan hē chá.",
        listOf("喝", "茶", "喜欢", "她"), listOf("hē", "chá", "xǐhuan", "tā"), listOf(3, 2, 0, 1),
        "她喜欢 ___ 茶。", listOf("吃", "看", "喝"), listOf("chī", "kàn", "hē"), 2, R.string.writing_zh_explain_3),
)
