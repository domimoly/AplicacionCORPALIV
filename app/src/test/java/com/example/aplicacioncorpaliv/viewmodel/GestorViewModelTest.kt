package com.example.aplicacioncorpaliv.viewmodel

import android.app.Application
import com.example.aplicacioncorpaliv.MainDispatcherRule
import com.example.aplicacioncorpaliv.data.GestorRepository
import com.example.aplicacioncorpaliv.data.SesionDataStore
import com.example.aplicacioncorpaliv.data.SesionGuardada
import com.example.aplicacioncorpaliv.errorHttp
import com.example.aplicacioncorpaliv.model.LoginResponse
import com.example.aplicacioncorpaliv.model.MensajeResponse
import com.example.aplicacioncorpaliv.model.ModoAcceso
import com.example.aplicacioncorpaliv.model.PerfilResponse
import com.example.aplicacioncorpaliv.model.RecuperarResponse
import com.example.aplicacioncorpaliv.model.RolUsuario
import com.example.aplicacioncorpaliv.solicitudDePrueba
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GestorViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private val aplicacion = mockk<Application>(relaxed = true)
    private val repositorio = mockk<GestorRepository>()
    private val sesion = mockk<SesionDataStore>(relaxed = true)
    private val respuestaLogin = LoginResponse("token-falso", "Gestor Prueba", "gestor@ejemplo.cl", "GESTOR")

    // 'guardada' es la sesión que había quedado en el teléfono (null = ninguna, como la primera vez que se abre la app)
    private fun crearViewModel(guardada: SesionGuardada? = null): GestorViewModel {
        coEvery { sesion.cargar() } returns guardada
        return GestorViewModel(aplicacion, repositorio, sesion)
    }

    // Crea el ViewModel con la sesión ya iniciada y 2 solicitudes cargadas
    private fun viewModelConSesion(): GestorViewModel {
        coEvery { repositorio.iniciarSesion("gestor@ejemplo.cl", "Clave123") } returns respuestaLogin
        coEvery { repositorio.listar("token-falso") } returns listOf(solicitudDePrueba(1), solicitudDePrueba(2))
        val viewModel = crearViewModel()
        viewModel.iniciarSesion("gestor@ejemplo.cl", "Clave123")
        return viewModel
    }

    @Test
    fun `no inicia sesion si el correo o la clave estan vacios`() {
        val viewModel = crearViewModel()

        viewModel.iniciarSesion("", "")

        assertEquals("Ingresa tu correo y tu clave", viewModel.errorLogin.value)
        assertNull(viewModel.gestorActual.value)
    }

    @Test
    fun `no inicia sesion si el correo no tiene arroba`() {
        val viewModel = crearViewModel()

        viewModel.iniciarSesion("gestor.ejemplo.cl", "Clave123")

        assertEquals("Ingresa un correo válido", viewModel.errorLogin.value)
    }

    @Test
    fun `inicio de sesion correcto guarda el nombre y carga las solicitudes`() {
        val viewModel = viewModelConSesion()

        assertEquals("Gestor Prueba", viewModel.gestorActual.value)
        assertNull(viewModel.errorLogin.value)
        assertEquals(2, viewModel.solicitudes.value.size)
        assertFalse(viewModel.iniciando.value)
    }

    @Test
    fun `clave incorrecta muestra correo o clave incorrectos`() {
        coEvery { repositorio.iniciarSesion(any(), any()) } throws errorHttp(401)
        val viewModel = crearViewModel()

        viewModel.iniciarSesion("gestor@ejemplo.cl", "mala")

        assertEquals("Correo o clave incorrectos", viewModel.errorLogin.value)
        assertNull(viewModel.gestorActual.value)
        assertFalse(viewModel.iniciando.value)
    }

    @Test
    fun `otro error del servidor en el login muestra su mensaje`() {
        coEvery { repositorio.iniciarSesion(any(), any()) } throws errorHttp(500)
        val viewModel = crearViewModel()

        viewModel.iniciarSesion("gestor@ejemplo.cl", "Clave123")

        assertEquals("El servidor respondió con un error (500).", viewModel.errorLogin.value)
    }

    @Test
    fun `sin conexion el login muestra el aviso de conexion`() {
        coEvery { repositorio.iniciarSesion(any(), any()) } throws IOException("sin conexión")
        val viewModel = crearViewModel()

        viewModel.iniciarSesion("gestor@ejemplo.cl", "Clave123")

        assertTrue(viewModel.errorLogin.value!!.startsWith("No hay conexión"))
    }

    @Test
    fun `cerrar sesion vacia la sesion y la lista`() {
        val viewModel = viewModelConSesion()

        viewModel.cerrarSesion()

        assertNull(viewModel.gestorActual.value)
        assertTrue(viewModel.solicitudes.value.isEmpty())
    }

    @Test
    fun `cargar sin sesion no llama al servidor`() {
        val viewModel = crearViewModel()

        viewModel.cargar()

        coVerify(exactly = 0) { repositorio.listar(any()) }
    }

    @Test
    fun `si el token vencio al cargar se cierra la sesion`() {
        val viewModel = viewModelConSesion()
        coEvery { repositorio.listar("token-falso") } throws errorHttp(401)

        viewModel.cargar()

        assertNull(viewModel.gestorActual.value)
        assertEquals(
            "Tu sesión expiró o no tienes permiso. Inicia sesión de nuevo.",
            viewModel.errorLogin.value
        )
    }

    @Test
    fun `un error al cargar deja un aviso`() {
        val viewModel = viewModelConSesion()
        coEvery { repositorio.listar("token-falso") } throws IOException("sin conexión")

        viewModel.cargar()

        assertTrue(viewModel.aviso.value!!.startsWith("No hay conexión"))
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun `cambiarEstado reemplaza la solicitud en la lista y avisa`() {
        val viewModel = viewModelConSesion()
        coEvery {
            repositorio.cambiarEstado("token-falso", 1, "EN_REVISION", "Hola")
        } returns solicitudDePrueba(1, "EN_REVISION")

        viewModel.cambiarEstado(solicitudDePrueba(1), "EN_REVISION", "Hola")

        assertEquals("EN_REVISION", viewModel.solicitudes.value.first { it.id == 1 }.estado)
        assertEquals("RECIBIDA", viewModel.solicitudes.value.first { it.id == 2 }.estado)
        assertEquals("Estado actualizado: En revisión.", viewModel.aviso.value)
    }

    @Test
    fun `cambiarEstado muestra el mensaje del servidor si lo rechaza`() {
        val viewModel = viewModelConSesion()
        coEvery { repositorio.cambiarEstado(any(), any(), any(), any()) } throws
            errorHttp(400, """{"message":"No se puede modificar una solicitud CONCRETADO"}""")

        viewModel.cambiarEstado(solicitudDePrueba(1), "RECIBIDA", "")

        assertEquals("No se puede modificar una solicitud CONCRETADO", viewModel.aviso.value)
        assertEquals("RECIBIDA", viewModel.solicitudes.value.first { it.id == 1 }.estado)
    }

    @Test
    fun `cambiarEstado sin sesion no llama al servidor`() {
        val viewModel = crearViewModel()

        viewModel.cambiarEstado(solicitudDePrueba(1), "EN_REVISION", "")

        coVerify(exactly = 0) { repositorio.cambiarEstado(any(), any(), any(), any()) }
    }

    @Test
    fun `eliminar quita la solicitud de la lista y avisa`() {
        val viewModel = viewModelConSesion()
        coEvery { repositorio.eliminar("token-falso", 1) } returns Unit

        viewModel.eliminar(solicitudDePrueba(1))

        assertEquals(listOf(2), viewModel.solicitudes.value.map { it.id })
        assertEquals("Solicitud eliminada.", viewModel.aviso.value)
    }

    @Test
    fun `eliminar con error deja la lista igual y avisa`() {
        val viewModel = viewModelConSesion()
        coEvery { repositorio.eliminar(any(), any()) } throws errorHttp(404)

        viewModel.eliminar(solicitudDePrueba(1))

        assertEquals(2, viewModel.solicitudes.value.size)
        assertEquals("No se encontró lo que se buscaba.", viewModel.aviso.value)
    }

    @Test
    fun `eliminar sin sesion no llama al servidor`() {
        val viewModel = crearViewModel()

        viewModel.eliminar(solicitudDePrueba(1))

        coVerify(exactly = 0) { repositorio.eliminar(any(), any()) }
    }

    @Test
    fun `limpiarAviso borra el mensaje`() {
        val viewModel = viewModelConSesion()
        coEvery { repositorio.eliminar(any(), any()) } returns Unit
        viewModel.eliminar(solicitudDePrueba(1))

        viewModel.limpiarAviso()

        assertNull(viewModel.aviso.value)
    }

    // ---------- roles ----------

    // Crea el ViewModel con la sesión iniciada con el rol indicado (las solicitudes cargadas son 2)
    private fun viewModelConRol(rol: String): GestorViewModel {
        coEvery { repositorio.iniciarSesion("persona@ejemplo.cl", "Clave123") } returns
            LoginResponse("token-falso", "Persona Prueba", "persona@ejemplo.cl", rol)
        coEvery { repositorio.listar("token-falso") } returns listOf(solicitudDePrueba(1), solicitudDePrueba(2))
        val viewModel = crearViewModel()
        viewModel.iniciarSesion("persona@ejemplo.cl", "Clave123")
        return viewModel
    }

    @Test
    fun `el inicio de sesion guarda el rol y el correo`() {
        val viewModel = viewModelConRol("ANALISTA")

        assertSame(RolUsuario.Analista, viewModel.rolActual.value)
        assertEquals("persona@ejemplo.cl", viewModel.correoActual.value)
    }

    @Test
    fun `un analista carga las solicitudes pero no puede modificarlas`() {
        val viewModel = viewModelConRol("ANALISTA")

        assertEquals(2, viewModel.solicitudes.value.size)
        assertFalse(viewModel.rolActual.value!!.puedeCambiarEstado)
        assertFalse(viewModel.rolActual.value!!.puedeEliminar)
    }

    @Test
    fun `un colaborador inicia sesion pero no carga las solicitudes`() {
        val viewModel = viewModelConRol("COLABORADOR")

        assertSame(RolUsuario.Colaborador, viewModel.rolActual.value)
        assertTrue(viewModel.solicitudes.value.isEmpty())
        coVerify(exactly = 0) { repositorio.listar(any()) }
    }

    @Test
    fun `cerrar sesion tambien borra el rol y el correo`() {
        val viewModel = viewModelConRol("GESTOR")

        viewModel.cerrarSesion()

        assertNull(viewModel.rolActual.value)
        assertNull(viewModel.correoActual.value)
    }

    @Test
    fun `un error 403 deja un aviso y no cierra la sesion`() {
        val viewModel = viewModelConRol("GESTOR")
        coEvery { repositorio.eliminar(any(), any()) } throws errorHttp(403)

        viewModel.eliminar(solicitudDePrueba(1))

        assertEquals("Tu rol no tiene permiso para hacer esto.", viewModel.aviso.value)
        assertEquals("Persona Prueba", viewModel.gestorActual.value)
        assertEquals(2, viewModel.solicitudes.value.size)
    }

    // ---------- modos de la pantalla de acceso ----------

    @Test
    fun `cambiarModo cambia la forma de la pantalla y limpia el error`() {
        val viewModel = crearViewModel()
        viewModel.iniciarSesion("", "")

        viewModel.cambiarModo(ModoAcceso.REGISTRO)

        assertEquals(ModoAcceso.REGISTRO, viewModel.modo.value)
        assertNull(viewModel.errorLogin.value)
    }

    // ---------- registro ----------

    @Test
    fun `registrar abre la sesion como colaborador`() {
        coEvery { repositorio.registrar("Ana Prueba", "ana@ejemplo.cl", "Clave1234") } returns
            LoginResponse("token-reg", "Ana Prueba", "ana@ejemplo.cl", "COLABORADOR")
        val viewModel = crearViewModel()
        viewModel.cambiarModo(ModoAcceso.REGISTRO)

        viewModel.registrar("Ana Prueba", "ana@ejemplo.cl", "Clave1234", "Clave1234")

        assertEquals("Ana Prueba", viewModel.gestorActual.value)
        assertSame(RolUsuario.Colaborador, viewModel.rolActual.value)
        assertEquals(ModoAcceso.LOGIN, viewModel.modo.value)
        assertNull(viewModel.errorLogin.value)
        assertFalse(viewModel.iniciando.value)
        coVerify(exactly = 0) { repositorio.listar(any()) }
    }

    @Test
    fun `registrar valida los datos antes de llamar al servidor`() {
        val viewModel = crearViewModel()

        viewModel.registrar("", "ana@ejemplo.cl", "Clave1234", "Clave1234")
        assertEquals("El nombre es obligatorio", viewModel.errorLogin.value)

        viewModel.registrar("Ana Prueba", "correo-malo", "Clave1234", "Clave1234")
        assertEquals("El correo no tiene un formato válido", viewModel.errorLogin.value)

        viewModel.registrar("Ana Prueba", "ana@ejemplo.cl", "corta", "corta")
        assertEquals("La clave debe tener al menos 8 caracteres", viewModel.errorLogin.value)

        viewModel.registrar("Ana Prueba", "ana@ejemplo.cl", "Clave1234", "Otra12345")
        assertEquals("Las claves no coinciden", viewModel.errorLogin.value)

        coVerify(exactly = 0) { repositorio.registrar(any(), any(), any()) }
        assertNull(viewModel.gestorActual.value)
    }

    @Test
    fun `registrar con un correo repetido muestra el mensaje del servidor`() {
        coEvery { repositorio.registrar(any(), any(), any()) } throws
            errorHttp(400, """{"message":"Ya existe un usuario con ese correo"}""")
        val viewModel = crearViewModel()

        viewModel.registrar("Ana Prueba", "ana@ejemplo.cl", "Clave1234", "Clave1234")

        assertEquals("Ya existe un usuario con ese correo", viewModel.errorLogin.value)
        assertNull(viewModel.gestorActual.value)
        assertFalse(viewModel.iniciando.value)
    }

    // ---------- recuperar la clave ----------

    @Test
    fun `solicitarCodigo guarda el codigo demo y pasa al paso 2`() {
        coEvery { repositorio.solicitarCodigo("ana@ejemplo.cl") } returns
            RecuperarResponse("Se generó un código", "123456")
        val viewModel = crearViewModel()
        viewModel.cambiarModo(ModoAcceso.RECUPERAR)

        viewModel.solicitarCodigo("ana@ejemplo.cl")

        assertTrue(viewModel.codigoSolicitado.value)
        assertEquals("123456", viewModel.codigoDemo.value)
        assertEquals("Se generó un código", viewModel.infoAcceso.value)
    }

    @Test
    fun `solicitarCodigo con un correo invalido no llama al servidor`() {
        val viewModel = crearViewModel()

        viewModel.solicitarCodigo("correo-malo")

        assertEquals("El correo no tiene un formato válido", viewModel.errorLogin.value)
        assertFalse(viewModel.codigoSolicitado.value)
        coVerify(exactly = 0) { repositorio.solicitarCodigo(any()) }
    }

    @Test
    fun `solicitarCodigo sin conexion deja el aviso de conexion`() {
        coEvery { repositorio.solicitarCodigo(any()) } throws IOException("sin conexión")
        val viewModel = crearViewModel()

        viewModel.solicitarCodigo("ana@ejemplo.cl")

        assertTrue(viewModel.errorLogin.value!!.startsWith("No hay conexión"))
        assertFalse(viewModel.codigoSolicitado.value)
    }

    @Test
    fun `restablecerClave correcta vuelve al login con el mensaje del servidor`() {
        coEvery { repositorio.restablecerClave("ana@ejemplo.cl", "123456", "NuevaClave1") } returns
            MensajeResponse("Clave actualizada. Ya puedes iniciar sesión")
        val viewModel = crearViewModel()
        viewModel.cambiarModo(ModoAcceso.RECUPERAR)

        viewModel.restablecerClave("ana@ejemplo.cl", "123456", "NuevaClave1", "NuevaClave1")

        assertEquals(ModoAcceso.LOGIN, viewModel.modo.value)
        assertEquals("Clave actualizada. Ya puedes iniciar sesión", viewModel.infoAcceso.value)
        assertFalse(viewModel.codigoSolicitado.value)
        assertNull(viewModel.errorLogin.value)
    }

    @Test
    fun `restablecerClave valida el codigo y las claves antes de llamar al servidor`() {
        val viewModel = crearViewModel()

        viewModel.restablecerClave("ana@ejemplo.cl", "12", "NuevaClave1", "NuevaClave1")
        assertEquals("El código tiene 6 dígitos", viewModel.errorLogin.value)

        viewModel.restablecerClave("ana@ejemplo.cl", "123456", "corta", "corta")
        assertEquals("La clave debe tener al menos 8 caracteres", viewModel.errorLogin.value)

        viewModel.restablecerClave("ana@ejemplo.cl", "123456", "NuevaClave1", "Distinta123")
        assertEquals("Las claves no coinciden", viewModel.errorLogin.value)

        coVerify(exactly = 0) { repositorio.restablecerClave(any(), any(), any()) }
    }

    @Test
    fun `restablecerClave con un codigo incorrecto muestra el mensaje del servidor`() {
        coEvery { repositorio.restablecerClave(any(), any(), any()) } throws
            errorHttp(400, """{"message":"El código no es válido o ya venció"}""")
        val viewModel = crearViewModel()
        viewModel.cambiarModo(ModoAcceso.RECUPERAR)

        viewModel.restablecerClave("ana@ejemplo.cl", "000000", "NuevaClave1", "NuevaClave1")

        assertEquals("El código no es válido o ya venció", viewModel.errorLogin.value)
        assertEquals(ModoAcceso.RECUPERAR, viewModel.modo.value)
    }

    // ---------- perfil ----------

    @Test
    fun `actualizarPerfil cambia el nombre y avisa`() {
        val viewModel = viewModelConSesion()
        coEvery { repositorio.actualizarPerfil("token-falso", "Nombre Nuevo", "", "") } returns
            PerfilResponse(1L, "Nombre Nuevo", "gestor@ejemplo.cl", "GESTOR")

        viewModel.actualizarPerfil("Nombre Nuevo", "", "", "")

        assertEquals("Nombre Nuevo", viewModel.gestorActual.value)
        assertEquals("Perfil actualizado.", viewModel.aviso.value)
        assertFalse(viewModel.guardando.value)
    }

    @Test
    fun `actualizarPerfil valida los datos antes de llamar al servidor`() {
        val viewModel = viewModelConSesion()

        viewModel.actualizarPerfil("", "", "", "")
        assertEquals("El nombre es obligatorio", viewModel.aviso.value)

        viewModel.actualizarPerfil("Nombre Nuevo", "", "NuevaClave1", "NuevaClave1")
        assertEquals("Escribe tu clave actual para poder cambiarla", viewModel.aviso.value)

        viewModel.actualizarPerfil("Nombre Nuevo", "Clave123", "corta", "corta")
        assertEquals("La clave debe tener al menos 8 caracteres", viewModel.aviso.value)

        viewModel.actualizarPerfil("Nombre Nuevo", "Clave123", "NuevaClave1", "Distinta123")
        assertEquals("Las claves no coinciden", viewModel.aviso.value)

        coVerify(exactly = 0) { repositorio.actualizarPerfil(any(), any(), any(), any()) }
    }

    @Test
    fun `actualizarPerfil con la clave actual incorrecta muestra el mensaje del servidor`() {
        val viewModel = viewModelConSesion()
        coEvery { repositorio.actualizarPerfil(any(), any(), any(), any()) } throws
            errorHttp(400, """{"message":"La clave actual no es correcta"}""")

        viewModel.actualizarPerfil("Gestor Prueba", "mala", "NuevaClave1", "NuevaClave1")

        assertEquals("La clave actual no es correcta", viewModel.aviso.value)
        assertEquals("Gestor Prueba", viewModel.gestorActual.value)
        assertFalse(viewModel.guardando.value)
    }

    @Test
    fun `actualizarPerfil sin sesion no llama al servidor`() {
        val viewModel = crearViewModel()

        viewModel.actualizarPerfil("Nombre Nuevo", "", "", "")

        coVerify(exactly = 0) { repositorio.actualizarPerfil(any(), any(), any(), any()) }
    }

    @Test
    fun `al iniciar sesion la guarda en el telefono`() {
        val viewModel = viewModelConSesion()

        coVerify { sesion.guardar(SesionGuardada("token-falso", "Gestor Prueba", "gestor@ejemplo.cl", "GESTOR")) }
        assertEquals("Gestor Prueba", viewModel.gestorActual.value)
    }

    @Test
    fun `al abrir la app restaura la sesion guardada sin pedir la clave`() {
        coEvery { repositorio.listar("token-guardado") } returns listOf(solicitudDePrueba(1))
        val guardada = SesionGuardada("token-guardado", "Ana Prueba", "ana@ejemplo.cl", "ANALISTA")

        val viewModel = crearViewModel(guardada)

        assertEquals("Ana Prueba", viewModel.gestorActual.value)
        assertEquals("ana@ejemplo.cl", viewModel.correoActual.value)
        assertSame(RolUsuario.Analista, viewModel.rolActual.value)
        assertEquals(1, viewModel.solicitudes.value.size)
        // La sesión restaurada ya estaba guardada: no se vuelve a guardar
        coVerify(exactly = 0) { sesion.guardar(any()) }
    }

    @Test
    fun `sin sesion guardada la app parte sin nadie ingresado`() {
        val viewModel = crearViewModel()

        assertNull(viewModel.rolActual.value)
        assertNull(viewModel.gestorActual.value)
    }

    @Test
    fun `cerrar sesion borra lo guardado en el telefono`() {
        val viewModel = viewModelConSesion()

        viewModel.cerrarSesion()

        coVerify { sesion.borrar() }
        assertNull(viewModel.rolActual.value)
    }

    @Test
    fun `tokenActual entrega el token de la sesion y queda vacio al cerrarla`() {
        val viewModel = viewModelConSesion()
        assertEquals("token-falso", viewModel.tokenActual())

        viewModel.cerrarSesion()

        assertNull(viewModel.tokenActual())
    }
}
