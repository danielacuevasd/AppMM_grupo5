package com.example.appmm_grupo5.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.appmm_grupo5.viewmodel.SesionViewModel
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.appmm_grupo5.ui.screens.AjustesScreen
import com.example.appmm_grupo5.ui.screens.AprenderScreen
import com.example.appmm_grupo5.ui.screens.DetalleScreen
import com.example.appmm_grupo5.ui.screens.EncuestaScreen
import com.example.appmm_grupo5.ui.screens.HomeScreenAdaptable
import com.example.appmm_grupo5.ui.screens.LoginScreen
import com.example.appmm_grupo5.ui.screens.PerfilScreen
import com.example.appmm_grupo5.ui.screens.RecuperarClaveScreen
import com.example.appmm_grupo5.ui.screens.RegistroScreen
import com.example.appmm_grupo5.ui.screens.SplashScreen
import com.example.appmm_grupo5.viewmodel.AccesibilidadViewModel
import com.example.appmm_grupo5.viewmodel.MainViewModel
import com.example.appmm_grupo5.viewmodel.PerfilViewModel
import com.example.appmm_grupo5.viewmodel.RecuperarClaveViewModel
import com.example.appmm_grupo5.viewmodel.UsuarioViewModel
import com.example.appmm_grupo5.viewmodel.CatalogoViewModel
import kotlinx.coroutines.flow.collectLatest
import com.example.appmm_grupo5.repository.ResultadoUsuario
import com.example.appmm_grupo5.model.Rol
import com.example.appmm_grupo5.ui.screens.PanelScreen
import com.example.appmm_grupo5.ui.screens.PostresScreen
import com.example.appmm_grupo5.ui.screens.VentasScreen
import com.example.appmm_grupo5.viewmodel.PanelViewModel
import com.example.appmm_grupo5.viewmodel.VentasViewModel
import com.example.appmm_grupo5.viewmodel.PostresViewModel

