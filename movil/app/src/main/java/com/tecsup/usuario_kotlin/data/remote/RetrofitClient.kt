package com.tecsup.usuario_kotlin.data.remote

import android.os.Build
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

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

    private val BASE_URL: String =
        if (esEmulador) "http://10.0.2.2:8081/" else "http://$IP_PC:8081/"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
