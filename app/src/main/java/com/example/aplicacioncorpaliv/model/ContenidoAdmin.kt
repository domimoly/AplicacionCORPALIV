package com.example.aplicacioncorpaliv.model

// DATOS DE LA GESTIÓN DE CONTENIDOS (los usa el gestor y el administrador para crear y editar programas y productos).
// EXPLICAR: son iguales a lo que responde el servidor, pero con el estado de publicación, que la parte pública no muestra.
// 'Request' = lo que la app ENVÍA al servidor al guardar. No lleva 'id': el número lo pone el servidor al crear.

data class ProgramaAdmin(
    val id: Int,
    val nombre: String,
    val resumen: String,
    val descripcion: String? = null,
    val categoria: String? = null,
    val imagenUrl: String? = null,
    // BORRADOR = todavía no se ve en la app. PUBLICADO = lo ve cualquier persona
    val estadoPublicacion: String = "BORRADOR"
)

data class ProgramaRequest(
    val nombre: String,
    val resumen: String,
    val descripcion: String?,
    val categoria: String?,
    val imagenUrl: String?,
    val estadoPublicacion: String
)

data class ProductoAdmin(
    val id: Int,
    val categoriaId: Int,
    val nombre: String,
    val descripcion: String? = null,
    val imagenUrl: String? = null,
    val precioReferencial: String? = null,
    val modalidadConsulta: String? = null,
    val disponible: Boolean = false,
    val publicado: Boolean = false
)

data class ProductoRequest(
    val categoriaId: Int,
    val nombre: String,
    val descripcion: String?,
    val imagenUrl: String?,
    val precioReferencial: String?,
    val modalidadConsulta: String?,
    val disponible: Boolean,
    val publicado: Boolean
)

object EstadoPublicacion {
    const val BORRADOR = "BORRADOR"
    const val PUBLICADO = "PUBLICADO"
}
