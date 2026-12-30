package com.example.gestionderendez_vous

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LoginScreen(onConnect: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("login", Context.MODE_PRIVATE) }
    var email by remember { mutableStateOf(prefs.getString("email", "") ?: "") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var rester by remember { mutableStateOf(prefs.getBoolean("rester", false)) }
    val auth = FirebaseAuth.getInstance()

    fun reussi() {
        prefs.edit().putString("email", email.trim()).putBoolean("rester", rester).apply()
        onConnect()
    }

    fun envoyer(creer: Boolean) {
        if (email.isBlank() || password.length < 6) {
            message = "Veuillez saisir votre e-mail et un mot de passe d'au moins 6 caractères."
            return
        }
        val tache = if (creer) auth.createUserWithEmailAndPassword(email.trim(), password)
        else auth.signInWithEmailAndPassword(email.trim(), password)
        tache.addOnCompleteListener {
            if (it.isSuccessful) reussi()
            else message = if (creer) "Impossible de créer le compte."
            else "Connexion impossible. Vérifiez vos identifiants."
        }
    }

    FondDegrade {
        Column(
            Modifier.align(Alignment.Center).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.DateRange, null, Modifier.size(72.dp), tint = Color.White)
            Text("Mes Rendez-vous", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(20.dp)) {
                    OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(),
                        label = { Text("E-mail") }, singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Email, null) })
                    OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(),
                        label = { Text("Mot de passe") }, singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        visualTransformation = PasswordVisualTransformation())

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(rester, { rester = it })
                        Text("Rester connecté")
                    }

                    Button({ envoyer(false) }, Modifier.fillMaxWidth().height(50.dp)) {
                        Text("Se connecter")
                    }
                    TextButton({ envoyer(true) }, Modifier.align(Alignment.CenterHorizontally)) {
                        Text("Créer un compte")
                    }
                    if (message.isNotEmpty()) Text(message, color = Color(0xFFB3261E))
                }
            }
        }
    }
}