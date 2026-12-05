package com.example.aplicacioncorpaliv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacioncorpaliv.data.ContenidosAdminRepository
import com.example.aplicacioncorpaliv.data.remote.mensajeDeError
import com.example.aplicacioncorpaliv.model.Categoria
import com.example.aplicacioncorpaliv.model.EstadoPublicacion
import com.example.aplicacioncorpaliv.model.ProductoAdmin
import com.example.aplicacioncorpaliv.model.ProductoRequest
import com.example.aplicacioncorpaliv.model.ProgramaAdmin
import com.example.aplicacioncorpaliv.model.ProgramaRequest
import com.example.aplicacioncorpaliv.model.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class TipoContenido { PROGRAMA, PRODUCTO }

// Lo que el gestor está escribiendo en el cuadro de crear o editar. Sirve para programas y para productos:
// los campos que no corresponden al tipo simplemente no se usan.
// EXPLICAR: 'id' null = se está CREANDO uno nuevo; con número = se está EDITANDO ese. 'errores' guarda un mensaje por campo
// (la clave es el nombre del campo, por ejemplo "nombre") y 'errorServidor' el error que respondió el servidor al guardar.
data class FormularioContenido(
    val tipo: TipoContenido,
    val id: Int? = null,
    val nombre: String = "",
    val resumen: String = "",           // solo programas
    val descripcion: String = "",
    val categoria: String = "",         // solo programas (texto libre)
    val categoriaId: Int? = null,       // solo productos (se elige de la lista de categorías)
    val imagenUrl: String = "",
    val precio: String = "",            // solo productos
    val modalidad: String = "",         // solo productos
    val disponible: Boolean = true,     // solo productos
    val publicado: Boolean = false,     // programa: PUBLICADO o BORRADOR. Producto: se ve o no se ve en la app
    val errores: Map<String, String> = emptyMap(),
    val errorServidor: String? = null
)

