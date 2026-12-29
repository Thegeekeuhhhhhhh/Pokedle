package com.thegeekeuhhhhhhhindustries.pokedle

import java.util.Locale

enum class Match { EXACT, PARTIAL, NONE }

data class Hint(
    val label: String,
    val value: String,
    val match: Match,
    /** Where the answer lies relative to this guess, for numeric hints. */
    val direction: Direction? = null,
)

enum class Direction { HIGHER, LOWER }

fun hintsFor(guess: Pokemon, target: Pokemon): List<Hint> {
    val targetTypes = listOf(target.type1, target.type2)

    fun type(label: String, value: String?, expected: String?) = Hint(
        label = label,
        value = value?.toLabel() ?: "None",
        match = when {
            value == expected -> Match.EXACT
            value != null && value in targetTypes -> Match.PARTIAL
            else -> Match.NONE
        },
    )

    fun number(label: String, text: String, value: Int, expected: Int) = Hint(
        label = label,
        value = text,
        match = if (value == expected) Match.EXACT else Match.NONE,
        direction = when {
            value < expected -> Direction.HIGHER
            value > expected -> Direction.LOWER
            else -> null
        },
    )

    fun text(label: String, value: String, same: Boolean) =
        Hint(label, value, if (same) Match.EXACT else Match.NONE)

    return listOf(
        type("Type 1", guess.type1, target.type1),
        type("Type 2", guess.type2, target.type2),
        text("Color", guess.color.toLabel(), guess.color == target.color),
        text("Habitat", guess.habitat?.toLabel() ?: "Unknown", guess.habitat == target.habitat),
        number("Gen", guess.generation.toString(), guess.generation, target.generation),
        number("Stage", guess.evolutionStage.toString(), guess.evolutionStage, target.evolutionStage),
        number("Height", formatHeight(guess.height), guess.height, target.height),
        number("Weight", formatWeight(guess.weight), guess.weight, target.weight),
    )
}

fun formatHeight(decimetres: Int): String = String.format(Locale.US, "%.1f m", decimetres / 10.0)

fun formatWeight(hectograms: Int): String = String.format(Locale.US, "%.1f kg", hectograms / 10.0)

/** "waters-edge" -> "Waters edge" */
fun String.toLabel(): String =
    replace('-', ' ').replaceFirstChar { it.titlecase(Locale.ROOT) }

/** [best] is the fewest guesses used to win, or 0 before the first win. */
data class Stats(val wins: Int = 0, val streak: Int = 0, val best: Int = 0) {
    fun afterWin(guesses: Int) = Stats(
        wins = wins + 1,
        streak = streak + 1,
        best = if (best == 0) guesses else minOf(best, guesses),
    )

    fun afterGivingUp() = copy(streak = 0)
}
