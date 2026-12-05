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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplicacioncorpaliv.model.ModoAcceso
import com.example.aplicacioncorpaliv.model.ProductoItem
import com.example.aplicacioncorpaliv.model.RolUsuario
import com.example.aplicacioncorpaliv.model.Solicitud
import com.example.aplicacioncorpaliv.model.EstadoSolicitud
import com.example.aplicacioncorpaliv.model.TiposColaboracion
import com.example.aplicacioncorpaliv.ui.componentes.EtiquetaEstado
import com.example.aplicacioncorpaliv.viewmodel.GestorViewModel
import com.example.aplicacioncorpaliv.viewmodel.ProductosViewModel

// PANTALLAS DE LA CUENTA: antes era una sola pantalla para todos; ahora son 3 y App.kt muestra cada una según el ROL.
//  - AccesoScreen: sin sesión. Según 'modo' muestra el login, el registro o la recuperación de la clave.
//    Es la primera pantalla después de la bienvenida: sin iniciar sesión no se ve nada más de la app.
//  - PanelScreen: solo el personal (administrador, gestor, analista). El panel de solicitudes (PanelGestor).
//  - MiCuentaScreen: todos los roles. La cuenta con el perfil editable (PerfilCuenta).
// EXPLICAR: el login se hace contra ms-admin y las solicitudes se piden a ms-vinculacion con Retrofit.
// Estas son TODAS las solicitudes que están en el servidor (no solo las enviadas desde este teléfono).
// Las 3 comparten el MISMO GestorViewModel (viewModel() entrega el mismo mientras la app esté abierta).

// ============================== ACCESO (sin sesión) ==============================
@Composable
fun AccesoScreen(
    modifier: Modifier = Modifier,
    viewModel: GestorViewModel = viewModel()
) {
    val modo by viewModel.modo.collectAsState()
    val errorLogin by viewModel.errorLogin.collectAsState()
    val infoAcceso by viewModel.infoAcceso.collectAsState()
    val codigoSolicitado by viewModel.codigoSolicitado.collectAsState()
    val codigoDemo by viewModel.codigoDemo.collectAsState()
    val iniciando by viewModel.iniciando.collectAsState()

    when (modo) {
        ModoAcceso.LOGIN -> LoginGestor(
            modifier = modifier,
            error = errorLogin,
            info = infoAcceso,
            iniciando = iniciando,
            onIngresar = { correo, clave -> viewModel.iniciarSesion(correo, clave) },
            onCrearCuenta = { viewModel.cambiarModo(ModoAcceso.REGISTRO) },
            onOlvideClave = { viewModel.cambiarModo(ModoAcceso.RECUPERAR) }
        )
        ModoAcceso.REGISTRO -> RegistroCuenta(
            modifier = modifier,
            error = errorLogin,
            iniciando = iniciando,
            onRegistrar = { nombre, correo, clave, repetir -> viewModel.registrar(nombre, correo, clave, repetir) },
            onVolver = { viewModel.cambiarModo(ModoAcceso.LOGIN) }
        )
        ModoAcceso.RECUPERAR -> RecuperarClave(
            modifier = modifier,
            error = errorLogin,
            info = infoAcceso,
            codigoSolicitado = codigoSolicitado,
            codigoDemo = codigoDemo,
            iniciando = iniciando,
            onPedirCodigo = { correo -> viewModel.solicitarCodigo(correo) },
            onRestablecer = { correo, codigo, clave, repetir -> viewModel.restablecerClave(correo, codigo, clave, repetir) },
            onVolver = { viewModel.cambiarModo(ModoAcceso.LOGIN) }
        )
    }
}

// ============================== PANEL (solo el personal) ==============================
// EXPLICAR: App.kt solo abre esta pantalla si el rol la tiene en su lista. Aun así se revisa aquí otra vez
// (rol.puedeVerPanel) por seguridad: un colaborador nunca ve el panel, y el servidor además respondería 403.
@Composable
fun PanelScreen(
    modifier: Modifier = Modifier,
    onVerMiCuenta: () -> Unit,
    viewModel: GestorViewModel = viewModel(),
    productosViewModel: ProductosViewModel = viewModel()
) {
    val gestorActual by viewModel.gestorActual.collectAsState()
    val rolActual by viewModel.rolActual.collectAsState()
    // EXPLICAR: el servidor guarda solo el NÚMERO del producto; el catálogo se usa para mostrar su nombre en cada solicitud
    val productos by productosViewModel.productos.collectAsState()

    // Se copian a variables normales para poder preguntar si son null y luego usarlas sin problemas
    val nombreGestor = gestorActual
    val rol = rolActual

    if (nombreGestor != null && rol != null && rol.puedeVerPanel) {
        PanelGestor(
            modifier = modifier,
            nombreGestor = nombreGestor,
            rol = rol,
            viewModel = viewModel,
            productos = productos,
            onVerPerfil = {
                viewModel.limpiarAviso()
                onVerMiCuenta()
            },
            onCerrarSesion = { viewModel.cerrarSesion() }
        )
    }
}

