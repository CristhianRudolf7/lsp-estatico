package pe.uncp.senas.domain

import pe.uncp.senas.data.Alphabet

data class PracticeLesson(
    val id: String,
    val title: String,
    val subtitle: String,
    val difficulty: String,
    val letters: List<String>,
    val xpReward: Int,
)

data class UserLevel(
    val level: Int,
    val title: String,
    val currentXpInLevel: Int,
    val xpNeededForNext: Int,
) {
    val progress: Float
        get() = if (xpNeededForNext <= 0) 1f else (currentXpInLevel.toFloat() / xpNeededForNext).coerceIn(0f, 1f)
}

object PracticeCurriculum {
    val recognizedLetters: List<String> = Alphabet.letters.filter { it.recognized }.map { it.letter }

    val lessons: List<PracticeLesson> = listOf(
        PracticeLesson(
            id = "vocales",
            title = "Vocales esenciales",
            subtitle = "Domina la base del deletreo en LSP",
            difficulty = "Básico",
            letters = listOf("A", "E", "I", "O", "U"),
            xpReward = 50,
        ),
        PracticeLesson(
            id = "consonantes_1",
            title = "Primeras consonantes",
            subtitle = "Señas frecuentes para saludos y nombres",
            difficulty = "Básico",
            letters = listOf("B", "C", "D", "F", "G"),
            xpReward = 60,
        ),
        PracticeLesson(
            id = "consonantes_2",
            title = "Consonantes medias I",
            subtitle = "Mejora precisión y postura de dedos",
            difficulty = "Intermedio",
            letters = listOf("H", "K", "L", "M", "N"),
            xpReward = 70,
        ),
        PracticeLesson(
            id = "consonantes_3",
            title = "Consonantes medias II",
            subtitle = "Consonantes clave del vocabulario diario",
            difficulty = "Intermedio",
            letters = listOf("P", "Q", "R", "S", "T"),
            xpReward = 75,
        ),
        PracticeLesson(
            id = "cierre_alfabeto",
            title = "Cierre del alfabeto",
            subtitle = "Completa las 24 letras estáticas",
            difficulty = "Avanzado",
            letters = listOf("V", "W", "X", "Y"),
            xpReward = 80,
        ),
    )

    const val TIMED_CHALLENGE_SECONDS = 60

    fun lessonById(id: String): PracticeLesson? = lessons.firstOrNull { it.id == id }

    fun levelForXp(totalXp: Int): UserLevel {
        val safeXp = totalXp.coerceAtLeast(0)
        val thresholds = listOf(
            0 to "Principiante",
            150 to "Aprendiz LSP",
            400 to "Explorador",
            800 to "Practicante",
            1400 to "Comunicador",
            2200 to "Maestro LSP",
        )
        var idx = 0
        for (i in thresholds.indices) {
            if (safeXp >= thresholds[i].first) idx = i
        }
        val currentFloor = thresholds[idx].first
        val nextFloor = thresholds.getOrNull(idx + 1)?.first ?: (currentFloor + 1000)
        return UserLevel(
            level = idx + 1,
            title = thresholds[idx].second,
            currentXpInLevel = safeXp - currentFloor,
            xpNeededForNext = nextFloor - currentFloor,
        )
    }
}
