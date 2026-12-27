package com.thegeekeuhhhhhhhindustries.pokedle

import android.content.Context
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.text.Normalizer

@Serializable
data class Pokemon(
    val id: Int,
    val name: String,
    @SerialName("french_name") val frenchName: String,
    val type1: String,
    val type2: String?,
    val habitat: String?,
    val color: String,
    val generation: Int,
    @SerialName("evolution_stage") val evolutionStage: Int,
    /** Decimetres, as published by PokeAPI. */
    val height: Int,
    /** Hectograms, as published by PokeAPI. */
    val weight: Int,
) {
    val searchKeys: List<String> by lazy { listOf(searchKey(name), searchKey(frenchName)).distinct() }
}

/** The whole species list ships inside the app: nothing is ever downloaded. */
object PokemonRepository {
    @Volatile
    private var cache: List<Pokemon>? = null

    fun load(context: Context): List<Pokemon> = cache ?: synchronized(this) {
        cache ?: context.resources.openRawResource(R.raw.data)
            .bufferedReader()
            .use { parsePokemon(it.readText()) }
            .also { cache = it }
    }
}

fun parsePokemon(json: String): List<Pokemon> = Json.decodeFromString(json)

private val DIACRITICS = Regex("\\p{Mn}+")

/** Lowercases and drops accents, spaces and punctuation, so "flabebe" finds "Flabébé". */
fun searchKey(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFD)
        .replace(DIACRITICS, "")
        .lowercase()
        .filter { it.isLetterOrDigit() }

/** Species whose English or French name matches [query]: exact names first, then prefixes. */
fun search(all: List<Pokemon>, query: String): List<Pokemon> {
    val key = searchKey(query)
    if (key.isEmpty()) return emptyList()
    return all.filter { p -> p.searchKeys.any { key in it } }
        .sortedBy { p ->
            when {
                key in p.searchKeys -> 0
                p.searchKeys.any { it.startsWith(key) } -> 1
                else -> 2
            }
        }
}
