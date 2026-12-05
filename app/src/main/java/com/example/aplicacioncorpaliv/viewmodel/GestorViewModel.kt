package com.example.aplicacioncorpaliv.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacioncorpaliv.data.GestorRepository
import com.example.aplicacioncorpaliv.data.SesionDataStore
import com.example.aplicacioncorpaliv.data.SesionGuardada
import com.example.aplicacioncorpaliv.data.remote.mensajeDeError
import com.example.aplicacioncorpaliv.model.EstadoSolicitud
import com.example.aplicacioncorpaliv.model.LoginResponse
import com.example.aplicacioncorpaliv.model.ModoAcceso
import com.example.aplicacioncorpaliv.model.RolUsuario
import com.example.aplicacioncorpaliv.model.Solicitud
import com.example.aplicacioncorpaliv.model.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

// VIEWMODEL DE LA CUENTA Y DEL PANEL: maneja el inicio de sesión, el registro, la recuperación de la clave,
// el perfil y las acciones del panel de gestión.
// EXPLICAR: al iniciar sesión (o al registrarse) el servidor (ms-admin) entrega un TOKEN. El ViewModel lo guarda en una
// variable PRIVADA y lo envía en cada petición. 'gestorActual' es null mientras nadie ha iniciado sesión: la pantalla mira
// ese valor y muestra el acceso o la cuenta. 'rolActual' guarda el ROL (un objeto RolUsuario): la pantalla le pregunta qué
// puede hacer (polimorfismo) y muestra u oculta los botones. La sesión se guarda también en el teléfono (SesionDataStore):
// se mantiene al girar el teléfono Y al cerrar y volver a abrir la app. Solo se borra al cerrar sesión.
// AVANZADO: es AndroidViewModel porque necesita el contexto de la app para usar DataStore. @JvmOverloads crea también el constructor
// que recibe SOLO 'application' (el que usa viewModel() en la app); en los tests unitarios los demás parámetros se reemplazan por MockK.
class GestorViewModel @JvmOverloads constructor(
    application: Application,
    private val repositorio: GestorRepository = GestorRepository(),
    private val sesion: SesionDataStore = SesionDataStore(application)
) : AndroidViewModel(application) {

    // El token JWT. No es un StateFlow porque la pantalla no necesita verlo, solo se usa para llamar al servidor
    private var token: String? = null

    // EXPLICAR: el token no se muestra, pero las pantallas de gestión (Contenidos y Usuarios) lo necesitan para llamar al servidor
    fun tokenActual(): String? = token

    private val _gestorActual = MutableStateFlow<String?>(null)
    val gestorActual: StateFlow<String?> = _gestorActual.asStateFlow()

    // Rol de quien tiene la sesión (null mientras nadie inició sesión)
    private val _rolActual = MutableStateFlow<RolUsuario?>(null)
    val rolActual: StateFlow<RolUsuario?> = _rolActual.asStateFlow()

    private val _correoActual = MutableStateFlow<String?>(null)
    val correoActual: StateFlow<String?> = _correoActual.asStateFlow()

    // Cuál de las 3 formas de la pantalla de acceso se muestra: iniciar sesión, registrarse o recuperar la clave
    private val _modo = MutableStateFlow(ModoAcceso.LOGIN)
    val modo: StateFlow<ModoAcceso> = _modo.asStateFlow()

    // Error de la pantalla de acceso (en cualquiera de sus 3 formas)
    private val _errorLogin = MutableStateFlow<String?>(null)
    val errorLogin: StateFlow<String?> = _errorLogin.asStateFlow()

    // Mensaje positivo de la pantalla de acceso (por ejemplo 'Clave actualizada. Ya puedes iniciar sesión')
    private val _infoAcceso = MutableStateFlow<String?>(null)
    val infoAcceso: StateFlow<String?> = _infoAcceso.asStateFlow()

    // Recuperar la clave tiene 2 pasos: true cuando ya se pidió el código y falta escribirlo junto a la clave nueva
    private val _codigoSolicitado = MutableStateFlow(false)
    val codigoSolicitado: StateFlow<Boolean> = _codigoSolicitado.asStateFlow()

    // Solo en modo demostración: el servidor devuelve el código porque el proyecto no tiene servicio de correo
    private val _codigoDemo = MutableStateFlow<String?>(null)
    val codigoDemo: StateFlow<String?> = _codigoDemo.asStateFlow()

    // true mientras se espera la respuesta del servidor (la pantalla desactiva el botón y muestra una ruedita)
    private val _iniciando = MutableStateFlow(false)
    val iniciando: StateFlow<Boolean> = _iniciando.asStateFlow()

    // true mientras se guardan los cambios del perfil
    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    // Todas las solicitudes que entrega el servidor
    private val _solicitudes = MutableStateFlow<List<Solicitud>>(emptyList())
    val solicitudes: StateFlow<List<Solicitud>> = _solicitudes.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    // Mensaje corto sobre la última acción (por ejemplo 'Estado actualizado' o el error del servidor)
    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()

    // EXPLICAR: este bloque va DESPUÉS de todas las variables de arriba, porque al abrir la sesión se usan esas variables.
    // Al crearse el ViewModel (al abrir la app) se busca si quedó una sesión guardada. Si la hay, se abre sola
    // (sin volver a pedir el correo y la clave) y no se vuelve a guardar porque ya estaba guardada.
    init {
        viewModelScope.launch {
            val guardada = sesion.cargar() ?: return@launch
            abrirSesion(LoginResponse(guardada.token, guardada.nombre, guardada.correo, guardada.rol), guardar = false)
        }
    }

    // Cambia entre iniciar sesión, registrarse y recuperar la clave. Limpia los mensajes de la forma anterior
    fun cambiarModo(nuevo: ModoAcceso) {
        _modo.value = nuevo
        _errorLogin.value = null
        _infoAcceso.value = null
        _codigoSolicitado.value = false
        _codigoDemo.value = null
    }

    // Primero se validan los campos (igual que en el formulario) y luego se le pregunta al servidor
    fun iniciarSesion(correo: String, clave: String) {
        if (correo.isBlank() || clave.isBlank()) {
            _errorLogin.value = "Ingresa tu correo y tu clave"
            return
        }
        if (!correo.contains("@")) {
            _errorLogin.value = "Ingresa un correo válido"
            return
        }
        viewModelScope.launch {
            _iniciando.value = true
            _errorLogin.value = null
            try {
                abrirSesion(repositorio.iniciarSesion(correo, clave))
            } catch (e: HttpException) {
                // El servidor responde 401 cuando el correo o la clave no coinciden
                _errorLogin.value = if (e.code() == 401) "Correo o clave incorrectos" else mensajeDeError(e)
            } catch (e: Exception) {
                _errorLogin.value = mensajeDeError(e)
            }
            _iniciando.value = false
        }
    }

    // REGISTRO: una persona crea su propia cuenta. El servidor siempre la deja con el rol COLABORADOR
    // y devuelve la sesión iniciada, así que no hay que volver a escribir los datos para entrar.
    fun registrar(nombre: String, correo: String, clave: String, repetirClave: String) {
        val error = Validaciones.nombre(nombre)
            ?: Validaciones.correo(correo)
            ?: Validaciones.clave(clave)
            ?: Validaciones.confirmacionClave(clave, repetirClave)
        if (error != null) {
            _errorLogin.value = error
            return
        }
        viewModelScope.launch {
            _iniciando.value = true
            _errorLogin.value = null
            try {
                abrirSesion(repositorio.registrar(nombre, correo, clave))
            } catch (e: Exception) {
                // Si el correo ya existe, el servidor responde 400 con su mensaje y mensajeDeError lo muestra
                _errorLogin.value = mensajeDeError(e)
            }
            _iniciando.value = false
        }
    }

    // RECUPERAR CLAVE, paso 1: se pide el código al servidor
    fun solicitarCodigo(correo: String) {
        val error = Validaciones.correo(correo)
        if (error != null) {
            _errorLogin.value = error
            return
        }
        viewModelScope.launch {
            _iniciando.value = true
            _errorLogin.value = null
            try {
                val respuesta = repositorio.solicitarCodigo(correo)
                _infoAcceso.value = respuesta.mensaje
                _codigoDemo.value = respuesta.codigoDemo
                _codigoSolicitado.value = true
            } catch (e: Exception) {
                _errorLogin.value = mensajeDeError(e)
            }
            _iniciando.value = false
        }
    }

    // RECUPERAR CLAVE, paso 2: se envía el código y la clave nueva. Si sale bien, se vuelve al login
    fun restablecerClave(correo: String, codigo: String, nuevaClave: String, repetirClave: String) {
        val error = Validaciones.codigoRecuperacion(codigo)
            ?: Validaciones.clave(nuevaClave)
            ?: Validaciones.confirmacionClave(nuevaClave, repetirClave)
        if (error != null) {
            _errorLogin.value = error
            return
        }
        viewModelScope.launch {
            _iniciando.value = true
            _errorLogin.value = null
            try {
                val respuesta = repositorio.restablecerClave(correo, codigo, nuevaClave)
                cambiarModo(ModoAcceso.LOGIN)
                _infoAcceso.value = respuesta.mensaje
            } catch (e: Exception) {
                _errorLogin.value = mensajeDeError(e)
            }
            _iniciando.value = false
        }
    }

    // PERFIL: modifica el nombre y, si se escribe una clave nueva, también la clave (hay que escribir la actual)
    fun actualizarPerfil(nombre: String, claveActual: String, nuevaClave: String, repetirClave: String) {
        val tokenActual = token ?: return
        val error = errorDePerfil(nombre, claveActual, nuevaClave, repetirClave)
        if (error != null) {
            _aviso.value = error
            return
        }
        viewModelScope.launch {
            _guardando.value = true
            try {
                val respuesta = repositorio.actualizarPerfil(tokenActual, nombre, claveActual, nuevaClave)
                _gestorActual.value = respuesta.nombre
                _aviso.value = "Perfil actualizado."
            } catch (e: Exception) {
                // Si la clave actual está mal, el servidor responde 400 con su mensaje
                manejarError(e)
            }
            _guardando.value = false
        }
    }

    private fun errorDePerfil(nombre: String, claveActual: String, nuevaClave: String, repetirClave: String): String? {
        Validaciones.nombre(nombre)?.let { return it }
        // Si no se escribió clave nueva, solo se está cambiando el nombre
        if (nuevaClave.isBlank()) return null
        if (claveActual.isBlank()) return "Escribe tu clave actual para poder cambiarla"
        return Validaciones.clave(nuevaClave) ?: Validaciones.confirmacionClave(nuevaClave, repetirClave)
    }

    // Guarda la sesión que entregó el servidor (login o registro). Solo el personal carga las solicitudes:
    // un colaborador no tiene permiso y el servidor le respondería 403
    private fun abrirSesion(respuesta: LoginResponse, guardar: Boolean = true) {
        val rol = RolUsuario.desde(respuesta.rol)
        token = respuesta.token
        _gestorActual.value = respuesta.nombre
        _correoActual.value = respuesta.correo
        _rolActual.value = rol
        cambiarModo(ModoAcceso.LOGIN)
        if (guardar) {
            viewModelScope.launch {
                sesion.guardar(SesionGuardada(respuesta.token, respuesta.nombre, respuesta.correo, respuesta.rol))
            }
        }
        if (rol.puedeVerPanel) {
            cargar()
        }
    }

    fun cerrarSesion() {
        // Se borra también lo guardado en el teléfono, para que la app no vuelva a abrir esta sesión
        viewModelScope.launch {
            sesion.borrar()
        }
        token = null
        _gestorActual.value = null
        _correoActual.value = null
        _rolActual.value = null
        _errorLogin.value = null
        _infoAcceso.value = null
        _solicitudes.value = emptyList()
        _aviso.value = null
        _modo.value = ModoAcceso.LOGIN
        _codigoSolicitado.value = false
        _codigoDemo.value = null
    }

    // Pide al servidor la lista de solicitudes (GET /solicitudes con el token)
    fun cargar() {
        val tokenActual = token ?: return
        viewModelScope.launch {
            _cargando.value = true
            try {
                _solicitudes.value = repositorio.listar(tokenActual)
            } catch (e: Exception) {
                manejarError(e)
            }
            _cargando.value = false
        }
    }

    // Cambiar el estado de una solicitud (Update). viewModelScope.launch ejecuta la tarea sin congelar la pantalla
    // EXPLICAR: el servidor devuelve la solicitud ya actualizada y se reemplaza en la lista. Si el servidor la rechaza
    // (por ejemplo, una solicitud CONCRETADO ya no se puede modificar) se muestra su mensaje.
    fun cambiarEstado(solicitud: Solicitud, estado: String, observacion: String) {
        val tokenActual = token ?: return
        viewModelScope.launch {
            try {
                val actualizada = repositorio.cambiarEstado(tokenActual, solicitud.id, estado, observacion)
                _solicitudes.value = _solicitudes.value.map { if (it.id == actualizada.id) actualizada else it }
                _aviso.value = "Estado actualizado: ${EstadoSolicitud.texto(estado)}."
            } catch (e: Exception) {
                manejarError(e)
            }
        }
    }

    // Eliminar una solicitud (Delete)
    fun eliminar(solicitud: Solicitud) {
        val tokenActual = token ?: return
        viewModelScope.launch {
            try {
                repositorio.eliminar(tokenActual, solicitud.id)
                _solicitudes.value = _solicitudes.value.filter { it.id != solicitud.id }
                _aviso.value = "Solicitud eliminada."
            } catch (e: Exception) {
                manejarError(e)
            }
        }
    }

    // EXPLICAR: si el servidor responde 401, el token venció (dura 8 horas): se cierra la sesión para volver a ingresar.
    // Si responde 403, el token sirve pero el ROL no tiene permiso: se muestra el aviso y la sesión sigue abierta
    private fun manejarError(e: Exception) {
        if (e is HttpException && e.code() == 401) {
            cerrarSesion()
            _errorLogin.value = mensajeDeError(e)
        } else {
            _aviso.value = mensajeDeError(e)
        }
    }

    fun limpiarAviso() {
        _aviso.value = null
    }
}
