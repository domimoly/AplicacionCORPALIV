package com.example.aplicacioncorpaliv.data

import com.example.aplicacioncorpaliv.data.remote.ContenidosApi
import com.example.aplicacioncorpaliv.data.remote.RetrofitInstance
import com.example.aplicacioncorpaliv.model.HistoriaImpacto
import com.example.aplicacioncorpaliv.model.IndicadorImpacto
import com.example.aplicacioncorpaliv.model.Programa
import com.google.gson.reflect.TypeToken

// REPOSITORIO: el intermediario entre los ViewModel y el microservicio ms-contenidos (igual que PostRepository del ejemplo).
// EXPLICAR: el ViewModel no sabe de Retrofit; solo le pide los datos a este repositorio.
// La 'api' se recibe por parámetro (con un valor por defecto) para poder reemplazarla por una falsa en los tests unitarios.
// EXPLICAR: 'copias' guarda en el teléfono lo último que respondió el servidor (ver CopiaLocal.kt). Así, si no hay internet,
// se siguen viendo los programas, las historias y los indicadores que se descargaron antes.
class ContenidosRepository(
    private val api: ContenidosApi = RetrofitInstance.contenidos,
    private val copias: CacheContenidoDao? = null
) {
    suspend fun getProgramas(): List<Programa> =
        conCopiaLocal(copias, "programas", object : TypeToken<List<Programa>>() {}.type) { api.getProgramas() }

    suspend fun getHistorias(): List<HistoriaImpacto> =
        conCopiaLocal(copias, "historias", object : TypeToken<List<HistoriaImpacto>>() {}.type) { api.getHistorias() }

    suspend fun getIndicadores(): List<IndicadorImpacto> =
        conCopiaLocal(copias, "indicadores", object : TypeToken<List<IndicadorImpacto>>() {}.type) { api.getIndicadores() }
}
