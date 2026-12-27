package com.thegeekeuhhhhhhhindustries.pokedle

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Runs the real screens on the JVM. Screenshots land in app/build/screenshots. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h720dp-xxhdpi")
class ScreensTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val all = PokemonRepository.load(ApplicationProvider.getApplicationContext())
    private val bulbasaur = all.first()

    private fun shoot(name: String) {
        rule.waitForIdle()
        val file = File("build/screenshots/$name.png").apply { parentFile!!.mkdirs() }
        rule.runOnUiThread {
            val view = rule.activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private fun pick(name: String) {
        rule.onNode(hasText(name) and hasClickAction() and !hasSetTextAction()).performClick()
    }

    private fun guess(name: String) {
        rule.onNode(hasSetTextAction()).performTextInput(name)
        pick(name)
    }

    @Test
    fun playingUntilTheWin() {
        val saved = mutableListOf<Stats>()
        val restoration = StateRestorationTester(rule)
        restoration.setContent {
            Screen { GameScreen(all, Stats(), saved::add, onHome = {}, pickTarget = { bulbasaur }) }
        }
        shoot("game-start")
        rule.onNode(hasSetTextAction()).performTextInput("char")
        shoot("game-search")
        pick("Charmander")
        guess("Paras")
        shoot("game-hints")

        restoration.emulateSavedInstanceStateRestore()
        rule.onNodeWithText("Paras").assertIsDisplayed()
        rule.onNodeWithContentDescription("Type 1: Fire, wrong").assertIsDisplayed()

        guess("Bulbasaur")
        rule.onNodeWithText("Correct! It was Bulbasaur.").assertIsDisplayed()
        assertEquals(listOf(Stats(wins = 1, streak = 1, best = 3)), saved)
        shoot("game-won")

        rule.onNodeWithText("Play again").performClick()
        rule.onAllNodesWithText("Paras").assertCountEquals(0)
    }

    @Test
    fun givingUpResetsTheStreak() {
        val saved = mutableListOf<Stats>()
        rule.setContent {
            Screen { GameScreen(all, Stats(4, 4, 2), saved::add, onHome = {}, pickTarget = { bulbasaur }) }
        }
        guess("Pikachu")
        rule.onNodeWithText("Give up").performClick()
        rule.onNodeWithText("The answer was Bulbasaur.").assertIsDisplayed()
        assertEquals(listOf(Stats(4, 0, 2)), saved)
    }

    @Test
    fun home() {
        rule.setContent { Screen { HomeScreen({}, {}) } }
        shoot("home")
        rule.onNodeWithText("About and privacy").performClick()
        rule.onNodeWithText("Close").assertIsDisplayed()
    }

    @Test
    fun pokedex() {
        rule.setContent { Screen { PokedexScreen(all) {} } }
        shoot("pokedex")
        rule.onNode(hasSetTextAction()).performTextInput("salam")
        pick("Charmander")
        rule.onNodeWithText("Weight: 8.5 kg").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w720dp-h360dp-land-xxhdpi")
    fun landscape() {
        rule.setContent {
            Screen { GameScreen(all, Stats(), {}, onHome = {}, pickTarget = { bulbasaur }) }
        }
        guess("Pikachu")
        shoot("game-landscape")
    }
}
