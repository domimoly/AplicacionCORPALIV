package com.example.aplicacioncorpaliv.model

// DATOS DE LA ADMINISTRACIÓN DE USUARIOS (solo la usa el rol ADMIN). Son iguales a lo que responde ms-admin.
// EXPLICAR: 'rol' llega como texto ("GESTOR", "ANALISTA"...). Al crear o editar se envía el NÚMERO del rol (rolId),
// que se saca de la lista de roles que entrega el servidor.

data class UsuarioAdmin(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String,
    val activo: Boolean
)

data class RolInfo(
    val id: Int,
    val nombre: String,
    val descripcion: String? = null
)

// 'clave' va null cuando no se quiere cambiar (al editar): así el servidor deja la clave que ya tenía
data class UsuarioRequest(
    val nombre: String,
    val correo: String,
    val clave: String?,
    val rolId: Int,
    val activo: Boolean
)
