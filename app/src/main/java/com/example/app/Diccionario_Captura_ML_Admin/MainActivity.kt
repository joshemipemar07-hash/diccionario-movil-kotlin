// Paquete principal donde vive esta actividad de la aplicación
package com.example.app.Diccionario_Captura_ML_Admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app.ui.theme.AppTheme
import com.example.app.view.AuthScreen
import com.example.app.view.MainDashboardScreen
import com.example.app.viewmodel.AppViewModel

// Actividad principal que se abre al lanzar la app en el teléfono o emulador
class MainActivity : ComponentActivity() {
    // Se ejecuta cuando se crea la pantalla por primera vez
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Definimos el contenido visual usando Jetpack Compose
        setContent {
            // Aplicamos el tema personalizado (AppTheme) con la paleta y tipografía del proyecto
            AppTheme {
                // Contenedor base con color de fondo acorde al tema
                Surface {
                    // Obtenemos o creamos la instancia del ViewModel que maneja el estado y la lógica de la app
                    val vm: AppViewModel = viewModel()
                    // Si no hay token guardado, mostramos la pantalla de login/registro; si ya hay sesión, el panel principal
                    if (vm.token.isEmpty()) {
                        AuthScreen(vm)
                    } else {
                        MainDashboardScreen(vm)
                    }
                }
            }
        }
    }
}