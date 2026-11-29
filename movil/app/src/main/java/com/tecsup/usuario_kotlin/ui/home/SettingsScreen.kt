package com.tecsup.usuario_kotlin.ui.home

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tecsup.usuario_kotlin.data.model.OutputMode
import com.tecsup.usuario_kotlin.data.model.TextSize
import com.tecsup.usuario_kotlin.data.model.VoiceSpeed
import com.tecsup.usuario_kotlin.data.repository.TranslationPreferencesRepository
import com.tecsup.usuario_kotlin.ui.auth.TerminosDialog
import com.tecsup.usuario_kotlin.ui.components.PantallaInterna
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors
import com.tecsup.usuario_kotlin.utils.TextToSpeechHelper

// Ajustes, igual a la web: apariencia, voz y traducción, notificaciones y acerca de
@Composable
fun SettingsScreen(
    preferencesRepository: TranslationPreferencesRepository,
    onBackClick: () -> Unit,
    userName: String = "",
    userPhoto: String? = null,
    notificationCount: Int = 0,
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToTraducir: () -> Unit = {},
    onNavigateToSenas: () -> Unit = {}
) {
    val context = LocalContext.current

    val outputMode by preferencesRepository.outputMode
        .collectAsStateWithLifecycle()

    val darkMode by preferencesRepository.darkMode
        .collectAsStateWithLifecycle()

    val textSize by preferencesRepository.textSize
        .collectAsStateWithLifecycle()

    val voiceSpeed by preferencesRepository.voiceSpeed
        .collectAsStateWithLifecycle()

    val avisarNuevas by preferencesRepository.notifyNewSigns
        .collectAsStateWithLifecycle()

    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    // "terminos" o "privacidad" cuando se abre el texto legal
    var legal by rememberSaveable { mutableStateOf<String?>(null) }

    // Voz de prueba
    var voz by remember { mutableStateOf<TextToSpeechHelper?>(null) }

    DisposableEffect(context.applicationContext) {
        val helper = TextToSpeechHelper(context.applicationContext)
        voz = helper

        onDispose {
            helper.close()
            voz = null
        }
    }

    // Términos y política (mismo texto que en el registro)
    legal?.let { pestana ->
        TerminosDialog(
            inicial = pestana,
            onCerrar = { legal = null }
        )
    }

    // Confirmación para restablecer preferencias
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = ProfileColors.CardDark,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = ProfileColors.AccentCyan
                )
            },
            title = {
                Text(
                    text = "¿Restablecer preferencias?",
                    color = ProfileColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Se recuperarán el modo Ambos, el tema oscuro, " +
                            "el tamaño de texto normal y la voz normal. " +
                            "Tu historial y tus datos no se eliminarán.",
                    color = ProfileColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        preferencesRepository.restablecerPreferencias()
                        showResetDialog = false
                    }
                ) {
                    Text(
                        text = "Restablecer",
                        color = ProfileColors.AccentCyan
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(
                        text = "Cancelar",
                        color = ProfileColors.TextSecondary
                    )
                }
            }
        )
    }

    PantallaInterna(
        titulo = "Ajustes",
        onBack = onBackClick,
        userName = userName,
        userPhoto = userPhoto,
        notificationCount = notificationCount,
        onNavigateToNotifications = onNavigateToNotifications,
        onNavigateToTraducir = onNavigateToTraducir,
        onNavigateToSenas = onNavigateToSenas,
        onNavigateToPerfil = onBackClick
    ) {
        // APARIENCIA
        Seccion("APARIENCIA")

        Tarjeta {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    TituloTarjeta("Modo oscuro")
                    Subtitulo("Fondo oscuro para usar de noche.")
                }

                Switch(
                    checked = darkMode,
                    onCheckedChange = {
                        preferencesRepository.cambiarModoOscuro(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = ProfileColors.AccentCyan,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = ProfileColors.TextSecondary
                            .copy(alpha = 0.6f),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }

        Tarjeta {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    TituloTarjeta("Tamaño del texto")
                    Subtitulo("Para la traducción y las señas.")
                }

                Segmentado(
                    opciones = TextSize.values().toList(),
                    elegida = textSize,
                    etiqueta = {
                        if (it == TextSize.EXTRA_LARGE) "Muy grande"
                        else it.label
                    },
                    onElegir = { preferencesRepository.cambiarTamanoTexto(it) }
                )

                // Vista previa del tamaño actual
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                ) {
                    val colorBorde = ProfileColors.WebBorder

                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = colorBorde,
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(12f, 8f), 0f
                                )
                            ),
                            cornerRadius = CornerRadius(
                                14.dp.toPx(), 14.dp.toPx()
                            )
                        )
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "VISTA PREVIA",
                            color = ProfileColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )

                        Text(
                            text = "Hola necesito ayuda",
                            color = ProfileColors.TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // VOZ Y TRADUCCIÓN
        Seccion("VOZ Y TRADUCCIÓN")

        Tarjeta {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    TituloTarjeta("Velocidad de la voz")
                    Subtitulo("Cómo suena “Decir en voz alta”.")
                }

                Segmentado(
                    opciones = VoiceSpeed.values().toList(),
                    elegida = voiceSpeed,
                    etiqueta = { it.label },
                    onElegir = { preferencesRepository.cambiarVelocidadVoz(it) }
                )

                // Probar la voz con la velocidad elegida
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            val helper = voz

                            if (helper == null || !helper.isReady) {
                                Toast.makeText(
                                    context,
                                    "El motor de voz no está disponible",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                helper.setRate(voiceSpeed.rate)
                                helper.speak("Hola, así suena mi voz")
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = ProfileColors.Navy
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = ProfileColors.NavyLine,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            text = "Probar voz",
                            color = ProfileColors.NavyLine,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        Tarjeta {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    TituloTarjeta("Salida por defecto")
                    Subtitulo("Lo que se usa al abrir Traducir.")
                }

                Segmentado(
                    opciones = OutputMode.values().toList(),
                    elegida = outputMode,
                    etiqueta = { it.label },
                    onElegir = { preferencesRepository.cambiarModoSalida(it) }
                )
            }
        }

        // NOTIFICACIONES
        Seccion("NOTIFICACIONES")

        Tarjeta {
            Column {
                // Activar o desactivar el aviso de señas nuevas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        TituloTarjeta("Avisarme de señas nuevas")
                        Subtitulo(
                            "Te llega una notificación cuando se agregan."
                        )
                    }

                    Switch(
                        checked = avisarNuevas,
                        onCheckedChange = {
                            preferencesRepository.cambiarAvisoSenasNuevas(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ProfileColors.AccentCyan,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = ProfileColors.TextSecondary
                                .copy(alpha = 0.6f),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }

                HorizontalDivider(color = ProfileColors.WebBorder)

                FilaAjuste(
                    titulo = "Ver notificaciones",
                    subtitulo = "Señas nuevas, bienvenida y prácticas",
                    insignia = notificationCount,
                    onClick = onNavigateToNotifications
                )
            }
        }

        // ACERCA DE
        Seccion("ACERCA DE SEÑASAPP")

        Tarjeta {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LogoApp()

                    Spacer(Modifier.width(14.dp))

                    Column {
                        TituloTarjeta("SeñasApp")
                        Subtitulo("Versión 1.0 · Lengua de Señas Peruana")
                    }
                }

                HorizontalDivider(color = ProfileColors.WebBorder)

                FilaAjuste(
                    titulo = "Términos y condiciones",
                    subtitulo = "Cómo se usa el servicio",
                    onClick = { legal = "terminos" }
                )

                HorizontalDivider(color = ProfileColors.WebBorder)

                FilaAjuste(
                    titulo = "Política de privacidad",
                    subtitulo = "Qué datos guardamos y para qué",
                    onClick = { legal = "privacidad" }
                )
            }
        }

        // Restablecer valores originales
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { showResetDialog = true },
            shape = RoundedCornerShape(14.dp),
            color = ProfileColors.ChipBg,
            border = BorderStroke(1.dp, ProfileColors.WebBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Restablecer preferencias",
                    color = ProfileColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

// Título pequeño de cada grupo (APARIENCIA, VOZ Y TRADUCCIÓN…)
@Composable
private fun Seccion(texto: String) {
    Text(
        text = texto,
        color = ProfileColors.TextSecondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun Tarjeta(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = ProfileColors.CardDark,
        border = BorderStroke(1.dp, ProfileColors.WebBorder),
        content = content
    )
}

@Composable
private fun TituloTarjeta(texto: String) {
    Text(
        text = texto,
        color = ProfileColors.TextPrimary,
        fontSize = 16.sp,
        fontWeight = FontWeight.ExtraBold
    )
}

@Composable
private fun Subtitulo(texto: String) {
    Text(
        text = texto,
        color = ProfileColors.TextSecondary,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
}

// Selector de 2 o 3 opciones: la elegida va en azul oscuro con texto turquesa
@Composable
private fun <T> Segmentado(
    opciones: List<T>,
    elegida: T,
    etiqueta: (T) -> String,
    onElegir: (T) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ProfileColors.ChipBg)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        opciones.forEach { opcion ->
            val activa = opcion == elegida

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (activa) ProfileColors.Navy else Color.Transparent
                    )
                    .clickable { onElegir(opcion) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = etiqueta(opcion),
                    color = if (activa) ProfileColors.NavyLine
                    else ProfileColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

// Fila con título, descripción, insignia opcional y flecha
@Composable
private fun FilaAjuste(
    titulo: String,
    subtitulo: String,
    onClick: () -> Unit,
    insignia: Int = 0
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                color = ProfileColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Subtitulo(subtitulo)
        }

        if (insignia > 0) {
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 24.dp, minHeight = 24.dp)
                    .clip(CircleShape)
                    .background(ProfileColors.OrangeNew),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = insignia.toString(),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.width(6.dp))
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = ProfileColors.TextSecondary,
            modifier = Modifier.size(22.dp)
        )
    }
}

// Logo de la app (res/drawable/logo); si no está, la mano
@Composable
private fun LogoApp() {
    val context = LocalContext.current
    val logoId = remember {
        context.resources.getIdentifier(
            "logo", "drawable", context.packageName
        )
    }

    if (logoId != 0) {
        Image(
            painter = painterResource(logoId),
            contentDescription = "Logo SeñasApp",
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .border(
                    1.dp,
                    ProfileColors.WebBorder,
                    CircleShape
                )
        )
    } else {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(ProfileColors.NavyPill),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PanTool,
                contentDescription = null,
                tint = ProfileColors.NavyLine,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
