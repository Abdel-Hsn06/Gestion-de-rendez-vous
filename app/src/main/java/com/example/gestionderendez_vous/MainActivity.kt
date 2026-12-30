package com.example.gestionderendez_vous

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.gestionderendez_vous.ui.theme.GestionDeRendezvousTheme
import androidx.compose.runtime.setValue
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GestionDeRendezvousTheme {
                var connecte by remember {
                    mutableStateOf(
                        getSharedPreferences("login", MODE_PRIVATE).getBoolean("rester", false) &&
                                com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null
                    )
                }
                if (connecte) RdvScreen()
                else LoginScreen(onConnect = { connecte = true })
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GestionDeRendezvousTheme {
        Greeting("Android")
    }
}