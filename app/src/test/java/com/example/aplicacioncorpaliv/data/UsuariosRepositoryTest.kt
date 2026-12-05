package com.example.aplicacioncorpaliv.data

import com.example.aplicacioncorpaliv.data.remote.AdminApi
import com.example.aplicacioncorpaliv.model.RolInfo
import com.example.aplicacioncorpaliv.model.UsuarioAdmin
import com.example.aplicacioncorpaliv.model.UsuarioRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class UsuariosRepositoryTest {

    private val adminApi = mockk<AdminApi>()
    private val repositorio = UsuariosRepository(adminApi)

    private val usuario = UsuarioAdmin(1, "Ana Prueba", "ana@ejemplo.cl", "GESTOR", true)
    private val datos = UsuarioRequest("Ana Prueba", "ana@ejemplo.cl", null, 2, true)

    @Test
    fun `listarUsuarios y listarRoles envian el token con el formato Bearer`() = runTest {
        val roles = listOf(RolInfo(1, "ADMIN"), RolInfo(2, "GESTOR"))
        coEvery { adminApi.getUsuarios("Bearer token-falso") } returns listOf(usuario)
        coEvery { adminApi.getRoles("Bearer token-falso") } returns roles

        assertEquals(listOf(usuario), repositorio.listarUsuarios("token-falso"))
        assertEquals(roles, repositorio.listarRoles("token-falso"))
    }

    @Test
    fun `un usuario sin id se crea y uno con id se modifica`() = runTest {
        coEvery { adminApi.crearUsuario("Bearer t", datos) } returns usuario
        coEvery { adminApi.actualizarUsuario("Bearer t", 4L, datos) } returns usuario

        repositorio.guardarUsuario("t", null, datos)
        repositorio.guardarUsuario("t", 4, datos)

        coVerify(exactly = 1) { adminApi.crearUsuario("Bearer t", datos) }
        coVerify(exactly = 1) { adminApi.actualizarUsuario("Bearer t", 4L, datos) }
    }
}
