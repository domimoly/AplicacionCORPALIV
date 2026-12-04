package com.example.aplicacioncorpaliv.data

import com.example.aplicacioncorpaliv.data.remote.AdminApi
import com.example.aplicacioncorpaliv.data.remote.RetrofitInstance
import com.example.aplicacioncorpaliv.data.remote.VinculacionApi
import com.example.aplicacioncorpaliv.model.CambioEstado
import com.example.aplicacioncorpaliv.model.LoginRequest
import com.example.aplicacioncorpaliv.model.LoginResponse
import com.example.aplicacioncorpaliv.model.MensajeResponse
import com.example.aplicacioncorpaliv.model.PerfilRequest
import com.example.aplicacioncorpaliv.model.PerfilResponse
import com.example.aplicacioncorpaliv.model.RecuperarRequest
import com.example.aplicacioncorpaliv.model.RecuperarResponse
import com.example.aplicacioncorpaliv.model.RegistroRequest
import com.example.aplicacioncorpaliv.model.RestablecerRequest
import com.example.aplicacioncorpaliv.model.Solicitud

// REPOSITORIO DE LA CUENTA Y DEL GESTOR: habla con ms-admin (login, registro, recuperar clave, perfil) y con ms-vinculacion (solicitudes).
// EXPLICAR: ya no hay una clave de demostración dentro de la app. La clave se envía al servidor (ms-admin), que la compara
// con la guardada (cifrada con BCrypt) y, si es correcta, devuelve un TOKEN JWT. Ese token se envía en cada llamada
// del gestor con el formato "Bearer <token>" para demostrar que ya inició sesión.
class GestorRepository(
    private val adminApi: AdminApi = RetrofitInstance.admin,
    private val vinculacionApi: VinculacionApi = RetrofitInstance.vinculacion
) {
    suspend fun iniciarSesion(correo: String, clave: String): LoginResponse {
        return adminApi.login(LoginRequest(correo.trim().lowercase(), clave))
    }

    // Crea la cuenta (el servidor la deja siempre como COLABORADOR) y devuelve la sesión iniciada, igual que el login
    suspend fun registrar(nombre: String, correo: String, clave: String): LoginResponse {
        return adminApi.registrar(RegistroRequest(nombre.trim(), correo.trim().lowercase(), clave))
    }

    // Recuperar la clave, paso 1: el servidor genera un código de 6 dígitos
    suspend fun solicitarCodigo(correo: String): RecuperarResponse {
        return adminApi.recuperar(RecuperarRequest(correo.trim().lowercase()))
    }

    // Recuperar la clave, paso 2: se envía el código y la clave nueva
    suspend fun restablecerClave(correo: String, codigo: String, nuevaClave: String): MensajeResponse {
        return adminApi.restablecer(RestablecerRequest(correo.trim().lowercase(), codigo.trim(), nuevaClave))
    }

    // Modifica el perfil de quien tiene la sesión. Si la clave viene vacía se envía null (así el servidor no la toca)
    suspend fun actualizarPerfil(token: String, nombre: String, claveActual: String, nuevaClave: String): PerfilResponse {
        val datos = PerfilRequest(
            nombre = nombre.trim(),
            claveActual = claveActual.ifBlank { null },
            nuevaClave = nuevaClave.ifBlank { null }
        )
        return adminApi.actualizarPerfil(bearer(token), datos)
    }

    suspend fun listar(token: String): List<Solicitud> = vinculacionApi.listar(bearer(token))

    suspend fun cambiarEstado(token: String, id: Int, estado: String, observacion: String): Solicitud {
        return vinculacionApi.cambiarEstado(bearer(token), id.toLong(), CambioEstado(estado, observacion.trim()))
    }

    suspend fun eliminar(token: String, id: Int) {
        vinculacionApi.eliminar(bearer(token), id.toLong())
    }

    private fun bearer(token: String) = "Bearer $token"
}
