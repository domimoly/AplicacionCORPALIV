package com.example.aplicacioncorpaliv.data

import com.example.aplicacioncorpaliv.data.remote.AdminApi
import com.example.aplicacioncorpaliv.data.remote.RetrofitInstance
import com.example.aplicacioncorpaliv.model.RolInfo
import com.example.aplicacioncorpaliv.model.UsuarioAdmin
import com.example.aplicacioncorpaliv.model.UsuarioRequest

// REPOSITORIO DE LA ADMINISTRACIÓN DE USUARIOS: habla con ms-admin (puerto 9093). Solo el rol ADMIN tiene permiso.
// EXPLICAR: igual que en la gestión de contenidos, 'guardarUsuario' CREA (POST) si el id es null y MODIFICA (PUT) si trae un número.
class UsuariosRepository(
    private val adminApi: AdminApi = RetrofitInstance.admin
) {
    suspend fun listarUsuarios(token: String): List<UsuarioAdmin> = adminApi.getUsuarios(bearer(token))

    suspend fun listarRoles(token: String): List<RolInfo> = adminApi.getRoles(bearer(token))

    suspend fun guardarUsuario(token: String, id: Int?, datos: UsuarioRequest): UsuarioAdmin =
        if (id == null) {
            adminApi.crearUsuario(bearer(token), datos)
        } else {
            adminApi.actualizarUsuario(bearer(token), id.toLong(), datos)
        }

    private fun bearer(token: String) = "Bearer $token"
}
