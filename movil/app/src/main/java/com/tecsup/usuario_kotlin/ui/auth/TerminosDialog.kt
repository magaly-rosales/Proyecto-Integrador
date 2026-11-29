package com.tecsup.usuario_kotlin.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

// Versión vigente: la misma que la web y la que guarda Spring (AuthService.VERSION_TERMINOS)
const val VERSION_TERMINOS = "1.0"
private const val FECHA_TERMINOS = "28 de noviembre de 2026"

private class SeccionLegal(val titulo: String, val parrafos: List<String>)

private val TERMINOS = listOf(
    SeccionLegal(
        "Qué es SeñasApp",
        listOf(
            "SeñasApp traduce la Lengua de Señas Peruana (LSP) a texto y voz usando la cámara de tu dispositivo. Es un proyecto integrador académico de TECSUP y una herramienta de apoyo para la comunicación.",
            "No reemplaza a un intérprete profesional de lengua de señas."
        )
    ),
    SeccionLegal(
        "Tu cuenta",
        listOf(
            "Para usar SeñasApp debes crear una cuenta con tu nombre, un correo válido y una contraseña de 6 a 30 caracteres.",
            "Debes dar datos verdaderos y mantener tu contraseña en secreto. Eres responsable de lo que se haga con tu cuenta."
        )
    ),
    SeccionLegal(
        "Uso permitido",
        listOf(
            "Usa SeñasApp solo para comunicarte y aprender. No la uses para fines ilegales, para acosar o engañar a otras personas, ni para intentar entrar sin permiso al sistema o a las cuentas de otros usuarios."
        )
    ),
    SeccionLegal(
        "Alcance y precisión",
        listOf(
            "SeñasApp reconoce únicamente las señas que están cargadas en su catálogo. Puede equivocarse, no reconocer una seña o mostrar un resultado dudoso.",
            "Solo traduce de señas a texto y voz; no traduce de voz a señas.",
            "No la uses como única forma de comunicación en emergencias, trámites médicos o asuntos legales."
        )
    ),
    SeccionLegal(
        "Cámara y voz",
        listOf(
            "Para traducir necesitas dar permiso para usar la cámara. Puedes quitarlo en cualquier momento desde tu navegador o tu dispositivo, pero entonces no podrás traducir.",
            "La voz se genera con la función de texto a voz de tu navegador o dispositivo. SeñasApp no usa tu micrófono."
        )
    ),
    SeccionLegal(
        "Suspensión de cuentas",
        listOf(
            "El administrador puede desactivar una cuenta si se incumplen estos términos. Una cuenta desactivada no puede iniciar sesión."
        )
    ),
    SeccionLegal(
        "Cambios en los términos",
        listOf(
            "Estos términos pueden actualizarse. La versión vigente, con su fecha, siempre está disponible en esta pantalla."
        )
    ),
    SeccionLegal(
        "Contacto",
        listOf(
            "Si tienes dudas sobre estos términos o sobre tu cuenta, comunícate con el equipo administrador de SeñasApp."
        )
    )
)

