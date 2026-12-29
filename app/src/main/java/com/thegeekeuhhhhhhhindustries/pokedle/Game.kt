package com.thegeekeuhhhhhhhindustries.pokedle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thegeekeuhhhhhhhindustries.pokedle.ui.theme.ExactGreen
import com.thegeekeuhhhhhhhindustries.pokedle.ui.theme.PartialYellow
import com.thegeekeuhhhhhhhindustries.pokedle.ui.theme.Sun
import com.thegeekeuhhhhhhhindustries.pokedle.ui.theme.WrongRed

class Game : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val all = PokemonRepository.load(applicationContext)
        val store = StatsStore(applicationContext)
        setScreen {
            GameScreen(all, store.load(), saveStats = store::save, onHome = ::finish)
        }
    }
}

@Composable
fun GameScreen(
    all: List<Pokemon>,
    initialStats: Stats,
    saveStats: (Stats) -> Unit,
    onHome: () -> Unit,
    pickTarget: () -> Pokemon = all::random,
) {
    val byId = remember(all) { all.associateBy { it.id } }

    // Saved as ids so that a rotation or a process death doesn't restart the game.
    var targetId by rememberSaveable { mutableIntStateOf(pickTarget().id) }
    var guessIds by rememberSaveable { mutableStateOf(intArrayOf()) }
    var gaveUp by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var stats by remember { mutableStateOf(initialStats) }

    val target = byId.getValue(targetId)
    val won = targetId in guessIds
    val finished = won || gaveUp
    val suggestions = remember(query, guessIds) { search(all, query).filter { it.id !in guessIds } }
    val focus = LocalFocusManager.current

    fun updateStats(new: Stats) {
        stats = new
        saveStats(new)
    }

    fun guess(pokemon: Pokemon) {
        if (finished || pokemon.id in guessIds) return
        guessIds += pokemon.id
        query = ""
        focus.clearFocus()
        if (pokemon.id == targetId) updateStats(stats.afterWin(guessIds.size))
    }

    Column(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TopBar(stringResource(R.string.app_name), onHome) {
            if (!finished && guessIds.isNotEmpty()) {
                TextButton(onClick = {
                    gaveUp = true
                    query = ""
                    focus.clearFocus()
                    updateStats(stats.afterGivingUp())
                }) {
                    Text(stringResource(R.string.give_up), color = Color.White)
                }
            }
        }

        if (finished) {
            ResultCard(target, won, guessIds.size, stats) {
                targetId = generateSequence(pickTarget).take(20).firstOrNull { it.id != targetId }?.id
                    ?: targetId
                guessIds = intArrayOf()
                gaveUp = false
            }
        } else {
            SearchField(query, { query = it }, stringResource(R.string.guess_label))
        }

        when {
            query.isNotBlank() && suggestions.isEmpty() ->
                Text(stringResource(R.string.no_match), color = Color.White)

            query.isNotBlank() -> SuggestionList(suggestions, ::guess)

            guessIds.isEmpty() && !finished ->
                Text(stringResource(R.string.rules), color = Color.White, fontSize = 16.sp)

            else -> GuessList(guessIds.reversed().map(byId::getValue), target)
        }
    }
}

@Composable
private fun SuggestionList(suggestions: List<Pokemon>, onPick: (Pokemon) -> Unit) {
    val state = rememberLazyListState()
    LaunchedEffect(suggestions) { state.scrollToItem(0) }
    LazyColumn(
        state = state,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(bottom = 12.dp),
    ) {
        items(suggestions, key = { it.id }) { pokemon ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .clickable { onPick(pokemon) }
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TypeBadge(pokemon)
                PokemonNames(pokemon)
            }
        }
    }
}

@Composable
private fun GuessList(guesses: List<Pokemon>, target: Pokemon) {
    val state = rememberLazyListState()
    LaunchedEffect(guesses.size) { state.scrollToItem(0) }
    LazyColumn(
        state = state,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 12.dp),
    ) {
        items(guesses, key = { it.id }) { GuessCard(it, target) }
    }
}

@Composable
private fun GuessCard(guess: Pokemon, target: Pokemon) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TypeBadge(guess)
            PokemonNames(guess)
        }
        // Four cells per row: a single row of eight doesn't fit on a phone.
        hintsFor(guess, target).chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { HintCell(it, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun HintCell(hint: Hint, modifier: Modifier) {
    val (background, foreground) = when {
        hint.match == Match.EXACT -> ExactGreen to Color.White
        hint.match == Match.PARTIAL || hint.direction != null -> PartialYellow to Color.Black
        else -> WrongRed to Color.White
    }
    val spoken = when {
        hint.match == Match.EXACT -> "correct"
        hint.direction == Direction.HIGHER -> "the answer is higher"
        hint.direction == Direction.LOWER -> "the answer is lower"
        hint.match == Match.PARTIAL -> "the answer has it as its other type"
        else -> "wrong"
    }
    val arrow = when (hint.direction) {
        Direction.HIGHER -> " ▲"
        Direction.LOWER -> " ▼"
        null -> ""
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .heightIn(min = 48.dp)
            .padding(horizontal = 2.dp, vertical = 4.dp)
            .clearAndSetSemantics { contentDescription = "${hint.label}: ${hint.value}, $spoken" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(hint.label, color = foreground, fontSize = 11.sp, lineHeight = 13.sp)
        Text(
            hint.value + arrow,
            color = foreground,
            fontSize = 13.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ResultCard(
    target: Pokemon,
    won: Boolean,
    guesses: Int,
    stats: Stats,
    onPlayAgain: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Sun)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            stringResource(if (won) R.string.won else R.string.lost, target.name),
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(R.string.result_stats, guesses, stats.streak, stats.wins, stats.best),
            textAlign = TextAlign.Center,
        )
        Button(onClick = onPlayAgain) { Text(stringResource(R.string.play_again)) }
    }
}
