package com.thegeekeuhhhhhhhindustries.pokedle.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// One fixed scheme: the screens draw white cards on a dark background in every system mode.
private val ColorScheme = lightColorScheme(primary = Teal, secondary = Navy, tertiary = Sun)

@Composable
fun PokedleTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorScheme, content = content)
}
