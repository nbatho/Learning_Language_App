package com.example.languagelearning.data.grammar

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun GrammarPointDto.toDomain(): GrammarPoint = pendingIntegration("mapper:grammar.GrammarPoint")
