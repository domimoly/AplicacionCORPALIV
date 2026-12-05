package com.example.aplicacioncorpaliv.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplicacioncorpaliv.model.Pantallas
import com.example.aplicacioncorpaliv.ui.componentes.AppDrawer
import com.example.aplicacioncorpaliv.ui.componentes.AppTopBar
import com.example.aplicacioncorpaliv.ui.screens.AccesoScreen
import com.example.aplicacioncorpaliv.ui.screens.BienvenidaScreen
import com.example.aplicacioncorpaliv.ui.screens.ConfiguracionScreen
import com.example.aplicacioncorpaliv.ui.screens.ContactoScreen
import com.example.aplicacioncorpaliv.ui.screens.ContenidosGestionScreen
import com.example.aplicacioncorpaliv.ui.screens.FormularioScreen
import com.example.aplicacioncorpaliv.ui.screens.ImpactoScreen
import com.example.aplicacioncorpaliv.ui.screens.InicioScreen
import com.example.aplicacioncorpaliv.ui.screens.MiCuentaScreen
import com.example.aplicacioncorpaliv.ui.screens.PanelScreen
import com.example.aplicacioncorpaliv.ui.screens.PerfilScreen
import com.example.aplicacioncorpaliv.ui.screens.ProductosScreen
import com.example.aplicacioncorpaliv.ui.screens.ProgramasScreen
import com.example.aplicacioncorpaliv.ui.screens.QuienesSomosScreen
import com.example.aplicacioncorpaliv.ui.screens.RegistrosScreen
import com.example.aplicacioncorpaliv.ui.screens.UsuariosScreen
import com.example.aplicacioncorpaliv.viewmodel.GestorViewModel

