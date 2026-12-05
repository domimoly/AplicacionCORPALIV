package com.example.aplicacioncorpaliv.model

// NOMBRES DE LAS PANTALLAS: son los mismos textos que usa el 'when' de App.kt, el menú lateral y la barra inferior.
// EXPLICAR: se guardan en constantes para no equivocarse al escribirlos en varios archivos.
object Pantallas {
    const val INICIO = "Inicio"
    const val QUIENES_SOMOS = "Quiénes somos"
    const val PROGRAMAS = "Programas"
    const val PRODUCTOS = "Productos"
    const val IMPACTO = "Impacto"
    const val COLABORAR = "Colaborar"
    const val MIS_SOLICITUDES = "Mis solicitudes"
    const val PERFIL = "Perfil"
    const val CONTACTO = "Contacto"
    const val PANEL = "Panel"
    const val CONTENIDOS = "Contenidos"
    const val USUARIOS = "Usuarios"
    const val MI_CUENTA = "Mi cuenta"
    const val CONFIGURACION = "Configuración"
}

// ROLES DE USUARIO con HERENCIA y POLIMORFISMO (programación orientada a objetos).
// EXPLICAR:
//  - HERENCIA: RolUsuario es la clase "padre". Personal hereda de RolUsuario (y deja entrar al panel).
//    Administrador, Gestor y Analista heredan de Personal; Colaborador hereda directo de RolUsuario.
//  - POLIMORFISMO: cada rol REDEFINE (override) lo que puede hacer y su mensaje de bienvenida. La pantalla no pregunta
//    "¿eres ADMIN?"; solo pregunta "rol.puedeEliminar" o llama "rol.mensajeDeBienvenida(...)" y cada rol responde distinto.
//  - VISTA POR ROL: cada rol también redefine QUÉ PANTALLAS VE (pantallas, pantallaInicial y barraInferior). El menú y la
//    navegación de la app solo muestran esas pantallas, así que cada rol tiene su propia vista.
//  - sealed class: la lista de roles es cerrada (solo estos 4), así Kotlin avisa si falta un caso en un 'when'.
// Los permisos de aquí son solo para MOSTRAR u OCULTAR botones. La seguridad real está en el backend:
// aunque alguien forzara un botón, el servidor responde 403 si su rol no tiene permiso.
sealed class RolUsuario(val nombre: String, val titulo: String) {

    // Por defecto un rol no puede nada. Cada subclase redefine solo lo que SÍ puede (override)
    open val puedeVerPanel: Boolean = false
    open val puedeCambiarEstado: Boolean = false
    open val puedeEliminar: Boolean = false
    open val puedeAdministrarUsuarios: Boolean = false
    // Crear y editar los programas y productos que ve el público (pantalla Contenidos)
    open val puedeGestionarContenidos: Boolean = false

    // Cada rol responde con su propio texto
    abstract fun mensajeDeBienvenida(nombreUsuario: String): String

    // VISTA DEL ROL (abstract: cada rol está obligado a decir qué ve)
    // - pantallas: todas las pantallas a las que puede entrar (la app no le deja abrir otras)
    // - pantallaInicial: la primera que ve al iniciar sesión
    // - barraInferior: las pantallas que van en la barra de abajo
    abstract val pantallas: List<String>
    abstract val pantallaInicial: String
    abstract val barraInferior: List<String>

    // true si este rol puede abrir esa pantalla
    fun puedeVer(pantalla: String): Boolean = pantalla in pantallas

    // Lista legible de lo que puede hacer. Usa las propiedades redefinidas: por eso el resultado cambia según el rol
    fun permisos(): List<String> = buildList {
        if (puedeVerPanel) add("Ver las solicitudes")
        if (puedeCambiarEstado) add("Cambiar el estado de las solicitudes")
        if (puedeEliminar) add("Eliminar solicitudes")
        if (puedeGestionarContenidos) add("Crear y editar programas y productos")
        if (puedeAdministrarUsuarios) add("Administrar usuarios")
        add("Modificar su propio perfil")
    }

