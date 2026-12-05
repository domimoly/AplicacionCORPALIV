package com.example.aplicacioncorpaliv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacioncorpaliv.data.UsuariosRepository
import com.example.aplicacioncorpaliv.data.remote.mensajeDeError
import com.example.aplicacioncorpaliv.model.RolInfo
import com.example.aplicacioncorpaliv.model.RolUsuario
import com.example.aplicacioncorpaliv.model.UsuarioAdmin
import com.example.aplicacioncorpaliv.model.UsuarioRequest
import com.example.aplicacioncorpaliv.model.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Lo que el administrador está escribiendo en el cuadro de crear o editar un usuario.
// EXPLICAR: 'id' null = usuario nuevo. 'esCuentaPropia' = es la cuenta del administrador que tiene la sesión abierta:
// en ese caso no se le deja cambiar su propio rol ni desactivarse (así nadie se queda sin acceso por error).
data class FormularioUsuario(
    val id: Int? = null,
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val rolId: Int? = null,
    val activo: Boolean = true,
    val esCuentaPropia: Boolean = false,
    val errores: Map<String, String> = emptyMap(),
    val errorServidor: String? = null
)

// VIEWMODEL DE LA ADMINISTRACIÓN DE USUARIOS: el administrador ve todos los usuarios, crea nuevos y cambia el nombre,
// el correo, el rol, el estado (activo o no) y, si quiere, la clave de los que ya existen.
// EXPLICAR: igual que ContenidosGestionViewModel: se valida antes de enviar y, si el servidor responde con error,
// el mensaje se muestra dentro del cuadro sin perder lo escrito. El token lo entrega la pantalla.
class UsuariosViewModel(
    private val repositorio: UsuariosRepository = UsuariosRepository()
) : ViewModel() {

    private val _usuarios = MutableStateFlow<List<UsuarioAdmin>>(emptyList())
    val usuarios: StateFlow<List<UsuarioAdmin>> = _usuarios.asStateFlow()

    private val _roles = MutableStateFlow<List<RolInfo>>(emptyList())
    val roles: StateFlow<List<RolInfo>> = _roles.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()

    // El cuadro de crear o editar. null = está cerrado
    private val _formulario = MutableStateFlow<FormularioUsuario?>(null)
    val formulario: StateFlow<FormularioUsuario?> = _formulario.asStateFlow()

    fun cargar(token: String?) {
        if (token == null) return
        viewModelScope.launch {
            _cargando.value = true
            cargarListas(token)
            _cargando.value = false
        }
    }

    private suspend fun cargarListas(token: String) {
        try {
            _usuarios.value = repositorio.listarUsuarios(token)
            _roles.value = repositorio.listarRoles(token)
        } catch (e: Exception) {
            _aviso.value = mensajeDeError(e)
        }
    }

    fun nuevoUsuario() {
        // Se deja elegido COLABORADOR (el rol de menos permisos) para no dar permisos de más por error
        _formulario.value = FormularioUsuario(
            rolId = _roles.value.firstOrNull { it.nombre == RolUsuario.Colaborador.nombre }?.id
        )
    }

    // 'correoPropio' es el correo de quien tiene la sesión abierta: sirve para detectar si se está editando su propia cuenta
    fun editarUsuario(usuario: UsuarioAdmin, correoPropio: String?) {
        _formulario.value = FormularioUsuario(
            id = usuario.id,
            nombre = usuario.nombre,
            correo = usuario.correo,
            rolId = _roles.value.firstOrNull { it.nombre == usuario.rol }?.id,
            activo = usuario.activo,
            esCuentaPropia = usuario.correo.equals(correoPropio, ignoreCase = true)
        )
    }

    fun cambiarFormulario(nuevo: FormularioUsuario) {
        _formulario.value = nuevo.copy(errores = emptyMap(), errorServidor = null)
    }

    fun cerrarFormulario() {
        _formulario.value = null
    }

    fun limpiarAviso() {
        _aviso.value = null
    }

    // 1) se validan los campos; 2) se envía (crear o modificar); 3) si sale bien se cierra el cuadro y se recarga la lista;
    // 4) si el servidor responde con error (por ejemplo "Ya existe un usuario con ese correo") se muestra dentro del cuadro
    fun guardar(token: String?) {
        val form = _formulario.value ?: return
        if (token == null) return
        val errores = validar(form)
        if (errores.isNotEmpty()) {
            _formulario.value = form.copy(errores = errores, errorServidor = null)
            return
        }
        viewModelScope.launch {
            _guardando.value = true
            try {
                val datos = UsuarioRequest(
                    nombre = form.nombre.trim(),
                    correo = form.correo.trim().lowercase(),
                    // Al editar, una clave vacía significa "dejar la que ya tiene" (se envía null)
                    clave = form.clave.ifBlank { null },
                    rolId = form.rolId!!,
                    activo = form.activo
                )
                repositorio.guardarUsuario(token, form.id, datos)
                _formulario.value = null
                _aviso.value = if (form.id == null) "Usuario creado." else "Usuario modificado."
                cargarListas(token)
            } catch (e: Exception) {
                _formulario.value = form.copy(errorServidor = mensajeDeError(e))
            }
            _guardando.value = false
        }
    }

    private fun validar(f: FormularioUsuario): Map<String, String> = buildMap {
        Validaciones.nombre(f.nombre)?.let { put("nombre", it) }
        Validaciones.correo(f.correo)?.let { put("correo", it) }
        // La clave es obligatoria al crear. Al editar solo se revisa si se escribió una nueva
        if (f.id == null || f.clave.isNotBlank()) {
            Validaciones.clave(f.clave)?.let { put("clave", it) }
        }
        if (f.rolId == null) put("rol", "Elige un rol")
    }
}
