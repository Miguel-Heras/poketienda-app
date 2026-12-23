package com.poketienda.app

import com.poketienda.app.data.sesion.estaVigente
import com.poketienda.app.data.sesion.leerExp
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Crea un JWT como los del backend: Base64 para URL y sin relleno. La firma no importa. */
fun tokenDePrueba(contenido: String): String {
    val base64 = Base64.getUrlEncoder().withoutPadding()
    return listOf("""{"typ":"JWT","alg":"HS256"}""", contenido, "firma")
        .joinToString(".") { base64.encodeToString(it.toByteArray()) }
}

/** Vigencia del token: RF-18. */
class JwtTest {

    private val ahora = 1_800_000_000L

    @Test
    fun `un token vigente se acepta hasta el segundo anterior a su exp`() {
        val token = tokenDePrueba("""{"sub":"u1","email":"ñandú@correo.com","rol":"ADMIN","iat":$ahora,"exp":${ahora + 3600}}""")

        assertEquals(ahora + 3600, leerExp(token))
        assertTrue(estaVigente(token, ahora))
        assertTrue(estaVigente(token, ahora + 3599))
    }

    @Test
    fun `un token vence justo en su exp, igual que en el backend`() {
        val token = tokenDePrueba("""{"exp":$ahora}""")

        assertFalse(estaVigente(token, ahora))
        assertFalse(estaVigente(token, ahora + 1))
    }

    @Test
    fun `un token danado cuenta como vencido y no lanza errores`() {
        val danados = listOf(
            "",
            "abc",
            "a.b",
            "a.%%%.c",
            "a..c",
            tokenDePrueba("esto no es json"),
            tokenDePrueba("[]"),
            tokenDePrueba("{}"),
            tokenDePrueba("""{"exp":null}"""),
            tokenDePrueba("""{"exp":"mañana"}"""),
        )
        for (token in danados) {
            assertNull("exp de '$token'", leerExp(token))
            assertFalse(estaVigente(token, ahora))
        }
    }
}
