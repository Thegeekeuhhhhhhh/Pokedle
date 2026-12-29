package com.thegeekeuhhhhhhhindustries.pokedle

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thegeekeuhhhhhhhindustries.pokedle.ui.theme.Sun

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setScreen {
            HomeScreen(
                onPlay = { startActivity(Intent(this@MainActivity, Game::class.java)) },
                onPokedex = { startActivity(Intent(this@MainActivity, Pokedex::class.java)) },
            )
        }
    }
}

@Composable
fun HomeScreen(onPlay: () -> Unit, onPokedex: () -> Unit) {
    var showAbout by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.app_name),
            color = Sun,
            fontSize = 52.sp,
            fontWeight = FontWeight.Black,
        )
        Text(stringResource(R.string.tagline), color = Color.White, fontSize = 16.sp)
        MenuButton(stringResource(R.string.start_game), onPlay)
        MenuButton(stringResource(R.string.pokedex), onPokedex)
        TextButton(onClick = { showAbout = true }) {
            Text(stringResource(R.string.about), color = Color.White)
        }
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) { Text(stringResource(R.string.close)) }
            },
            title = { Text(stringResource(R.string.about)) },
            text = {
                Text(
                    stringResource(R.string.about_text),
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                )
            },
        )
    }
}

@Composable
private fun MenuButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth().heightIn(min = 64.dp),
    ) {
        Text(text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}
