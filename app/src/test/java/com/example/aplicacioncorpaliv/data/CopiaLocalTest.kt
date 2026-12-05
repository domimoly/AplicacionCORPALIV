package com.example.aplicacioncorpaliv.data

import com.example.aplicacioncorpaliv.errorHttp
import com.example.aplicacioncorpaliv.model.Programa
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import java.io.IOException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

// EXPLICAR: se prueba la copia guardada en el teléfono. El DAO es un 'mock' (falso): así no se necesita una base de datos real.
class CopiaLocalTest {

    private val copias = mockk<CacheContenidoDao>()
    private val tipo = object : TypeToken<List<Programa>>() {}.type
    private val programas = listOf(Programa(1, "Programa Prueba", "Resumen", "Descripción", "Educación"))

    @Test
    fun `si el servidor responde guarda la copia y entrega lo del servidor`() = runTest {
        val guardada = slot<CacheContenido>()
        coEvery { copias.guardar(capture(guardada)) } returns Unit

        val resultado = conCopiaLocal(copias, "programas", tipo) { programas }

        assertEquals(programas, resultado)
        assertEquals("programas", guardada.captured.clave)
        assertEquals(Gson().toJson(programas), guardada.captured.json)
    }

    @Test
    fun `sin conexion entrega la ultima copia guardada`() = runTest {
        coEvery { copias.obtener("programas") } returns CacheContenido("programas", Gson().toJson(programas))

        // EXPLICAR: se indica <List<Programa>> porque, si el bloque solo lanza un error, Kotlin no puede adivinar el tipo
        val resultado = conCopiaLocal<List<Programa>>(copias, "programas", tipo) { throw IOException("sin internet") }

        assertEquals(programas, resultado)
    }

    @Test
    fun `si el servidor responde con error tambien entrega la copia guardada`() = runTest {
        coEvery { copias.obtener("programas") } returns CacheContenido("programas", Gson().toJson(programas))

        val resultado = conCopiaLocal<List<Programa>>(copias, "programas", tipo) { throw errorHttp(503) }

        assertEquals(programas, resultado)
    }

    @Test
    fun `sin conexion y sin copia vuelve a lanzar el error`() {
        coEvery { copias.obtener("programas") } returns null

        assertThrows(IOException::class.java) {
            runBlocking {
                conCopiaLocal<List<Programa>>(copias, "programas", tipo) { throw IOException("sin internet") }
            }
        }
    }

    @Test
    fun `sin DAO no guarda nada y el error pasa tal cual`() {
        assertThrows(IOException::class.java) {
            runBlocking {
                conCopiaLocal<List<Programa>>(null, "programas", tipo) { throw IOException("sin internet") }
            }
        }
        coVerify(exactly = 0) { copias.guardar(any()) }
    }
}
