package com.example.languagelearning

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class ArchitectureBoundariesTest {
    private val source = listOf(
        File("src/main/java/com/example/languagelearning"),
        File("app/src/main/java/com/example/languagelearning"),
    ).first { it.isDirectory }

    @Test fun domainAndFeaturesRespectTheirDependencyBoundaries() {
        for (file in File(source, "domain").walkTopDown().filter { it.extension == "kt" }) {
            val imports = file.readLines().filter { it.startsWith("import ") }
            assertFalse(file.path, imports.any {
                it.contains("android.") || it.contains("androidx.") || it.contains("retrofit") ||
                    it.contains("gson") || it.contains("languagelearning.data.") || it.contains("languagelearning.core.")
            })
        }
        for (file in File(source, "feature").walkTopDown().filter { it.extension == "kt" }) {
            assertFalse(file.path, file.readLines().filter { it.startsWith("import ") }.any {
                it.contains("languagelearning.data.") || it.contains("languagelearning.core.network.") ||
                    it.contains("retrofit") || it.contains("gson")
            })
        }
    }

    @Test fun futureRepositoriesAreNotRegisteredInTheApp() {
        val container = File(source, "app/di/DefaultAppContainer.kt").readText()
        for (name in listOf("Vocabulary", "Review", "Grammar", "Handwriting", "Pronunciation", "Assessment", "Game", "Planner", "Notification", "Feature", "Health")) {
            assertFalse(name, container.contains("Default${name}Repository"))
        }
    }

    @Test fun modelsAndDataHaveNoSingleFileIntermediateFolders() {
        val models = File(source, "domain/model")
        assertFalse(models.listFiles().orEmpty().any { it.isDirectory })
        assertTrue(models.listFiles().orEmpty().filter { it.extension == "kt" }.all { it.name.endsWith("Models.kt") })
        for (feature in File(source, "data").listFiles().orEmpty().filter { it.isDirectory }) {
            assertFalse(feature.path, feature.listFiles().orEmpty().any { it.isDirectory })
        }
    }
}
