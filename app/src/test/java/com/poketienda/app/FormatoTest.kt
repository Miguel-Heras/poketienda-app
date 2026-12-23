package com.poketienda.app

import com.poketienda.app.util.inicial
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatoTest {

    @Test
    fun `la inicial sale en mayuscula y sin espacios`() {
        val casos = mapOf("ana" to "A", "  luis pérez" to "L", "élena" to "É", "😀 Ana" to "😀", "" to "?", "   " to "?")
        for ((nombre, esperada) in casos) assertEquals(nombre, esperada, inicial(nombre))
    }
}
