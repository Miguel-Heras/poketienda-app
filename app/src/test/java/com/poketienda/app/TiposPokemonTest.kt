package com.poketienda.app

import com.poketienda.app.util.tipoEnEspanol
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tipos en español: RF-24. */
class TiposPokemonTest {

    @Test
    fun `los 18 tipos de PokeAPI salen en español`() {
        val tipos = "normal fire water fighting ground dark grass electric ice poison ghost steel flying psychic bug rock dragon fairy"
        val enEspanol = "Normal Fuego Agua Lucha Tierra Siniestro Planta Eléctrico Hielo Veneno Fantasma Acero " +
            "Volador Psíquico Bicho Roca Dragón Hada"

        assertEquals(enEspanol.split(" "), tipos.split(" ").map(::tipoEnEspanol))
    }

    @Test
    fun `un tipo desconocido sale tal como llega`() = assertEquals("stellar", tipoEnEspanol("stellar"))
}
