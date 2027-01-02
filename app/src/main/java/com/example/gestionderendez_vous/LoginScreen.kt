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
    var password by remember { mutableStateOf(Coffre.dechiffrer(prefs.getString("mdp", "") ?: "")) }
    var message by remember { mutableStateOf("") }
    var rester by remember { mutableStateOf(prefs.getBoolean("rester", false)) }
    val auth = FirebaseAuth.getInstance()

    fun reussi() {
        prefs.edit()
            .putString("email", email.trim())
            .putString("mdp", if (rester) Coffre.chiffrer(password) else "")
            .putBoolean("rester", rester)
            .apply()
        onConnect()
    }

    fun envoyer(creer: Boolean) {
        if (email.isBlank() || password.length < 6) {
            message = t("Veuillez saisir votre e-mail et un mot de passe d'au moins 6 caractères.",
                "Please enter your email and a password of at least 6 characters.")
            return
        }
        val tache = if (creer) auth.createUserWithEmailAndPassword(email.trim(), password)
        else auth.signInWithEmailAndPassword(email.trim(), password)
        tache.addOnCompleteListener {
            if (it.isSuccessful) reussi()
            else message = if (creer) t("Impossible de créer le compte.", "Unable to create the account.")
            else t("Connexion impossible. Vérifiez vos identifiants.", "Login failed. Check your credentials.")
        }
    }

    FondDegrade {
        Column(
            Modifier.align(Alignment.Center).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.DateRange, null, Modifier.size(72.dp), tint = Color.White)
            Text(t("Mes Rendez-vous", "My Appointments"), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(20.dp)) {
                    OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(),
                        label = { Text(t("E-mail", "Email")) }, singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Email, null) })
                    OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(),
                        label = { Text(t("Mot de passe", "Password")) }, singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        visualTransformation = PasswordVisualTransformation())

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(rester, { rester = it })
                        Text(t("Se souvenir de moi", "Remember me"))
                    }

                    Text(
                        t("Nouveau ? Créez un compte. Déjà inscrit ? Connectez-vous avec le même e-mail.",
                            "New? Create an account. Already registered? Sign in with the same email."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))

                    Button({ envoyer(false) }, Modifier.fillMaxWidth().height(50.dp)) {
                        Text(t("Se connecter", "Log in"))
                    }
                    TextButton({ envoyer(true) }, Modifier.align(Alignment.CenterHorizontally)) {
                        Text(t("Créer un compte", "Create an account"))
                    }
                    TextButton({
                        if (email.isBlank()) message = t("Veuillez saisir votre e-mail.", "Please enter your email.")
                        else {
                            auth.setLanguageCode(if (Langue.anglais) "en" else "fr")
                            auth.sendPasswordResetEmail(email.trim())
                                .addOnCompleteListener {
                                    message = if (it.isSuccessful)
                                        t("Si un compte existe, un lien de réinitialisation a été envoyé à cette adresse.",
                                            "If an account exists, a reset link has been sent to this address.")
                                    else t("Envoi impossible. Vérifiez l'adresse e-mail et votre connexion.",
                                        "Unable to send. Check the email address and your connection.")
                                }
                        }
                    }, Modifier.align(Alignment.CenterHorizontally)) {
                        Text(t("Mot de passe oublié ?", "Forgot password?"))
                    }
                    if (message.isNotEmpty()) Text(message, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}