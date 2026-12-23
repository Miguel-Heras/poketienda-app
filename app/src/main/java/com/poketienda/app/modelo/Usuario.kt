package com.poketienda.app.modelo

/** [rol] es "ADMIN" o "VENDEDOR". */
data class Usuario(
    val id: String,
    val nombre: String,
    val email: String,
    val rol: String,
) {
    val esAdmin: Boolean get() = rol == "ADMIN"
}
