package com.example.aplicacioncorpaliv.data.remote

import com.example.aplicacioncorpaliv.model.LoginRequest
import com.example.aplicacioncorpaliv.model.LoginResponse
import com.example.aplicacioncorpaliv.model.MensajeResponse
import com.example.aplicacioncorpaliv.model.PerfilRequest
import com.example.aplicacioncorpaliv.model.PerfilResponse
import com.example.aplicacioncorpaliv.model.RecuperarRequest
import com.example.aplicacioncorpaliv.model.RecuperarResponse
import com.example.aplicacioncorpaliv.model.RegistroRequest
import com.example.aplicacioncorpaliv.model.RestablecerRequest
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

// Endpoints de ms-admin (puerto 9093): la cuenta de la persona.
// EXPLICAR: login, registro, recuperar y restablecer son PÚBLICOS (todavía no hay sesión). El perfil necesita el token:
// @Header("Authorization") lo envía con el formato "Bearer <token>". Login y registro devuelven el token JWT.
interface AdminApi {
    @POST("auth/login")
    suspend fun login(@Body datos: LoginRequest): LoginResponse

    @POST("auth/registro")
    suspend fun registrar(@Body datos: RegistroRequest): LoginResponse

    @POST("auth/recuperar")
    suspend fun recuperar(@Body datos: RecuperarRequest): RecuperarResponse

    @POST("auth/restablecer")
    suspend fun restablecer(@Body datos: RestablecerRequest): MensajeResponse

    @PUT("auth/perfil")
    suspend fun actualizarPerfil(
        @Header("Authorization") token: String,
        @Body datos: PerfilRequest
    ): PerfilResponse
}
