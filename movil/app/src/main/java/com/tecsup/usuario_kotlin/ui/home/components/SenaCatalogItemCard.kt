package com.tecsup.usuario_kotlin.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tecsup.usuario_kotlin.data.model.SenaCatalogoDto
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors
import com.tecsup.usuario_kotlin.utils.CatalogMediaUtils

// Color de la categoría que envía el servidor (#RRGGBB); si no viene, el color de la app
fun colorDeCategoria(hex: String?, respaldo: Color): Color {
    val texto = hex?.trim().orEmpty()

    if (texto.isEmpty()) return respaldo

    return try {
        Color(android.graphics.Color.parseColor(
            if (texto.startsWith("#")) texto else "#$texto"
        ))
    } catch (e: IllegalArgumentException) {
        respaldo
    }
}

// Tarjeta de la cuadrícula, igual a la de la web: imagen con brillo del color de
// la categoría, insignia, nombre y categoría
@Composable
fun SenaGridCard(
    sena: SenaCatalogoDto,
    apiUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = colorDeCategoria(sena.color, ProfileColors.NavyLine)
    val fondo = ProfileColors.CardDark

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = fondo,
        border = BorderStroke(1.dp, ProfileColors.WebBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                color.copy(alpha = 0.28f),
                                fondo
                            )
                        )
                    )
            ) {
                SenaCatalogImage(
                    imagenSena = sena.imagen,
                    imagenCategoria = sena.imagenCategoria,
                    apiUrl = apiUrl,
                    modifier = Modifier.fillMaxSize(),
                    iconSize = 56.dp,
                    cornerRadius = 0.dp,
                    iconTint = color,
                    bordered = false,
                    transparentBackground = true,
                    contentScale = ContentScale.Crop
                )

                // "Nueva" o "Video", como en la web
                when {
                    sena.nueva -> InsigniaSena(
                        texto = "Nueva",
                        fondo = ProfileColors.OrangeNew,
                        modifier = Modifier.align(Alignment.TopEnd)
                    )

                    !sena.video.isNullOrBlank() -> InsigniaSena(
                        texto = "Video",
                        fondo = ProfileColors.Navy.copy(alpha = 0.85f),
                        modifier = Modifier.align(Alignment.TopEnd)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = sena.nombre,
                    color = ProfileColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!sena.categoria.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text(
                            text = sena.categoria,
                            color = ProfileColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsigniaSena(
    texto: String,
    fondo: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(10.dp)
            .clip(RoundedCornerShape(50))
            .background(fondo)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text = texto,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

// Imagen reutilizable para catálogo y detalles
@Composable
fun SenaCatalogImage(
    imagenSena: String?,
    imagenCategoria: String?,
    apiUrl: String?,
    modifier: Modifier = Modifier.size(46.dp),
    iconSize: Dp = 22.dp,
    cornerRadius: Dp = 12.dp,
    contentDescription: String? = null,
    iconTint: Color = ProfileColors.AccentCyan,
    bordered: Boolean = true,
    transparentBackground: Boolean = false,
    contentScale: ContentScale = ContentScale.Fit
) {
    // Obtener imágenes disponibles por prioridad
    val imagenes = remember(
        imagenSena,
        imagenCategoria,
        apiUrl
    ) {
        if (apiUrl.isNullOrBlank()) {

            emptyList()

        } else {

            CatalogMediaUtils.obtenerImagenes(
                imagenSena = imagenSena,
                imagenCategoria = imagenCategoria,
                apiUrl = apiUrl
            )
        }
    }

    var imageIndex by remember(imagenes) {
        mutableIntStateOf(0)
    }

    val currentImage = imagenes.getOrNull(imageIndex)

    var imageLoaded by remember(currentImage) {
        mutableStateOf(false)
    }

    val imageShape =
        RoundedCornerShape(cornerRadius)

    val colorFondo = ProfileColors.ChipBg
    val colorBorde = ProfileColors.AccentCyan.copy(alpha = 0.5f)

    Box(
        modifier = modifier
            .clip(imageShape)
            .then(
                if (transparentBackground) Modifier
                else Modifier.background(colorFondo)
            )
            .then(
                if (bordered) {
                    Modifier.border(
                        width = 1.dp,
                        color = colorBorde,
                        shape = imageShape
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        // Icono alternativo mientras carga o si falla
        if (!imageLoaded || currentImage == null) {

            Icon(
                imageVector = Icons.Rounded.PanTool,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }

        // Descargar y mostrar imagen
        if (currentImage != null) {

            key(currentImage) {

                AsyncImage(
                    model = currentImage,
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (bordered) 1.dp else 0.dp),
                    contentScale = contentScale,
                    onLoading = {
                        imageLoaded = false
                    },
                    onSuccess = {
                        imageLoaded = true
                    },
                    onError = {

                        imageLoaded = false

                        // Intentar cargar la imagen alternativa
                        if (
                            imagenes.getOrNull(imageIndex) ==
                            currentImage
                        ) {
                            imageIndex++
                        }
                    }
                )
            }
        }
    }
}

// Etiqueta reutilizable de seña nueva
@Composable
fun NuevaSenaBadge(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(ProfileColors.OrangeNew)
            .padding(
                horizontal = 8.dp,
                vertical = 2.dp
            )
    ) {
        Text(
            text = "NUEVA",
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
