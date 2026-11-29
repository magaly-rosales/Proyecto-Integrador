package com.tecsup.usuario_kotlin.ui.translation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors

@Composable
fun SenasBottomBar(
    selectedTab: Int,
    onSelectTraducir: () -> Unit,
    onSelectSenas: () -> Unit,
    onSelectPerfil: () -> Unit
) {
    // Mismo estilo del menú de la web: fondo azul oscuro y píldora activa
    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = Color.White,
        selectedTextColor = Color.White,
        unselectedIconColor = ProfileColors.NavyText,
        unselectedTextColor = ProfileColors.NavyText,
        indicatorColor = ProfileColors.AccentCyan.copy(alpha = 0.35f)
    )

    Column {
    HorizontalDivider(
        color = ProfileColors.NavyLine.copy(alpha = 0.45f),
        thickness = 1.dp
    )

    NavigationBar(
        containerColor = ProfileColors.Navy,
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = onSelectTraducir,
            icon = {
                Icon(
                    Icons.Outlined.Videocam,
                    contentDescription = "Traducir"
                )
            },
            label = { Text("Traducir", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
            colors = navColors
        )

        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = onSelectSenas,
            icon = {
                Icon(
                    Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = "Señas"
                )
            },
            label = { Text("Señas", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
            colors = navColors
        )

        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = onSelectPerfil,
            icon = {
                Icon(
                    Icons.Outlined.Person,
                    contentDescription = "Perfil"
                )
            },
            label = { Text("Perfil", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
            colors = navColors
        )
    }
    }
}