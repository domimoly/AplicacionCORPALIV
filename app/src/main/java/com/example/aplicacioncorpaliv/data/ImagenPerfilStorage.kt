package com.example.aplicacioncorpaliv.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// GUARDAR LA IMAGEN DEL PERFIL en la memoria interna de la app.
// EXPLICAR: la foto de la cámara queda en una carpeta temporal y la de la galería es un permiso prestado que se pierde al cerrar la app.
// Por eso aquí se COPIA la imagen a una carpeta propia de la app (filesDir). El nombre del archivo se guarda en DataStore (PerfilDataStore)
// y al abrir la app se vuelve a mostrar.
class ImagenPerfilStorage(private val context: Context) {

    // Copia la imagen elegida y devuelve la ruta del archivo copiado (null si no se pudo copiar).
    // withContext(Dispatchers.IO) hace el trabajo de archivos fuera del hilo principal, para que la pantalla no se trabe.
    suspend fun copiar(origen: Uri): String? = withContext(Dispatchers.IO) {
        try {
            // Cada imagen tiene un nombre nuevo (con la hora), así la pantalla nota que cambió y no muestra la anterior
            val destino = File(context.filesDir, "perfil_${System.currentTimeMillis()}.jpg")
            val entrada = context.contentResolver.openInputStream(origen) ?: return@withContext null
            entrada.use { lectura ->
                destino.outputStream().use { escritura -> lectura.copyTo(escritura) }
            }
            // Se borran las imágenes de perfil anteriores para no llenar el teléfono
            context.filesDir.listFiles { archivo -> archivo.name.startsWith("perfil_") && archivo != destino }
                ?.forEach { it.delete() }
            destino.absolutePath
        } catch (e: IOException) {
            null
        }
    }

    // Convierte la ruta guardada en una dirección (Uri) para mostrarla. Si el archivo ya no existe devuelve null.
    fun comoUri(ruta: String): Uri? {
        val archivo = File(ruta)
        return if (archivo.exists()) Uri.fromFile(archivo) else null
    }
}
