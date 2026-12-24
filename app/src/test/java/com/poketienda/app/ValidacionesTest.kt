package com.poketienda.app

import com.poketienda.app.ui.formulario.Campo
import com.poketienda.app.ui.formulario.validarProducto
import com.poketienda.app.util.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Tabla *Validaciones de los formularios* de la spec. */
class ValidacionesTest {

    @Test
    fun `el correo necesita la forma texto@dominio_ext`() {
        for (valido in listOf("ana@correo.com", "  ana@correo.com ", "a.b+c@sub.dominio.mx")) {
            assertNull(valido, Validaciones.correo(valido))
        }
        for (malo in listOf("", "   ", "abc", "abc@", "@correo.com", "ana@correo", "ana@@correo.com", "ana maria@correo.com")) {
            assertEquals(malo, "Escribe un correo válido", Validaciones.correo(malo))
        }
    }

    @Test
    fun `la contrasena del login solo no puede estar vacia`() {
        assertEquals("Escribe tu contraseña", Validaciones.contrasenaLogin(""))
        assertNull(Validaciones.contrasenaLogin("abc"))
    }

    @Test
    fun `la contrasena del registro lleva 8 caracteres o mas`() {
        for (corta in listOf("", "1234567")) assertEquals("Usa al menos 8 caracteres", Validaciones.contrasenaRegistro(corta))
        for (valida in listOf("12345678", "con espacios")) assertNull(Validaciones.contrasenaRegistro(valida))
    }

    @Test
    fun `un campo obligatorio no acepta solo espacios`() {
        for (vacio in listOf("", "   ")) assertEquals("Este campo es obligatorio", Validaciones.obligatorio(vacio))
        assertNull(Validaciones.obligatorio(" Ana "))
    }

    @Test
    fun `la especie acepta letras sin acento, numeros y guiones`() {
        for (valida in listOf("pikachu", " Mr-Mime ", "PORYGON2")) assertNull(valida, Validaciones.especie(valida))
        for (mala in listOf("", "   ", "flabébé", "mr mime", "ho_oh", "pikachu!")) {
            assertEquals(mala, "Usa letras sin acento, números o guiones. Ejemplo: mr-mime", Validaciones.especie(mala))
        }
        assertEquals("mr-mime", Validaciones.aEspecie(" Mr-Mime "))
    }

    @Test
    fun `el precio acepta punto o coma y hasta 2 decimales`() {
        val validos = mapOf("299.90" to 299.9, "299,90" to 299.9, " 5 " to 5.0, "0.01" to 0.01, "1,5" to 1.5)
        for ((valor, precio) in validos) assertEquals(valor, precio, Validaciones.aPrecio(valor)!!, 0.0)
        for (malo in listOf("", "0", "0.00", "1.999", "-5", "1,299.90", "5.", "abc", "1e3", "٣")) {
            assertEquals(malo, "Escribe un precio mayor a 0", Validaciones.precio(malo))
        }
    }

    @Test
    fun `el stock es un entero de 0 o mas`() {
        for ((valor, stock) in mapOf("0" to 0, " 15 " to 15, "007" to 7)) assertEquals(stock, Validaciones.aStock(valor))
        for (malo in listOf("", "1.5", "-1", "abc", "99999999999")) {
            assertEquals(malo, "Escribe un número entero, 0 o más", Validaciones.stock(malo))
        }
    }

    @Test
    fun `el formulario de producto vacio marca todo menos la descripcion`() {
        assertEquals(
            mapOf(
                Campo.NOMBRE to "Este campo es obligatorio",
                Campo.ESPECIE to "Usa letras sin acento, números o guiones. Ejemplo: mr-mime",
                Campo.CATEGORIA to "Elige una categoría",
                Campo.UBICACION to "Este campo es obligatorio",
                Campo.PRECIO to "Escribe un precio mayor a 0",
                Campo.STOCK to "Escribe un número entero, 0 o más",
            ),
            validarProducto(emptyMap()),
        )
    }
}