// VIEWMODEL DE LA GESTIÓN DE CONTENIDOS: el gestor (o el administrador) ve todos los programas y productos,
// crea nuevos y edita los que ya existen.
// EXPLICAR: el token lo entrega la pantalla (viene de GestorViewModel.tokenActual()). Antes de enviar nada se validan los
// campos (Validaciones); si el servidor responde con error, el mensaje se muestra dentro del mismo cuadro y no se pierde lo escrito.
class ContenidosGestionViewModel(
    private val repositorio: ContenidosAdminRepository = ContenidosAdminRepository()
) : ViewModel() {

    private val _programas = MutableStateFlow<List<ProgramaAdmin>>(emptyList())
    val programas: StateFlow<List<ProgramaAdmin>> = _programas.asStateFlow()

    private val _productos = MutableStateFlow<List<ProductoAdmin>>(emptyList())
    val productos: StateFlow<List<ProductoAdmin>> = _productos.asStateFlow()

    private val _categorias = MutableStateFlow<List<Categoria>>(emptyList())
    val categorias: StateFlow<List<Categoria>> = _categorias.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    // Mensaje corto sobre la última acción ("Programa creado." o el error del servidor)
    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()

    // El cuadro de crear o editar. null = está cerrado
    private val _formulario = MutableStateFlow<FormularioContenido?>(null)
    val formulario: StateFlow<FormularioContenido?> = _formulario.asStateFlow()

    // Pide al servidor los programas, los productos y las categorías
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
            _programas.value = repositorio.listarProgramas(token)
            _productos.value = repositorio.listarProductos(token)
            _categorias.value = repositorio.listarCategorias()
        } catch (e: Exception) {
            _aviso.value = mensajeDeError(e)
        }
    }

    // ---------- abrir y cerrar el cuadro ----------

    fun nuevoPrograma() {
        _formulario.value = FormularioContenido(tipo = TipoContenido.PROGRAMA)
    }

    fun nuevoProducto() {
        // Se deja elegida la primera categoría para que el producto nuevo no parta sin categoría
        _formulario.value = FormularioContenido(
            tipo = TipoContenido.PRODUCTO,
            categoriaId = _categorias.value.firstOrNull()?.id
        )
    }

    fun editarPrograma(programa: ProgramaAdmin) {
        _formulario.value = FormularioContenido(
            tipo = TipoContenido.PROGRAMA,
            id = programa.id,
            nombre = programa.nombre,
            resumen = programa.resumen,
            descripcion = programa.descripcion.orEmpty(),
            categoria = programa.categoria.orEmpty(),
            imagenUrl = programa.imagenUrl.orEmpty(),
            publicado = programa.estadoPublicacion == EstadoPublicacion.PUBLICADO
        )
    }

    fun editarProducto(producto: ProductoAdmin) {
        _formulario.value = FormularioContenido(
            tipo = TipoContenido.PRODUCTO,
            id = producto.id,
            nombre = producto.nombre,
            descripcion = producto.descripcion.orEmpty(),
            categoriaId = producto.categoriaId,
            imagenUrl = producto.imagenUrl.orEmpty(),
            precio = producto.precioReferencial.orEmpty(),
            modalidad = producto.modalidadConsulta.orEmpty(),
            disponible = producto.disponible,
            publicado = producto.publicado
        )
    }

    // La pantalla envía el formulario ya cambiado (formulario.copy(nombre = ...)). Al escribir se borran los errores viejos
    fun cambiarFormulario(nuevo: FormularioContenido) {
        _formulario.value = nuevo.copy(errores = emptyMap(), errorServidor = null)
    }

    fun cerrarFormulario() {
        _formulario.value = null
    }

    fun limpiarAviso() {
        _aviso.value = null
    }

    // ---------- guardar ----------

    // EXPLICAR: 1) se validan los campos; si hay errores se muestran y NO se llama al servidor.
    // 2) se envía (crear o modificar según tenga o no 'id'). 3) si sale bien se cierra el cuadro y se vuelve a pedir la lista.
    // 4) si el servidor responde con error (try/catch) se muestra dentro del cuadro y no se pierde lo escrito.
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
                if (form.tipo == TipoContenido.PROGRAMA) {
                    repositorio.guardarPrograma(token, form.id, aProgramaRequest(form))
                } else {
                    repositorio.guardarProducto(token, form.id, aProductoRequest(form))
                }
                _formulario.value = null
                val que = if (form.tipo == TipoContenido.PROGRAMA) "Programa" else "Producto"
                _aviso.value = if (form.id == null) "$que creado." else "$que modificado."
                cargarListas(token)
            } catch (e: Exception) {
                _formulario.value = form.copy(errorServidor = mensajeDeError(e))
            }
            _guardando.value = false
        }
    }

    private fun validar(f: FormularioContenido): Map<String, String> = buildMap {
        Validaciones.textoContenido(f.nombre, "El nombre", 120, true)?.let { put("nombre", it) }
        Validaciones.textoContenido(f.imagenUrl, "La dirección de la imagen", 300, false)?.let { put("imagenUrl", it) }
        if (f.tipo == TipoContenido.PROGRAMA) {
            Validaciones.textoContenido(f.resumen, "El resumen", 200, true)?.let { put("resumen", it) }
            Validaciones.textoContenido(f.descripcion, "La descripción", 2000, false)?.let { put("descripcion", it) }
            Validaciones.textoContenido(f.categoria, "La categoría", 100, false)?.let { put("categoria", it) }
        } else {
            if (f.categoriaId == null) put("categoria", "Elige una categoría")
            Validaciones.textoContenido(f.descripcion, "La descripción", 500, false)?.let { put("descripcion", it) }
            Validaciones.textoContenido(f.precio, "El precio", 40, false)?.let { put("precio", it) }
            Validaciones.textoContenido(f.modalidad, "La modalidad de consulta", 150, false)?.let { put("modalidad", it) }
        }
    }

    // Un texto vacío se envía como null (así el servidor no guarda textos en blanco)
    private fun aProgramaRequest(f: FormularioContenido) = ProgramaRequest(
        nombre = f.nombre.trim(),
        resumen = f.resumen.trim(),
        descripcion = f.descripcion.trim().ifBlank { null },
        categoria = f.categoria.trim().ifBlank { null },
        imagenUrl = f.imagenUrl.trim().ifBlank { null },
        estadoPublicacion = if (f.publicado) EstadoPublicacion.PUBLICADO else EstadoPublicacion.BORRADOR
    )

    // 'categoriaId!!' es seguro porque validar() ya revisó que no sea null
    private fun aProductoRequest(f: FormularioContenido) = ProductoRequest(
        categoriaId = f.categoriaId!!,
        nombre = f.nombre.trim(),
        descripcion = f.descripcion.trim().ifBlank { null },
        imagenUrl = f.imagenUrl.trim().ifBlank { null },
        precioReferencial = f.precio.trim().ifBlank { null },
        modalidadConsulta = f.modalidad.trim().ifBlank { null },
        disponible = f.disponible,
        publicado = f.publicado
    )
}
