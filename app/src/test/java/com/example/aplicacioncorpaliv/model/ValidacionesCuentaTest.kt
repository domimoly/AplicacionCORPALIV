package com.example.aplicacioncorpaliv.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas de las reglas de la cuenta: clave, confirmación de la clave y código de recuperación.
class ValidacionesCuentaTest {

    @Test
    fun `la clave es obligatoria`() {
        assertEquals("La clave es obligatoria", Validaciones.clave(""))
        assertEquals("La clave es obligatoria", Validaciones.clave("   "))
    }

    @Test
    fun `la clave necesita al menos 8 caracteres`() {
        assertEquals("La clave debe tener al menos 8 caracteres", Validaciones.clave("1234567"))
        assertNull(Validaciones.clave("12345678"))
    }

    @Test
    fun `la clave no puede superar los 60 caracteres`() {
        assertNull(Validaciones.clave("a".repeat(60)))
        assertEquals("La clave no puede superar los 60 caracteres", Validaciones.clave("a".repeat(61)))
    }

    @Test
    fun `las dos claves deben coincidir`() {
        assertNull(Validaciones.confirmacionClave("Clave1234", "Clave1234"))
        assertEquals("Las claves no coinciden", Validaciones.confirmacionClave("Clave1234", "clave1234"))
    }

    @Test
    fun `el codigo de recuperacion tiene 6 digitos`() {
        assertNull(Validaciones.codigoRecuperacion("123456"))
        assertNull(Validaciones.codigoRecuperacion(" 004821 "))
        assertEquals("Escribe el código de 6 dígitos", Validaciones.codigoRecuperacion(""))
        assertEquals("El código tiene 6 dígitos", Validaciones.codigoRecuperacion("12345"))
        assertEquals("El código tiene 6 dígitos", Validaciones.codigoRecuperacion("1234567"))
        assertEquals("El código tiene 6 dígitos", Validaciones.codigoRecuperacion("12a456"))
    }
}
