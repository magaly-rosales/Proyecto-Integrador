package com.tecsup.usuario_kotlin.data.model

// Solicitud de inicio de sesión
data class LoginRequest(
    val email: String,
    val password: String
)

// Respuesta del inicio de sesión
// Respuesta del inicio de sesión
data class LoginResponse(
    val idUsuario: Int? = null,
    val nombre: String? = null,
    val email: String? = null,
    val rol: String? = null,
    val foto: String? = null,
    val tokenAdmin: String? = null,
    val tokenUsuario: String? = null
)

// Solicitud de registro
data class RegisterRequest(
    val nombre: String,
    val email: String,
    val password: String,
    val aceptaTerminos: Boolean
)

// Respuesta del registro
data class RegisterResponse(
    val idUsuario: Int? = null,
    val nombre: String? = null,
    val email: String? = null,
    val error: String? = null
)

// Recuperación de contraseña con código de 6 dígitos enviado al correo
// Paso 1: pedir el código
data class RecuperarSolicitudRequest(
    val email: String
)

// Paso 2: enviar el código y la nueva contraseña
data class RecuperarConfirmacionRequest(
    val email: String,
    val codigo: String,
    val nuevaPassword: String
)

// Respuesta de los dos pasos: { "mensaje": "..." } o { "error": "..." }
data class RecuperarResponse(
    val mensaje: String? = null,
    val error: String? = null
)

// Solicitud de actualización de datos personales
data class PerfilDatosRequest(
    val nombre: String,
    val email: String
)

// Respuesta de actualización del perfil
data class PerfilResponse(
    val idUsuario: Int? = null,
    val nombre: String? = null,
    val email: String? = null,
    val rol: String? = null,
    val foto: String? = null
)

// Solicitud de cambio de contraseña
data class PasswordRequest(
    val actual: String,
    val nueva: String
)

// Respuesta del cambio de contraseña
data class PasswordResponse(
    val mensaje: String? = null
)

// Solicitud de actualización de foto de perfil
data class FotoRequest(
    val foto: String
)