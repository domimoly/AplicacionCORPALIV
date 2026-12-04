package com.example.aplicacioncorpaliv.data

import com.example.aplicacioncorpaliv.data.remote.AdminApi
import com.example.aplicacioncorpaliv.data.remote.VinculacionApi
import com.example.aplicacioncorpaliv.model.CambioEstado
import com.example.aplicacioncorpaliv.model.LoginRequest
import com.example.aplicacioncorpaliv.model.LoginResponse
import com.example.aplicacioncorpaliv.model.MensajeResponse
import com.example.aplicacioncorpaliv.model.PerfilRequest
import com.example.aplicacioncorpaliv.model.PerfilResponse
import com.example.aplicacioncorpaliv.model.RecuperarRequest
import com.example.aplicacioncorpaliv.model.RecuperarResponse
import com.example.aplicacioncorpaliv.model.RegistroRequest
import com.example.aplicacioncorpaliv.model.RestablecerRequest
import com.example.aplicacioncorpaliv.solicitudDePrueba
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GestorRepositoryTest {

    private val adminApi = mockk<AdminApi>()
    private val vinculacionApi = mockk<VinculacionApi>()
    private val repositorio = GestorRepository(adminApi, vinculacionApi)

    @Test
    fun `iniciarSesion envia el correo en minusculas y sin espacios`() = runTest {
        val respuesta = LoginResponse("token-falso", "Gestor Prueba", "gestor@ejemplo.cl", "GESTOR")
        coEvery { adminApi.login(LoginRequest("gestor@ejemplo.cl", "Clave123")) } returns respuesta

        val resultado = repositorio.iniciarSesion("  Gestor@Ejemplo.CL ", "Clave123")

        assertEquals("token-falso", resultado.token)
    }

    @Test
    fun `listar envia el token con el formato Bearer`() = runTest {
        coEvery { vinculacionApi.listar("Bearer token-falso") } returns listOf(solicitudDePrueba())

        val lista = repositorio.listar("token-falso")

        assertEquals(1, lista.size)
    }

    @Test
    fun `cambiarEstado envia el token, el id y la observacion sin espacios sobrantes`() = runTest {
        val actualizada = solicitudDePrueba(id = 7, estado = "EN_REVISION")
        coEvery {
            vinculacionApi.cambiarEstado("Bearer token-falso", 7L, CambioEstado("EN_REVISION", "Te llamamos"))
        } returns actualizada

        val resultado = repositorio.cambiarEstado("token-falso", 7, "EN_REVISION", "  Te llamamos ")

        assertEquals("EN_REVISION", resultado.estado)
    }

    @Test
    fun `eliminar llama al servidor con el id de la solicitud`() = runTest {
        coEvery { vinculacionApi.eliminar("Bearer token-falso", 7L) } just Runs

        repositorio.eliminar("token-falso", 7)

        coVerify { vinculacionApi.eliminar("Bearer token-falso", 7L) }
    }

    @Test
    fun `registrar envia el nombre y el correo limpios y devuelve la sesion`() = runTest {
        val respuesta = LoginResponse("token-reg", "Ana Prueba", "ana@ejemplo.cl", "COLABORADOR")
        coEvery {
            adminApi.registrar(RegistroRequest("Ana Prueba", "ana@ejemplo.cl", "Clave1234"))
        } returns respuesta

        val resultado = repositorio.registrar("  Ana Prueba ", " Ana@Ejemplo.CL ", "Clave1234")

        assertEquals("COLABORADOR", resultado.rol)
    }

    @Test
    fun `solicitarCodigo envia el correo en minusculas y sin espacios`() = runTest {
        coEvery {
            adminApi.recuperar(RecuperarRequest("ana@ejemplo.cl"))
        } returns RecuperarResponse("Se generó un código", "123456")

        val resultado = repositorio.solicitarCodigo("  Ana@Ejemplo.CL ")

        assertEquals("123456", resultado.codigoDemo)
    }

    @Test
    fun `restablecerClave envia el correo, el codigo y la clave nueva`() = runTest {
        coEvery {
            adminApi.restablecer(RestablecerRequest("ana@ejemplo.cl", "123456", "NuevaClave1"))
        } returns MensajeResponse("Clave actualizada")

        val resultado = repositorio.restablecerClave(" Ana@Ejemplo.CL ", " 123456 ", "NuevaClave1")

        assertEquals("Clave actualizada", resultado.mensaje)
    }

    @Test
    fun `actualizarPerfil envia el token Bearer y deja las claves vacias como null`() = runTest {
        coEvery {
            adminApi.actualizarPerfil("Bearer token-falso", PerfilRequest("Nombre Nuevo", null, null))
        } returns PerfilResponse(1L, "Nombre Nuevo", "gestor@ejemplo.cl", "GESTOR")

        val resultado = repositorio.actualizarPerfil("token-falso", "  Nombre Nuevo ", "", "")

        assertEquals("Nombre Nuevo", resultado.nombre)
    }

    @Test
    fun `actualizarPerfil con clave nueva envia la actual y la nueva`() = runTest {
        coEvery {
            adminApi.actualizarPerfil("Bearer token-falso", PerfilRequest("Gestor", "Clave1234", "NuevaClave1"))
        } returns PerfilResponse(1L, "Gestor", "gestor@ejemplo.cl", "GESTOR")

        val resultado = repositorio.actualizarPerfil("token-falso", "Gestor", "Clave1234", "NuevaClave1")

        assertEquals("GESTOR", resultado.rol)
    }
}
