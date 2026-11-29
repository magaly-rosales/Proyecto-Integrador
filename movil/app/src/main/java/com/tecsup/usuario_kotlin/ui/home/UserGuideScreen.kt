package com.tecsup.usuario_kotlin.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.usuario_kotlin.ui.components.PantallaInterna
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors

// Los 4 pasos de la guía (los mismos textos de la web)
private class PasoGuia(
    val titulo: String,
    val texto: String,
    val icono: ImageVector
)

private val PASOS = listOf(
    PasoGuia(
        "Apunta la cámara",
        "Hacia la persona que está señando, a un metro más o menos.",
        Icons.Outlined.Videocam
    ),
    PasoGuia(
        "Que se vea la mano",
        "Con buena luz y dentro del recuadro.",
        Icons.Rounded.PanTool
    ),
    PasoGuia(
        "Espera la seña",
        "Cada seña reconocida se suma a la frase.",
        Icons.Rounded.Visibility
    ),
    PasoGuia(
        "Escucha o lee",
        "Toca “Decir en voz alta” al terminar.",
        Icons.AutoMirrored.Rounded.VolumeUp
    )
)

@Composable
fun UserGuideScreen(
    onBackClick: () -> Unit,
    userName: String = "",
    userPhoto: String? = null,
    notificationCount: Int = 0,
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToTraducir: () -> Unit = {},
    onNavigateToSenas: () -> Unit = {}
) {
    var paso by rememberSaveable { mutableIntStateOf(0) }
    val actual = PASOS[paso]
    val esUltimo = paso == PASOS.lastIndex

    PantallaInterna(
        titulo = "Guía de uso",
        onBack = onBackClick,
        userName = userName,
        userPhoto = userPhoto,
        notificationCount = notificationCount,
        onNavigateToNotifications = onNavigateToNotifications,
        onNavigateToTraducir = onNavigateToTraducir,
        onNavigateToSenas = onNavigateToSenas,
        onNavigateToPerfil = onBackClick
    ) {
        // Tarjeta del paso actual
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 400.dp),
            shape = RoundedCornerShape(28.dp),
            color = ProfileColors.CardDark,
            border = BorderStroke(1.dp, ProfileColors.WebBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "PASO ${paso + 1} DE ${PASOS.size}",
                    color = ProfileColors.AccentCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )

                Spacer(Modifier.height(28.dp))

                // Círculo con degradado e ícono, como en la web
                Box(
                    modifier = Modifier
                        .size(132.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF0D3448),
                                    Color(0xFF061E2B)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = actual.icono,
                        contentDescription = null,
                        tint = ProfileColors.NavyLine,
                        modifier = Modifier.size(64.dp)
                    )
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    text = actual.titulo,
                    color = ProfileColors.TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = actual.texto,
                    color = ProfileColors.TextSecondary,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Puntos de avance
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PASOS.forEachIndexed { i, _ ->
                val ancho by animateDpAsState(
                    targetValue = if (i == paso) 28.dp else 10.dp,
                    label = "ancho"
                )
                val color by animateColorAsState(
                    targetValue = if (i == paso) ProfileColors.NavyLine
                    else ProfileColors.WebBorder,
                    label = "color"
                )

                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(10.dp)
                        .width(ancho)
                        .clip(RoundedCornerShape(50))
                        .background(color)
                        .clickable { paso = i }
                )
            }
        }

        // Anterior / Siguiente (en el último paso lleva a Traducir)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = paso > 0) { paso-- },
                shape = RoundedCornerShape(16.dp),
                color = ProfileColors.ChipBg,
                border = BorderStroke(1.dp, ProfileColors.WebBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Anterior",
                        color = if (paso > 0) ProfileColors.TextPrimary
                        else ProfileColors.TextSecondary.copy(alpha = 0.6f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1.4f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        if (esUltimo) onNavigateToTraducir() else paso++
                    },
                shape = RoundedCornerShape(16.dp),
                color = ProfileColors.Navy
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (esUltimo) "Ir a traducir" else "Siguiente",
                        color = ProfileColors.NavyLine,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
