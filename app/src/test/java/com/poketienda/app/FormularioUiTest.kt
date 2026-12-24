package com.poketienda.app

import com.poketienda.app.modelo.Categoria
import com.poketienda.app.modelo.Producto
import com.poketienda.app.ui.formulario.Campo
import com.poketienda.app.ui.formulario.FormularioUi
import com.poketienda.app.ui.formulario.camposDe
import com.poketienda.app.ui.formulario.conLaActual
import com.poketienda.app.ui.formulario.validarProducto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Edición de productos: RF-28, RF-29 y RF-33. */
class FormularioUiTest {

    private val peluches = Categoria("c1", "Peluches", "", "A1")
    private val producto = Producto("p1", "Peluche", "pikachu", "Estante 3", 299.9, 15, "Oficial", peluches)
    private val edicion = FormularioUi(esEdicion = true, original = producto, campos = camposDe(producto))

    private fun con(campo: Campo, valor: String) = edicion.copy(campos = edicion.campos + (campo to valor))

    @Test
    fun `carga todos los datos y son validos`() {
        assertEquals(
            mapOf(
                Campo.NOMBRE to "Peluche",
                Campo.DESCRIPCION to "Oficial",
                Campo.ESPECIE to "pikachu",
                Campo.CATEGORIA to "c1",
                Campo.UBICACION to "Estante 3",
                Campo.PRECIO to "299.90",
                Campo.STOCK to "15",
            ),
            edicion.campos,
        )
        assertEquals(emptyMap<Campo, String>(), validarProducto(edicion.campos))
    }

    @Test
    fun `sin cambios no se puede guardar`() {
        assertFalse(edicion.sePuedeGuardar)
        // Se escriben distinto, pero valen lo mismo
        assertFalse(con(Campo.NOMBRE, " Peluche ").sePuedeGuardar)
        assertFalse(con(Campo.ESPECIE, "Pikachu").sePuedeGuardar)
        assertFalse(con(Campo.PRECIO, "299,9").sePuedeGuardar)
        assertFalse(con(Campo.STOCK, "015").sePuedeGuardar)

        val sinCategoria = producto.copy(categoria = null, descripcion = "")
        assertFalse(edicion.copy(original = sinCategoria, campos = camposDe(sinCategoria)).sePuedeGuardar)
    }

    @Test
    fun `cualquier cambio permite guardar, aunque no sea valido`() {
        for (campo in Campo.entries) {
            assertTrue(campo.name, con(campo, "7").sePuedeGuardar)
            assertTrue(campo.name, con(campo, "").sePuedeGuardar) // así se ve el error del campo
        }
    }

    @Test
    fun `un alta siempre se puede guardar y una edicion sin cargar no`() {
        assertTrue(FormularioUi().sePuedeGuardar)
        assertFalse(FormularioUi(esEdicion = true).sePuedeGuardar) // se enviaría como un alta
    }

    @Test
    fun `el selector conserva la categoria inactiva del producto`() {
        val tazas = Categoria("c2", "Tazas", "", "B1")

        assertEquals(listOf(tazas, peluches), conLaActual(listOf(tazas), peluches))
        assertEquals(listOf(peluches, tazas), conLaActual(listOf(peluches, tazas), peluches))
        assertEquals(listOf(tazas), conLaActual(listOf(tazas), null))
    }
}