// EXPLICAR: la app tiene 3 etapas, y cada una se decide mirando si hay sesión y qué ROL tiene:
//  1) Bienvenida (una sola vez al abrir la app).
//  2) Acceso: iniciar sesión, crear cuenta o recuperar la clave. Mientras no haya sesión NO se ve nada más.
//  3) La app con la vista de su rol: el menú, la barra inferior y las pantallas permitidas salen de RolUsuario.
//     El personal ve su panel; el colaborador ve la parte pública y lo suyo.
// 'gestorViewModel' guarda la sesión. viewModel() entrega SIEMPRE el mismo mientras la app está abierta,
// por eso las pantallas de acceso, panel y mi cuenta comparten la misma sesión.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    gestorViewModel: GestorViewModel = viewModel()
) {
    // Quién tiene la sesión abierta (null = nadie). Es un objeto RolUsuario: cada rol sabe qué pantallas ve
    val rolActual by gestorViewModel.rolActual.collectAsState()
    val rol = rolActual

    // Si este valor cambia, la pantalla cambia sola. Lo usan el menú lateral, la barra inferior y los botones del Inicio.
    var pantallaActual by rememberSaveable {
        mutableStateOf(Pantallas.INICIO)
    }

    // EXPLICAR: mientras sea true se muestra la pantalla de Bienvenida; al presionar 'Continuar' pasa a false
    // y aparece el acceso (o la app, si ya hay sesión). rememberSaveable evita que vuelva a salir al girar el teléfono
    var mostrarBienvenida by rememberSaveable {
        mutableStateOf(true)
    }

    if (mostrarBienvenida) {
        BienvenidaScreen(
            onContinuar = {
                mostrarBienvenida = false
            }
        )
    } else if (rol == null) {
        // ETAPA 2: sin sesión solo se puede iniciar sesión, crear una cuenta o recuperar la clave.
        // No hay menú ni barra inferior, así que no hay forma de llegar a otras pantallas sin cuenta.
        // Al cerrar sesión se vuelve aquí y la próxima persona parte otra vez desde 'Inicio'.
        LaunchedEffect(Unit) {
            pantallaActual = Pantallas.INICIO
        }
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            AccesoScreen(
                modifier = Modifier.padding(innerPadding),
                viewModel = gestorViewModel
            )
        }
    } else {
        // ETAPA 3: la app con la vista del rol.
        // EXPLICAR: protección de la navegación. Si 'pantallaActual' no está en la lista del rol (por ejemplo, se quedó
        // guardada la de otra cuenta), se muestra la pantalla inicial de su rol. Así ningún rol abre una pantalla que no le toca.
        val pantallaMostrada = if (rol.puedeVer(pantallaActual)) pantallaActual else rol.pantallaInicial

        // Todos los botones de la app cambian de pantalla con esta función, que solo acepta destinos permitidos para el rol
        val irA: (String) -> Unit = { destino ->
            if (rol.puedeVer(destino)) {
                pantallaActual = destino
            }
        }

        // Menú lateral: envuelve toda la pantalla. Recibe el rol, la pantalla actual y avisa cuando se elige otra
        AppDrawer(
            rol = rol,
            pantallaActual = pantallaMostrada,
            onPantallaSeleccionada = irA
        ) { abrirMenu ->
            // Barra inferior (en pantallas anchas se convierte en riel lateral). Sus opciones salen del rol:
            // el colaborador tiene Inicio, Colaborar y Contacto; el personal tiene Panel y Mi cuenta
            NavigationSuiteScaffold(
                navigationSuiteItems = {
                    rol.barraInferior.forEach { destino ->
                        item(
                            icon = {
                                Icon(
                                    imageVector = iconoDe(destino),
                                    contentDescription = destino
                                )
                            },
                            label = { Text(destino) },
                            selected = destino == pantallaMostrada,
                            onClick = { irA(destino) }
                        )
                    }
                }
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        AppTopBar(
                            titulo = pantallaMostrada,
                            onMenuClick = {
                                abrirMenu()
                            }
                        )
                    }
                ) { innerPadding ->
                    // Según el texto de pantallaMostrada se muestra una pantalla u otra.
                    // Para agregar una pantalla: crear su archivo, sumar un caso aquí, un ítem en AppDrawer
                    // y ponerla en la lista 'pantallas' de los roles que la pueden ver (RolUsuario.kt)
                    // EXPLICAR: Crossfade hace una transición suave (un desvanecido) cada vez que cambia la pantalla.
                    // Dentro, 'pantalla' es la pantalla que se está mostrando en ese momento.
                    Crossfade(targetState = pantallaMostrada, label = "cambioDePantalla") { pantalla ->
                        when (pantalla) {
                            Pantallas.INICIO -> {
                                InicioScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onPantallaSeleccionada = irA
                                )
                            }
                            Pantallas.QUIENES_SOMOS -> {
                                QuienesSomosScreen(
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            Pantallas.PROGRAMAS -> {
                                ProgramasScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onPantallaSeleccionada = irA
                                )
                            }
                            Pantallas.PRODUCTOS -> {
                                ProductosScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onPantallaSeleccionada = irA
                                )
                            }
                            // Historias e indicadores de impacto. Su botón final lleva a 'Colaborar'
                            Pantallas.IMPACTO -> {
                                ImpactoScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onPantallaSeleccionada = irA
                                )
                            }
                            // Antes 'Registros': muestra las solicitudes enviadas con su estado
                            Pantallas.MIS_SOLICITUDES -> {
                                RegistrosScreen(
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            // Perfil local del colaborador (foto con cámara o galería, nombre y contacto). El personal no lo ve
                            Pantallas.PERFIL -> {
                                PerfilScreen(
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            Pantallas.COLABORAR -> {
                                FormularioScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    // Desde la tarjeta del código de seguimiento se puede saltar a 'Mis solicitudes'
                                    onVerMisSolicitudes = {
                                        irA(Pantallas.MIS_SOLICITUDES)
                                    }
                                )
                            }
                            Pantallas.CONTACTO -> {
                                ContactoScreen(
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            // Antes 'Accesibilidad'. Incluye también el interruptor de novedades (antes pantalla 'Novedades')
                            Pantallas.CONFIGURACION -> {
                                ConfiguracionScreen(
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            // Solo el personal: administrador, gestor y analista. Lista de solicitudes del servidor
                            Pantallas.PANEL -> {
                                PanelScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onVerMiCuenta = {
                                        irA(Pantallas.MI_CUENTA)
                                    },
                                    viewModel = gestorViewModel
                                )
                            }
                            // Solo gestor y administrador: crear y editar los programas y productos que ve el público
                            Pantallas.CONTENIDOS -> {
                                ContenidosGestionScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    gestorViewModel = gestorViewModel
                                )
                            }
                            // Solo el administrador: crear usuarios y cambiar su rol o estado
                            Pantallas.USUARIOS -> {
                                UsuariosScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    gestorViewModel = gestorViewModel
                                )
                            }
                            // Todos los roles: los datos de la cuenta (nombre y clave) y cerrar sesión
                            Pantallas.MI_CUENTA -> {
                                MiCuentaScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onVolverAlPanel = {
                                        irA(Pantallas.PANEL)
                                    },
                                    viewModel = gestorViewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Ícono de cada opción de la barra inferior. Los textos son los de 'Pantallas'
private fun iconoDe(destino: String): ImageVector = when (destino) {
    Pantallas.INICIO -> Icons.Filled.Home
    Pantallas.COLABORAR -> Icons.Filled.Favorite
    Pantallas.CONTACTO -> Icons.Filled.Person
    Pantallas.PANEL -> Icons.Filled.Dashboard
    Pantallas.MI_CUENTA -> Icons.Filled.Lock
    else -> Icons.Filled.Home
}
