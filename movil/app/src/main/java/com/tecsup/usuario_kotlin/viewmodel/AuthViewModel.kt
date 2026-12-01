package com.tecsup.usuario_kotlin.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.usuario_kotlin.data.model.RecuperarConfirmacionRequest
import com.tecsup.usuario_kotlin.data.model.RecuperarSolicitudRequest
import com.tecsup.usuario_kotlin.data.model.LoginRequest
import com.tecsup.usuario_kotlin.data.model.RegisterRequest
import com.tecsup.usuario_kotlin.data.remote.RetrofitClient
import com.tecsup.usuario_kotlin.utils.NetworkErrorUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val api = RetrofitClient.apiService

    // Fuente compartida de los datos del usuario
    val sessionState = SessionState()

    // Datos del usuario autenticado
    val loginSuccess get() = sessionState.loginSuccess
    val loggedUserId get() = sessionState.loggedUserId
    val loggedUserName get() = sessionState.loggedUserName
    val loggedUserEmail get() = sessionState.loggedUserEmail
    val loggedUserRole get() = sessionState.loggedUserRole
    val loggedUserPhoto get() = sessionState.loggedUserPhoto

    // Estados generales
    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Estado del registro
    var registerSuccess by mutableStateOf(false)
        private set

    // Estados de recuperación de contraseña (código de 6 dígitos por correo)
    // forgotPasswordSuccess = el código ya fue pedido (paso 2); recuperacionExitosa = contraseña cambiada
    var forgotPasswordSuccess by mutableStateOf(false)
        private set

    var recuperacionExitosa by mutableStateOf(false)
        private set

    var forgotPasswordMessage by mutableStateOf<String?>(null)
        private set

    private var authJob: Job? = null
    private var authVersion = 0L

    // Inicio de sesión
    fun login(
        usernameOrEmail: String,
        password: String
    ) = ejecutarAuth {

        val response = api.login(
            LoginRequest(
                email = usernameOrEmail,
                password = password
            )
        )

        response.errorBody()?.close()

        currentCoroutineContext().ensureActive()

        if (!response.isSuccessful) {
            errorMessage = when (response.code()) {
                401 ->
                    "Correo o contraseña incorrectos"

                403 ->
                    "Tu cuenta no tiene acceso. " +
                            "Contacta al administrador."

                else -> NetworkErrorUtils.mensajeHttp(
                    code = response.code(),
                    predeterminado =
                        "No se pudo iniciar sesión"
                )
            }

            return@ejecutarAuth
        }

        val user = response.body()
        val id = user?.idUsuario
        val token = user?.tokenUsuario

        if (user == null || id == null || id <= 0 || token.isNullOrBlank()) {
            errorMessage =
                "El servidor devolvió una sesión no válida"

            return@ejecutarAuth
        }

        sessionState.iniciarSesion(
            SessionUser(
                id = id,
                nombre = user.nombre
                    ?: user.email
                    ?: "Usuario",
                email = user.email
                    ?: if (usernameOrEmail.contains("@")) {
                        usernameOrEmail
                    } else {
                        ""
                    },
                rol = user.rol,
                foto = user.foto,
                tokenUsuario = token
            )
        )
    }

    // Registro de usuario
    fun register(
        username: String,
        email: String,
        password: String,
        aceptaTerminos: Boolean
    ) = ejecutarAuth {

        registerSuccess = false

        val response = api.register(
            RegisterRequest(
                nombre = username,
                email = email,
                password = password,
                aceptaTerminos = aceptaTerminos
            )
        )

        response.errorBody()?.close()

        currentCoroutineContext().ensureActive()

        if (response.isSuccessful) {
            registerSuccess = true
        } else {
            errorMessage = when (response.code()) {
                409 ->
                    "El usuario o correo ya está registrado"

                else -> NetworkErrorUtils.mensajeHttp(
                    code = response.code(),
                    predeterminado =
                        "No se pudo registrar el usuario"
                )
            }
        }
    }

    // Paso 1: pedir el código de 6 dígitos (llega al correo si está registrado)
    fun solicitarCodigo(
        email: String
    ) = ejecutarAuth {

        forgotPasswordMessage = null

        val response = api.solicitarCodigo(
            RecuperarSolicitudRequest(email)
        )

        // El servidor responde { "mensaje": ... } o { "error": ... }
        val errorServidor = leerError(response)

        currentCoroutineContext().ensureActive()

        if (response.isSuccessful) {
            forgotPasswordSuccess = true
            forgotPasswordMessage = response.body()?.mensaje
                ?: "Si el correo está registrado, te enviamos un código."
        } else {
            errorMessage = errorServidor ?: NetworkErrorUtils.mensajeHttp(
                code = response.code(),
                predeterminado = "No se pudo enviar el código"
            )
        }
    }

    // Paso 2: validar el código y guardar la nueva contraseña
    fun confirmarRecuperacion(
        email: String,
        codigo: String,
        nuevaPassword: String
    ) = ejecutarAuth {

        val response = api.confirmarRecuperacion(
            RecuperarConfirmacionRequest(email, codigo, nuevaPassword)
        )

        val errorServidor = leerError(response)

        currentCoroutineContext().ensureActive()

        if (response.isSuccessful) {
            recuperacionExitosa = true
            forgotPasswordMessage = response.body()?.mensaje
                ?: "Contraseña actualizada. Ya puedes iniciar sesión."
        } else {
            errorMessage = errorServidor ?: NetworkErrorUtils.mensajeHttp(
                code = response.code(),
                predeterminado = "No se pudo cambiar la contraseña"
            )
        }
    }

    // Lee el mensaje { "error": "..." } que envía Spring y cierra el cuerpo de la respuesta
    private fun leerError(response: retrofit2.Response<*>): String? {
        val cuerpo = try {
            response.errorBody()?.string()
        } catch (e: Exception) {
            null
        } finally {
            response.errorBody()?.close()
        }
        if (cuerpo.isNullOrBlank()) return null
        return try {
            org.json.JSONObject(cuerpo).optString("error").takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }

    // Centralizar las peticiones de autenticación
    private fun ejecutarAuth(
        action: suspend () -> Unit
    ) {
        if (isLoading) return

        val version = ++authVersion

        isLoading = true
        errorMessage = null

        authJob = viewModelScope.launch {
            try {
                action()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                if (version == authVersion) {
                    errorMessage =
                        NetworkErrorUtils.mensaje(
                            error = e,
                            predeterminado =
                                "No se pudo completar la solicitud"
                        )
                }

            } finally {
                if (version == authVersion) {
                    isLoading = false
                }
            }
        }
    }

    // Cierre de sesión
    fun logout() {
        authVersion++

        authJob?.cancel()
        authJob = null

        sessionState.cerrarSesion()

        isLoading = false
        errorMessage = null

        resetRegisterSuccess()
        resetForgotPasswordSuccess()
    }

    // Quitar el mensaje de error al cambiar de formulario
    fun clearError() {
        errorMessage = null
    }

    // Limpiar estado del registro
    fun resetRegisterSuccess() {
        registerSuccess = false
    }

    // Limpiar estado de recuperación de contraseña
    fun resetForgotPasswordSuccess() {
        forgotPasswordSuccess = false
        recuperacionExitosa = false
        errorMessage = null
        forgotPasswordMessage = null
    }
}