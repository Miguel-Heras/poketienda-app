package com.poketienda.app

import com.poketienda.app.util.enPesos
import com.poketienda.app.util.inicial
import com.poketienda.app.util.precioEditable
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatoTest {

    @Test
    fun `la inicial sale en mayuscula y sin espacios`() {
        val casos = mapOf("ana" to "A", "  luis pérez" to "L", "élena" to "É", "😀 Ana" to "😀", "" to "?", "   " to "?")
        for ((nombre, esperada) in casos) assertEquals(nombre, esperada, inicial(nombre))
    }

    @Test
    fun `el precio sale en pesos con dos decimales`() {
        val casos = mapOf(299.9 to "$299.90", 0.01 to "$0.01", 1299.0 to "$1,299.00", 1234567.891 to "$1,234,567.89")
        for ((precio, esperado) in casos) assertEquals(esperado, enPesos(precio))
    }

    @Test
    fun `el precio para editar no se redondea ni lleva comas`() {
        val casos = mapOf(299.9 to "299.90", 10.0 to "10.00", 0.01 to "0.01", 12345678.5 to "12345678.50", 1.999 to "1.999")
        for ((precio, esperado) in casos) assertEquals(esperado, precioEditable(precio))
    }
}
