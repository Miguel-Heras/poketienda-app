package com.poketienda.app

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
}
