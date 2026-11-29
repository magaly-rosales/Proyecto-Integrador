package com.tecsup.usuario_kotlin.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.usuario_kotlin.data.model.TextSize
import com.tecsup.usuario_kotlin.ui.components.ProfileAvatar as SharedProfileAvatar
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors
import com.tecsup.usuario_kotlin.ui.translation.components.SenasBottomBar
import com.tecsup.usuario_kotlin.ui.translation.components.SenasTopBar

// Pantalla "Mi cuenta", igual a la de la web:
// tarjeta con foto y nombre, menú (Mi perfil, Ajustes, Guía de uso) y cerrar sesión.
// El modo oscuro y el tamaño del texto se cambian dentro de Ajustes.
@Composable
fun ProfileScreen(
    userName: String,
    userEmail: String,
    notificationCount: Int = 0,
    onNavigateToTraducir: () -> Unit,
    onNavigateToSenas: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToEditProfile: () -> Unit = {},
    userPhoto: String? = null,
    darkModeEnabled: Boolean = true,
    onDarkModeChange: (Boolean) -> Unit = {},
    textSize: TextSize = TextSize.NORMAL,
    onTextSizeChange: (TextSize) -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToGuide: () -> Unit = {},
    userRole: String? = null
) {
    val displayName = userName.ifBlank { "Usuario" }

    val displayEmail = userEmail.ifBlank {
        "Correo no disponible"
    }

    // Comprobar el rol recibido del servidor
    val isAdmin =
        userRole?.trim().equals("admin", ignoreCase = true) ||
                userRole?.trim().equals(
                    "administrador",
                    ignoreCase = true
                )

    var showAdminDialog by remember {
        mutableStateOf(false)
    }

    // Información administrativa según el rol
    if (showAdminDialog && isAdmin) {
        AlertDialog(
            onDismissRequest = {
                showAdminDialog = false
            },
            containerColor = ProfileColors.CardDark,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Security,
                    contentDescription = null,
                    tint = ProfileColors.AccentCyan
                )
            },
            title = {
                Text(
                    text = "Panel de administración",
                    color = ProfileColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Tu cuenta tiene un rol administrativo. " +
                            "Las funciones de administración se " +
                            "realizan desde la plataforma web de SeñasApp.",
                    color = ProfileColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAdminDialog = false
                    }
                ) {
                    Text(
                        text = "Entendido",
                        color = ProfileColors.AccentCyan
                    )
                }
            }
        )
    }

    Scaffold(
        containerColor = ProfileColors.BgDark,
        topBar = {
            SenasTopBar(
                userInitial = displayName.trim()
                    .firstOrNull()?.uppercase() ?: "U",
                notificationCount = notificationCount,
                onNotificationsClick = onNavigateToNotifications,
                userPhoto = userPhoto
            )
        },
        bottomBar = {
            SenasBottomBar(
                selectedTab = 2,
                onSelectTraducir = onNavigateToTraducir,
                onSelectSenas = onNavigateToSenas,
                onSelectPerfil = {}
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta del usuario: foto centrada, nombre, correo y "Editar perfil"
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = ProfileColors.CardDark,
                border = BorderStroke(
                    1.dp,
                    ProfileColors.WebBorder
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 20.dp,
                            vertical = 24.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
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
                            userName = displayName,
                            foto = userPhoto,
                            avatarSize = 96.dp,
                            fontSize = 40.sp
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = displayName,
                        color = ProfileColors.TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = displayEmail,
                        color = ProfileColors.TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(14.dp))

                    // Botón "Editar perfil"
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ProfileColors.ChipBg)
                            .clickable(onClick = onNavigateToEditProfile)
                            .padding(
                                horizontal = 18.dp,
                                vertical = 8.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = ProfileColors.AccentCyan,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "Editar perfil",
                            color = ProfileColors.AccentCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Menú
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = ProfileColors.CardDark,
                border = BorderStroke(
                    1.dp,
                    ProfileColors.WebBorder
                )
            ) {
                Column {
                    ProfileMenuItem(
                        icon = Icons.Outlined.Person,
                        title = "Mi perfil",
                        subtitle = "Foto, nombre y contraseña",
                        onClick = onNavigateToEditProfile
                    )

                    ProfileDivider()

                    ProfileMenuItem(
                        icon = Icons.Outlined.Tune,
                        title = "Ajustes",
                        subtitle = "Apariencia, voz, notificaciones y más",
                        badge = notificationCount,
                        onClick = onNavigateToSettings
                    )

                    ProfileDivider()

                    // Visible únicamente para administradores
                    if (isAdmin) {
                        ProfileMenuItem(
                            icon = Icons.Outlined.Security,
                            title = "Panel de administración",
                            subtitle = "Se gestiona desde la web",
                            onClick = { showAdminDialog = true }
                        )

                        ProfileDivider()
                    }

                    ProfileMenuItem(
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        title = "Guía de uso",
                        subtitle = "Cómo traducir en 4 pasos",
                        onClick = onNavigateToGuide
                    )
                }
            }

            // Cerrar sesión
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        ProfileColors.ErrorColor.copy(alpha = 0.14f)
                    )
                    .clickable(onClick = onLogout)
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    tint = ProfileColors.ErrorColor,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = "Cerrar sesión",
                    color = ProfileColors.ErrorColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun ProfileDivider() {
    HorizontalDivider(
        color = ProfileColors.WebBorder,
        thickness = 1.dp
    )
}

// Fila del menú: icono en cuadro, título, descripción, insignia y flecha
@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: Int = 0,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ProfileColors.ChipBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ProfileColors.AccentCyan,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = ProfileColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = subtitle,
                color = ProfileColors.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }

        if (badge > 0) {
            Spacer(Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 24.dp, minHeight = 24.dp)
                    .clip(CircleShape)
                    .background(ProfileColors.OrangeNew),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge.toString(),
                    color = androidx.compose.ui.graphics.Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(Modifier.width(6.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = ProfileColors.TextSecondary,
            modifier = Modifier.size(22.dp)
        )
    }
}
