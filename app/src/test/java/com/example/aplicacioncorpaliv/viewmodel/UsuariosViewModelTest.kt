package com.example.aplicacioncorpaliv.viewmodel

import com.example.aplicacioncorpaliv.MainDispatcherRule
import com.example.aplicacioncorpaliv.data.UsuariosRepository
import com.example.aplicacioncorpaliv.errorHttp
import com.example.aplicacioncorpaliv.model.RolInfo
import com.example.aplicacioncorpaliv.model.UsuarioAdmin
import com.example.aplicacioncorpaliv.model.UsuarioRequest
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

class UsuariosViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private val repositorio = mockk<UsuariosRepository>()
    private val roles = listOf(RolInfo(1, "ADMIN"), RolInfo(2, "GESTOR"), RolInfo(3, "ANALISTA"), RolInfo(4, "COLABORADOR"))
    private val ana = UsuarioAdmin(10, "Ana Prueba", "ana@ejemplo.cl", "GESTOR", true)
    private val admin = UsuarioAdmin(1, "Admin Prueba", "admin@ejemplo.cl", "ADMIN", true)

    private fun crearViewModel(): UsuariosViewModel {
        coEvery { repositorio.listarUsuarios("t") } returns listOf(admin, ana)
        coEvery { repositorio.listarRoles("t") } returns roles
        val viewModel = UsuariosViewModel(repositorio)
        viewModel.cargar("t")
        return viewModel
    }

    @Test
    fun `cargar trae los usuarios y los roles`() {
        val viewModel = crearViewModel()

        assertEquals(listOf(admin, ana), viewModel.usuarios.value)
        assertEquals(roles, viewModel.roles.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun `si el servidor responde 403 se avisa que el rol no tiene permiso`() {
        coEvery { repositorio.listarUsuarios("t") } throws errorHttp(403)
        val viewModel = UsuariosViewModel(repositorio)

        viewModel.cargar("t")

        assertEquals("Tu rol no tiene permiso para hacer esto.", viewModel.aviso.value)
    }

    @Test
    fun `un usuario nuevo parte con el rol de colaborador`() {
        val viewModel = crearViewModel()

        viewModel.nuevoUsuario()

        assertEquals(4, viewModel.formulario.value?.rolId)
        assertNull(viewModel.formulario.value?.id)
    }

    @Test
    fun `editar un usuario copia sus datos y reconoce la cuenta propia`() {
        val viewModel = crearViewModel()

        viewModel.editarUsuario(ana, "admin@ejemplo.cl")
        assertEquals(2, viewModel.formulario.value?.rolId)
        assertFalse(viewModel.formulario.value!!.esCuentaPropia)

        viewModel.editarUsuario(admin, "ADMIN@ejemplo.cl")
        assertTrue(viewModel.formulario.value!!.esCuentaPropia)
    }

    @Test
    fun `crear un usuario sin clave muestra el error y no llama al servidor`() {
        val viewModel = crearViewModel()
        viewModel.nuevoUsuario()
        viewModel.cambiarFormulario(viewModel.formulario.value!!.copy(nombre = "Beto Prueba", correo = "beto@ejemplo.cl"))

        viewModel.guardar("t")

        assertEquals("La clave es obligatoria", viewModel.formulario.value!!.errores["clave"])
        coVerify(exactly = 0) { repositorio.guardarUsuario(any(), any(), any()) }
    }

    @Test
    fun `datos invalidos muestran un error por campo`() {
        val viewModel = crearViewModel()
        viewModel.nuevoUsuario()
        viewModel.cambiarFormulario(
            viewModel.formulario.value!!.copy(nombre = "Be", correo = "correo-malo", clave = "corta", rolId = null)
        )

        viewModel.guardar("t")

        val errores = viewModel.formulario.value!!.errores
        assertNotNull(errores["nombre"])
        assertNotNull(errores["correo"])
        assertNotNull(errores["clave"])
        assertEquals("Elige un rol", errores["rol"])
    }

    @Test
    fun `crear un usuario envia el correo en minusculas y cierra el cuadro`() {
        val viewModel = crearViewModel()
        val esperado = UsuarioRequest("Beto Prueba", "beto@ejemplo.cl", "Clave12345", 4, true)
        coEvery { repositorio.guardarUsuario("t", null, esperado) } returns ana
        viewModel.nuevoUsuario()
        viewModel.cambiarFormulario(
            viewModel.formulario.value!!.copy(nombre = "Beto Prueba", correo = " Beto@Ejemplo.CL ", clave = "Clave12345")
        )

        viewModel.guardar("t")

        coVerify { repositorio.guardarUsuario("t", null, esperado) }
        assertNull(viewModel.formulario.value)
        assertEquals("Usuario creado.", viewModel.aviso.value)
    }

    @Test
    fun `al editar sin escribir clave se envia null para mantener la actual`() {
        val viewModel = crearViewModel()
        val esperado = UsuarioRequest("Ana Prueba", "ana@ejemplo.cl", null, 3, false)
        coEvery { repositorio.guardarUsuario("t", 10, esperado) } returns ana
        viewModel.editarUsuario(ana, "admin@ejemplo.cl")
        viewModel.cambiarFormulario(viewModel.formulario.value!!.copy(rolId = 3, activo = false))

        viewModel.guardar("t")

        coVerify { repositorio.guardarUsuario("t", 10, esperado) }
        assertEquals("Usuario modificado.", viewModel.aviso.value)
    }

    @Test
    fun `si el correo ya existe el servidor responde 400 y el cuadro muestra su mensaje`() {
        val viewModel = crearViewModel()
        coEvery { repositorio.guardarUsuario(any(), any(), any()) } throws
            errorHttp(400, """{"message":"Ya existe un usuario con ese correo"}""")
        viewModel.editarUsuario(ana, "admin@ejemplo.cl")

        viewModel.guardar("t")

        assertEquals("Ya existe un usuario con ese correo", viewModel.formulario.value!!.errorServidor)
        assertFalse(viewModel.guardando.value)
    }

    @Test
    fun `sin conexion al guardar el cuadro sigue abierto`() {
        val viewModel = crearViewModel()
        coEvery { repositorio.guardarUsuario(any(), any(), any()) } throws IOException("sin internet")
        viewModel.editarUsuario(ana, "admin@ejemplo.cl")

        viewModel.guardar("t")

        assertNotNull(viewModel.formulario.value)
        assertNotNull(viewModel.formulario.value!!.errorServidor)
    }
}
