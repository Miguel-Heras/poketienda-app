package com.poketienda.app

import com.poketienda.app.modelo.Categoria
import com.poketienda.app.ui.categorias.HojaUi
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HojaUiTest {

    @Test
    fun `una edicion sin cambios no se puede guardar`() {
        val original = Categoria("c1", "Peluches", "Oficiales", "A1")
        val hoja = HojaUi(original, nombre = "Peluches", descripcion = "Oficiales", pasillo = "A1")

        assertFalse(hoja.sePuedeGuardar)
        assertFalse(hoja.copy(nombre = " Peluches ").sePuedeGuardar) // los espacios no cuentan
        assertTrue(hoja.copy(pasillo = "B2").sePuedeGuardar)
        assertTrue(HojaUi().sePuedeGuardar) // un alta vacía muestra los errores de cada campo
    }
}
