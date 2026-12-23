package com.poketienda.app.data.red

import java.util.concurrent.TimeUnit
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Se llama una sola vez: toda la app comparte este Retrofit. [depurar] recibe `BuildConfig.DEBUG`. */
fun crearRetrofit(baseUrl: String, auth: Interceptor, depurar: Boolean): Retrofit {
    val cliente = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS) // margen para que Railway despierte la API y esta consulte PokéAPI
        .addInterceptor(auth)
        .addInterceptor { cadena ->
            // Si la conexión se corta, OkHttp repite la petición por su cuenta: un alta quedaría duplicada
            val esAlta = cadena.request().method == "POST"
            (if (esAlta) cadena.withRetryOnConnectionFailure(false) else cadena).proceed(cadena.request())
        }
        .apply {
            if (depurar) addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC // BODY mostraría contraseñas y tokens en Logcat
            })
        }
        .build()

    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(cliente)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}
