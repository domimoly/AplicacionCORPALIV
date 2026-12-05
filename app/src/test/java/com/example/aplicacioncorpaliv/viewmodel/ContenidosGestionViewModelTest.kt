package com.example.aplicacioncorpaliv.viewmodel

import com.example.aplicacioncorpaliv.MainDispatcherRule
import com.example.aplicacioncorpaliv.data.ContenidosAdminRepository
import com.example.aplicacioncorpaliv.errorHttp
import com.example.aplicacioncorpaliv.model.Categoria
import com.example.aplicacioncorpaliv.model.ProductoAdmin
import com.example.aplicacioncorpaliv.model.ProductoRequest
import com.example.aplicacioncorpaliv.model.ProgramaAdmin
import com.example.aplicacioncorpaliv.model.ProgramaRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// EXPLICAR: el repositorio es falso (mock), así se prueba la lógica del ViewModel (validar, guardar, mostrar errores)
// sin servidor. MainDispatcherRule hace que viewModelScope.launch se ejecute al instante dentro del test.
class ContenidosGestionViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private val repositorio = mockk<ContenidosAdminRepository>()
    private val categorias = listOf(Categoria(3, "Bienestar", "PRODUCTO"), Categoria(4, "Servicios", "SERVICIO"))
    private val programa = ProgramaAdmin(1, "Programa Prueba", "Resumen de prueba", "Detalle", "Educación", null, "PUBLICADO")
    private val producto = ProductoAdmin(7, 3, "Producto Prueba", "Detalle", null, "$2.000", "Escribir desde la app", true, false)

    private fun crearViewModel(): ContenidosGestionViewModel {
        coEvery { repositorio.listarProgramas("t") } returns listOf(programa)
        coEvery { repositorio.listarProductos("t") } returns listOf(producto)
        coEvery { repositorio.listarCategorias() } returns categorias
        val viewModel = ContenidosGestionViewModel(repositorio)
        viewModel.cargar("t")
        return viewModel
    }

    @Test
    fun `cargar trae programas, productos y categorias del servidor`() {
        val viewModel = crearViewModel()

        assertEquals(listOf(programa), viewModel.programas.value)
        assertEquals(listOf(producto), viewModel.productos.value)
        assertEquals(categorias, viewModel.categorias.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun `cargar sin token no llama al servidor`() {
        val viewModel = ContenidosGestionViewModel(repositorio)

        viewModel.cargar(null)

        coVerify(exactly = 0) { repositorio.listarProgramas(any()) }
    }

    @Test
    fun `si cargar falla muestra el mensaje de error`() {
        coEvery { repositorio.listarProgramas("t") } throws IOException("sin conexión")
        val viewModel = ContenidosGestionViewModel(repositorio)

        viewModel.cargar("t")

        assertNotNull(viewModel.aviso.value)
        assertTrue(viewModel.programas.value.isEmpty())
    }

    @Test
    fun `un producto nuevo parte con la primera categoria elegida`() {
        val viewModel = crearViewModel()

        viewModel.nuevoProducto()

        assertEquals(3, viewModel.formulario.value?.categoriaId)
        assertNull(viewModel.formulario.value?.id)
    }

    @Test
    fun `editar un programa copia sus datos al formulario`() {
        val viewModel = crearViewModel()

        viewModel.editarPrograma(programa)

        val form = viewModel.formulario.value!!
        assertEquals(TipoContenido.PROGRAMA, form.tipo)
        assertEquals(1, form.id)
        assertEquals("Programa Prueba", form.nombre)
        assertEquals("Resumen de prueba", form.resumen)
        assertTrue(form.publicado)
    }

    @Test
    fun `guardar con campos vacios muestra errores y no llama al servidor`() {
        val viewModel = crearViewModel()
        viewModel.nuevoPrograma()

        viewModel.guardar("t")

        val errores = viewModel.formulario.value!!.errores
        assertEquals("El nombre es obligatorio", errores["nombre"])
        assertEquals("El resumen es obligatorio", errores["resumen"])
        coVerify(exactly = 0) { repositorio.guardarPrograma(any(), any(), any()) }
    }

    @Test
    fun `un producto sin categoria no se puede guardar`() {
        val viewModel = ContenidosGestionViewModel(repositorio)
        viewModel.nuevoProducto()
        viewModel.cambiarFormulario(viewModel.formulario.value!!.copy(nombre = "Producto Prueba"))

        viewModel.guardar("t")

        assertEquals("Elige una categoría", viewModel.formulario.value!!.errores["categoria"])
        coVerify(exactly = 0) { repositorio.guardarProducto(any(), any(), any()) }
    }

    @Test
    fun `un texto demasiado largo se avisa antes de enviar`() {
        val viewModel = crearViewModel()
        viewModel.nuevoPrograma()
        viewModel.cambiarFormulario(
            viewModel.formulario.value!!.copy(nombre = "a".repeat(121), resumen = "Resumen")
        )

        viewModel.guardar("t")

        assertEquals("El nombre no puede superar los 120 caracteres", viewModel.formulario.value!!.errores["nombre"])
    }

    @Test
    fun `guardar un programa nuevo lo crea, cierra el cuadro y recarga la lista`() {
        val viewModel = crearViewModel()
        val esperado = ProgramaRequest("Programa Nuevo", "Resumen nuevo", null, null, null, "PUBLICADO")
        coEvery { repositorio.guardarPrograma("t", null, esperado) } returns programa
        viewModel.nuevoPrograma()
        viewModel.cambiarFormulario(
            viewModel.formulario.value!!.copy(nombre = "  Programa Nuevo ", resumen = "Resumen nuevo", publicado = true)
        )

        viewModel.guardar("t")

        coVerify { repositorio.guardarPrograma("t", null, esperado) }
        assertNull(viewModel.formulario.value)
        assertEquals("Programa creado.", viewModel.aviso.value)
        coVerify(atLeast = 2) { repositorio.listarProgramas("t") }
    }

    @Test
    fun `guardar un programa existente lo modifica`() {
        val viewModel = crearViewModel()
        val esperado = ProgramaRequest("Programa Prueba", "Resumen de prueba", "Detalle", "Educación", null, "PUBLICADO")
        coEvery { repositorio.guardarPrograma("t", 1, esperado) } returns programa
        viewModel.editarPrograma(programa)

        viewModel.guardar("t")

        coVerify { repositorio.guardarPrograma("t", 1, esperado) }
        assertEquals("Programa modificado.", viewModel.aviso.value)
    }

    @Test
    fun `guardar un producto envia sus datos y un texto vacio va como null`() {
        val viewModel = crearViewModel()
        val esperado = ProductoRequest(3, "Producto Nuevo", null, null, "$1.500", null, true, true)
        coEvery { repositorio.guardarProducto("t", null, esperado) } returns producto
        viewModel.nuevoProducto()
        viewModel.cambiarFormulario(
            viewModel.formulario.value!!.copy(nombre = "Producto Nuevo", precio = "$1.500", publicado = true)
        )

        viewModel.guardar("t")

        coVerify { repositorio.guardarProducto("t", null, esperado) }
        assertEquals("Producto creado.", viewModel.aviso.value)
    }

    @Test
    fun `si el servidor rechaza el guardado el cuadro sigue abierto con el mensaje`() {
        val viewModel = crearViewModel()
        coEvery { repositorio.guardarPrograma(any(), any(), any()) } throws errorHttp(403)
        viewModel.editarPrograma(programa)

        viewModel.guardar("t")

        val form = viewModel.formulario.value!!
        assertEquals("Tu rol no tiene permiso para hacer esto.", form.errorServidor)
        assertEquals("Programa Prueba", form.nombre)
        assertFalse(viewModel.guardando.value)
    }

    @Test
    fun `al escribir se borran los errores anteriores`() {
        val viewModel = crearViewModel()
        viewModel.nuevoPrograma()
        viewModel.guardar("t")
        assertTrue(viewModel.formulario.value!!.errores.isNotEmpty())

        viewModel.cambiarFormulario(viewModel.formulario.value!!.copy(nombre = "Programa"))

        assertTrue(viewModel.formulario.value!!.errores.isEmpty())
    }
}
