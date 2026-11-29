package br.edu.fornada

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.edu.fornada.ui.navigation.FornadaApp
import br.edu.fornada.ui.theme.FornadaTheme

/** A Activity só inicia a interface. Não contém regra de negócio nem SQL. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as FornadaApplication).container
        setContent {
            FornadaTheme {
                FornadaApp(container)
            }
        }
    }
}
