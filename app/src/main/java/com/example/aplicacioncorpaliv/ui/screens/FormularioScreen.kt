package com.example.aplicacioncorpaliv.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.aplicacioncorpaliv.model.TiposColaboracion
import com.example.aplicacioncorpaliv.ui.componentes.BotonEscuchar
import com.example.aplicacioncorpaliv.ui.componentes.ModalidadesColaboracion
import com.example.aplicacioncorpaliv.ui.componentes.TarjetaFeriados
import com.example.aplicacioncorpaliv.viewmodel.FormularioViewModel
import com.example.aplicacioncorpaliv.viewmodel.ProductosViewModel

import kotlinx.coroutines.delay

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Formulario de colaboración | los datos y las validaciones están en FormularioViewModel
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioScreen(
    modifier: Modifier = Modifier,
    onVerMisSolicitudes: () -> Unit = {},
    viewModel: FormularioViewModel = viewModel(),
    productosViewModel: ProductosViewModel = viewModel()
) {
    // collectAsState | Sirva para cada vez que el ViewModel cambia un dato, la pantalla se vuelve a dibujar sola
    val formulario by
    viewModel.formulario.collectAsState()

    val errores by
    viewModel.errores.collectAsState()

    val guardadoCorrectamente by
    viewModel.guardadoCorrectamente.collectAsState()

    // Código de seguimiento de la solicitud recién enviada (null = no hay nada que mostrar)
    val codigoGenerado by viewModel.codigoGenerado.collectAsState()

    var mostrarDatePicker by
    remember {
        mutableStateOf(false)
    }
    // EXPLICAR: 'enviando' viene del ViewModel y es true mientras se espera la respuesta del servidor. 'errorEnvio' trae el mensaje si falló
    val cargando by viewModel.enviando.collectAsState()
    val errorEnvio by viewModel.errorEnvio.collectAsState()

    // EXPLICAR: la lista de productos para 'Compra de productos' sale del mismo ViewModel de la pantalla Productos (ms-catalogo)
    val productos by productosViewModel.productos.collectAsState()

    // =====================================================================================================
    // DICTADO POR VOZ (hablar en vez de escribir el mensaje)
    // CÓMO FUNCIONA: es igual que la cámara. La app NO reconoce la voz por sí misma: le pide a Android que abra
    // su pantalla de 'Habla ahora' (el reconocedor de voz de Google). Cuando la persona termina de hablar,
    // esa pantalla se cierra y devuelve el texto. Por eso NO hace falta pedir el permiso del micrófono.
    //  1) rememberLauncherForActivityResult prepara el 'lanzador' y dice QUÉ hacer cuando vuelve el resultado.
    //  2) El resultado trae una lista de posibles frases (EXTRA_RESULTS); la primera es la más probable.
    //  3) Esa frase se agrega al mensaje con viewModel.actualizarDescripcion (el mismo método del teclado).
    // =====================================================================================================
    val contexto = LocalContext.current
    val lanzadorVoz = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        // RESULT_OK = la persona habló y el reconocedor devolvió algo (si canceló, no se hace nada)
        if (resultado.resultCode == Activity.RESULT_OK) {
            val frases = resultado.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val dictado = frases?.firstOrNull()
            if (!dictado.isNullOrBlank()) {
                // Si ya había texto, lo dictado se agrega al final; si no, queda como mensaje
                val actual = formulario.descripcion
                viewModel.actualizarDescripcion(
                    if (actual.isBlank()) dictado else "$actual $dictado"
                )
            }
        }
    }

    // EXPLICAR: la lista de tipos vive en model/TipoColaboracion.kt (es la misma que usará el servidor más adelante)
    val tipos = TiposColaboracion.todos
    var categoriaExpandida by remember { mutableStateOf(false) }
    var productoExpandido by remember { mutableStateOf(false) }

    // Al abrir la pantalla se rellenan nombre y contacto con lo que la persona guardó en 'Perfil'
    LaunchedEffect(Unit) {
        viewModel.precargarDesdePerfil()
    }

    LaunchedEffect(guardadoCorrectamente) {
        if (guardadoCorrectamente) {
            delay(2000)
            viewModel.ocultarMensajeGuardado()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Quiero colaborar",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(
            modifier = Modifier.height(10.dp)
        )
        // Datos de una API EXTERNA (Nager.Date). Es independiente del formulario y de los microservicios
        TarjetaFeriados()
        Spacer(modifier = Modifier.height(10.dp))
        // Campo de texto. isError lo pinta en rojo, supportingText muestra el mensaje y trailingIcon el ícono de error (vienen del ViewModel).
        // AnimatedVisibility hace que el ícono aparezca y desaparezca con fundido
        OutlinedTextField(
            value = formulario.nombre,
            onValueChange = { viewModel.actualizarNombre(it) },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = errores.nombre != null,
            trailingIcon = {
                AnimatedVisibility(visible = errores.nombre != null) {
                    Icon(
                        imageVector = Icons.Filled.Error,
                        contentDescription = "Error"
                    )
                }
            },
            supportingText = { errores.nombre?.let { Text(it) } }
        )
        // EXPLICAR: este campo acepta un correo O un teléfono (la regla está en Validaciones.medioContacto)
        OutlinedTextField(
            value = formulario.medioContacto,
            onValueChange = { viewModel.actualizarMedioContacto(it) },
            label = { Text("Correo o teléfono de contacto") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = errores.medioContacto != null,
            trailingIcon = {
                AnimatedVisibility(visible = errores.medioContacto != null) {
                    Icon(
                        imageVector = Icons.Filled.Error,
                        contentDescription = "Error"
                    )
                }
            },
            supportingText = { errores.medioContacto?.let { Text(it) } }
        )
        OutlinedTextField(
            value = formulario.descripcion,
            onValueChange = { viewModel.actualizarDescripcion(it) },
            label = { Text("Mensaje") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            isError = errores.descripcion != null,
            trailingIcon = {
                AnimatedVisibility(visible = errores.descripcion != null) {
                    Icon(
                        imageVector = Icons.Filled.Error,
                        contentDescription = "Error"
                    )
                }
            },
            supportingText = { errores.descripcion?.let { Text(it) } }
        )

        // Botones del mensaje: 'Dictar' (hablar para escribir) y 'Escuchar' (leer en voz alta lo escrito)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    // Intent = 'pedido' a Android. Aquí: reconocer voz, con idioma español de Chile
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                        )
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-CL")
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla ahora para dictar tu mensaje")
                    }
                    // Si el teléfono no tiene reconocedor de voz instalado, launch lanza una excepción: se avisa con un mensaje
                    try {
                        lanzadorVoz.launch(intent)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(
                            contexto,
                            "Tu teléfono no tiene dictado por voz disponible",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Dictar")
            }

            // Solo se muestra si ya hay un mensaje escrito (o dictado) y 'Leer en voz alta' está activado
            if (formulario.descripcion.isNotBlank()) {
                BotonEscuchar(
                    texto = formulario.descripcion,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Explica cada modalidad y a qué ayuda el aporte (tarjeta que se despliega al tocarla)
        ModalidadesColaboracion()

        // Lista desplegable para elegir el tipo de colaboración
        ExposedDropdownMenuBox(
            expanded = categoriaExpandida,
            onExpandedChange = { categoriaExpandida = !categoriaExpandida })
        {
            OutlinedTextField(
                value = TiposColaboracion.nombre(formulario.categoria),
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipo de colaboración") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoriaExpandida) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                isError = errores.categoria != null
            )

            ExposedDropdownMenu(
                expanded = categoriaExpandida,
                onDismissRequest = { categoriaExpandida = false })
            {
                tipos.forEach { tipo ->
                    DropdownMenuItem(
                        text = { Text(tipo.nombre) },
                        onClick = {
                            // Se guarda el CÓDIGO (por ejemplo DONACION), no el nombre que se ve en pantalla
                            viewModel.actualizarCategoria(tipo.codigo)
                            categoriaExpandida = false
                        })
                }
            }
        }

        if (errores.categoria != null) {
            Row(
                modifier = Modifier.padding(start = 0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Error,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = errores.categoria!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        // EXPLICAR: igual que el monto, esta lista solo aparece cuando el tipo es 'Compra de productos'.
        // La persona elige un producto o servicio del catálogo y se guarda su número (productoId), no su nombre.
        AnimatedVisibility(visible = formulario.categoria == TiposColaboracion.COMPRA) {
            ExposedDropdownMenuBox(
                expanded = productoExpandido,
                onExpandedChange = { productoExpandido = !productoExpandido })
            {
                OutlinedTextField(
                    value = productos.firstOrNull { it.id == formulario.productoId }?.nombre ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Producto o servicio") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productoExpandido) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    isError = errores.producto != null,
                    // Muestra el error si lo hay; si no, avisa mientras el catálogo todavía se está cargando
                    supportingText = {
                        val aviso = errores.producto ?: if (productos.isEmpty()) "Cargando productos..." else null
                        aviso?.let { Text(it) }
                    }
                )

                ExposedDropdownMenu(
                    expanded = productoExpandido,
                    onDismissRequest = { productoExpandido = false })
                {
                    productos.forEach { producto ->
                        DropdownMenuItem(
                            text = { Text(producto.nombre + " - " + producto.precio) },
                            onClick = {
                                viewModel.actualizarProducto(producto.id)
                                productoExpandido = false
                            })
                    }
                }
            }
        }

        // EXPLICAR: la organización solo se pide cuando el tipo es Alianza empresarial. En los demás tipos el campo ni aparece
        AnimatedVisibility(visible = formulario.categoria == TiposColaboracion.ALIANZA_RSE) {
            OutlinedTextField(
                value = formulario.organizacion,
                onValueChange = { viewModel.actualizarOrganizacion(it) },
                label = { Text("Organización o empresa") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = errores.organizacion != null,
                trailingIcon = {
                    AnimatedVisibility(visible = errores.organizacion != null) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "Error"
                        )
                    }
                },
                supportingText = {
                    if (errores.organizacion != null) {
                        Text(errores.organizacion!!)
                    } else {
                        Text("Nombre de la empresa que se suma a la alianza")
                    }
                }
            )
        }

        // EXPLICAR: el monto solo se pide cuando el tipo es Donación. En los demás tipos el campo ni aparece
        AnimatedVisibility(visible = formulario.categoria == TiposColaboracion.DONACION) {
            OutlinedTextField(
                value = formulario.cantidad,
                onValueChange = { viewModel.actualizarCantidad(it) },
                label = { Text("Monto de aporte (CLP)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = errores.cantidad != null,
                trailingIcon = {
                    AnimatedVisibility(visible = errores.cantidad != null) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "Error"
                        )
                    }
                },
                supportingText = {
                    if (errores.cantidad != null) {
                        Text(errores.cantidad!!)
                    } else {
                        Text("Desde 1.000 hasta 10.000.000")
                    }
                }
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = formulario.aceptaTerminos,
                onCheckedChange = { viewModel.actualizarAceptaTerminos(it) })
            Text(
                text = "Acepto la política de privacidad y que CORPALIV me contacte"
            )
        }

        if (errores.aceptaTerminos != null) {
            Row(
                modifier = Modifier.padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Error,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = errores.aceptaTerminos!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Contacto prioritario")
            Switch(
                checked = formulario.activo,
                onCheckedChange = { viewModel.actualizarActivo(it) }
            )
        }

        val fechaTexto = formulario.fecha?.let {
            SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.getDefault()
            ).format(Date(it))
        } ?: "Seleccionar fecha"

        // EXPLICAR: un SOLO campo para la fecha. Se muestra la fecha elegida (o 'Seleccionar fecha') y al tocarlo se abre el calendario.
        // AVANZADO: enabled = false hace que el toque lo reciba el 'clickable' de afuera; los colores se fuerzan para que no se vea gris.
        OutlinedTextField(
            value = fechaTexto,
            onValueChange = {},
            enabled = false,
            label = { Text("Fecha preferida de contacto (opcional)") },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Filled.DateRange,
                    contentDescription = "Abrir calendario"
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { mostrarDatePicker = true }
        )

        // ANIMACIÓN: el mensaje de éxito aparece y desaparece con fundido
        AnimatedVisibility(
            visible = guardadoCorrectamente,
            enter = fadeIn() +
                    expandVertically(),
            exit = fadeOut() +
                    shrinkVertically()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Guardado correctamente",
                    tint = Color(0xFF2E7D32)
                )
                Text(
                    text = "¡Registro guardado correctamente!",
                    color = Color(0xFF2E7D32),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        // TARJETA CON EL CÓDIGO DE SEGUIMIENTO: aparece al enviar y se queda hasta que la persona la cierre.
        // EXPLICAR: SelectionContainer permite mantener presionado el código para copiarlo.
        codigoGenerado?.let { codigo ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tu código de seguimiento",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    SelectionContainer {
                        Text(
                            text = codigo,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text("Anótalo: con este código puedes consultar el estado de tu solicitud en 'Mis solicitudes'.")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            viewModel.cerrarCodigo()
                            onVerMisSolicitudes()
                        }) {
                            Text("Ver mis solicitudes")
                        }
                        TextButton(onClick = { viewModel.cerrarCodigo() }) {
                            Text("Cerrar")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Si el servidor no respondió o rechazó los datos, se muestra el motivo en rojo
        errorEnvio?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Botón guardar: llama a viewModel.guardar(), que envía la solicitud al servidor y muestra 'Enviando...' mientras espera
        Button(
            onClick = { viewModel.guardar() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando
        ) {
            if (cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enviando...")
            } else {
                Text("Guardar")
            }
        }

        if (mostrarDatePicker) {
            // Calendario para elegir la fecha
            val datePickerState =
                rememberDatePickerState(initialSelectedDateMillis = formulario.fecha)
            DatePickerDialog(
                onDismissRequest = { mostrarDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.actualizarFecha(datePickerState.selectedDateMillis)
                        mostrarDatePicker = false
                    })
                    {
                        Text("Aceptar")
                    }
                },

                dismissButton = {
                    TextButton(onClick = { mostrarDatePicker = false }) {
                        Text("Cancelar")
                    }
                }) {
                DatePicker(
                    state = datePickerState
                )
            }
        }
    }
}