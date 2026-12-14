package com.example.appmm_grupo5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.appmm_grupo5.navigation.AppNavGraph
import com.example.appmm_grupo5.navigation.LocalUsuarioActual
import com.example.appmm_grupo5.ui.theme.AppMM_grupo5Theme
import com.example.appmm_grupo5.viewmodel.AccesibilidadViewModel
import com.example.appmm_grupo5.viewmodel.MainViewModel
import com.example.appmm_grupo5.viewmodel.SesionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Los ajustes de accesibilidad se leen antes del tema, porque lo modifican
            val accesibilidadViewModel: AccesibilidadViewModel = viewModel()
            val ajustes by accesibilidadViewModel.ajustes.collectAsState()

            AppMM_grupo5Theme(ajustes = ajustes) {
                // ViewModel de navegacion y controlador de navegacion
                val viewModel: MainViewModel = viewModel()
                val navController = rememberNavController()

                // Las pantallas vienen desde el graph
                val sesionViewModel: SesionViewModel = viewModel()
                val usuarioSesion by sesionViewModel.usuarioActual.collectAsState()
                CompositionLocalProvider(LocalUsuarioActual provides usuarioSesion) {
                    AppNavGraph(navController = navController, viewModel = viewModel)
                }
            }
        }
    }
}