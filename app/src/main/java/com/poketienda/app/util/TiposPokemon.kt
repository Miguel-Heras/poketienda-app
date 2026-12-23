package com.poketienda.app.util

private val TIPOS = mapOf(
    "normal" to "Normal",
    "fire" to "Fuego",
    "water" to "Agua",
    "fighting" to "Lucha",
    "ground" to "Tierra",
    "dark" to "Siniestro",
    "grass" to "Planta",
    "electric" to "Eléctrico",
    "ice" to "Hielo",
    "poison" to "Veneno",
    "ghost" to "Fantasma",
    "steel" to "Acero",
    "flying" to "Volador",
    "psychic" to "Psíquico",
    "bug" to "Bicho",
    "rock" to "Roca",
    "dragon" to "Dragón",
    "fairy" to "Hada",
)

/** Tipo de PokéAPI en español. Uno desconocido sale tal como llega (plan.md, sección 5). */
fun tipoEnEspanol(tipo: String): String = TIPOS[tipo] ?: tipo
