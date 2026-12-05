package com.example.aplicacioncorpaliv.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

// COPIA GUARDADA EN EL TELÉFONO de lo que responde el servidor (programas, productos, historias e indicadores).
// EXPLICAR: cada vez que el servidor responde bien, la respuesta se guarda aquí como texto (JSON) con un nombre ('clave'),
// por ejemplo 'programas'. Si después no hay internet, se muestra la última copia guardada. Si se guarda otra vez con la
// misma clave, reemplaza a la anterior (OnConflictStrategy.REPLACE).
@Entity(tableName = "cache_contenido")
data class CacheContenido(
    @PrimaryKey val clave: String,
    val json: String,
    val guardadoEn: Long = System.currentTimeMillis()
)

// DAO = las operaciones sobre la tabla 'cache_contenido': guardar y buscar por clave
@Dao
interface CacheContenidoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(copia: CacheContenido)

    // Devuelve null si todavía no hay nada guardado con esa clave
    @Query("SELECT * FROM cache_contenido WHERE clave = :clave")
    suspend fun obtener(clave: String): CacheContenido?
}
