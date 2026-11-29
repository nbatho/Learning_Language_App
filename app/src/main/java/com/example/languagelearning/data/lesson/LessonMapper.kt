package com.example.languagelearning.data.lesson

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*

fun LessonContentDto.toDomain(): LessonContent = LessonContent(
    stimuli = stimuli?.let { it.mapRequired { it.toDomain() } },
    objective = objective,
    blocks = blocks.orEmpty().mapRequired {
        LessonBlock(it.type.requireField("LessonBlock.type"), it.text.requireField("LessonBlock.text"))
    },
)

fun LessonDto.toDomain(): Lesson = Lesson(
    id = id.requireField("Lesson.id"),
    courseId = courseId.requireField("Lesson.courseId"),
    unitId = unitId.requireField("Lesson.unitId"),
    title = title.requireField("Lesson.title"),
    contentVersion = contentVersion.requireField("Lesson.contentVersion"),
    status = status.requireField("Lesson.status"),
    content = content?.let { it.toDomain() },
)

fun LessonStimulusDto.toDomain(): LessonStimulus = LessonStimulus(
    type = type.requireField("LessonStimulus.type"),
    text = text,
    mediaUrl = mediaUrl,
)

fun PublishLessonCommand.toRequest(): PublishLessonRequest = PublishLessonRequest(expectedVersion)
