package com.poketienda.app.data.repositorio

import com.poketienda.app.data.red.Resultado

/** Un 403 en una acción que la app sí mostró suele ser un cambio de rol con la sesión abierta (RF-43). */
internal fun Resultado.Error.conSugerenciaDeRol(): Resultado.Error =
    if (codigo == 403) copy(mensaje = "${mensaje.trimEnd('.')}. Si cambiaron tu rol, vuelve a iniciar sesión") else this