    // Segundo nivel de herencia: todo el personal de CORPALIV puede ver el panel de solicitudes
    sealed class Personal(nombre: String, titulo: String) : RolUsuario(nombre, titulo) {
        override val puedeVerPanel: Boolean = true

        // El personal solo ve su panel, su cuenta y la configuración. No ve lo del colaborador (perfil con foto, colaborar, contacto...)
        // Además, si el rol tiene el permiso, ve 'Contenidos' (programas y productos) y 'Usuarios'.
        // EXPLICAR: es un 'get()' (se calcula cada vez que se pregunta) porque los permisos los redefine cada subclase
        // DESPUÉS de crearse Personal; con 'get()' ya tienen su valor final cuando se arma la lista.
        override val pantallas: List<String>
            get() = buildList {
                add(Pantallas.PANEL)
                if (puedeGestionarContenidos) add(Pantallas.CONTENIDOS)
                if (puedeAdministrarUsuarios) add(Pantallas.USUARIOS)
                add(Pantallas.MI_CUENTA)
                add(Pantallas.CONFIGURACION)
            }
        override val pantallaInicial: String = Pantallas.PANEL
        override val barraInferior: List<String> = listOf(Pantallas.PANEL, Pantallas.MI_CUENTA)
    }

    object Administrador : Personal("ADMIN", "Administrador") {
        override val puedeCambiarEstado: Boolean = true
        override val puedeEliminar: Boolean = true
        override val puedeAdministrarUsuarios: Boolean = true
        override val puedeGestionarContenidos: Boolean = true
        override fun mensajeDeBienvenida(nombreUsuario: String) =
            "Hola $nombreUsuario. Como administrador gestionas solicitudes, contenidos y usuarios."
    }

    object Gestor : Personal("GESTOR", "Gestor") {
        override val puedeCambiarEstado: Boolean = true
        override val puedeEliminar: Boolean = true
        override val puedeGestionarContenidos: Boolean = true
        override fun mensajeDeBienvenida(nombreUsuario: String) =
            "Hola $nombreUsuario. Como gestor atiendes las solicitudes de colaboración."
    }

    // El analista hereda de Personal (ve el panel) pero NO redefine los permisos de modificar: queda en solo lectura
    object Analista : Personal("ANALISTA", "Analista") {
        override fun mensajeDeBienvenida(nombreUsuario: String) =
            "Hola $nombreUsuario. Como analista puedes consultar las solicitudes, sin modificarlas."
    }

    // El colaborador es quien se registró desde la app: no tiene panel, solo su cuenta
    object Colaborador : RolUsuario("COLABORADOR", "Colaborador") {
        override fun mensajeDeBienvenida(nombreUsuario: String) =
            "Hola $nombreUsuario. Gracias por crear tu cuenta en CORPALIV."

        // El colaborador ve la parte pública de la app y lo suyo (sus solicitudes, su perfil), pero no el panel del personal
        override val pantallas: List<String> = listOf(
            Pantallas.INICIO, Pantallas.QUIENES_SOMOS, Pantallas.PROGRAMAS, Pantallas.PRODUCTOS, Pantallas.IMPACTO,
            Pantallas.COLABORAR, Pantallas.MIS_SOLICITUDES, Pantallas.PERFIL, Pantallas.CONTACTO,
            Pantallas.MI_CUENTA, Pantallas.CONFIGURACION
        )
        override val pantallaInicial: String = Pantallas.INICIO
        override val barraInferior: List<String> = listOf(Pantallas.INICIO, Pantallas.COLABORAR, Pantallas.CONTACTO)
    }

    companion object {
        // Convierte el texto que manda el servidor ("GESTOR", "ADMIN"...) en el objeto del rol.
        // Un rol desconocido queda como Colaborador: el de menos permisos (más seguro que dar de más)
        fun desde(nombre: String?): RolUsuario = when (nombre?.trim()?.uppercase()) {
            "ADMIN" -> Administrador
            "GESTOR" -> Gestor
            "ANALISTA" -> Analista
            else -> Colaborador
        }
    }
}
