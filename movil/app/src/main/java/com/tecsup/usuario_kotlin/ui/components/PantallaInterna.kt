package com.tecsup.usuario_kotlin.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors
import com.tecsup.usuario_kotlin.ui.translation.components.SenasBottomBar
import com.tecsup.usuario_kotlin.ui.translation.components.SenasTopBar

// Marco común de las pantallas de la cuenta (Mi perfil, Ajustes, Guía de uso),
// igual al de la web: barra azul arriba, título con flecha, contenido y menú inferior
@Composable
fun PantallaInterna(
    titulo: String,
    onBack: () -> Unit,
    userName: String,
    userPhoto: String?,
    notificationCount: Int,
    onNavigateToNotifications: () -> Unit,
    onNavigateToTraducir: () -> Unit,
    onNavigateToSenas: () -> Unit,
    onNavigateToPerfil: () -> Unit,
    backEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    BackHandler(enabled = backEnabled, onBack = onBack)

    Scaffold(
        containerColor = ProfileColors.BgDark,
        topBar = {
            SenasTopBar(
                userInitial = userName.trim()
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
                onSelectPerfil = onNavigateToPerfil
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            // Título con flecha de regreso
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    enabled = backEnabled
                ) {
                    Icon(
                        imageVector =
                            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Regresar",
                        tint = ProfileColors.TextPrimary
                    )
                }

                Text(
                    text = titulo,
                    color = ProfileColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            HorizontalDivider(color = ProfileColors.WebBorder)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        }
    }
}
