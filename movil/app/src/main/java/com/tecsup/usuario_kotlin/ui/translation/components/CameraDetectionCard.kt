package com.tecsup.usuario_kotlin.ui.translation.components

import androidx.camera.core.CameraSelector
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.usuario_kotlin.camera.CameraPreview
import com.tecsup.usuario_kotlin.camera.HandSkeletonOverlay
import com.tecsup.usuario_kotlin.data.model.PuntoManoDto
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors

@Composable
fun CameraDetectionCard(
    hasCameraPermission: Boolean,
    screenActive: Boolean,
    cameraError: String?,
    landmarks: List<PuntoManoDto>,
    lensFacing: Int,
    detectedLabel: String,
    onRequestPermission: () -> Unit,
    onSwitchCamera: () -> Unit,
    onHandsDetected: (List<List<PuntoManoDto>>) -> Unit,
    onCameraError: (String?) -> Unit,
    onCameraDisposed: () -> Unit
) {
    val handDetected = landmarks.isNotEmpty()
    val disposeCallback by rememberUpdatedState(onCameraDisposed)

    // Fondo de la cámara igual a la web: gris en oscuro, azul marino en claro
    val esClaro = ProfileColors.BgDark.luminance() > 0.5f
    val fondoCamara = if (esClaro) {
        Brush.radialGradient(
            colors = listOf(Color(0xFF0D3448), Color(0xFF061E2B))
        )
    } else {
        Brush.radialGradient(
            colors = listOf(Color(0xFF2A2F35), Color(0xFF141619))
        )
    }

    val handStatus = when (landmarks.size) {
        0 -> "Buscando mano..."
        21 -> "1 mano detectada"
        42 -> "2 manos detectadas"
        else -> "Mano detectada"
    }

    // La etiqueta solo se muestra cuando hay una seña o un movimiento reconocido
    val mostrarEtiqueta = handDetected &&
            !detectedLabel.startsWith("BUSCANDO")

    // Línea de escaneo que sube y baja mientras se busca la mano
    val transicion = rememberInfiniteTransition(label = "escaneo")
    val barrido by transicion.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "barrido"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(fondoCamara)
            .border(
                2.dp,
                ProfileColors.NavyLine,
                RoundedCornerShape(24.dp)
            )
    ) {
        if (hasCameraPermission) {

            if (screenActive) {
                DisposableEffect(lensFacing) {
                    onDispose {
                        disposeCallback()
                    }
                }

                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    lensFacing = lensFacing,
                    onHandsDetected = onHandsDetected,
                    onError = onCameraError
                )

                HandSkeletonOverlay(
                    landmarks = landmarks,
                    isFrontCamera =
                        lensFacing == CameraSelector.LENS_FACING_FRONT,
                    modifier = Modifier.fillMaxSize()
                )
            }

        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfileColors.AccentCyan,
                        contentColor = ProfileColors.Navy
                    )
                ) {
                    Text(
                        text = "Permitir acceso a la cámara",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            // Estado de la mano
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (handDetected) ProfileColors.NavyLine
                            else ProfileColors.OrangeNew
                        )
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = handStatus,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Cambiar cámara
            IconButton(
                onClick = onSwitchCamera,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.35f),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Outlined.FlipCameraAndroid,
                    contentDescription = "Cambiar cámara frontal/trasera",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Recuadro punteado con la línea de escaneo
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.56f)
                    .aspectRatio(1f)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.75f),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(14f, 10f), 0f
                            )
                        ),
                        cornerRadius = CornerRadius(
                            16.dp.toPx(), 16.dp.toPx()
                        )
                    )

                    if (!handDetected) {
                        val y = size.height * barrido
                        val inicio = size.width * 0.08f
                        val fin = size.width * 0.92f

                        // Resplandor y línea
                        drawLine(
                            color = ProfileColors.NavyLine.copy(alpha = 0.35f),
                            start = Offset(inicio, y),
                            end = Offset(fin, y),
                            strokeWidth = 8.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = ProfileColors.NavyLine,
                            start = Offset(inicio, y),
                            end = Offset(fin, y),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Seña o movimiento reconocido
                if (mostrarEtiqueta) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-12).dp)
                            .clip(RoundedCornerShape(50))
                            .background(ProfileColors.NavyLine)
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = detectedLabel,
                            color = ProfileColors.Navy,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Leyenda inferior o error de cámara
            if (cameraError != null) {
                Text(
                    text = cameraError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                )
            } else if (hasCameraPermission) {
                Text(
                    text = "Pon la mano de la persona dentro del recuadro",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                )
            }
        }
    }
}
