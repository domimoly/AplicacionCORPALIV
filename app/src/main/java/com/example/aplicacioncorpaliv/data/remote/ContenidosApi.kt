package com.example.aplicacioncorpaliv.data.remote

import com.example.aplicacioncorpaliv.model.HistoriaImpacto
import com.example.aplicacioncorpaliv.model.IndicadorImpacto
import com.example.aplicacioncorpaliv.model.Programa
import com.example.aplicacioncorpaliv.model.ProgramaAdmin
import com.example.aplicacioncorpaliv.model.ProgramaRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// EXPLICAR: una interfaz de Retrofit describe los endpoints del microservicio. Cada función es UNA llamada:
// @GET("programas") significa "pide a http://.../programas". 'suspend' = se ejecuta sin congelar la pantalla.
// Estos tres endpoints son públicos (no piden token) y solo devuelven lo que está PUBLICADO.
interface ContenidosApi {
    @GET("programas")
    suspend fun getProgramas(): List<Programa>

    @GET("historias")
    suspend fun getHistorias(): List<HistoriaImpacto>

    @GET("indicadores")
    suspend fun getIndicadores(): List<IndicadorImpacto>

    // GESTIÓN (solo con token de gestor o administrador). EXPLICAR: '/admin' entrega también los borradores.
    // @Header("Authorization") envía el token con el formato "Bearer <token>". @Path reemplaza {id} en la dirección.
    @GET("programas/admin")
    suspend fun getProgramasAdmin(@Header("Authorization") token: String): List<ProgramaAdmin>

    @POST("programas")
    suspend fun crearPrograma(
        @Header("Authorization") token: String,
        @Body datos: ProgramaRequest
    ): ProgramaAdmin

    @PUT("programas/{id}")
    suspend fun actualizarPrograma(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body datos: ProgramaRequest
    ): ProgramaAdmin
}
