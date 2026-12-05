package com.example.aplicacioncorpaliv.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas de los roles (herencia y polimorfismo): cada rol responde distinto a las mismas preguntas.
class RolUsuarioTest {

    @Test
    fun `desde reconoce los 4 roles que envia el servidor`() {
        assertSame(RolUsuario.Administrador, RolUsuario.desde("ADMIN"))
        assertSame(RolUsuario.Gestor, RolUsuario.desde("GESTOR"))
        assertSame(RolUsuario.Analista, RolUsuario.desde("ANALISTA"))
        assertSame(RolUsuario.Colaborador, RolUsuario.desde("COLABORADOR"))
    }

    @Test
    fun `desde ignora mayusculas y espacios`() {
        assertSame(RolUsuario.Gestor, RolUsuario.desde("  gestor "))
    }

    @Test
    fun `un rol desconocido o nulo queda como colaborador, el de menos permisos`() {
        assertSame(RolUsuario.Colaborador, RolUsuario.desde("SUPERUSUARIO"))
        assertSame(RolUsuario.Colaborador, RolUsuario.desde(null))
        assertSame(RolUsuario.Colaborador, RolUsuario.desde(""))
    }

    @Test
    fun `el nombre de cada rol coincide con el que usa el servidor`() {
        assertEquals("ADMIN", RolUsuario.Administrador.nombre)
        assertEquals("GESTOR", RolUsuario.Gestor.nombre)
        assertEquals("ANALISTA", RolUsuario.Analista.nombre)
        assertEquals("COLABORADOR", RolUsuario.Colaborador.nombre)
    }

    @Test
    fun `el administrador puede todo`() {
        val rol = RolUsuario.Administrador
        assertTrue(rol.puedeVerPanel)
        assertTrue(rol.puedeCambiarEstado)
        assertTrue(rol.puedeEliminar)
        assertTrue(rol.puedeAdministrarUsuarios)
    }

    @Test
    fun `el gestor modifica solicitudes pero no administra usuarios`() {
        val rol = RolUsuario.Gestor
        assertTrue(rol.puedeVerPanel)
        assertTrue(rol.puedeCambiarEstado)
        assertTrue(rol.puedeEliminar)
        assertFalse(rol.puedeAdministrarUsuarios)
    }

    @Test
    fun `el analista ve el panel pero no puede modificar nada`() {
        val rol = RolUsuario.Analista
        assertTrue(rol.puedeVerPanel)
        assertFalse(rol.puedeCambiarEstado)
        assertFalse(rol.puedeEliminar)
        assertFalse(rol.puedeAdministrarUsuarios)
    }

    @Test
    fun `el colaborador no ve el panel`() {
        val rol = RolUsuario.Colaborador
        assertFalse(rol.puedeVerPanel)
        assertFalse(rol.puedeCambiarEstado)
        assertFalse(rol.puedeEliminar)
        assertFalse(rol.puedeAdministrarUsuarios)
    }

    // HERENCIA: los 3 roles del personal heredan de Personal, que es quien les da el acceso al panel
    @Test
    fun `los roles del personal heredan el acceso al panel de Personal`() {
        val personal = listOf(RolUsuario.Administrador, RolUsuario.Gestor, RolUsuario.Analista)
        assertTrue(personal.all { it is RolUsuario.Personal })
        assertTrue(personal.all { it.puedeVerPanel })
        assertFalse(RolUsuario.Colaborador is RolUsuario.Personal)
    }

    // POLIMORFISMO: la misma llamada, mensajeDeBienvenida, da un texto distinto según el rol
    @Test
    fun `cada rol responde su propio mensaje de bienvenida`() {
        val roles = listOf(
            RolUsuario.Administrador, RolUsuario.Gestor, RolUsuario.Analista, RolUsuario.Colaborador
        )
        val mensajes = roles.map { it.mensajeDeBienvenida("Ana") }

        assertEquals(4, mensajes.toSet().size)
        assertTrue(mensajes.all { it.contains("Ana") })
        assertTrue(RolUsuario.Analista.mensajeDeBienvenida("Ana").contains("sin modificarlas"))
    }

    @Test
    fun `los permisos listados cambian segun el rol`() {
        assertEquals(6, RolUsuario.Administrador.permisos().size)
        assertEquals(5, RolUsuario.Gestor.permisos().size)
        assertEquals(2, RolUsuario.Analista.permisos().size)
        assertEquals(listOf("Modificar su propio perfil"), RolUsuario.Colaborador.permisos())
        assertNotEquals(RolUsuario.Gestor.permisos(), RolUsuario.Analista.permisos())
    }

