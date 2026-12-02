package cl.cmqsalud.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import cl.cmqsalud.app.navigation.CmqSaludNavHost
import cl.cmqsalud.app.ui.theme.CMQ_SaludTheme

/**
 * Única Activity de la app (arquitectura single-activity).
 * Solo aplica el tema y delega TODO el flujo de pantallas al NavHost.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CMQ_SaludTheme {
                // El Scaffold con la barra superior vive en CmqSaludNavHost; aquí solo el fondo del tema.
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    CmqSaludNavHost()
                }
            }
        }
    }
}
