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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class Pokedex : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val all = PokemonRepository.load(applicationContext)
        setScreen { PokedexScreen(all, onHome = ::finish) }
    }
}

@Composable
fun PokedexScreen(all: List<Pokemon>, onHome: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedId by rememberSaveable { mutableIntStateOf(0) }
    val grid = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val shown = remember(all, query) { if (query.isBlank()) all else search(all, query) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TopBar(stringResource(R.string.pokedex), onHome)
        SearchField(
            value = query,
            onValueChange = {
                query = it
                scope.launch { grid.scrollToItem(0) }
            },
            placeholder = stringResource(R.string.search_label),
        )
        if (shown.isEmpty()) Text(stringResource(R.string.no_match), color = Color.White)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 280.dp),
            state = grid,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            items(shown, key = { it.id }) { pokemon ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .clickable { selectedId = pokemon.id }
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TypeBadge(pokemon)
                    PokemonNames(pokemon, Modifier.weight(1f))
                    Text("#${pokemon.id}", color = Color.DarkGray)
                }
            }
        }
    }

    all.firstOrNull { it.id == selectedId }?.let { pokemon ->
        AlertDialog(
            onDismissRequest = { selectedId = 0 },
            confirmButton = {
                TextButton(onClick = { selectedId = 0 }) { Text(stringResource(R.string.close)) }
            },
            icon = { TypeBadge(pokemon) },
            title = { Text(pokemon.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Comparing a species with itself yields its own characteristics.
                    hintsFor(pokemon, pokemon).forEach { Text("${it.label}: ${it.value}") }
                }
            },
        )
    }
}