    // ===== VISTA POR ROL: cada rol ve solo sus pantallas =====

    private val todosLosRoles = listOf(
        RolUsuario.Administrador, RolUsuario.Gestor, RolUsuario.Analista, RolUsuario.Colaborador
    )

    @Test
    fun `cada rol del personal ve su panel, su cuenta, la configuracion y lo que su permiso le deja`() {
        assertEquals(
            listOf(Pantallas.PANEL, Pantallas.CONTENIDOS, Pantallas.USUARIOS, Pantallas.MI_CUENTA, Pantallas.CONFIGURACION),
            RolUsuario.Administrador.pantallas
        )
        assertEquals(
            listOf(Pantallas.PANEL, Pantallas.CONTENIDOS, Pantallas.MI_CUENTA, Pantallas.CONFIGURACION),
            RolUsuario.Gestor.pantallas
        )
        assertEquals(
            listOf(Pantallas.PANEL, Pantallas.MI_CUENTA, Pantallas.CONFIGURACION),
            RolUsuario.Analista.pantallas
        )
        listOf(RolUsuario.Administrador, RolUsuario.Gestor, RolUsuario.Analista).forEach { rol ->
            assertEquals(Pantallas.PANEL, rol.pantallaInicial)
        }
    }

    @Test
    fun `solo el gestor y el administrador pueden gestionar contenidos`() {
        assertTrue(RolUsuario.Administrador.puedeGestionarContenidos)
        assertTrue(RolUsuario.Gestor.puedeGestionarContenidos)
        assertFalse(RolUsuario.Analista.puedeGestionarContenidos)
        assertFalse(RolUsuario.Colaborador.puedeGestionarContenidos)
        assertTrue(RolUsuario.Gestor.puedeVer(Pantallas.CONTENIDOS))
        assertFalse(RolUsuario.Gestor.puedeVer(Pantallas.USUARIOS))
        assertFalse(RolUsuario.Analista.puedeVer(Pantallas.CONTENIDOS))
        assertFalse(RolUsuario.Colaborador.puedeVer(Pantallas.CONTENIDOS))
        assertFalse(RolUsuario.Colaborador.puedeVer(Pantallas.USUARIOS))
    }

    @Test
    fun `el personal no ve lo del colaborador, como el perfil con foto`() {
        val personal = listOf(RolUsuario.Administrador, RolUsuario.Gestor, RolUsuario.Analista)
        personal.forEach { rol ->
            assertFalse(rol.puedeVer(Pantallas.PERFIL))
            assertFalse(rol.puedeVer(Pantallas.COLABORAR))
            assertFalse(rol.puedeVer(Pantallas.CONTACTO))
            assertFalse(rol.puedeVer(Pantallas.MIS_SOLICITUDES))
            assertFalse(rol.puedeVer(Pantallas.INICIO))
        }
    }

    @Test
    fun `el colaborador no puede abrir el panel del personal`() {
        val rol = RolUsuario.Colaborador
        assertFalse(rol.puedeVer(Pantallas.PANEL))
        assertTrue(rol.puedeVer(Pantallas.PERFIL))
        assertTrue(rol.puedeVer(Pantallas.COLABORAR))
        assertTrue(rol.puedeVer(Pantallas.MI_CUENTA))
        assertEquals(Pantallas.INICIO, rol.pantallaInicial)
    }

    // POLIMORFISMO: la misma pregunta (pantallaInicial) da una respuesta distinta según el rol
    @Test
    fun `la pantalla inicial cambia segun el rol`() {
        assertNotEquals(RolUsuario.Gestor.pantallaInicial, RolUsuario.Colaborador.pantallaInicial)
    }

    @Test
    fun `una pantalla que no existe no la ve ningun rol`() {
        todosLosRoles.forEach { assertFalse(it.puedeVer("Pantalla inventada")) }
    }

    @Test
    fun `todos los roles ven su cuenta y la configuracion`() {
        todosLosRoles.forEach {
            assertTrue(it.puedeVer(Pantallas.MI_CUENTA))
            assertTrue(it.puedeVer(Pantallas.CONFIGURACION))
        }
    }

    @Test
    fun `la pantalla inicial y la barra inferior son pantallas que el rol puede ver`() {
        todosLosRoles.forEach { rol ->
            assertTrue(rol.puedeVer(rol.pantallaInicial))
            assertTrue(rol.barraInferior.all { rol.puedeVer(it) })
        }
    }

    @Test
    fun `las pantallas de cada rol no se repiten`() {
        todosLosRoles.forEach { rol ->
            assertEquals(rol.pantallas.size, rol.pantallas.toSet().size)
        }
    }
}
