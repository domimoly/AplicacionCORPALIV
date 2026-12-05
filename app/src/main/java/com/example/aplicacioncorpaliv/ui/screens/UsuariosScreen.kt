package com.example.aplicacioncorpaliv.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplicacioncorpaliv.model.RolInfo
import com.example.aplicacioncorpaliv.model.RolUsuario
import com.example.aplicacioncorpaliv.viewmodel.FormularioUsuario
import com.example.aplicacioncorpaliv.viewmodel.GestorViewModel
import com.example.aplicacioncorpaliv.viewmodel.UsuariosViewModel

// PANTALLA "USUARIOS": solo el administrador. Antes esto solo se podía hacer desde Swagger.
// EXPLICAR: App.kt solo abre esta pantalla si el rol la tiene en su lista, y aquí se revisa otra vez (puedeAdministrarUsuarios).
// El servidor además responde 403 si el token no es de un ADMIN.
@Composable
fun UsuariosScreen(
    modifier: Modifier = Modifier,
    gestorViewModel: GestorViewModel = viewModel(),
    viewModel: UsuariosViewModel = viewModel()
) {
    val rol by gestorViewModel.rolActual.collectAsState()
    val correoPropio by gestorViewModel.correoActual.collectAsState()
    val usuarios by viewModel.usuarios.collectAsState()
    val roles by viewModel.roles.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val guardando by viewModel.guardando.collectAsState()
    val aviso by viewModel.aviso.collectAsState()
    val formulario by viewModel.formulario.collectAsState()

    if (rol?.puedeAdministrarUsuarios == true) {
        LaunchedEffect(Unit) { viewModel.cargar(gestorViewModel.tokenActual()) }

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Text(
                text = "Administrar usuarios",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Crea cuentas y cambia el rol o el estado de las que ya existen.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { viewModel.nuevoUsuario() }) {
                    Text("Nuevo usuario")
                }
                OutlinedButton(
                    onClick = { viewModel.cargar(gestorViewModel.tokenActual()) },
                    enabled = !cargando
                ) {
                    Text(if (cargando) "Cargando..." else "Actualizar")
                }
            }
            aviso?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(8.dp))

            Text("Usuarios: ${usuarios.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (usuarios.isEmpty()) {
                    item { Text("No hay usuarios para mostrar.") }
                }
                items(usuarios, key = { it.id }) { usuario ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(usuario.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(usuario.correo, style = MaterialTheme.typography.bodyMedium)
                            // EXPLICAR: RolUsuario.desde(...) convierte el texto del servidor en el objeto del rol, que sabe su título ("Gestor")
                            Text(
                                text = "${RolUsuario.desde(usuario.rol).titulo} · ${if (usuario.activo) "Activo" else "Inactivo"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { viewModel.editarUsuario(usuario, correoPropio) }) {
                                Text("Editar")
                            }
                        }
                    }
                }
            }
        }

        formulario?.let { actual ->
            DialogUsuario(
                formulario = actual,
                roles = roles,
                guardando = guardando,
                onCambiar = { viewModel.cambiarFormulario(it) },
                onGuardar = { viewModel.guardar(gestorViewModel.tokenActual()) },
                onCancelar = { viewModel.cerrarFormulario() }
            )
        }
    }
}

// ============================== CUADRO DE DIÁLOGO ==============================
@Composable
private fun DialogUsuario(
    formulario: FormularioUsuario,
    roles: List<RolInfo>,
    guardando: Boolean,
    onCambiar: (FormularioUsuario) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    val esNuevo = formulario.id == null

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (esNuevo) "Nuevo usuario" else "Editar usuario") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CampoUsuario("Nombre", formulario.nombre, formulario.errores["nombre"]) {
                    onCambiar(formulario.copy(nombre = it))
                }
                CampoUsuario("Correo", formulario.correo, formulario.errores["correo"], KeyboardType.Email) {
                    onCambiar(formulario.copy(correo = it))
                }
                // La clave se esconde con puntos. Al editar es opcional: vacía = se mantiene la que ya tiene
                CampoUsuario(
                    etiqueta = if (esNuevo) "Clave" else "Clave nueva (opcional)",
                    valor = formulario.clave,
                    error = formulario.errores["clave"],
                    teclado = KeyboardType.Password,
                    esClave = true
                ) {
                    onCambiar(formulario.copy(clave = it))
                }

                if (formulario.esCuentaPropia) {
                    // EXPLICAR: el administrador no puede cambiar su propio rol ni desactivarse (se quedaría sin acceso)
                    Text(
                        text = "Es tu cuenta: no puedes cambiar tu propio rol ni desactivarla.",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Text("Rol", style = MaterialTheme.typography.bodyMedium)
                    Column(modifier = Modifier.selectableGroup()) {
                        roles.forEach { rolInfo ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = formulario.rolId == rolInfo.id,
                                        onClick = { onCambiar(formulario.copy(rolId = rolInfo.id)) },
                                        role = Role.RadioButton
                                    )
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = formulario.rolId == rolInfo.id, onClick = null)
                                Text(
                                    text = RolUsuario.desde(rolInfo.nombre).titulo,
                                    modifier = Modifier.padding(start = 12.dp)
                                )
                            }
                        }
                    }
                    formulario.errores["rol"]?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cuenta activa")
                        Switch(
                            checked = formulario.activo,
                            onCheckedChange = { onCambiar(formulario.copy(activo = it)) }
                        )
                    }
                }

                formulario.errorServidor?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onGuardar, enabled = !guardando) {
                Text(if (guardando) "Guardando..." else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun CampoUsuario(
    etiqueta: String,
    valor: String,
    error: String?,
    teclado: KeyboardType = KeyboardType.Text,
    esClave: Boolean = false,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        isError = error != null,
        supportingText = { error?.let { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        visualTransformation = if (esClave) PasswordVisualTransformation() else VisualTransformation.None
    )
}