// ============================== MI CUENTA (todos los roles) ==============================
@Composable
fun MiCuentaScreen(
    modifier: Modifier = Modifier,
    onVolverAlPanel: () -> Unit = {},
    viewModel: GestorViewModel = viewModel()
) {
    val gestorActual by viewModel.gestorActual.collectAsState()
    val rolActual by viewModel.rolActual.collectAsState()
    val correoActual by viewModel.correoActual.collectAsState()
    val guardando by viewModel.guardando.collectAsState()
    val aviso by viewModel.aviso.collectAsState()

    val nombreGestor = gestorActual
    val rol = rolActual

    // Lo que hace el botón 'Volver al panel' (solo existe para el personal)
    val volverAlPanel: () -> Unit = {
        viewModel.limpiarAviso()
        onVolverAlPanel()
    }

    if (nombreGestor != null && rol != null) {
        PerfilCuenta(
            modifier = modifier,
            nombre = nombreGestor,
            correo = correoActual.orEmpty(),
            rol = rol,
            aviso = aviso,
            guardando = guardando,
            onGuardar = { nombre, actual, nueva, repetir -> viewModel.actualizarPerfil(nombre, actual, nueva, repetir) },
            // Solo el personal tiene un panel al que volver
            onVolver = if (rol.puedeVerPanel) volverAlPanel else null,
            onCerrarSesion = { viewModel.cerrarSesion() }
        )
    }
}

// ============================== CAMPO DE CLAVE ==============================
// EXPLICAR: campo de texto reutilizable para claves (login, registro, recuperar y perfil). PasswordVisualTransformation
// dibuja puntos (•••) en vez de las letras. El ícono del ojo cambia 'mostrar' para poder ver la clave escrita
// (ayuda a quien se equivoca al teclear). La clave NO se guarda con rememberSaveable a propósito.
@Composable
private fun CampoClave(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    hayError: Boolean
) {
    var mostrar by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (mostrar) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { mostrar = !mostrar }) {
                Icon(
                    imageVector = if (mostrar) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (mostrar) "Ocultar clave" else "Mostrar clave"
                )
            }
        },
        isError = hayError
    )
}

// ============================== LOGIN ==============================
@Composable
private fun LoginGestor(
    modifier: Modifier,
    error: String?,
    info: String?,
    iniciando: Boolean,
    onIngresar: (String, String) -> Unit,
    onCrearCuenta: () -> Unit,
    onOlvideClave: () -> Unit
) {
    // remember: guarda lo que se escribe mientras la pantalla se redibuja. La clave NO se guarda con rememberSaveable a propósito
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Iniciar sesión",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Para el equipo de CORPALIV (administrador, gestor y analista) y para quienes crearon su cuenta de colaborador.",
            style = MaterialTheme.typography.bodyMedium
        )

        // Mensaje positivo (por ejemplo, después de cambiar la clave)
        if (info != null) {
            Text(
                text = info,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = error != null
        )

        CampoClave(
            valor = clave,
            onCambio = { clave = it },
            etiqueta = "Clave",
            hayError = error != null
        )

        // Mensaje de error del ViewModel (campos vacíos, correo inválido o datos incorrectos)
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = { onIngresar(correo, clave) },
            enabled = !iniciando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (iniciando) "Ingresando..." else "Ingresar")
        }

        // Las otras dos formas de la pantalla: registrarse y recuperar la clave
        OutlinedButton(
            onClick = onCrearCuenta,
            enabled = !iniciando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crear cuenta")
        }
        TextButton(
            onClick = onOlvideClave,
            enabled = !iniciando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("¿Olvidaste tu clave?")
        }

        // Ayuda solo para la demostración: son las cuentas de prueba (datos ficticios) que crea el backend al iniciar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Cuentas de demostración",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("Gestor: gestor@ejemplo.cl / Gestor2026")
                Text("Analista (solo lectura): analista@ejemplo.cl / Analista2026")
            }
        }
    }
}

