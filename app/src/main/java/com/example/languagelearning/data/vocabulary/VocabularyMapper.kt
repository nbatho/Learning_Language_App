package com.example.languagelearning.data.vocabulary

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*

fun LexemeDto.toDomain(): Lexeme = Lexeme(
    id = id.requireField("Lexeme.id"),
    languageCode = languageCode.requireField("Lexeme.languageCode"),
    text = text.requireField("Lexeme.text"),
    pronunciation = pronunciation,
    pronunciationType = pronunciationType,
    traditional = traditional.requireField("Lexeme.traditional").mapRequired { it },
    meanings = meanings.requireField("Lexeme.meanings").mapRequired { it.toDomain() }.sortedBy { it.senseIndex },
    audioUrl = audioUrl,
)

fun LexemeMeaningDto.toDomain(): LexemeMeaning = LexemeMeaning(
    senseIndex = senseIndex.requireField("LexemeMeaning.senseIndex"),
    locale = locale.requireField("LexemeMeaning.locale"),
    partOfSpeech = partOfSpeech,
    gloss = gloss.requireField("LexemeMeaning.gloss"),
    examples = examples?.mapRequired { it },
)

fun TopicDto.toDomain(): Topic = Topic(
    id = id.requireField("Topic.id"),
    languageCode = languageCode.requireField("Topic.languageCode"),
    title = title.requireField("Topic.title"),
)

fun Page<LexemeDto>.toLexemes(): Paged<Lexeme> =
    Paged(items.requireField("items").mapRequired { it.toDomain() }, nextCursor?.takeIf { it.isNotBlank() })
