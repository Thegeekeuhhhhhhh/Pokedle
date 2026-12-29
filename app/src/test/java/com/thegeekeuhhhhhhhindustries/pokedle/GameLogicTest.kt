package com.thegeekeuhhhhhhhindustries.pokedle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GameLogicTest {
    private val all = parsePokemon(File("src/main/res/raw/data.json").readText())
    private fun named(name: String) = all.single { it.name == name }
    private fun hint(guess: String, target: String, label: String) =
        hintsFor(named(guess), named(target)).single { it.label == label }

    @Test
    fun dataIsCompleteAndUnique() {
        assertEquals((1..1025).toList(), all.map { it.id })
        assertEquals(all.size, all.map { it.name }.toSet().size)
        assertTrue(all.all { it.evolutionStage in 1..3 && it.generation in 1..9 })
    }

    @Test
    fun branchingEvolutionsShareTheirStage() {
        listOf("Vaporeon", "Jolteon", "Sylveon").forEach { assertEquals(2, named(it).evolutionStage) }
    }

    @Test
    fun correctGuessIsExactEverywhere() {
        all.forEach { p -> assertTrue(hintsFor(p, p).all { it.match == Match.EXACT && it.direction == null }) }
    }

    @Test
    fun swappedTypeIsPartial() {
        // Paras is bug/grass, Bulbasaur grass/poison.
        assertEquals(Match.PARTIAL, hint("Bulbasaur", "Paras", "Type 1").match)
        assertEquals(Match.NONE, hint("Bulbasaur", "Paras", "Type 2").match)
    }

    @Test
    fun arrowsPointTowardsTheAnswer() {
        assertEquals(Direction.HIGHER, hint("Bulbasaur", "Venusaur", "Weight").direction)
        assertEquals(Direction.LOWER, hint("Venusaur", "Bulbasaur", "Weight").direction)
        assertNull(hint("Bulbasaur", "Bulbasaur", "Weight").direction)
    }

    @Test
    fun unitsAreConverted() {
        assertEquals("6.9 kg", hint("Bulbasaur", "Venusaur", "Weight").value)
        assertEquals("0.7 m", hint("Bulbasaur", "Venusaur", "Height").value)
    }

    @Test
    fun searchIgnoresAccentsCaseAndPunctuationInBothLanguages() {
        fun first(q: String) = search(all, q).first().name
        assertEquals("Flabébé", first("flabebe"))
        assertEquals("Mr. Mime", first("mr mime"))
        assertEquals("Charmander", first("SALAMECHE"))
        assertEquals(2, search(all, "nidoran").size)
        assertTrue(search(all, "  -").isEmpty())
        assertEquals("Mew", first("mew"))
    }

    @Test
    fun statsTrackStreakAndBest() {
        val stats = Stats().afterWin(5).afterWin(3).afterWin(8)
        assertEquals(Stats(wins = 3, streak = 3, best = 3), stats)
        assertEquals(Stats(wins = 3, streak = 0, best = 3), stats.afterGivingUp())
    }
}
