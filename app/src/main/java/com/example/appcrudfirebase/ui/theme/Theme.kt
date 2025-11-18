package com.example.appcrudfirebase.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Em ui.theme/Theme.kt

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryMidnightBlue, // <-- O topo do app e botões em azul escuro
    secondary = SecondarySkyBlue,  // <-- Cor para ícones de edição
    tertiary = Pink80,
    background = Color(0xFF121212) // Fundo bem escuro
    // ... outros campos ...
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryMidnightBlue, // <-- O topo do app e botões em azul escuro
    secondary = SecondarySkyBlue,
    tertiary = Pink40,
    background = Color.White // Fundo branco
    /* Outros padrões... */
)

@Composable
fun AppCrudFirebaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is not available on Android 12+
    dynamicColor: Boolean = true, // Se quiser cores dinâmicas
    content: @Composable () -> Unit
) {
    // Escolhe a paleta
    val colorScheme = when {
        // ... lógica de cores ...
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme, // Aplica a nova paleta
        typography = Typography,
        content = content
    )
}