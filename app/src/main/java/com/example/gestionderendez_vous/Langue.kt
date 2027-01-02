package com.example.gestionderendez_vous

import android.content.Context
import androidx.compose.runtime.*

object Langue {
    var anglais by mutableStateOf(false)
        private set

    fun charger(context: Context) {
        val prefs = context.getSharedPreferences("langue", Context.MODE_PRIVATE)
        anglais = prefs.getBoolean("anglais", false)
    }

    fun basculer(context: Context) {
        anglais = !anglais
        context.getSharedPreferences("langue", Context.MODE_PRIVATE)
            .edit().putBoolean("anglais", anglais).apply()
    }
}

fun t(fr: String, en: String) = if (Langue.anglais) en else fr

