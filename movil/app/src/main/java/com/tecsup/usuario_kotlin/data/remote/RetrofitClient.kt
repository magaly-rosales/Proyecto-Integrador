package com.tecsup.usuario_kotlin.data.remote

import android.os.Build
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

internal object TokenSesion {
    @Volatile
    var valor: String? = null
}

object RetrofitClient {
    // Celular físico: pon aquí la IPv4 de tu PC (CMD -> ipconfig). Celular y PC en el mismo Wi-Fi.
    private const val IP_PC = "192.168.1.45"

    // En el emulador, 10.0.2.2 es la PC; en un celular físico se usa IP_PC.
    private val esEmulador: Boolean =
        Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.contains("emulator") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for") ||
                Build.PRODUCT.contains("sdk") ||
                Build.HARDWARE.contains("ranchu") ||
                Build.HARDWARE.contains("goldfish")

    private const val BASE_URL = "https://senasapp-usuario-api.onrender.com/"

    private val clienteHttp = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request()
            val token = TokenSesion.valor
            val ruta = request.url.encodedPath

            val protegida =
                ruta.startsWith("/api/perfil/") ||
                        ruta.startsWith("/api/reconocimiento/") ||
                        ruta == "/api/traducciones"

            val nuevaPeticion = if (
                protegida &&
                request.url.host == "senasapp-usuario-api.onrender.com" &&
                !token.isNullOrBlank()
            ) {
                request.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                request
            }

            if (protegida) {
                android.util.Log.d(
                    "SenasAuth",
                    "Ruta: $ruta | Token presente: ${!token.isNullOrBlank()} | Authorization: ${nuevaPeticion.header("Authorization") != null}"
                )
            }

            val respuesta = chain.proceed(nuevaPeticion)

            if (protegida) {
                android.util.Log.d(
                    "SenasAuth",
                    "HTTP: ${respuesta.code} | Host: ${respuesta.request.url.host} | Token inválido: ${respuesta.header("WWW-Authenticate")?.contains("invalid_token") == true}"
                )
            }

            respuesta
        }
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