// Graph de navegacion une cada ruta screen con su correspondiente
// - NavController: lleva las pantallas y los eventos de navegacion.
// - NavHost: muestra la pantalla que corresponde
@Composable
fun AppNavGraph(
    navController: NavHostController,
    viewModel: MainViewModel
) {
    // Un solo ViewModel por Login y Registro
    val usuarioViewModel: UsuarioViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    // ViewModel para el perfil del negocio y la encuesta
    val perfilViewModel: PerfilViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    // ViewModel de la sesion la cual recuerda si hay una sesion guardada
    val sesionViewModel: SesionViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    // ViewModel del catálogo (filtros y lista de contenidos)
    val catalogoViewModel: CatalogoViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    // Ajustes de accesibilidad: es la misma instancia que usa MainActivity para el tema
    val accesibilidadViewModel: AccesibilidadViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val ajustesAccesibilidad by accesibilidadViewModel.ajustes.collectAsState()
    val sesionActiva by sesionViewModel.sesionActiva.collectAsState()
    val correoSesion by sesionViewModel.correo.collectAsState()
    val usuarioId by sesionViewModel.usuarioId.collectAsState()

    LaunchedEffect(usuarioId) {
        perfilViewModel.reiniciar()
        val id = usuarioId
        if (id != null && id > 0L) {
            sesionViewModel.cargarDatosUsuario(id) { perfil, encuesta ->
                perfil?.let { perfilViewModel.cargarPerfil(it) }
                encuesta?.let { perfilViewModel.cargarEncuesta(it) }
            }
            sesionViewModel.cargarFotoPerfil(id) { foto ->
                if (foto != null) perfilViewModel.onImagenDeGaleria(foto)
            }
        }
    }

    // Escucha los eventos que emite el ViewModel y los ejecuta en el NavController
    LaunchedEffect(key1 = Unit) {
        viewModel.navigationEvents.collectLatest { event ->
            when (event) {
                is NavigationEvent.NavigateTo -> {
                    // Las rutas con argumento (Detalle) se arman con su valor real
                    val ruta = (event.route as? Screen.Detalle)?.buildRoute() ?: event.route.route
                    navController.navigate(ruta) {
                        event.popUpToRoute?.let { destino ->
                            popUpTo(destino.route) { inclusive = event.inclusive }
                        }
                        launchSingleTop = event.singleTop
                        restoreState = true
                    }
                }

                is NavigationEvent.PopBackStack -> navController.popBackStack()
                is NavigationEvent.NavigateUp -> navController.navigateUp()
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        // Transiciones entre pantallas:
        // al avanzar, la nueva entra desde la derecha y la anterior se desvanece;
        enterTransition = {
            fadeIn(tween(300)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                tween(300)
            )
        },
        exitTransition = {
            fadeOut(tween(300)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                tween(300),
                targetOffset = { it / 4 }
            )
        },
        popEnterTransition = {
            fadeIn(tween(300)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                tween(300),
                initialOffset = { it / 4 }
            )
        },
        popExitTransition = {
            fadeOut(tween(300)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                tween(300)
            )
        }
    ) {
        composable(
            route = Screen.Splash.route,
            exitTransition = { fadeOut(tween(400)) }
        ) {
            // El splash termina su animación, pero antes de salir hay que saber si hay sesión guardada
            var animacionTerminada by remember { mutableStateOf(false) }

            LaunchedEffect(animacionTerminada, sesionActiva) {
                if (animacionTerminada && sesionActiva != null) {
                    // Con sesión guardada se va directo a Inicio; sin sesión, al Login
                    val destino = if (sesionActiva == true) Screen.Inicio else Screen.Login
                    viewModel.navigateTo(destino, popUpTo = Screen.Splash, inclusive = true)
                }
            }

            SplashScreen(onTerminar = { animacionTerminada = true })
        }
        composable(
            route = Screen.Login.route,
            enterTransition = { fadeIn(tween(400)) }
        ) {
            LoginScreen(
                viewModel = usuarioViewModel,
                onLoginExitoso = {
                    viewModel.navigateTo(Screen.Inicio, popUpTo = Screen.Login, inclusive = true)
                },
                onIrARegistro = { viewModel.navigateTo(Screen.Registro, singleTop = true) },
                onOlvideClave = { viewModel.navigateTo(Screen.RecuperarClave, singleTop = true) },
                onIngresar = { resultado ->
                    val login = usuarioViewModel.login.value
                    sesionViewModel.ingresar(login.correo, login.clave, resultado)
                }
            )
        }
        composable(route = Screen.RecuperarClave.route) {
            // Un ViewModel nuevo cada vez que se entra, así el formulario parte limpio
            val recuperarClaveViewModel: RecuperarClaveViewModel =
                androidx.lifecycle.viewmodel.compose.viewModel()
            RecuperarClaveScreen(
                viewModel = recuperarClaveViewModel,
                onVolver = { viewModel.navigateBack() }
            )
        }
        composable(route = Screen.Registro.route) {
            RegistroScreen(
                viewModel = usuarioViewModel,
                onRegistroExitoso = {
                    viewModel.navigateTo(Screen.Inicio, popUpTo = Screen.Login, inclusive = true)
                },
                onVolver = { viewModel.navigateBack() },
                onRegistrar = { resultado ->
                    val registro = usuarioViewModel.registro.value
                    sesionViewModel.registrar(
                        registro.nombre,
                        registro.correo,
                        registro.telefono,
                        registro.clave,
                        registro.rol ?: Rol.CLIENTE,
                        resultado
                    )
                }
            )
        }
        composable(route = Screen.Inicio.route) {
            HomeScreenAdaptable(
                onComenzar = { viewModel.navigateTo(Screen.Aprender) },
                onIrA = { destino -> viewModel.navigateTo(destino, singleTop = true) }
            )
        }
        composable(route = Screen.Aprender.route) {
            AprenderScreen(
                viewModel = viewModel,
                catalogoViewModel = catalogoViewModel,
                usuarioId = usuarioId,
                onAbrirContenido = { id -> viewModel.navigateTo(Screen.Detalle(id.toString())) }
            )
        }
        composable(
            route = Screen.Detalle("").route,   // "detalle/{contenidoId}"
            arguments = listOf(navArgument("contenidoId") { type = NavType.StringType })
        ) { entrada ->
            val contenidoId = entrada.arguments?.getString("contenidoId")?.toLongOrNull()
            DetalleScreen(
                contenidoId = contenidoId,
                usuarioId = usuarioId,
                onVolver = { viewModel.navigateBack() }
            )
        }

        composable(route = Screen.Postres.route) {
            val postresViewModel: PostresViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
            PostresScreen(viewModel = viewModel, postresViewModel = postresViewModel)
        }
        composable(route = Screen.Ventas.route) {
            val ventasViewModel: VentasViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
            val usuarioActual by sesionViewModel.usuarioActual.collectAsState()
            VentasScreen(viewModel = viewModel, ventasViewModel = ventasViewModel, usuario = usuarioActual)
        }
        composable(route = Screen.Panel.route) {
            val panelViewModel: PanelViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
            val usuarioActual by sesionViewModel.usuarioActual.collectAsState()
            PanelScreen(
                viewModel = viewModel,
                panelViewModel = panelViewModel,
                usuario = usuarioActual,
                // Tras crear, editar o eliminar, Aprender vuelve a pedir la lista al servidor
                onContenidoCambiado = catalogoViewModel::recargar
            )
        }

        composable(route = Screen.Perfil.route) {
            val usuarioActual by sesionViewModel.usuarioActual.collectAsState()
            PerfilScreen(
                viewModel = viewModel,
                perfilViewModel = perfilViewModel,
                correo = correoSesion,
                usuario = usuarioActual,
                onIrAEncuesta = { viewModel.navigateTo(Screen.Encuesta) },
                onIrAAjustes = { viewModel.navigateTo(Screen.Ajustes) },
                onCerrarSesion = {
                    sesionViewModel.cerrarSesion()
                    usuarioViewModel.reiniciarFormularios()
                    viewModel.navigateTo(Screen.Login, popUpTo = Screen.Inicio, inclusive = true)
                },
                onGuardar = { sesionViewModel.guardarPerfil(it) },
                onFotoElegida = { origen ->
                    sesionViewModel.guardarFotoPerfil(origen) { copia ->
                        perfilViewModel.onImagenDeGaleria(copia)
                    }
                }
            )
        }
        composable(route = Screen.Ajustes.route) {
            val usuarioActual by sesionViewModel.usuarioActual.collectAsState()
            AjustesScreen(
                nombreUsuario = usuarioActual?.nombre ?: "",
                telefonoUsuario = usuarioActual?.telefono ?: "",
                onActualizarCuenta = { nombre, telefono, clave, resultado ->
                    sesionViewModel.actualizarCuenta(nombre, telefono, clave, resultado)
                },
                onEliminarCuenta = { resultado ->
                    sesionViewModel.eliminarCuenta { r ->
                        if (r is ResultadoUsuario.Eliminado) {
                            usuarioViewModel.reiniciarFormularios()
                            viewModel.navigateTo(Screen.Login, popUpTo = Screen.Inicio, inclusive = true)
                        }
                        resultado(r)
                    }
                },
                ajustesAccesibilidad = ajustesAccesibilidad,
                onCambiarEscalaTexto = accesibilidadViewModel::cambiarEscala,
                onCambiarAltoContraste = accesibilidadViewModel::cambiarAltoContraste,
                onRestablecerAccesibilidad = accesibilidadViewModel::restablecer,
                onVolver = { viewModel.navigateBack() }
            )
        }
        composable(route = Screen.Encuesta.route) {
            EncuestaScreen(
                perfilViewModel = perfilViewModel,
                onVolver = { viewModel.navigateBack() },
                onGuardar = { sesionViewModel.guardarEncuesta(it) }
            )
        }
    }
}