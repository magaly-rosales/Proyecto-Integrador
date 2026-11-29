package com.tecsup.usuario_kotlin.data.model

// Velocidad con la que suena "Decir en voz alta"
enum class VoiceSpeed(
    val label: String,
    val rate: Float
) {
    SLOW(
        label = "Lenta",
        rate = 0.75f
    ),

    NORMAL(
        label = "Normal",
        rate = 1.0f
    ),

    FAST(
        label = "Rápida",
        rate = 1.3f
    );

    companion object {
        fun fromName(value: String?): VoiceSpeed {
            return values().firstOrNull {
                it.name == value
            } ?: NORMAL
        }
    }
}
