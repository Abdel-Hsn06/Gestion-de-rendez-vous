package com.example.gestionderendez_vous

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Violet = Color(0xFF7C3AED)
val Bleu = Color(0xFF2563EB)

@Composable
fun FondDegrade(contenu: @Composable BoxScope.() -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("theme", Context.MODE_PRIVATE) }
    var sombre by remember { mutableStateOf(prefs.getBoolean("sombre", false)) }

    val couleurs = if (sombre) darkColorScheme(primary = Color(0xFFB794F6))
    else lightColorScheme(primary = Violet)
    val degrade = Brush.linearGradient(
        if (sombre) listOf(Color(0xFF1E1038), Color(0xFF0B1B3F)) else listOf(Violet, Bleu)
    )

    MaterialTheme(colorScheme = couleurs) {
        Box(Modifier.fillMaxSize().background(degrade).safeDrawingPadding()) {
            contenu()

            TextButton(
                onClick = { Langue.basculer(context) },
                modifier = Modifier.align(Alignment.TopStart),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (sombre) Color.White else Color(0xFF1A1A2E)
                )
            ) {
                Text(if (Langue.anglais) "FR" else "EN", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            TextButton(
                onClick = {
                    sombre = !sombre
                    prefs.edit().putBoolean("sombre", sombre).apply()
                },
                modifier = Modifier.align(Alignment.TopEnd),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (sombre) Color.White else Color(0xFF1A1A2E)
                )
            ) {
                Text(if (sombre) "☀️" else "🌙", fontSize = 26.sp)
            }
        }
    }
}