private val PRIVACIDAD = listOf(
    SeccionLegal(
        "Qué datos guardamos",
        listOf(
            "Al registrarte guardamos tu nombre, tu correo, tu contraseña, y la fecha y versión de los términos que aceptaste. Si la agregas, también guardamos tu foto de perfil.",
            "Tu contraseña se guarda cifrada (hash): nadie puede leerla, ni siquiera el administrador."
        )
    ),
    SeccionLegal(
        "Tu cámara",
        listOf(
            "Mientras traduces, el video de tu cámara no se envía ni se guarda. La detección de la mano se hace en tu propio dispositivo: se obtienen 21 puntos por mano.",
            "Los videos que ves en el catálogo de señas son videos de referencia grabados por el administrador para mostrar cómo se hace cada seña; no son videos de los usuarios.",
            "Para reconocer la seña, solo se envían esas coordenadas al servidor. Esos puntos no se guardan; únicamente se guardan los que registra el administrador al entrenar el catálogo de señas."
        )
    ),
    SeccionLegal(
        "Traducciones y estadísticas",
        listOf(
            "Cuando se traduce una seña, el servidor anota el nombre de la seña y la fecha para las estadísticas del administrador. Ese registro no incluye tu nombre ni tu cuenta.",
            "Tus frases recientes y tus preferencias (tema, tamaño de letra, avisos) se guardan en tu propio dispositivo."
        )
    ),
    SeccionLegal(
        "Para qué usamos tus datos",
        listOf(
            "Usamos tus datos solo para iniciar tu sesión, mostrarte la traducción, administrar las cuentas y mejorar el catálogo de señas. No vendemos tus datos ni los compartimos con terceros con fines comerciales."
        )
    ),
    SeccionLegal(
        "Quién puede ver tus datos",
        listOf(
            "El administrador del sistema puede ver tu nombre, tu correo y si tu cuenta está activa, y puede activarla o desactivarla.",
            "El panel de administración incluye un asistente con inteligencia artificial (Google Gemini). Cuando el administrador lo usa para buscar usuarios, los nombres y correos que aparecen en esa consulta se envían a Google para generar la respuesta."
        )
    ),
    SeccionLegal(
        "Tus derechos",
        listOf(
            "Puedes ver y cambiar tu nombre, tu correo, tu contraseña y tu foto desde tu perfil. Para pedir que se elimine tu cuenta o para consultar tus datos, comunícate con el equipo administrador.",
            "El tratamiento de datos personales en el Perú se rige por la Ley N.º 29733, Ley de Protección de Datos Personales."
        )
    )
)

private val Navy = Color(0xFF031A27)
private val Cyan = Color(0xFF2BBCC9)
private val LinkTeal = Color(0xFF02707A)
private val TextoGris = Color(0xFF3A4B53)
private val SubGris = Color(0xFF4C5E66)

// Pantalla completa con los términos y la política (se abre sin salir del registro,
// así no se pierde lo que ya escribiste)
@Composable
fun TerminosDialog(
    inicial: String, // "terminos" o "privacidad"
    onCerrar: () -> Unit
) {
    var pestana by remember { mutableStateOf(inicial) }
    val esTerminos = pestana == "terminos"
    val secciones = if (esTerminos) TERMINOS else PRIVACIDAD

    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
            Column(modifier = Modifier.fillMaxSize()) {

                // Cabecera
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Navy)
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Términos y privacidad",
                        style = TextStyle(color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        "Cerrar",
                        style = TextStyle(color = Cyan, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                        modifier = Modifier
                            .clickable { onCerrar() }
                            .padding(8.dp)
                    )
                }

                // Pestañas
                Row(modifier = Modifier.fillMaxWidth()) {
                    Pestana("Términos y condiciones", esTerminos, Modifier.weight(1f)) { pestana = "terminos" }
                    Pestana("Política de privacidad", !esTerminos, Modifier.weight(1f)) { pestana = "privacidad" }
                }

                // Texto
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState(), enabled = true)
                        .navigationBarsPadding()
                        .padding(horizontal = 22.dp, vertical = 18.dp)
                ) {
                    Text(
                        if (esTerminos) "Términos y condiciones" else "Política de privacidad",
                        style = TextStyle(color = Navy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Versión $VERSION_TERMINOS · Actualizado el $FECHA_TERMINOS",
                        style = TextStyle(color = SubGris, fontSize = 13.sp)
                    )

                    secciones.forEachIndexed { i, s ->
                        Spacer(Modifier.height(18.dp))
                        Text(
                            "${i + 1}. ${s.titulo}",
                            style = TextStyle(color = LinkTeal, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        )
                        s.parrafos.forEach { p ->
                            Spacer(Modifier.height(6.dp))
                            Text(p, style = TextStyle(color = TextoGris, fontSize = 15.sp, lineHeight = 22.sp))
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun Pestana(texto: String, activa: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            texto,
            style = TextStyle(
                color = if (activa) LinkTeal else SubGris,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(if (activa) Cyan else Color(0xFFD5DEDB))
        )
    }
}
