package com.tecsup.usuario_kotlin.ui.translation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.usuario_kotlin.data.model.FraseReciente
import com.tecsup.usuario_kotlin.data.model.OutputMode
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Tiempos de la animación de limpiar (letras que caen al tachito)
private const val RETARDO_LETRA_MS = 45f
private const val DURACION_LETRA_MS = 450f

@Composable
fun TranslationPhraseCard(
    words: List<String>,
    outputMode: OutputMode,
    onOutputModeChange: (OutputMode) -> Unit,
    onSpeakClick: () -> Unit,
    onDeleteLastClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
    recientes: List<FraseReciente> = emptyList(),
    onRepeatRecent: (FraseReciente) -> Unit = {}
) {
    val hasWords = words.isNotEmpty()
    val phrase = words.joinToString(" ")

    val displayText = when {
        !hasWords -> "Esperando seña..."
        outputMode.showsText -> phrase
        else -> "Frase lista para reproducir"
    }

    // El subrayado cyan marca la última palabra, como en la web
    val subrayar = hasWords && outputMode.showsText
    val colorSubrayado = ProfileColors.AccentCyan
    val colorTexto = if (hasWords) ProfileColors.TextPrimary
    else ProfileColors.TextSecondary
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }

    // Animación de limpiar: las letras vuelan una a una hasta el tachito
    val scope = rememberCoroutineScope()
    val vuelo = remember { Animatable(0f) }
    var limpiando by remember { mutableStateOf(false) }
    var centroPapelera by remember { mutableStateOf(Offset.Zero) }
    var origenFrase by remember { mutableStateOf(Offset.Zero) }

    val totalLetras = displayText.length
    val duracionTotal = (
            totalLetras * RETARDO_LETRA_MS + DURACION_LETRA_MS
            ).toInt().coerceAtMost(2000)

    fun progresoLetra(indice: Int): Float {
        val tiempo = vuelo.value * duracionTotal
        return ((tiempo - indice * RETARDO_LETRA_MS) / DURACION_LETRA_MS)
            .coerceIn(0f, 1f)
    }

    fun limpiarConAnimacion() {
        if (limpiando || !hasWords) return

        limpiando = true

        scope.launch {
            vuelo.snapTo(0f)
            vuelo.animateTo(
                1f,
                tween(duracionTotal, easing = LinearEasing)
            )

            onClearClick()

            limpiando = false
            vuelo.snapTo(0f)
        }
    }

    // El tachito crece un poco a medida que se llena
    val llenado = if (limpiando && totalLetras > 0) {
        (0 until totalLetras).count { progresoLetra(it) >= 1f }
            .toFloat() / totalLetras
    } else 0f

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = ProfileColors.CardDark,
        border = BorderStroke(1.dp, ProfileColors.WebBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cabecera: cantidad de señas y modo de salida
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TRADUCCIÓN · " +
                            if (words.size == 1) "1 SEÑA" else "${words.size} SEÑAS",
                    color = ProfileColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )

                OutputModeDropdown(
                    selectedMode = outputMode,
                    onModeChange = onOutputModeChange
                )
            }

            // Frase traducida
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .onGloballyPositioned {
                        origenFrase = it.positionInWindow()
                    }
            ) {
                Text(
                    text = displayText,
                    color = colorTexto,
                    fontSize = 28.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    onTextLayout = { layout = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        // Mientras caen las letras, el texto original se oculta
                        .graphicsLayer { alpha = if (limpiando) 0f else 1f }
                        .drawBehind {
                            val l = layout ?: return@drawBehind
                            if (!subrayar || phrase.isEmpty()) return@drawBehind

                            val inicio = phrase.lastIndexOf(' ') + 1
                            val fin = phrase.length - 1
                            if (inicio > fin || fin >= l.layoutInput.text.length) {
                                return@drawBehind
                            }

                            val a = l.getBoundingBox(inicio)
                            val b = l.getBoundingBox(fin)
                            val lineaInicio = l.getLineForOffset(inicio)
                            val lineaFin = l.getLineForOffset(fin)

                            // Si la palabra cae en una sola línea se subraya entera
                            val derecha = if (lineaInicio == lineaFin) b.right
                            else l.getLineRight(lineaInicio)

                            drawLine(
                                color = colorSubrayado,
                                start = Offset(a.left, a.bottom + 2.dp.toPx()),
                                end = Offset(derecha, a.bottom + 2.dp.toPx()),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                )

                // Letras que viajan hacia el tachito en orden
                if (limpiando) {
                    val l = layout

                    if (l != null) {
                        val destino = centroPapelera - origenFrase

                        displayText.forEachIndexed { i, letra ->
                            if (
                                !letra.isWhitespace() &&
                                i < l.layoutInput.text.length
                            ) {
                                val caja = l.getBoundingBox(i)

                                Text(
                                    text = letra.toString(),
                                    color = colorTexto,
                                    fontSize = 28.sp,
                                    lineHeight = 36.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    softWrap = false,
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                caja.left.roundToInt(),
                                                caja.top.roundToInt()
                                            )
                                        }
                                        .graphicsLayer {
                                            val p = progresoLetra(i)
                                            val e = p * p

                                            translationX =
                                                (destino.x - caja.center.x) * e
                                            translationY =
                                                (destino.y - caja.center.y) * e

                                            val escala = 1f - 0.8f * p
                                            scaleX = escala
                                            scaleY = escala

                                            alpha = if (p >= 1f) 0f
                                            else 1f - 0.5f * p
                                        }
                                )
                            }
                        }
                    }
                }
            }

            // Acción principal, borrar última seña y limpiar frase
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSpeakClick,
                    enabled = hasWords && !limpiando,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfileColors.Navy,
                        contentColor = ProfileColors.NavyLine,
                        disabledContainerColor =
                            ProfileColors.Navy.copy(alpha = 0.45f),
                        disabledContentColor =
                            ProfileColors.NavyLine.copy(alpha = 0.5f)
                    )
                ) {
                    Icon(
                        imageVector = if (outputMode.usesVoice) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.Outlined.Save
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = if (outputMode.usesVoice) {
                            "Decir en voz alta"
                        } else {
                            "Guardar frase"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                CuadroAccion(
                    enabled = hasWords && !limpiando,
                    onClick = onDeleteLastClick,
                    tint = ProfileColors.TextPrimary
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Backspace,
                        contentDescription = "Borrar última seña",
                        modifier = Modifier.size(22.dp)
                    )
                }

                CuadroAccion(
                    enabled = hasWords && !limpiando,
                    onClick = { limpiarConAnimacion() },
                    tint = ProfileColors.ErrorColor,
                    modifier = Modifier.onGloballyPositioned {
                        val p = it.positionInWindow()
                        centroPapelera = Offset(
                            p.x + it.size.width / 2f,
                            p.y + it.size.height / 2f
                        )
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Limpiar frase",
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                val crecer = 1f + 0.35f * llenado
                                scaleX = crecer
                                scaleY = crecer
                            }
                    )
                }
            }

            // Frases recientes como chips (datos reales del historial)
            if (recientes.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recientes.forEach { frase ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(ProfileColors.ItemBg)
                                .border(
                                    1.dp,
                                    ProfileColors.WebBorder,
                                    RoundedCornerShape(50)
                                )
                                .clickable(enabled = !limpiando) {
                                    onRepeatRecent(frase)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = ProfileColors.AccentCyan,
                                modifier = Modifier.size(16.dp)
                            )

                            Spacer(Modifier.width(6.dp))

                            Text(
                                text = frase.texto,
                                color = ProfileColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

// Botón cuadrado con borde, como los de la web
@Composable
private fun CuadroAccion(
    enabled: Boolean,
    onClick: () -> Unit,
    tint: Color,
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(52.dp),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(0.dp),
        border = BorderStroke(1.dp, ProfileColors.WebBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = ProfileColors.ItemBg,
            contentColor = tint,
            disabledContentColor = tint.copy(alpha = 0.4f)
        )
    ) {
        contenido()
    }
}

// Selector desplegable del modo de salida (Texto, Voz, Texto y voz)
@Composable
private fun OutputModeDropdown(
    selectedMode: OutputMode,
    onModeChange: (OutputMode) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(ProfileColors.ItemBg)
                .border(
                    1.dp,
                    ProfileColors.WebBorder,
                    RoundedCornerShape(50)
                )
                .clickable { abierto = true }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.TextFields,
                contentDescription = null,
                tint = ProfileColors.TextPrimary,
                modifier = Modifier.size(16.dp)
            )

            Spacer(Modifier.width(6.dp))

            Text(
                text = selectedMode.label,
                color = ProfileColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Cambiar modo de salida",
                tint = ProfileColors.TextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }

        DropdownMenu(
            expanded = abierto,
            onDismissRequest = { abierto = false },
            containerColor = ProfileColors.CardDark
        ) {
            OutputMode.values().forEach { mode ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = mode.label,
                            color = if (mode == selectedMode)
                                ProfileColors.AccentCyan
                            else ProfileColors.TextPrimary,
                            fontWeight = if (mode == selectedMode)
                                FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    onClick = {
                        abierto = false
                        onModeChange(mode)
                    }
                )
            }
        }
    }
}
