package com.tecsup.usuario_kotlin.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors

// Campo de texto con el estilo de los formularios de la web:
// etiqueta arriba, borde fino y fondo claro. Con esContrasena muestra el ojito.
@Composable
fun CampoWeb(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    esContrasena: Boolean = false,
    habilitado: Boolean = true,
    soloLectura: Boolean = false,
    hayError: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text
) {
    var ver by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = etiqueta,
            color = ProfileColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            modifier = Modifier.fillMaxWidth(),
            enabled = habilitado && !soloLectura,
            singleLine = true,
            isError = hayError,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (esContrasena) KeyboardType.Password
                else teclado,
                autoCorrectEnabled = false
            ),
            visualTransformation =
                if (esContrasena && !ver) PasswordVisualTransformation()
                else VisualTransformation.None,
            placeholder = {
                if (placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        color = ProfileColors.TextSecondary,
                        fontSize = 14.sp
                    )
                }
            },
            trailingIcon = if (esContrasena) {
                {
                    IconButton(
                        onClick = { ver = !ver },
                        enabled = habilitado
                    ) {
                        Icon(
                            imageVector = if (ver) Icons.Outlined.VisibilityOff
                            else Icons.Outlined.Visibility,
                            contentDescription = if (ver) "Ocultar contraseña"
                            else "Mostrar contraseña",
                            tint = ProfileColors.TextSecondary
                        )
                    }
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ProfileColors.ItemBg,
                unfocusedContainerColor = ProfileColors.ItemBg,
                errorContainerColor = ProfileColors.ItemBg,
                disabledContainerColor = ProfileColors.ChipBg,
                focusedBorderColor = ProfileColors.AccentCyan,
                unfocusedBorderColor = ProfileColors.WebBorder,
                disabledBorderColor = ProfileColors.WebBorder,
                errorBorderColor = ProfileColors.ErrorColor,
                focusedTextColor = ProfileColors.TextPrimary,
                unfocusedTextColor = ProfileColors.TextPrimary,
                disabledTextColor = ProfileColors.TextSecondary,
                errorTextColor = ProfileColors.TextPrimary,
                cursorColor = ProfileColors.AccentCyan
            )
        )
    }
}
