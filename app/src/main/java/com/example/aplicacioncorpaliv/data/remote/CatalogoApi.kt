package com.example.aplicacioncorpaliv.data.remote

import com.example.aplicacioncorpaliv.model.Categoria
import com.example.aplicacioncorpaliv.model.ProductoAdmin
import com.example.aplicacioncorpaliv.model.ProductoRequest
import com.example.aplicacioncorpaliv.model.ProductoServicio
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints de ms-catalogo (puerto 9094): los dos primeros son públicos; los de gestión piden el token del gestor
interface CatalogoApi {
    @GET("productos")
    suspend fun getProductos(): List<ProductoServicio>

    @GET("categorias")
    suspend fun getCategorias(): List<Categoria>

    // GESTIÓN (solo con token de gestor o administrador): '/admin' entrega también los productos no publicados
    @GET("productos/admin")
    suspend fun getProductosAdmin(@Header("Authorization") token: String): List<ProductoAdmin>

    @POST("productos")
    suspend fun crearProducto(
        @Header("Authorization") token: String,
        @Body datos: ProductoRequest
    ): ProductoAdmin

    @PUT("productos/{id}")
    suspend fun actualizarProducto(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body datos: ProductoRequest
    ): ProductoAdmin
}
