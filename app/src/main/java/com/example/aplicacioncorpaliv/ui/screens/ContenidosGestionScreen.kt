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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplicacioncorpaliv.model.Categoria
import com.example.aplicacioncorpaliv.model.EstadoPublicacion
import com.example.aplicacioncorpaliv.viewmodel.ContenidosGestionViewModel
import com.example.aplicacioncorpaliv.viewmodel.FormularioContenido
import com.example.aplicacioncorpaliv.viewmodel.GestorViewModel
import com.example.aplicacioncorpaliv.viewmodel.TipoContenido

// PANTALLA "CONTENIDOS": el gestor y el administrador crean y editan los programas y productos que ve todo el público.
// EXPLICAR: App.kt solo abre esta pantalla si el rol la tiene en su lista, y aquí se revisa otra vez (puedeGestionarContenidos).
// El servidor además responde 403 si el rol no tiene permiso. Los cambios se ven en las pantallas Programas y Productos.
@Composable
fun ContenidosGestionScreen(
    modifier: Modifier = Modifier,
    gestorViewModel: GestorViewModel = viewModel(),
    viewModel: ContenidosGestionViewModel = viewModel()
) {
    val rol by gestorViewModel.rolActual.collectAsState()
    val programas by viewModel.programas.collectAsState()
    val productos by viewModel.productos.collectAsState()
    val categorias by viewModel.categorias.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val guardando by viewModel.guardando.collectAsState()
    val aviso by viewModel.aviso.collectAsState()
    val formulario by viewModel.formulario.collectAsState()

    // true = se está gestionando la lista de programas; false = la de productos
    var verProgramas by rememberSaveable { mutableStateOf(true) }

    if (rol?.puedeGestionarContenidos == true) {
        // Al abrir la pantalla se piden las listas al servidor
        LaunchedEffect(Unit) { viewModel.cargar(gestorViewModel.tokenActual()) }

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Text(
                text = "Gestión de contenidos",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Crea y edita lo que las personas ven en Programas y Productos.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))

            // Dos opciones para elegir qué lista se ve (igual que los filtros de la pantalla Productos)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = verProgramas,
                    onClick = { verProgramas = true },
                    label = { Text("Programas (${programas.size})") }
                )
                FilterChip(
                    selected = !verProgramas,
                    onClick = { verProgramas = false },
                    label = { Text("Productos (${productos.size})") }
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { if (verProgramas) viewModel.nuevoPrograma() else viewModel.nuevoProducto() }
                ) {
                    Text(if (verProgramas) "Nuevo programa" else "Nuevo producto")
                }
                OutlinedButton(
                    onClick = { viewModel.cargar(gestorViewModel.tokenActual()) },
                    enabled = !cargando
                ) {
                    Text(if (cargando) "Cargando..." else "Actualizar")
                }
            }

            // El aviso puede ser una confirmación ('Programa creado.') o el error que respondió el servidor
            aviso?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (verProgramas) {
                    if (programas.isEmpty()) {
                        item { Text("No hay programas para mostrar.") }
                    }
                    items(programas, key = { it.id }) { programa ->
                        TarjetaContenido(
                            titulo = programa.nombre,
                            estado = if (programa.estadoPublicacion == EstadoPublicacion.PUBLICADO) "Publicado" else "Borrador",
                            detalle = programa.resumen,
                            onEditar = { viewModel.editarPrograma(programa) }
                        )
                    }
                } else {
                    if (productos.isEmpty()) {
                        item { Text("No hay productos para mostrar.") }
                    }
                    items(productos, key = { it.id }) { producto ->
                        // EXPLICAR: el servidor guarda solo el número de la categoría; aquí se busca su nombre en la lista
                        val nombreCategoria = categorias.firstOrNull { it.id == producto.categoriaId }?.nombre ?: "Sin categoría"
                        val publicado = if (producto.publicado) "Publicado" else "Borrador"
                        val disponible = if (producto.disponible) "Disponible" else "No disponible"
                        TarjetaContenido(
                            titulo = producto.nombre,
                            estado = "$publicado · $disponible",
                            detalle = "$nombreCategoria · ${producto.precioReferencial ?: "Sin precio"}",
                            onEditar = { viewModel.editarProducto(producto) }
                        )
                    }
                }
            }
        }

        // Cuadro de crear o editar: solo existe mientras 'formulario' no sea null
        formulario?.let { actual ->
            DialogContenido(
                formulario = actual,
                categorias = categorias,
                guardando = guardando,
                onCambiar = { viewModel.cambiarFormulario(it) },
                onGuardar = { viewModel.guardar(gestorViewModel.tokenActual()) },
                onCancelar = { viewModel.cerrarFormulario() }
            )
        }
    }
}

