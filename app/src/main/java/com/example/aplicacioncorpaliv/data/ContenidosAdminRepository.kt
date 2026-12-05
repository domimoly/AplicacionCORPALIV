package com.example.aplicacioncorpaliv.data

import com.example.aplicacioncorpaliv.data.remote.CatalogoApi
import com.example.aplicacioncorpaliv.data.remote.ContenidosApi
import com.example.aplicacioncorpaliv.data.remote.RetrofitInstance
import com.example.aplicacioncorpaliv.model.Categoria
import com.example.aplicacioncorpaliv.model.ProductoAdmin
import com.example.aplicacioncorpaliv.model.ProductoRequest
import com.example.aplicacioncorpaliv.model.ProgramaAdmin
import com.example.aplicacioncorpaliv.model.ProgramaRequest

// REPOSITORIO DE LA GESTIÓN DE CONTENIDOS: lo usa el gestor (o el administrador) para ver todos los programas y productos
// (también los borradores), crearlos y editarlos. Los programas están en ms-contenidos y los productos en ms-catalogo.
// EXPLICAR: 'guardar...' recibe el id: si es null se CREA uno nuevo (POST) y si trae un número se MODIFICA ese (PUT).
// El servidor revisa el token y el rol: si no es gestor ni administrador responde 403.
class ContenidosAdminRepository(
    private val contenidosApi: ContenidosApi = RetrofitInstance.contenidos,
    private val catalogoApi: CatalogoApi = RetrofitInstance.catalogo
) {
    suspend fun listarProgramas(token: String): List<ProgramaAdmin> =
        contenidosApi.getProgramasAdmin(bearer(token))

    suspend fun listarProductos(token: String): List<ProductoAdmin> =
        catalogoApi.getProductosAdmin(bearer(token))

    // Las categorías son públicas: sirven para elegir la categoría de un producto
    suspend fun listarCategorias(): List<Categoria> = catalogoApi.getCategorias()

    suspend fun guardarPrograma(token: String, id: Int?, datos: ProgramaRequest): ProgramaAdmin =
        if (id == null) {
            contenidosApi.crearPrograma(bearer(token), datos)
        } else {
            contenidosApi.actualizarPrograma(bearer(token), id.toLong(), datos)
        }

    suspend fun guardarProducto(token: String, id: Int?, datos: ProductoRequest): ProductoAdmin =
        if (id == null) {
            catalogoApi.crearProducto(bearer(token), datos)
        } else {
            catalogoApi.actualizarProducto(bearer(token), id.toLong(), datos)
        }

    private fun bearer(token: String) = "Bearer $token"
}
