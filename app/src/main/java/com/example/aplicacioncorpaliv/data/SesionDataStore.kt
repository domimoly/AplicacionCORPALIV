package com.example.aplicacioncorpaliv.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStoreSesion by preferencesDataStore(
    name = "preferencias_sesion"
)

// Los datos de la sesión que se guardan en el teléfono: el token que entregó el servidor y quién es la persona.
data class SesionGuardada(
    val token: String,
    val nombre: String,
    val correo: String,
    val rol: String
)

// SESIÓN GUARDADA con DataStore (el mismo recurso que PerfilDataStore).
// EXPLICAR: antes el token vivía solo en memoria y se perdía al cerrar la app. Ahora se guarda aquí al iniciar sesión o registrarse,
// se lee al abrir la app y se borra al cerrar sesión. Así la persona no tiene que ingresar otra vez cada vez que abre la app.
// Si el token ya venció (dura 8 horas), el servidor responde 401 en la primera consulta y GestorViewModel cierra la sesión solo.
// AVANZADO: en una app real el token se guardaría cifrado (Android Keystore). Aquí basta con DataStore porque es un proyecto académico.
class SesionDataStore(private val context: Context) {

    companion object {
        private val TOKEN = stringPreferencesKey("sesion_token")
        private val NOMBRE = stringPreferencesKey("sesion_nombre")
        private val CORREO = stringPreferencesKey("sesion_correo")
        private val ROL = stringPreferencesKey("sesion_rol")
    }

    // Devuelve la sesión guardada, o null si no hay ninguna (o si quedó incompleta)
    suspend fun cargar(): SesionGuardada? {
        val preferencias = context.dataStoreSesion.data.first()
        val token = preferencias[TOKEN] ?: return null
        val rol = preferencias[ROL] ?: return null
        return SesionGuardada(
            token = token,
            nombre = preferencias[NOMBRE] ?: "",
            correo = preferencias[CORREO] ?: "",
            rol = rol
        )
    }

    suspend fun guardar(sesion: SesionGuardada) {
        context.dataStoreSesion.edit { preferencias ->
            preferencias[TOKEN] = sesion.token
            preferencias[NOMBRE] = sesion.nombre
            preferencias[CORREO] = sesion.correo
            preferencias[ROL] = sesion.rol
        }
    }

    // Se usa al cerrar sesión: deja el DataStore sin datos de la sesión
    suspend fun borrar() {
        context.dataStoreSesion.edit { preferencias -> preferencias.clear() }
    }
}
