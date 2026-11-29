package com.example.languagelearning.data.handwriting

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*

fun HanziStudyContentDto.toDomain(): HanziStudyContent {
    val default = defaultCharacter.requireField("HanziStudyContent.defaultCharacter")
    val entries = characters.requireField("HanziStudyContent.characters").mapRequired { entry ->
        HanziCharacter(
            entry.character.requireField("HanziCharacter.character"),
            entry.pinyin.requireField("HanziCharacter.pinyin"),
            entry.meaning.requireField("HanziCharacter.meaning"),
            entry.tone.requireField("HanziCharacter.tone"),
            entry.radicals.requireField("HanziCharacter.radicals").mapRequired { it },
            entry.strokes.requireField("HanziCharacter.strokes").mapRequired { stroke ->
                HanziStroke(
                    stroke.outline.requireField("HanziStroke.outline"),
                    stroke.median.requireField("HanziStroke.median").mapRequired { it.toPoint("HanziStroke.median") }
                        .takeIf { it.size >= 2 } ?: throw invalidResponse("HanziStroke.median"),
                )
            }.ifEmpty { throw invalidResponse("HanziCharacter.strokes") },
        )
    }
    if (entries.none { it.character == default } || entries.distinctBy { it.character }.size != entries.size) {
        throw invalidResponse("HanziStudyContent.characters")
    }
    val common = commonRadicals.requireField("HanziStudyContent.commonRadicals").mapRequired {
        CommonRadical(it.symbol.requireField("CommonRadical.symbol"), it.strokeCount.requireField("CommonRadical.strokeCount"),
            it.guide.requireField("CommonRadical.guide"))
    }
    return HanziStudyContent(default, common, entries)
}

fun CoordinateSystemDto.toDomain(): CoordinateSystem = CoordinateSystem(
    viewBox = viewBox.requireField("CoordinateSystem.viewBox"),
    transform = transform.requireField("CoordinateSystem.transform"),
)

fun RadicalGuideDto.toDomain(): RadicalGuide = RadicalGuide(
    guideId = guideId.requireField("RadicalGuide.guideId"),
    languageCode = languageCode.requireField("RadicalGuide.languageCode"),
    radicalNumber = radicalNumber.requireField("RadicalGuide.radicalNumber"),
    character = character.requireField("RadicalGuide.character"),
    symbol = symbol.requireField("RadicalGuide.symbol"),
    strokeCount = strokeCount.requireField("RadicalGuide.strokeCount"),
    variants = variants.requireField("RadicalGuide.variants").mapRequired { it },
    guidance = guidance.requireField("RadicalGuide.guidance").mapRequired { it },
    coordinateSystem = coordinateSystem.requireField("RadicalGuide.coordinateSystem").toDomain(),
    strokes = strokes.requireField("RadicalGuide.strokes").mapRequired { it.toDomain() }.sortedBy { it.order },
)

fun RadicalStrokeDto.toDomain(): RadicalStroke = RadicalStroke(
    order = order.requireField("RadicalStroke.order"),
    nextOrder = nextOrder,
    instruction = instruction.requireField("RadicalStroke.instruction"),
    startPoint = startPoint.requireField("RadicalStroke.startPoint").toPoint("RadicalStroke.startPoint"),
    endPoint = endPoint.requireField("RadicalStroke.endPoint").toPoint("RadicalStroke.endPoint"),
    path = path.requireField("RadicalStroke.path"),
    median = median.requireField("RadicalStroke.median")
        .mapRequired { it.toPoint("RadicalStroke.median") }
        .ifEmpty { throw invalidResponse("RadicalStroke.median") },
)

fun RadicalSummaryDto.toDomain(): RadicalSummary = RadicalSummary(
    guideId = guideId.requireField("RadicalSummary.guideId"),
    languageCode = languageCode.requireField("RadicalSummary.languageCode"),
    radicalNumber = radicalNumber.requireField("RadicalSummary.radicalNumber"),
    character = character.requireField("RadicalSummary.character"),
    symbol = symbol.requireField("RadicalSummary.symbol"),
    strokeCount = strokeCount.requireField("RadicalSummary.strokeCount"),
    variants = variants.requireField("RadicalSummary.variants").mapRequired { it },
)

fun Page<RadicalSummaryDto>.toRadicals(): Paged<RadicalSummary> =
    Paged(items.requireField("items").mapRequired { it.toDomain() }, nextCursor?.takeIf { it.isNotBlank() })

/** Points travel as `[x, y]` in the Hanzi Writer coordinate system. */
private fun List<Double?>.toPoint(field: String): DrawingPoint {
    if (size != 2) throw invalidResponse(field)
    return DrawingPoint(this[0].requireField(field), this[1].requireField(field))
}
