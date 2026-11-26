package com.example.app.Diccionario_Captura_ML_Admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app.view.AuthScreen
import com.example.app.view.MainDashboardScreen
import com.example.app.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val vm: AppViewModel = viewModel()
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