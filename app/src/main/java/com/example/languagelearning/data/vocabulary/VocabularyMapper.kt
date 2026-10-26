package com.example.languagelearning.data.vocabulary

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun LexemeDto.toDomain(): Lexeme = pendingIntegration("mapper:vocabulary.Lexeme")

fun LexemeMeaningDto.toDomain(): LexemeMeaning = pendingIntegration("mapper:vocabulary.LexemeMeaning")

fun TopicDto.toDomain(): Topic = pendingIntegration("mapper:vocabulary.Topic")