// Una tarjeta de la lista: título, estado, un detalle corto y el botón Editar
@Composable
private fun TarjetaContenido(
    titulo: String,
    estado: String,
    detalle: String,
    onEditar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(estado, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            if (detalle.isNotBlank()) {
                Text(detalle, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onEditar) {
                Text("Editar")
            }
        }
    }
}

// ============================== CUADRO DE DIÁLOGO ==============================
// EXPLICAR: sirve para programas y para productos: según 'formulario.tipo' muestra unos campos u otros.
// No guarda nada por su cuenta: cada vez que se escribe avisa con onCambiar y el ViewModel guarda el formulario.
@Composable
private fun DialogContenido(
    formulario: FormularioContenido,
    categorias: List<Categoria>,
    guardando: Boolean,
    onCambiar: (FormularioContenido) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    val esPrograma = formulario.tipo == TipoContenido.PROGRAMA
    val accion = if (formulario.id == null) "Nuevo" else "Editar"

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("$accion ${if (esPrograma) "programa" else "producto"}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CampoContenido("Nombre", formulario.nombre, formulario.errores["nombre"]) {
                    onCambiar(formulario.copy(nombre = it))
                }
                if (esPrograma) {
                    CampoContenido("Resumen", formulario.resumen, formulario.errores["resumen"]) {
                        onCambiar(formulario.copy(resumen = it))
                    }
                    CampoContenido("Descripción (opcional)", formulario.descripcion, formulario.errores["descripcion"], 3) {
                        onCambiar(formulario.copy(descripcion = it))
                    }
                    CampoContenido("Categoría (opcional)", formulario.categoria, formulario.errores["categoria"]) {
                        onCambiar(formulario.copy(categoria = it))
                    }
                } else {
                    // La categoría de un producto se elige de la lista (una fila tocable por categoría, como en Cambiar estado)
                    Text("Categoría", style = MaterialTheme.typography.bodyMedium)
                    if (categorias.isEmpty()) {
                        Text("No hay categorías cargadas. Cierra este cuadro y toca Actualizar.")
                    }
                    Column(modifier = Modifier.selectableGroup()) {
                        categorias.forEach { categoria ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = formulario.categoriaId == categoria.id,
                                        onClick = { onCambiar(formulario.copy(categoriaId = categoria.id)) },
                                        role = Role.RadioButton
                                    )
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = formulario.categoriaId == categoria.id, onClick = null)
                                Text(categoria.nombre, modifier = Modifier.padding(start = 12.dp))
                            }
                        }
                    }
                    formulario.errores["categoria"]?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    CampoContenido("Descripción (opcional)", formulario.descripcion, formulario.errores["descripcion"], 3) {
                        onCambiar(formulario.copy(descripcion = it))
                    }
                    CampoContenido("Precio referencial (opcional)", formulario.precio, formulario.errores["precio"]) {
                        onCambiar(formulario.copy(precio = it))
                    }
                    CampoContenido("Modalidad de consulta (opcional)", formulario.modalidad, formulario.errores["modalidad"]) {
                        onCambiar(formulario.copy(modalidad = it))
                    }
                    FilaInterruptor("Disponible", formulario.disponible) {
                        onCambiar(formulario.copy(disponible = it))
                    }
                }
                CampoContenido("Dirección de la imagen (opcional)", formulario.imagenUrl, formulario.errores["imagenUrl"]) {
                    onCambiar(formulario.copy(imagenUrl = it))
                }
                FilaInterruptor("Publicado (visible en la app)", formulario.publicado) {
                    onCambiar(formulario.copy(publicado = it))
                }
                // Error que respondió el servidor al guardar (por ejemplo 403 o sin conexión). Lo escrito no se pierde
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

// Un campo de texto con su mensaje de error debajo (isError lo pinta en rojo)
@Composable
private fun CampoContenido(
    etiqueta: String,
    valor: String,
    error: String?,
    lineas: Int = 1,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(),
        minLines = lineas,
        isError = error != null,
        supportingText = { error?.let { Text(it) } }
    )
}

// Texto a la izquierda y un interruptor a la derecha
@Composable
private fun FilaInterruptor(texto: String, activo: Boolean, onCambio: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(texto)
        Switch(checked = activo, onCheckedChange = onCambio)
    }
}