// ============================== REGISTRO ==============================
// EXPLICAR: una persona crea su propia cuenta. No elige rol: el servidor siempre la crea como COLABORADOR.
// Las validaciones (nombre, correo, clave de 8 o más caracteres y que las dos claves coincidan) están en el ViewModel.
@Composable
private fun RegistroCuenta(
    modifier: Modifier,
    error: String?,
    iniciando: Boolean,
    onRegistrar: (String, String, String, String) -> Unit,
    onVolver: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Crea tu cuenta de colaborador. Con ella puedes iniciar sesión y modificar tu perfil.",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = error != null
        )
        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = error != null
        )
        CampoClave(valor = clave, onCambio = { clave = it }, etiqueta = "Clave (mínimo 8 caracteres)", hayError = error != null)
        CampoClave(valor = repetir, onCambio = { repetir = it }, etiqueta = "Repite la clave", hayError = error != null)

        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = { onRegistrar(nombre, correo, clave, repetir) },
            enabled = !iniciando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (iniciando) "Creando cuenta..." else "Crear cuenta")
        }
        TextButton(
            onClick = onVolver,
            enabled = !iniciando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ya tengo cuenta")
        }
    }
}

// ============================== RECUPERAR CLAVE ==============================
// EXPLICAR: tiene 2 pasos en la misma pantalla. Paso 1: se escribe el correo y el servidor genera un código de 6 dígitos
// (vence en 15 minutos). Paso 2: se escribe el código y la clave nueva. Como el proyecto no tiene servicio de correo,
// en modo demostración el servidor devuelve el código y se muestra aquí mismo; en un sistema real llegaría por correo.
@Composable
private fun RecuperarClave(
    modifier: Modifier,
    error: String?,
    info: String?,
    codigoSolicitado: Boolean,
    codigoDemo: String?,
    iniciando: Boolean,
    onPedirCodigo: (String) -> Unit,
    onRestablecer: (String, String, String, String) -> Unit,
    onVolver: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Recuperar clave",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (codigoSolicitado) {
                "Paso 2 de 2: escribe el código de 6 dígitos y tu clave nueva."
            } else {
                "Paso 1 de 2: escribe tu correo para recibir un código de recuperación."
            },
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = error != null
        )

        if (!codigoSolicitado) {
            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Button(
                onClick = { onPedirCodigo(correo) },
                enabled = !iniciando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (iniciando) "Pidiendo código..." else "Pedir código")
            }
        } else {
            if (info != null) {
                Text(info, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
            }
            // Solo en modo demostración: el servidor entrega el código porque no hay correo real
            if (codigoDemo != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Código de demostración", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = codigoDemo,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "En un sistema real este código llegaría por correo. Dura 15 minutos.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            OutlinedTextField(
                value = codigo,
                onValueChange = { if (it.length <= 6) codigo = it },
                label = { Text("Código de 6 dígitos") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = error != null
            )
            CampoClave(valor = clave, onCambio = { clave = it }, etiqueta = "Clave nueva (mínimo 8 caracteres)", hayError = error != null)
            CampoClave(valor = repetir, onCambio = { repetir = it }, etiqueta = "Repite la clave nueva", hayError = error != null)
            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Button(
                onClick = { onRestablecer(correo, codigo, clave, repetir) },
                enabled = !iniciando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (iniciando) "Cambiando clave..." else "Cambiar clave")
            }
        }

        TextButton(
            onClick = onVolver,
            enabled = !iniciando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver a iniciar sesión")
        }
    }
}

