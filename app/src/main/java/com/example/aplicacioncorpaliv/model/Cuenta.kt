package com.example.aplicacioncorpaliv.model

// DATOS que se envían y reciben de ms-admin para la cuenta propia: registro, recuperar clave y perfil.
// Gson convierte estas clases a JSON y viceversa (los nombres de los campos coinciden con los del backend).

// POST /auth/registro. No lleva rol: el servidor siempre crea la cuenta como COLABORADOR
data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val clave: String
)

// POST /auth/recuperar (paso 1)
data class RecuperarRequest(
    val correo: String
)

// 'codigoDemo' solo viene en modo demostración (el proyecto no tiene servicio de correo)
data class RecuperarResponse(
    val mensaje: String,
    val codigoDemo: String? = null
)

// POST /auth/restablecer (paso 2)
data class RestablecerRequest(
    val correo: String,
    val codigo: String,
    val nuevaClave: String
)

data class MensajeResponse(
    val mensaje: String
)

// PUT /auth/perfil. La clave nueva es opcional: si va, hay que enviar también la clave actual.
// Gson no envía los campos que son null, así que el servidor solo recibe lo que se quiere cambiar
data class PerfilRequest(
    val nombre: String,
    val claveActual: String? = null,
    val nuevaClave: String? = null
)

data class PerfilResponse(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String,
    val activo: Boolean = true
)

// Las 3 formas que tiene la pantalla de acceso cuando todavía no hay sesión
enum class ModoAcceso { LOGIN, REGISTRO, RECUPERAR }
