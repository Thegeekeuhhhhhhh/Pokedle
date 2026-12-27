package com.thegeekeuhhhhhhhindustries.pokedle

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thegeekeuhhhhhhhindustries.pokedle.ui.theme.Navy
import com.thegeekeuhhhhhhhindustries.pokedle.ui.theme.NavyDark
import com.thegeekeuhhhhhhhindustries.pokedle.ui.theme.PokedleTheme

/** Edge-to-edge content on the app background, kept clear of system bars, notches and the keyboard. */
fun ComponentActivity.setScreen(content: @Composable BoxScope.() -> Unit) {
    val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
    enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
    setContent { Screen(content) }
}

@Composable
fun Screen(content: @Composable BoxScope.() -> Unit) {
    PokedleTheme {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Navy, NavyDark)))) {
            Box(
                modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                contentAlignment = Alignment.TopCenter,
                content = content,
            )
        }
    }
}

@Composable
fun TopBar(title: String, onHome: () -> Unit, trailing: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onHome) {
            Icon(
                painterResource(R.drawable.ic_home),
                contentDescription = stringResource(R.string.home),
                tint = Color.White,
            )
        }
        Text(
            title,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.weight(1f).padding(start = 4.dp),
        )
        trailing()
    }
}

@Composable
fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            autoCorrectEnabled = false,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Stands in for artwork: the species' initial on its type colours. */
@Composable
fun TypeBadge(pokemon: Pokemon, modifier: Modifier = Modifier) {
    val first = typeColor(pokemon.type1)
    val second = pokemon.type2?.let(::typeColor) ?: first
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(0.5f to first, 0.5f to second))
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(pokemon.name.take(1), color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
    }
}

@Composable
fun PokemonNames(pokemon: Pokemon, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(pokemon.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        if (pokemon.frenchName != pokemon.name) {
            Text(pokemon.frenchName, fontSize = 13.sp, color = Color.DarkGray)
        }
    }
}

fun typeColor(type: String): Color = when (type) {
    "normal" -> Color(0xFF7A7A6A)
    "fighting" -> Color(0xFFB23A2E)
    "flying" -> Color(0xFF6C7FC4)
    "poison" -> Color(0xFF8E3F8E)
    "ground" -> Color(0xFFA9803A)
    "rock" -> Color(0xFF8C7A35)
    "bug" -> Color(0xFF75861B)
    "ghost" -> Color(0xFF5E4B82)
    "steel" -> Color(0xFF6B7F8E)
    "fire" -> Color(0xFFD2601A)
    "water" -> Color(0xFF3B6FD0)
    "grass" -> Color(0xFF3F8F3F)
    "electric" -> Color(0xFFB08A00)
    "psychic" -> Color(0xFFCF3F6E)
    "ice" -> Color(0xFF3C9A9A)
    "dragon" -> Color(0xFF5530C8)
    "dark" -> Color(0xFF50443A)
    "fairy" -> Color(0xFFC0638F)
    else -> Color.Gray
}
