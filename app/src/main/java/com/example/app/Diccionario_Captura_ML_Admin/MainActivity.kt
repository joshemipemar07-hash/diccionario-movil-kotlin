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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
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