package com.tecsup.usuario_kotlin.ui.home

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.usuario_kotlin.ui.components.CampoWeb
import com.tecsup.usuario_kotlin.ui.components.ErrorMessage
import com.tecsup.usuario_kotlin.ui.components.PantallaInterna
import com.tecsup.usuario_kotlin.ui.components.ProfileAvatar as SharedProfileAvatar
import com.tecsup.usuario_kotlin.ui.home.components.DeletePhotoDialog
import com.tecsup.usuario_kotlin.ui.home.components.PhotoOptionsDialog
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors
import com.tecsup.usuario_kotlin.ui.viewmodel.ProfileViewModel
import com.tecsup.usuario_kotlin.utils.prepararFotoPerfil as prepararImagen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Mi perfil, igual a la web: foto, datos y cambio de contraseña en una sola página
@Composable
fun EditProfileScreen(
    profileViewModel: ProfileViewModel,
    onBackClick: () -> Unit,
    notificationCount: Int = 0,
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToTraducir: () -> Unit = {},
    onNavigateToSenas: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val userId = profileViewModel.loggedUserId

    // El correo es el usuario para entrar: se muestra pero no se cambia
    val correo = profileViewModel.loggedUserEmail

    var nombre by rememberSaveable(userId) {
        mutableStateOf(profileViewModel.loggedUserName)
    }

    // Las contraseñas solo viven en memoria
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }

    var showPhotoOptions by rememberSaveable(userId) {
        mutableStateOf(false)
    }

    var showDeletePhotoDialog by rememberSaveable(userId) {
        mutableStateOf(false)
    }

    var isPreparingPhoto by remember(userId) {
        mutableStateOf(false)
    }

    val isPhotoBusy =
        isPreparingPhoto || profileViewModel.isUpdatingPhoto

    val isBusy =
        isPreparingPhoto || profileViewModel.isBusy

    val hasPhoto =
        !profileViewModel.loggedUserPhoto.isNullOrBlank()

    // Selector de fotografías
    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->

        if (
            uri != null && userId != null &&
            !isBusy && profileViewModel.loginSuccess
        ) {
            profileViewModel.resetPhotoUpdateState()
            isPreparingPhoto = true

            scope.launch {
                try {
                    val foto = prepararImagen(
                        context.applicationContext,
                        uri
                    )

                    if (
                        profileViewModel.loginSuccess &&
                        profileViewModel.loggedUserId == userId
                    ) {
                        profileViewModel.actualizarFotoPerfil(foto)
                    }

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {
                    if (profileViewModel.loggedUserId == userId) {
                        profileViewModel.mostrarErrorFoto(
                            if (e is IllegalArgumentException) {
                                e.message ?: "Imagen no válida"
                            } else {
                                "No se pudo procesar la imagen seleccionada"
                            }
                        )
                    }

                } finally {
                    isPreparingPhoto = false
                }
            }
        }
    }

    val abrirOpcionesFoto: () -> Unit = {
        if (!isBusy) {
            profileViewModel.resetPhotoUpdateState()
            showPhotoOptions = true
        }
    }

    val regresar: () -> Unit = {
        if (!isBusy) {
            profileViewModel.resetProfileUpdateState()
            profileViewModel.resetPasswordChangeState()
            profileViewModel.resetPhotoUpdateState()
            onBackClick()
        }
    }

    // Datos guardados: se avisa y se queda en la página
    LaunchedEffect(profileViewModel.profileUpdateSuccess) {
        if (profileViewModel.profileUpdateSuccess) {

            nombre = profileViewModel.loggedUserName

            Toast.makeText(
                context,
                "Datos guardados",
                Toast.LENGTH_SHORT
            ).show()

            profileViewModel.resetProfileUpdateState()
        }
    }

    // Contraseña cambiada
    LaunchedEffect(profileViewModel.passwordChangeSuccess) {
        if (profileViewModel.passwordChangeSuccess) {

            actual = ""
            nueva = ""
            repetir = ""
            focusManager.clearFocus()

            Toast.makeText(
                context,
                "Contraseña actualizada",
                Toast.LENGTH_SHORT
            ).show()

            profileViewModel.resetPasswordChangeState()
        }
    }

    // Foto actualizada
    LaunchedEffect(profileViewModel.photoUpdateSuccess) {
        if (profileViewModel.photoUpdateSuccess) {
            Toast.makeText(
                context,
                profileViewModel.photoSuccessMessage
                    ?: "Foto de perfil actualizada",
                Toast.LENGTH_SHORT
            ).show()

            profileViewModel.resetPhotoUpdateState()
        }
    }

    // Diálogos de la foto
    if (showPhotoOptions) {
        PhotoOptionsDialog(
            hasPhoto = hasPhoto,
            enabled = !isBusy,
            onDismiss = { showPhotoOptions = false },
            onSelectPhoto = {
                showPhotoOptions = false

                try {
                    photoLauncher.launch("image/*")
                } catch (e: Exception) {
                    profileViewModel.mostrarErrorFoto(
                        "No se pudo abrir el selector de imágenes"
                    )
                }
            },
            onDeletePhoto = {
                showPhotoOptions = false
                showDeletePhotoDialog = true
            }
        )
    }

    if (showDeletePhotoDialog) {
        DeletePhotoDialog(
            enabled = !isBusy,
            onDismiss = { showDeletePhotoDialog = false },
            onConfirm = {
                showDeletePhotoDialog = false
                profileViewModel.eliminarFotoPerfil()
            }
        )
    }

    val reglaLargo = nueva.length in 6..30
    val reglaDistinta = nueva.isNotEmpty() && nueva != actual
    val noCoinciden = repetir.isNotEmpty() && nueva != repetir

    PantallaInterna(
        titulo = "Mi perfil",
        onBack = regresar,
        backEnabled = !isBusy,
        userName = profileViewModel.loggedUserName,
        userPhoto = profileViewModel.loggedUserPhoto,
        notificationCount = notificationCount,
        onNavigateToNotifications = onNavigateToNotifications,
        onNavigateToTraducir = onNavigateToTraducir,
        onNavigateToSenas = onNavigateToSenas,
        onNavigateToPerfil = regresar
    ) {
        // Foto
        TarjetaWeb {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box {
                    Box(
                        modifier = Modifier
                            .border(
                                2.dp,
                                ProfileColors.AccentCyan,
                                CircleShape
                            )
                            .padding(3.dp)
                    ) {
                        SharedProfileAvatar(
                            userName = profileViewModel.loggedUserName,
                            foto = profileViewModel.loggedUserPhoto,
                            avatarSize = 96.dp,
                            fontSize = 40.sp
                        )
                    }

                    // Botón de cámara sobre la foto
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(38.dp)
                            .background(ProfileColors.CardDark, CircleShape)
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(ProfileColors.AccentCyan)
                            .clickable(enabled = !isBusy) {
                                abrirOpcionesFoto()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = "Cambiar foto de perfil",
                            tint = ProfileColors.Navy,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                if (isPhotoBusy) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = ProfileColors.AccentCyan,
                            strokeWidth = 2.dp
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = if (isPreparingPhoto) "Procesando imagen..."
                            else "Actualizando foto...",
                            color = ProfileColors.AccentCyan,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    Text(
                        text = "JPG o PNG · se ajusta automáticamente",
                        color = ProfileColors.TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                ErrorMessage(
                    message = profileViewModel.photoErrorMessage,
                    topSpacing = 8.dp
                )
            }
        }

        // Datos
        TarjetaWeb {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Datos",
                    color = ProfileColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                CampoWeb(
                    etiqueta = "Nombre",
                    valor = nombre,
                    onCambio = {
                        nombre = it
                        profileViewModel.resetProfileUpdateState()
                    },
                    habilitado = !isBusy
                )

                Column {
                    CampoWeb(
                        etiqueta = "Correo",
                        valor = correo,
                        onCambio = {},
                        soloLectura = true
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Es tu usuario para entrar; no se puede cambiar.",
                        color = ProfileColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }

                ErrorMessage(message = profileViewModel.profileErrorMessage)

                BotonNavy(
                    texto = "Guardar cambios",
                    cargando = profileViewModel.isUpdatingProfile,
                    habilitado = !isBusy,
                    onClick = {
                        focusManager.clearFocus()
                        profileViewModel.actualizarPerfil(nombre, correo)
                    }
                )
            }
        }

        // Contraseña
        TarjetaWeb {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Cambiar contraseña",
                    color = ProfileColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                CampoWeb(
                    etiqueta = "Contraseña actual",
                    valor = actual,
                    onCambio = {
                        actual = it
                        profileViewModel.resetPasswordChangeState()
                    },
                    esContrasena = true,
                    habilitado = !isBusy
                )

                CampoWeb(
                    etiqueta = "Nueva contraseña",
                    valor = nueva,
                    onCambio = {
                        nueva = it
                        profileViewModel.resetPasswordChangeState()
                    },
                    placeholder = "Mínimo 6 caracteres",
                    esContrasena = true,
                    habilitado = !isBusy
                )

                CampoWeb(
                    etiqueta = "Repite la nueva",
                    valor = repetir,
                    onCambio = {
                        repetir = it
                        profileViewModel.resetPasswordChangeState()
                    },
                    placeholder = "Escríbela otra vez",
                    esContrasena = true,
                    habilitado = !isBusy,
                    hayError = noCoinciden
                )

                if (noCoinciden) {
                    Text(
                        text = "Las contraseñas no coinciden",
                        color = ProfileColors.ErrorColor,
                        fontSize = 11.sp
                    )
                }

                // Requisitos que se van cumpliendo
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Requisito("De 6 a 30 caracteres", reglaLargo)
                    Requisito("Distinta a la actual", reglaDistinta)
                }

                ErrorMessage(message = profileViewModel.passwordErrorMessage)

                // Botón secundario, como en la web
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isBusy) {
                            focusManager.clearFocus()
                            profileViewModel.cambiarPassword(
                                actual = actual,
                                nueva = nueva,
                                confirmacion = repetir
                            )
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = ProfileColors.ItemBg,
                    border = BorderStroke(1.dp, ProfileColors.WebBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileViewModel.isChangingPassword) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = ProfileColors.AccentCyan,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Actualizar contraseña",
                                color = ProfileColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

// Tarjeta blanca con borde, como las de la web
@Composable
private fun TarjetaWeb(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = ProfileColors.CardDark,
        border = BorderStroke(1.dp, ProfileColors.WebBorder),
        content = content
    )
}

// Botón azul oscuro con texto turquesa
@Composable
private fun BotonNavy(
    texto: String,
    cargando: Boolean,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = habilitado, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = ProfileColors.Navy
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            contentAlignment = Alignment.Center
        ) {
            if (cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = ProfileColors.NavyLine,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = texto,
                    color = ProfileColors.NavyLine,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

// Requisito de la contraseña: se pinta en turquesa cuando se cumple
@Composable
private fun Requisito(texto: String, cumplido: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(
                    if (cumplido) ProfileColors.AccentCyan
                    else ProfileColors.TextSecondary.copy(alpha = 0.5f)
                )
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = texto,
            color = if (cumplido) ProfileColors.AccentCyan
            else ProfileColors.TextSecondary,
            fontSize = 12.sp
        )
    }
}