// ============================== MI CUENTA (PERFIL) ==============================
// EXPLICAR: la ven todos los roles. Muestra el rol y lo que puede hacer (rol.permisos(): cada rol responde distinto,
// eso es polimorfismo) y permite modificar el nombre y, si se quiere, la clave. Los cambios se guardan en el servidor
// (PUT /auth/perfil). 'onVolver' es null para el colaborador porque no tiene panel al que volver.
@Composable
private fun PerfilCuenta(
    modifier: Modifier,
    nombre: String,
    correo: String,
    rol: RolUsuario,
    aviso: String?,
    guardando: Boolean,
    onGuardar: (String, String, String, String) -> Unit,
    onVolver: (() -> Unit)?,
    onCerrarSesion: () -> Unit
) {
    // remember(nombre): si el nombre cambia (porque el servidor lo actualizó), el campo se actualiza con él
    var nombreEditado by remember(nombre) { mutableStateOf(nombre) }
    var claveActual by remember { mutableStateOf("") }
    var claveNueva by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Mi cuenta",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(rol.mensajeDeBienvenida(nombre), style = MaterialTheme.typography.bodyMedium)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Correo: $correo")
                Text("Rol: ${rol.titulo}", fontWeight = FontWeight.SemiBold)
                Text("Con este rol puedes:", style = MaterialTheme.typography.bodyMedium)
                rol.permisos().forEach { permiso ->
                    Text("• $permiso", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Text(
            text = "Modificar mis datos",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        OutlinedTextField(
            value = nombreEditado,
            onValueChange = { nombreEditado = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Text(
            text = "Cambiar la clave (opcional)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        CampoClave(valor = claveActual, onCambio = { claveActual = it }, etiqueta = "Clave actual", hayError = false)
        CampoClave(valor = claveNueva, onCambio = { claveNueva = it }, etiqueta = "Clave nueva (mínimo 8 caracteres)", hayError = false)
        CampoClave(valor = repetir, onCambio = { repetir = it }, etiqueta = "Repite la clave nueva", hayError = false)

        // Confirmación ('Perfil actualizado.') o error (por ejemplo, 'La clave actual no es correcta')
        if (aviso != null) {
            Text(aviso, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
        }

        Button(
            onClick = { onGuardar(nombreEditado, claveActual, claveNueva, repetir) },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (guardando) "Guardando..." else "Guardar cambios")
        }
        if (onVolver != null) {
            OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                Text("Volver al panel")
            }
        }
        OutlinedButton(onClick = onCerrarSesion, modifier = Modifier.fillMaxWidth()) {
            Text("Cerrar sesión")
        }
    }
}

// ============================== PANEL ==============================
@Composable
private fun PanelGestor(
    modifier: Modifier,
    nombreGestor: String,
    rol: RolUsuario,
    viewModel: GestorViewModel,
    productos: List<ProductoItem>,
    onVerPerfil: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val solicitudes by viewModel.solicitudes.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val mensaje by viewModel.aviso.collectAsState()

    // Al abrir el panel se piden las solicitudes al servidor
    LaunchedEffect(Unit) { viewModel.cargar() }

    // Solicitud que se está editando. Si es null, el cuadro de diálogo está cerrado
    var solicitudEditando by remember { mutableStateOf<Solicitud?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Panel de gestión",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Sesión iniciada: $nombreGestor · Rol: ${rol.titulo}",
            style = MaterialTheme.typography.bodyMedium
        )
        // EXPLICAR: cada rol responde con su propio mensaje (polimorfismo): la pantalla no pregunta qué rol es
        Text(
            text = rol.mensajeDeBienvenida(nombreGestor),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onVerPerfil,
                modifier = Modifier.weight(1f)
            ) {
                Text("Mi perfil")
            }
            OutlinedButton(
                onClick = onCerrarSesion,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cerrar sesión")
            }
        }

        Spacer(Modifier.height(16.dp))
        // count { condición } cuenta cuántas solicitudes cumplen la condición (aquí, las que siguen en estado RECIBIDA)
        val porAtender = solicitudes.count { it.estado == EstadoSolicitud.RECIBIDA }
        Text(
            text = "Solicitudes: ${solicitudes.size} (por atender: $porAtender)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        // El aviso puede ser una confirmación ('Estado actualizado') o el error que respondió el servidor
        mensaje?.let {
            Spacer(Modifier.height(4.dp))
            Text(it, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { viewModel.cargar() }, enabled = !cargando) {
            Text(if (cargando) "Cargando..." else "Actualizar lista")
        }
        Spacer(Modifier.height(8.dp))

        if (solicitudes.isEmpty()) {
            Text("No hay solicitudes para mostrar. Cuando alguien envíe el formulario Colaborar, aparecerá aquí.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // key = { it.id } ayuda a Compose a reconocer cada solicitud aunque cambie el orden o el contenido de la lista
                items(solicitudes, key = { it.id }) { solicitud ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = solicitud.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                EtiquetaEstado(estado = solicitud.estado)
                            }
                            Spacer(Modifier.height(4.dp))
                            // El monto solo existe en las donaciones; el tipo se muestra con su nombre (no con el código)
                            val tipoTexto = TiposColaboracion.nombre(solicitud.tipo)
                            val monto = solicitud.monto ?: 0
                            Text(if (monto > 0) "$tipoTexto - $monto CLP" else tipoTexto)
                            // Solo las solicitudes de 'Compra de productos' traen un producto: se busca su nombre en el catálogo
                            solicitud.productoId?.let { idProducto ->
                                val nombreProducto = productos.firstOrNull { it.id == idProducto }?.nombre ?: "N.º $idProducto"
                                Text("Producto: $nombreProducto")
                            }
                            // El gestor necesita el medio de contacto para poder responder, y el código para identificar la solicitud
                            // La organización solo existe en las alianzas empresariales
                            if (!solicitud.organizacion.isNullOrBlank()) {
                                Text("Organización: ${solicitud.organizacion}")
                            }
                            Text("Contacto: ${solicitud.medioContacto}")
                            Text("Código: ${solicitud.codigoSeguimiento}")
                            if (solicitud.prioritario) {
                                Text(
                                    text = "Contacto prioritario",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            if (!solicitud.mensaje.isNullOrBlank()) {
                                Text(solicitud.mensaje)
                            }
                            Spacer(Modifier.height(4.dp))
                            // El servidor entrega la fecha como '2026-11-19T10:15:30': se muestran solo los primeros 10 caracteres (el día)
                            Text(
                                text = "Enviada el " + (solicitud.fechaCreacion?.take(10) ?: "-"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!solicitud.observacion.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Observación: ${solicitud.observacion}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            // EXPLICAR: los botones dependen del ROL (polimorfismo): el analista no ve ninguno (solo lectura).
                            // Aunque se mostraran, el servidor respondería 403: la seguridad real está en el backend.
                            if (rol.puedeEliminar || rol.puedeCambiarEstado) {
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                ) {
                                    if (rol.puedeEliminar) {
                                        OutlinedButton(
                                            onClick = { viewModel.eliminar(solicitud) }
                                        ) {
                                            Text("Eliminar")
                                        }
                                    }
                                    if (rol.puedeCambiarEstado) {
                                        // Al tocar este botón se guarda la solicitud en 'solicitudEditando' y se abre el cuadro de diálogo
                                        Button(onClick = { solicitudEditando = solicitud }) {
                                            Text("Cambiar estado")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ?.let { } ejecuta el bloque SOLO si solicitudEditando no es null, o sea, solo cuando hay un diálogo abierto
    solicitudEditando?.let { solicitud ->
        DialogCambiarEstado(
            solicitud = solicitud,
            onGuardar = { estado, observacion ->
                viewModel.cambiarEstado(solicitud, estado, observacion)
                solicitudEditando = null
            },
            onCancelar = { solicitudEditando = null }
        )
    }
}

// ============================== CUADRO DE DIÁLOGO ==============================
// EXPLICAR: ventana emergente (AlertDialog) para elegir el nuevo estado y, si se quiere, escribir un mensaje para la persona.
// Guarda lo elegido en variables propias y solo avisa a la pantalla cuando se toca 'Guardar' (onGuardar).
@Composable
private fun DialogCambiarEstado(
    solicitud: Solicitud,
    onGuardar: (String, String) -> Unit,
    onCancelar: () -> Unit
) {
    // remember(solicitud.id): si se abre el diálogo para otra solicitud, estas variables vuelven a empezar con sus datos
    var estadoElegido by remember(solicitud.id) { mutableStateOf(solicitud.estado) }
    var observacion by remember(solicitud.id) { mutableStateOf(solicitud.observacion.orEmpty()) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Cambiar estado") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Solicitud de ${solicitud.nombre}")
                // Mismo patrón de opciones del tamaño de texto en Configuración: una fila tocable por cada opción
                Column(modifier = Modifier.selectableGroup()) {
                    EstadoSolicitud.todos.forEach { estado ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = estadoElegido == estado,
                                    onClick = { estadoElegido = estado },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = estadoElegido == estado,
                                onClick = null
                            )
                            Text(
                                text = EstadoSolicitud.texto(estado),
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = observacion,
                    // Se limita a 120 caracteres para que el mensaje sea corto y fácil de leer
                    onValueChange = { if (it.length <= 120) observacion = it },
                    label = { Text("Mensaje para la persona (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    supportingText = { Text("${observacion.length}/120") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(estadoElegido, observacion) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar")
            }
        }
    )
}
