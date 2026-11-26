package com.example.languagelearning.data.grammar

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.exercise.ExerciseDto
import com.example.languagelearning.data.exercise.toDomain
import com.example.languagelearning.domain.model.*

fun GrammarPointDto.toDomain(): GrammarPoint = GrammarPoint(
    id = id.requireField("GrammarPoint.id"),
    languageCode = languageCode.requireField("GrammarPoint.languageCode"),
    title = title.requireField("GrammarPoint.title"),
    level = level.requireField("GrammarPoint.level"),
    explanation = explanation.requireField("GrammarPoint.explanation"),
    examples = examples.requireField("GrammarPoint.examples").mapRequired { it },
)

fun Page<GrammarPointDto>.toGrammarPoints(): Paged<GrammarPoint> =
    Paged(items.requireField("items").mapRequired { it.toDomain() }, nextCursor?.takeIf { it.isNotBlank() })

fun Page<ExerciseDto>.toExercises(): Paged<Exercise> =
    Paged(items.requireField("items").mapRequired { it.toDomain() }, nextCursor?.takeIf { it.isNotBlank() })
