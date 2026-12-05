package com.example.aplicacioncorpaliv.data

import com.example.aplicacioncorpaliv.data.remote.CatalogoApi
import com.example.aplicacioncorpaliv.data.remote.ContenidosApi
import com.example.aplicacioncorpaliv.model.Categoria
import com.example.aplicacioncorpaliv.model.ProductoAdmin
import com.example.aplicacioncorpaliv.model.ProductoRequest
import com.example.aplicacioncorpaliv.model.ProgramaAdmin
import com.example.aplicacioncorpaliv.model.ProgramaRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

// EXPLICAR: se prueba que el repositorio envíe el token con el formato "Bearer ..." y que elija bien entre CREAR (POST)
// y MODIFICAR (PUT) según tenga o no 'id'. Las dos APIs son falsas (mock): no se necesita servidor.
class ContenidosAdminRepositoryTest {

    private val contenidosApi = mockk<ContenidosApi>()
    private val catalogoApi = mockk<CatalogoApi>()
    private val repositorio = ContenidosAdminRepository(contenidosApi, catalogoApi)

    private val programa = ProgramaAdmin(1, "Programa Prueba", "Resumen", estadoPublicacion = "PUBLICADO")
    private val producto = ProductoAdmin(1, 2, "Producto Prueba", precioReferencial = "$1.000")
    private val datosPrograma = ProgramaRequest("Programa Prueba", "Resumen", null, null, null, "BORRADOR")
    private val datosProducto = ProductoRequest(2, "Producto Prueba", null, null, null, null, true, false)

    @Test
    fun `listarProgramas envia el token con el formato Bearer`() = runTest {
        coEvery { contenidosApi.getProgramasAdmin("Bearer token-falso") } returns listOf(programa)

        assertEquals(listOf(programa), repositorio.listarProgramas("token-falso"))
    }

    @Test
    fun `listarProductos pide la lista de gestion al catalogo`() = runTest {
        coEvery { catalogoApi.getProductosAdmin("Bearer token-falso") } returns listOf(producto)

        assertEquals(listOf(producto), repositorio.listarProductos("token-falso"))
    }

    @Test
    fun `listarCategorias no necesita token`() = runTest {
        val categorias = listOf(Categoria(1, "Bienestar", "PRODUCTO"))
        coEvery { catalogoApi.getCategorias() } returns categorias

        assertEquals(categorias, repositorio.listarCategorias())
    }

    @Test
    fun `un programa sin id se crea y uno con id se modifica`() = runTest {
        coEvery { contenidosApi.crearPrograma("Bearer t", datosPrograma) } returns programa
        coEvery { contenidosApi.actualizarPrograma("Bearer t", 5L, datosPrograma) } returns programa

        repositorio.guardarPrograma("t", null, datosPrograma)
        repositorio.guardarPrograma("t", 5, datosPrograma)

        coVerify(exactly = 1) { contenidosApi.crearPrograma("Bearer t", datosPrograma) }
        coVerify(exactly = 1) { contenidosApi.actualizarPrograma("Bearer t", 5L, datosPrograma) }
    }

    @Test
    fun `un producto sin id se crea y uno con id se modifica`() = runTest {
        coEvery { catalogoApi.crearProducto("Bearer t", datosProducto) } returns producto
        coEvery { catalogoApi.actualizarProducto("Bearer t", 8L, datosProducto) } returns producto

        repositorio.guardarProducto("t", null, datosProducto)
        repositorio.guardarProducto("t", 8, datosProducto)

        coVerify(exactly = 1) { catalogoApi.crearProducto("Bearer t", datosProducto) }
        coVerify(exactly = 1) { catalogoApi.actualizarProducto("Bearer t", 8L, datosProducto) }
    }
}
