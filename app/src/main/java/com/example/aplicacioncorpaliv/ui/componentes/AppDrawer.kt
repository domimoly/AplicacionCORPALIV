package com.example.aplicacioncorpaliv.ui.componentes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.aplicacioncorpaliv.model.Pantallas
import com.example.aplicacioncorpaliv.model.RolUsuario
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// MENÚ LATERAL (el que se abre con el botón MENU de la barra superior).
// EXPLICAR: el menú DEPENDE DEL ROL. Cada ítem se muestra solo si el rol puede ver esa pantalla (rol.puedeVer):
//   - Colaborador: 1) conocer CORPALIV  2) lo mío (solicitudes y perfil)  3) mi cuenta  4) configuración.
//   - Personal (administrador, gestor, analista): panel de solicitudes, mi cuenta y configuración. El gestor y el administrador
//     ven además 'Contenidos', y el administrador también 'Usuarios'.
// Cada ítem es una llamada a 'ItemMenu'. Para agregar una pantalla: sumar un ItemMenu aquí (el texto debe ser igual
// al del 'when' de App.kt), agregarla a la lista 'pantallas' de los roles que la pueden ver (RolUsuario.kt) y un caso en el 'when'.
@Composable
fun AppDrawer(
    rol: RolUsuario,
    pantallaActual: String,
    onPantallaSeleccionada: (String) -> Unit,
    contenido: @Composable (abrirMenu: () -> Unit) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                // EXPLICAR: la Column con verticalScroll permite deslizar el menú si hay más ítems de los que caben
                // en la pantalla (por ejemplo con el teléfono girado o con el texto grande)
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    // El logo es un componente aparte (LogoCorpaliv) que se reutiliza en varias pantallas
                    LogoCorpaliv(
                        modifier = Modifier
                            .padding(16.dp)
                            .width(220.dp)
                    )

                    // Grupo 1: conocer CORPALIV (la parte pública: solo el colaborador)
                    ItemMenu(rol, Pantallas.QUIENES_SOMOS, Icons.Filled.Info, pantallaActual, onPantallaSeleccionada, drawerState, scope)
                    ItemMenu(rol, Pantallas.PROGRAMAS, Icons.Filled.Groups, pantallaActual, onPantallaSeleccionada, drawerState, scope)
                    ItemMenu(rol, Pantallas.PRODUCTOS, Icons.Filled.ShoppingCart, pantallaActual, onPantallaSeleccionada, drawerState, scope)
                    ItemMenu(rol, Pantallas.IMPACTO, Icons.Filled.Star, pantallaActual, onPantallaSeleccionada, drawerState, scope)

                    // EXPLICAR: cada línea separadora se dibuja solo si el rol ve el primer ítem de su grupo (así no quedan líneas sueltas)
                    if (rol.puedeVer(Pantallas.QUIENES_SOMOS)) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))
                    }

                    // Grupo 2: lo que es de la persona (solo el colaborador)
                    ItemMenu(rol, Pantallas.MIS_SOLICITUDES, Icons.Filled.CheckCircle, pantallaActual, onPantallaSeleccionada, drawerState, scope)
                    ItemMenu(rol, Pantallas.PERFIL, Icons.Filled.Person, pantallaActual, onPantallaSeleccionada, drawerState, scope)

                    if (rol.puedeVer(Pantallas.MIS_SOLICITUDES)) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))
                    }

                    // Grupo 3: el panel de solicitudes (solo el personal) y la cuenta (todos los roles)
                    ItemMenu(rol, Pantallas.PANEL, Icons.Filled.Dashboard, pantallaActual, onPantallaSeleccionada, drawerState, scope)
                    ItemMenu(rol, Pantallas.CONTENIDOS, Icons.Filled.Edit, pantallaActual, onPantallaSeleccionada, drawerState, scope)
                    ItemMenu(rol, Pantallas.USUARIOS, Icons.Filled.AccountCircle, pantallaActual, onPantallaSeleccionada, drawerState, scope)
                    ItemMenu(rol, Pantallas.MI_CUENTA, Icons.Filled.Lock, pantallaActual, onPantallaSeleccionada, drawerState, scope)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))

                    // Grupo 4: el engranaje va al final. Incluye accesibilidad y novedades
                    ItemMenu(rol, Pantallas.CONFIGURACION, Icons.Filled.Settings, pantallaActual, onPantallaSeleccionada, drawerState, scope)
                }
            }
        }
    ) {
        contenido {
            scope.launch {
                drawerState.open()
            }
        }
    }
}

// Un ítem del menú: ícono + texto. Al tocarlo cambia la pantalla y cierra el menú.
// EXPLICAR: si el rol no puede ver esa pantalla, el ítem simplemente no se dibuja (return).
@Composable
private fun ItemMenu(
    rol: RolUsuario,
    texto: String,
    icono: ImageVector,
    pantallaActual: String,
    onPantallaSeleccionada: (String) -> Unit,
    drawerState: DrawerState,
    scope: CoroutineScope
) {
    if (!rol.puedeVer(texto)) {
        return
    }
    NavigationDrawerItem(
        label = { Text(texto) },
        icon = { Icon(imageVector = icono, contentDescription = null) },
        selected = pantallaActual == texto,
        onClick = {
            onPantallaSeleccionada(texto)
            scope.launch {
                drawerState.close()
            }
        },
        modifier = Modifier.padding(horizontal = 12.dp)
    )
}
