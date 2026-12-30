package com.example.gestionderendez_vous

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

data class Rdv(val id: String, val nom: String, val date: String, val heure: String)

@Composable
fun RdvScreen() {
    var nom by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var heure by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var liste by remember { mutableStateOf(listOf<Rdv>()) }
    val context = LocalContext.current
    val collection = remember {
        FirebaseAuth.getInstance().currentUser?.let {
            FirebaseFirestore.getInstance()
                .collection("users").document(it.uid).collection("rdv")
        }
    }

    DisposableEffect(collection) {
        val listener = collection?.addSnapshotListener { data, erreur ->
            if (erreur != null) message = "Impossible de charger les rendez-vous."
            else liste = data?.documents?.map {
                Rdv(it.id, it.getString("nom") ?: "",
                    it.getString("date") ?: "", it.getString("heure") ?: "")
            } ?: emptyList()
        }
        onDispose { listener?.remove() }
    }

    FondDegrade {
        Surface(
            Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp, top = 56.dp, bottom = 12.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Mes Rendez-vous", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                OutlinedTextField(nom, { nom = it }, Modifier.fillMaxWidth(),
                    label = { Text("Nom") }, singleLine = true)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        val cal = Calendar.getInstance()
                        val dialog = DatePickerDialog(
                            context,
                            { _, a, m, j -> date = "%02d/%02d/%d".format(j, m + 1, a) },
                            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        )
                        dialog.datePicker.minDate = cal.timeInMillis
                        dialog.show()
                    }, Modifier.weight(1f)) { Text(date.ifBlank { "📅 Date" }) }

                    OutlinedButton(onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, min -> heure = "%02d:%02d".format(h, min) },
                            9, 0, true
                        ).show()
                    }, Modifier.weight(1f)) { Text(heure.ifBlank { "🕘 Heure" }) }
                }

                Button(onClick = {
                    if (nom.isBlank() || date.isBlank() || heure.isBlank()) {
                        message = "Veuillez remplir tous les champs."
                    } else {
                        collection?.add(mapOf("nom" to nom, "date" to date, "heure" to heure))
                            ?.addOnFailureListener { message = "L'enregistrement a échoué." }
                        nom = ""; date = ""; heure = ""; message = ""
                    }
                }, Modifier.fillMaxWidth()) { Text("Ajouter") }

                if (message.isNotEmpty()) Text(message, color = MaterialTheme.colorScheme.error)

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(liste, key = { it.id }) { rdv ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(rdv.nom, fontWeight = FontWeight.Bold)
                                    Text("${rdv.date} à ${rdv.heure}")
                                }
                                TextButton(onClick = { collection?.document(rdv.id)?.delete() }) {
                                    Text("Supprimer")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}