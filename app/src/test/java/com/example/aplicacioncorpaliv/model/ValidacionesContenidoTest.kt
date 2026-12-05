package com.example.aplicacioncorpaliv.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Reglas de los textos que escribe el gestor al crear programas y productos
class ValidacionesContenidoTest {

    @Test
    fun `un texto obligatorio vacio o en blanco da error`() {
        assertEquals("El nombre es obligatorio", Validaciones.textoContenido("", "El nombre", 120, true))
        assertEquals("El nombre es obligatorio", Validaciones.textoContenido("   ", "El nombre", 120, true))
    }

    @Test
    fun `un texto opcional vacio es valido`() {
        assertNull(Validaciones.textoContenido("", "La descripción", 500, false))
    }

    @Test
    fun `un texto que supera el maximo da error con el largo permitido`() {
        val largo = "a".repeat(121)
        assertEquals(
            "El nombre no puede superar los 120 caracteres",
            Validaciones.textoContenido(largo, "El nombre", 120, true)
        )
    }

    @Test
    fun `un texto justo en el maximo es valido`() {
        assertNull(Validaciones.textoContenido("a".repeat(120), "El nombre", 120, true))
    }
}
