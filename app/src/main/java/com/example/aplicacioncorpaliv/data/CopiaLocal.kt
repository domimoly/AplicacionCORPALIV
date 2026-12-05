package com.example.aplicacioncorpaliv.data

import com.google.gson.Gson
import java.io.IOException
import java.lang.reflect.Type
import retrofit2.HttpException

// Pide los datos al servidor y los guarda en el teléfono; si el servidor no responde, entrega la última copia guardada.
// EXPLICAR: 'pedir' es la llamada al servidor. Si sale bien, se guarda la copia y se devuelve lo del servidor.
// Si falla por falta de conexión (IOException) o por un error del servidor (HttpException) se busca la copia guardada.
// Si tampoco hay copia, se vuelve a lanzar el error y el ViewModel muestra sus datos de respaldo con el aviso.
// 'copias' puede ser null (por ejemplo en los tests): entonces no se guarda nada y el error pasa tal cual.
// AVANZADO: 'tipo' le dice a Gson qué clase de lista debe armar al leer el texto guardado (por ejemplo List<Programa>).
internal suspend fun <T> conCopiaLocal(
    copias: CacheContenidoDao?,
    clave: String,
    tipo: Type,
    pedir: suspend () -> T
): T {
    val gson = Gson()
    try {
        val datos = pedir()
        copias?.guardar(CacheContenido(clave, gson.toJson(datos)))
        return datos
    } catch (e: IOException) {
        return copiaGuardada(copias, clave, tipo, gson) ?: throw e
    } catch (e: HttpException) {
        return copiaGuardada(copias, clave, tipo, gson) ?: throw e
    }
}

private suspend fun <T> copiaGuardada(copias: CacheContenidoDao?, clave: String, tipo: Type, gson: Gson): T? {
    val guardada = copias?.obtener(clave) ?: return null
    return gson.fromJson<T>(guardada.json, tipo)
}
