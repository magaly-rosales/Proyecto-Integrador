package com.tecsup.usuario_kotlin.ui.translation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.usuario_kotlin.ui.components.ProfileAvatar
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors

// Barra superior igual al menú de la web: azul oscuro con línea cyan abajo
@Composable
fun SenasTopBar(
    userInitial: String,
    notificationCount: Int,
    onNotificationsClick: (() -> Unit)? = {},
    userPhoto: String? = null
) {
    val accentCyan = ProfileColors.AccentCyan

    // Logo real de la app (res/drawable/logo); si no está, se usa la mano
    val context = LocalContext.current
    val logoId = remember {
        context.resources.getIdentifier("logo", "drawable", context.packageName)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ProfileColors.Navy)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Logo y nombre de la aplicación
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (logoId != 0) {
                    Image(
                        painter = painterResource(logoId),
                        contentDescription = "Logo SeñasApp",
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .border(
                                2.dp,
                                Color.White.copy(alpha = 0.85f),
                                CircleShape
                            )
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(ProfileColors.NavyPill)
                            .border(
                                2.dp,
                                Color.White.copy(alpha = 0.85f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PanTool,
                            contentDescription = "Logo SeñasApp",
                            tint = ProfileColors.NavyLine,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        ) {
                            append("Señas")
                        }

                        withStyle(
                            SpanStyle(
                                color = accentCyan,
                                fontWeight = FontWeight.ExtraBold
                            )
                        ) {
                            append("App")
                        }
                    },
                    fontSize = 24.sp
                )
            }

            // Notificaciones e inicial del usuario
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onNotificationsClick != null) {
                    IconButton(
                        onClick = onNotificationsClick
                    ) {
                        Box(
                            modifier = Modifier.size(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector =
                                    Icons.Outlined.Notifications,
                                contentDescription =
                                    "Notificaciones: $notificationCount sin leer",
                                tint = ProfileColors.NavyText,
                                modifier = Modifier.size(26.dp)
                            )

                            if (notificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(
                                            x = 4.dp,
                                            y = (-4).dp
                                        )
                                        .sizeIn(
                                            minWidth = 16.dp,
                                            minHeight = 16.dp
                                        )
                                        .clip(CircleShape)
                                        .background(
                                            ProfileColors.OrangeNew
                                        )
                                        .padding(
                                            horizontal = 4.dp,
                                            vertical = 1.dp
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = notificationCount.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(4.dp))
                }

                // Foto del usuario; si no tiene, su inicial
                ProfileAvatar(
                    userName = userInitial,
                    foto = userPhoto,
                    avatarSize = 38.dp,
                    fontSize = 16.sp
                )
            }
        }

        HorizontalDivider(
            color = ProfileColors.NavyLine.copy(alpha = 0.45f),
            thickness = 1.dp
        )
    }
}
