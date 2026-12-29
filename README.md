<p align="center">
  <img src="app/src/main/res/drawable/logo_corpaliv.png" width="320" alt="Logo de CORPALIV">
</p>

<h1 align="center">CORPALIV · Aplicación móvil</h1>

<p align="center">
  Inclusión social y laboral de personas con discapacidad múltiple, ahora también en tu teléfono.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-6A60AA?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-FF5FA2?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Spring%20Boot-00A878?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot">
  <img src="https://img.shields.io/badge/MySQL-FFC30D?style=for-the-badge&logo=mysql&logoColor=black" alt="MySQL">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/DSY1105-Desarrollo%20de%20Aplicaciones%20M%C3%B3viles-6A60AA?style=flat-square" alt="Asignatura">
  <img src="https://img.shields.io/badge/Duoc%20UC-Evaluaci%C3%B3n%20Parcial%204-FF5FA2?style=flat-square" alt="Evaluación">
  <img src="https://img.shields.io/badge/Datos-ficticios-00A878?style=flat-square" alt="Datos ficticios">
  <img src="https://img.shields.io/badge/Estado-MVP-FFC30D?style=flat-square&labelColor=555" alt="MVP">
</p>

---

## Índice

1. [Integrantes](#integrantes)
2. [¿De qué trata el proyecto?](#de-qué-trata-el-proyecto)
3. [Funcionalidades](#funcionalidades)
4. [Recursos nativos del teléfono](#recursos-nativos-del-teléfono)
5. [Tecnologías usadas](#tecnologías-usadas)
6. [Cómo está organizado el proyecto](#cómo-está-organizado-el-proyecto)
7. [Microservicios (backend)](#microservicios-backend)
8. [Endpoints](#endpoints)
9. [Roles y privilegios](#roles-y-privilegios)
10. [Programación orientada a objetos](#programación-orientada-a-objetos)
11. [API externa](#api-externa)
12. [Cómo ejecutar la app](#cómo-ejecutar-la-app)
13. [Cómo ejecutar el backend](#cómo-ejecutar-el-backend)
14. [Pruebas unitarias](#pruebas-unitarias)
15. [Evidencia de trabajo colaborativo](#evidencia-de-trabajo-colaborativo)
16. [APK firmado](#apk-firmado)
17. [Cosas que faltan por mejorar](#cosas-que-faltan-por-mejorar)

---

## Integrantes

| Integrante | Rol |
|---|---|
| **Javiera Faundez** | Desarrollo de la app y del backend |
| **Dominga Ruiz** | Desarrollo de la app y del backend |

## ¿De qué trata el proyecto?

**CORPALIV (Alba Lab)** es una organización sin fines de lucro que trabaja por la inclusión social y laboral de personas con discapacidad múltiple.

Hicimos una app móvil para que empresas y personas que quieran ayudar puedan:

- **Conocer** qué hace la organización, sus programas, productos e impacto.
- **Colaborar** enviando una solicitud (donación, voluntariado, alianza, compra, capacitación u otro).
- **Seguir** en qué estado va su solicitud, usando un código de seguimiento.
- **Escribir** al equipo por el formulario de contacto.

Cualquier persona puede **crear su cuenta** y, si olvida la clave, **recuperarla**. El equipo de CORPALIV entra con correo y clave y, según su **rol** (administrador, gestor o analista), revisa las solicitudes y puede cambiarles el estado. Los permisos están en [Roles y privilegios](#roles-y-privilegios).

> [!NOTE]
> Es un MVP (una primera versión), no una app lista para publicar. Todos los datos que aparecen son **ficticios**, de ejemplo.

> [!IMPORTANT]
> **Estado actual:** la app está conectada a los 4 microservicios con **Retrofit**: programas, productos e impacto se leen del servidor; las solicitudes y mensajes de contacto se envían al servidor; y las personas inician sesión con un token JWT que lleva su rol. Programas, productos e impacto se **guardan en el teléfono** al descargarlos: si el servidor no responde se muestra la última copia guardada (y solo si nunca se descargaron, datos de respaldo) con un aviso y botón **Reintentar**. La **sesión** y la **imagen del perfil** también se guardan, así que siguen ahí al cerrar y volver a abrir la app. Room y DataStore se usan para esas copias locales, "Mis solicitudes", el perfil y la accesibilidad. El gestor crea y edita programas y productos desde la app, y el administrador administra los usuarios. Además usa una **API externa** (feriados de Chile).

## Funcionalidades

| Pantalla | Qué permite hacer |
|---|---|
| **Bienvenida** | Pantalla inicial con el logo y qué se puede hacer en la app. Su botón **Ingresar** lleva a la pantalla de acceso. |
| **Acceso** | Es la pantalla principal mientras no haya sesión: **iniciar sesión**, **crear cuenta** (rol Colaborador) y **recuperar la clave** (código de 6 dígitos en 2 pasos). Sin iniciar sesión no hay menú ni otras pantallas. Al entrar, la app muestra la vista del rol de la cuenta (ver [Roles y privilegios](#roles-y-privilegios)). |
| **Inicio** | Mensaje de bienvenida, cifras de ejemplo y botones para ir a Colaborar y a Contacto. |
| **Quiénes somos, Programas, Productos e Impacto** | Tarjetas que se expanden, filtro por categoría, historias e indicadores de impacto. Programas, Productos e Impacto vienen de los microservicios y se guardan en el teléfono para verlos sin conexión. En **Productos**, el botón **Solicitar** abre el formulario Colaborar con ese producto ya elegido. |
| **Colaborar** | Formulario con nombre, **organización o empresa** (campo propio que aparece solo en las alianzas empresariales), correo o teléfono, mensaje (se puede **dictar por voz**), una tarjeta que explica cada **modalidad de colaboración** y a qué ayuda el aporte, tipo de colaboración, **producto o servicio** (una lista que aparece solo si el tipo es "Compra de productos"), monto (solo si es donación), fecha opcional, contacto prioritario y política de privacidad. La app registra el interés y no hace pagos. Cada campo se valida y muestra un ícono y un mensaje si hay un error. Arriba muestra los **próximos feriados de Chile** (API externa) para ayudar a elegir la fecha. Al enviar, el servidor entrega un **código de seguimiento** que se puede copiar. |
| **Mis solicitudes** | Lista de las solicitudes enviadas con su estado y el mensaje del equipo; el botón **Actualizar estados** pregunta al servidor el estado actual. Se puede consultar una solicitud escribiendo su código. También muestra los mensajes enviados por Contacto, con botón para eliminar. |
| **Contacto** | Formulario con nombre, correo, mensaje y casilla de privacidad, también con validaciones. El mensaje llega al servidor como una solicitud de tipo "Otro". |
| **Perfil** | Guarda nombre y correo o teléfono (rellenan solos los formularios) y permite elegir una imagen desde la galería o tomarla con la cámara. La imagen queda guardada al cerrar la app. |
| **Panel** | Solo para el personal (administrador, gestor, analista): **todas las solicitudes del servidor**. El gestor y el administrador además les cambian el estado, dejan un mensaje o las eliminan, y el analista solo las lee. En las solicitudes de compra se ve también el producto elegido. |
| **Contenidos** | Solo gestor y administrador: lista de **todos** los programas y productos (también los borradores), con botones para **crear** uno nuevo y **editar** los existentes (nombre, resumen, descripción, categoría, precio, publicado, etc.). Cada campo se valida antes de enviarlo y, si el servidor responde con error, el mensaje aparece en el mismo cuadro. |
| **Usuarios** | Solo el administrador: lista de usuarios, **crear** cuentas y **editar** nombre, correo, rol, estado (activa o no) y, si se quiere, la clave. El administrador no puede cambiar su propio rol ni desactivar su propia cuenta. |
| **Mi cuenta** | Para todos los roles: ver el rol y lo que puede hacer, **modificar el perfil** (nombre y clave, que se guarda en el servidor) y cerrar sesión. |
| **Configuración** | Accesibilidad (por ejemplo lectura en voz alta y alto contraste) y preferencia de novedades. Se abre con el engranaje, al final del menú lateral. |
| **Navegación** | Menú lateral con grupos e íconos y barra inferior. **Cambian según el rol**: el colaborador ve Inicio, Colaborar y Contacto abajo; el personal ve Panel y Mi cuenta (y, en el menú, Contenidos y Usuarios según su rol). |
| **Animaciones** | Transición suave entre pantallas, mensajes de éxito que aparecen y desaparecen, íconos de error e indicador de carga al guardar. |

### Estados de una solicitud

<p>
  <img src="https://img.shields.io/badge/Recibida-3B6FB6?style=for-the-badge" alt="Recibida">
  <img src="https://img.shields.io/badge/En%20revisi%C3%B3n-C0622D?style=for-the-badge" alt="En revisión">
  <img src="https://img.shields.io/badge/Contactado-6A60AA?style=for-the-badge" alt="Contactado">
  <img src="https://img.shields.io/badge/Concretado-00897B?style=for-the-badge" alt="Concretado">
  <img src="https://img.shields.io/badge/Descartado-D81B60?style=for-the-badge" alt="Descartado">
</p>

> [!TIP]
> Los estados **Concretado** y **Descartado** son finales: una vez puestos, la solicitud ya no se puede modificar.

## Recursos nativos del teléfono

| Recurso | Para qué se usa |
|---|---|
| Cámara | Tomar la imagen del perfil (pide permiso al usuario) |
| Galería | Elegir la imagen del perfil |
| Dictado por voz | Dictar el mensaje de Colaborar (reconocedor de voz de Android) |
| Lectura en voz alta | Escuchar textos de la app (Text-to-Speech) |

## Tecnologías usadas

**App Android**

<p>
  <img src="https://img.shields.io/badge/Kotlin-6A60AA?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-FF5FA2?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material%203-00A878?style=flat-square&logo=materialdesign&logoColor=white" alt="Material 3">
  <img src="https://img.shields.io/badge/MVVM-FFC30D?style=flat-square&labelColor=555" alt="MVVM">
  <img src="https://img.shields.io/badge/Room-6A60AA?style=flat-square&logo=android&logoColor=white" alt="Room">
  <img src="https://img.shields.io/badge/DataStore-FF5FA2?style=flat-square" alt="DataStore">
  <img src="https://img.shields.io/badge/Coil-00A878?style=flat-square" alt="Coil">
  <img src="https://img.shields.io/badge/Retrofit-FFC30D?style=flat-square&labelColor=555" alt="Retrofit">
  <img src="https://img.shields.io/badge/MockK%20%2B%20JUnit-6A60AA?style=flat-square" alt="MockK y JUnit">
  <img src="https://img.shields.io/badge/JaCoCo-FF5FA2?style=flat-square" alt="JaCoCo">
</p>

**Backend** (repositorio aparte: [AplicacionCORPALIVBackend](https://github.com/domimoly/AplicacionCORPALIVBackend))

<p>
  <img src="https://img.shields.io/badge/Java%2017-6A60AA?style=flat-square&logo=openjdk&logoColor=white" alt="Java 17">
  <img src="https://img.shields.io/badge/Spring%20Boot-00A878?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Maven-FF5FA2?style=flat-square&logo=apachemaven&logoColor=white" alt="Maven">
  <img src="https://img.shields.io/badge/MySQL-FFC30D?style=flat-square&logo=mysql&logoColor=black" alt="MySQL">
  <img src="https://img.shields.io/badge/JWT-6A60AA?style=flat-square&logo=jsonwebtokens&logoColor=white" alt="JWT">
  <img src="https://img.shields.io/badge/Swagger-00A878?style=flat-square&logo=swagger&logoColor=white" alt="Swagger">
  <img src="https://img.shields.io/badge/JUnit%20%2B%20Mockito-FF5FA2?style=flat-square&logo=junit5&logoColor=white" alt="JUnit y Mockito">
</p>

**Organización**

<p>
  <img src="https://img.shields.io/badge/Git-6A60AA?style=flat-square&logo=git&logoColor=white" alt="Git">
  <img src="https://img.shields.io/badge/GitHub-FF5FA2?style=flat-square&logo=github&logoColor=white" alt="GitHub">
  <img src="https://img.shields.io/badge/Trello-00A878?style=flat-square&logo=trello&logoColor=white" alt="Trello">
</p>

Enlace al tablero de Trello: **[CORPALIV - DSY1105](https://trello.com/b/0xajfhos/corpaliv-dsy1105)**

## Cómo está organizado el proyecto

Dentro de `app/src/main/java/com/example/aplicacioncorpaliv/`:

| Carpeta | Contenido |
|---|---|
| `model/` | Datos de los formularios, tipos de colaboración, estados, código de seguimiento, **validaciones** (`Validaciones.kt`), datos de la cuenta (`Cuenta.kt`) y los **roles** (`RolUsuario.kt`) |
| `data/` | Base de datos Room, DataStore (sesión, perfil, accesibilidad), copia guardada de programas, productos e impacto, repositorios y cámara |
| `data/remote/` | Retrofit: direcciones (`ApiConfig`), interfaces de cada servicio y de la API externa, y mensajes de error |
| `viewmodel/` | La lógica de cada pantalla |
| `ui/screens/` | Las pantallas |
| `ui/componentes/` | Menú lateral, barra superior y otros componentes |
| `ui/theme/` | Colores y tema (sacados del logo de CORPALIV) |

## Microservicios (backend)

| Servicio | Puerto | Base de datos | Qué hace |
|---|---|---|---|
| `ms-admin` | 9093 | `bd_admin` | Login, usuarios y roles. Es el único que firma los tokens JWT |
| `ms-contenidos` | 9091 | `bd_contenidos` | Programas, historias e indicadores de impacto |
| `ms-vinculacion` | 9092 | `bd_vinculacion` | Solicitudes de colaboración, tipos y seguimiento |
| `ms-catalogo` | 9094 | `bd_catalogo` | Categorías, productos y servicios |

Cada servicio valida el token por su cuenta. La documentación de cada uno está en `http://localhost:<puerto>/doc/swagger-ui.html`.

## Endpoints

Los que dicen **token** requieren el encabezado `Authorization: Bearer <token>`.

![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) consulta ·
![POST](https://img.shields.io/badge/POST-6A60AA?style=flat-square) crea ·
![PUT](https://img.shields.io/badge/PUT-FFC30D?style=flat-square&labelColor=555) edita ·
![PATCH](https://img.shields.io/badge/PATCH-FF8A3D?style=flat-square) cambia una parte ·
![DELETE](https://img.shields.io/badge/DELETE-D81B60?style=flat-square) elimina

### ms-admin · puerto 9093

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| ![POST](https://img.shields.io/badge/POST-6A60AA?style=flat-square) | `/auth/login` | público | Entrega el token (correo y clave) |
| ![POST](https://img.shields.io/badge/POST-6A60AA?style=flat-square) | `/auth/registro` | público | Una persona crea su cuenta. El servidor siempre le da el rol COLABORADOR y devuelve el token |
| ![POST](https://img.shields.io/badge/POST-6A60AA?style=flat-square) | `/auth/recuperar` | público | Recuperar la clave, paso 1: genera un código de 6 dígitos (vence en 15 minutos) |
| ![POST](https://img.shields.io/badge/POST-6A60AA?style=flat-square) | `/auth/restablecer` | público | Recuperar la clave, paso 2: correo + código + clave nueva |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) ![PUT](https://img.shields.io/badge/PUT-FFC30D?style=flat-square&labelColor=555) | `/auth/perfil` | token (cualquier rol) | Ver y modificar el perfil propio (nombre y clave) |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) ![POST](https://img.shields.io/badge/POST-6A60AA?style=flat-square) | `/usuarios` | token de ADMIN | Lista y crea usuarios |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) ![PUT](https://img.shields.io/badge/PUT-FFC30D?style=flat-square&labelColor=555) ![DELETE](https://img.shields.io/badge/DELETE-D81B60?style=flat-square) | `/usuarios/{id}` | token de ADMIN | Consulta, edita y elimina un usuario |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/roles` | token de ADMIN | Lista de roles |

### ms-contenidos · puerto 9091

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/programas`, `/programas/{id}` | público | Programas publicados |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/historias`, `/historias/{id}` | público | Historias de impacto |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/indicadores`, `/indicadores/{id}` | público | Indicadores de impacto |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/programas/{id}/exists` | público | Lo usa ms-vinculacion |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/programas/admin`, `/historias/admin`, `/indicadores/admin` | token (ADMIN, GESTOR o ANALISTA) | Lista completa, incluye borradores |
| ![POST](https://img.shields.io/badge/POST-6A60AA?style=flat-square) | `/programas`, `/historias`, `/indicadores` | token (ADMIN o GESTOR) | Crear |
| ![PUT](https://img.shields.io/badge/PUT-FFC30D?style=flat-square&labelColor=555) ![DELETE](https://img.shields.io/badge/DELETE-D81B60?style=flat-square) | `/programas/{id}`, `/historias/{id}`, `/indicadores/{id}` | token (ADMIN o GESTOR) | Editar y eliminar |

### ms-vinculacion · puerto 9092

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| ![POST](https://img.shields.io/badge/POST-6A60AA?style=flat-square) | `/solicitudes` | público | Crea una solicitud y devuelve su código de seguimiento. En las compras recibe el `productoId` y `ms-vinculacion` comprueba con `ms-catalogo` que exista |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/solicitudes/seguimiento/{codigo}` | público | Estado de una solicitud (sin datos personales) |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/tipos-colaboracion` | público | Tipos de colaboración |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/solicitudes` (filtro opcional `?estado=`), `/solicitudes/{id}`, `/solicitudes/{id}/historial` | token (ADMIN, GESTOR o ANALISTA) | Consulta para el personal |
| ![PATCH](https://img.shields.io/badge/PATCH-FF8A3D?style=flat-square) | `/solicitudes/{id}/estado` | token (ADMIN o GESTOR) | Cambia el estado y deja el historial |
| ![DELETE](https://img.shields.io/badge/DELETE-D81B60?style=flat-square) | `/solicitudes/{id}` | token (ADMIN o GESTOR) | Elimina la solicitud y su historial |

### ms-catalogo · puerto 9094

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/productos`, `/productos/{id}`, `/categorias`, `/categorias/{id}` | público | Catálogo |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/productos/{id}/exists` | público | Lo usa ms-vinculacion |
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `/productos/admin` | token (ADMIN, GESTOR o ANALISTA) | Lista completa del catálogo |
| ![POST](https://img.shields.io/badge/POST-6A60AA?style=flat-square) | `/productos`, `/categorias` | token (ADMIN o GESTOR) | Crear |
| ![PUT](https://img.shields.io/badge/PUT-FFC30D?style=flat-square&labelColor=555) ![DELETE](https://img.shields.io/badge/DELETE-D81B60?style=flat-square) | `/productos/{id}`, `/categorias/{id}` | token (ADMIN o GESTOR) | Editar y eliminar |

## Roles y privilegios

El sistema tiene **4 roles**. El rol viaja dentro del token JWT (dato `rol`) y **cada microservicio lo revisa por su cuenta** (`hasAnyRole` en su `SecurityConfig`). Si el token es válido pero el rol no tiene permiso, el servidor responde **403**; si el token falta o venció, responde **401**.

| Privilegio | ADMIN | GESTOR | ANALISTA | COLABORADOR |
|---|:---:|:---:|:---:|:---:|
| Cómo se obtiene la cuenta | cuenta de ejemplo | cuenta de ejemplo | cuenta de ejemplo | **se registra desde la app** |
| Ver el panel de solicitudes | ✅ | ✅ | ✅ (solo lectura) | ❌ |
| Cambiar el estado de una solicitud | ✅ | ✅ | ❌ | ❌ |
| Eliminar una solicitud | ✅ | ✅ | ❌ | ❌ |
| Ver las listas completas `/admin` (con borradores) | ✅ | ✅ | ✅ | ❌ |
| Crear, editar y eliminar programas, historias, indicadores y productos (en la app: pantalla **Contenidos**, crear y editar programas y productos) | ✅ | ✅ | ❌ | ❌ |
| Administrar usuarios y roles (`/usuarios`, `/roles`; pantalla **Usuarios** de la app o Swagger) | ✅ | ❌ | ❌ | ❌ |
| Ver y modificar su propio perfil (`/auth/perfil`) | ✅ | ✅ | ✅ | ✅ |

**Cuentas de ejemplo (ficticias, las crea `ms-admin` al iniciar):**

| Correo | Clave | Rol |
|---|---|---|
| `admin@ejemplo.cl` | `Admin2026` | ADMIN |
| `gestor@ejemplo.cl` | `Gestor2026` | GESTOR |
| `analista@ejemplo.cl` | `Analista2026` | ANALISTA |

- **Registro seguro:** quien se registra desde la app no elige el rol. La petición de registro ni siquiera tiene ese campo: el servidor siempre crea la cuenta como COLABORADOR, así nadie puede registrarse como administrador.
- **Recuperar la clave:** se pide un código de 6 dígitos, que se guarda con hash, vence a los 15 minutos, sirve una sola vez y se anula tras 5 intentos equivocados. El servidor puede **enviar el código por correo**: se activa configurando el correo en un archivo local que no se sube a GitHub (ver el README del backend). Si el correo no está configurado, queda el **modo demostración** (`recuperacion.mostrar-codigo=true`): el servidor devuelve el código y la app lo muestra en pantalla.
- **En la app** las pantallas y los botones se muestran u ocultan según el rol (por ejemplo, el analista no ve "Eliminar" ni "Cambiar estado"), pero la seguridad real está en el backend: aunque se mostrara el botón, el servidor respondería 403.
- **Vista por rol:** al iniciar sesión, cada rol entra a **su propia vista**. El menú lateral y la barra inferior salen de la lista de pantallas del rol (`RolUsuario.pantallas`), y si se intenta abrir una pantalla que no está en esa lista, la app lo devuelve a la pantalla inicial de su rol.

| Pantalla | ADMIN | GESTOR | ANALISTA | COLABORADOR |
|---|:---:|:---:|:---:|:---:|
| Panel de solicitudes | ✅ | ✅ | ✅ (solo lectura) | ❌ |
| Contenidos (crear y editar programas y productos) | ✅ | ✅ | ❌ | ❌ |
| Usuarios (administrar cuentas) | ✅ | ❌ | ❌ | ❌ |
| Mi cuenta (perfil, cerrar sesión) | ✅ | ✅ | ✅ | ✅ |
| Configuración (accesibilidad) | ✅ | ✅ | ✅ | ✅ |
| Inicio, Quiénes somos, Programas, Productos e Impacto | ❌ | ❌ | ❌ | ✅ |
| Colaborar, Mis solicitudes y Contacto | ❌ | ❌ | ❌ | ✅ |
| Perfil con foto (cámara o galería) | ❌ | ❌ | ❌ | ✅ |
| Pantalla con la que empieza | Panel | Panel | Panel | Inicio |

**Cómo comprobarlo:** iniciar sesión en la app con `analista@ejemplo.cl` (ve las solicitudes sin botones para modificarlas), con `gestor@ejemplo.cl` (ve los botones) y con una cuenta de colaborador recién creada (ve la parte pública y no el panel). Ninguna cuenta del personal ve el perfil con foto, Colaborar ni Contacto. O en Swagger: con el token del analista, `PATCH /solicitudes/{id}/estado` responde 403.

## Programación orientada a objetos

| Concepto | Dónde está |
|---|---|
| **Herencia** | `RolUsuario` (`model/RolUsuario.kt`) es la clase padre. `Personal` hereda de ella, y `Administrador`, `Gestor` y `Analista` heredan de `Personal`; `Colaborador` hereda directo de `RolUsuario`. En Android también se hereda de `ViewModel` y, en el backend, las excepciones heredan de `RuntimeException`. |
| **Polimorfismo** | Cada rol **redefine** (`override`) lo que puede hacer (`puedeCambiarEstado`, `puedeEliminar`...), qué pantallas ve (`pantallas`, `pantallaInicial`, `barraInferior`) y su `mensajeDeBienvenida(...)`. La pantalla no pregunta "¿eres ADMIN?": llama a `rol.puedeEliminar` o `rol.mensajeDeBienvenida(nombre)` y cada rol responde distinto. |
| **Clases abstractas y selladas** | `RolUsuario` es una `sealed class` con un método abstracto: la lista de roles es cerrada (solo esos 4). También `ResultadoConsulta` (`sealed interface`) y `AppDatabase` (`abstract class`). |
| **Interfaces** | Las APIs de Retrofit (`AdminApi`, `VinculacionApi`...), los DAO de Room y, en el backend, los repositorios (`JpaRepository`) y `DataLoader` (`CommandLineRunner`). |
| **Encapsulamiento** | El token vive en una variable `private` del `GestorViewModel`; los estados son `MutableStateFlow` privados que se exponen solo como `StateFlow` de lectura. En el backend, `RolSistema` (enum) concentra los nombres de los roles. |

## API externa

La app consulta **Nager.Date**, una API pública y gratuita (no pide clave) que entrega los feriados de cada país. Se muestra en la pantalla **Colaborar** como tarjeta "Próximos feriados en Chile".

| Método | URL | Descripción |
|---|---|---|
| ![GET](https://img.shields.io/badge/GET-00A878?style=flat-square) | `https://date.nager.at/api/v3/PublicHolidays/{año}/CL` | Feriados públicos de Chile del año indicado |

Se usa con su propio Retrofit, repositorio y ViewModel, **separados** de los microservicios y de Room: si la API falla (sin internet o servicio caído), solo se muestra un aviso con **Reintentar** y el resto de la app sigue funcionando.

## Cómo ejecutar la app

1. Tener instalado **Android Studio**.
2. Descargar o clonar este repositorio y abrir la carpeta con Android Studio.
3. En `File > Settings > Build, Execution, Deployment > Build Tools > Gradle`, elegir **JDK 21** en "Gradle JDK".
4. Esperar que termine el **Sync** de Gradle.
5. Dejar **encendidos los 4 microservicios** (ver la sección anterior). Sin ellos la app igual abre, pero muestra avisos de conexión y la última copia guardada (o datos de respaldo si nunca se descargó nada).
6. Crear o abrir un emulador (Android 7.0 / API 24 o superior) y presionar **Run**. El emulador llega al computador con la dirección `10.0.2.2`, que está en `data/remote/ApiConfig.kt`.
7. Para probar en un **celular real**: conectarlo a la misma red WiFi del computador y cambiar `HOST` en `ApiConfig.kt` por la IP del computador (por ejemplo `"192.168.1.15"`).

> [!WARNING]
> Con Java 25 en "Gradle JDK" da error. Si ya tenías instalada una versión anterior de la app, desinstálala antes, porque la base de datos cambió (la última versión agregó la tabla de la copia guardada y vacía lo que había en la base local, como "Mis solicitudes").

**Cuentas de prueba (ficticias, las crea el backend):** `gestor@ejemplo.cl` / `Gestor2026` y `analista@ejemplo.cl` / `Analista2026`. Las cuentas de colaborador se crean con **Ingresar → Crear cuenta**. Todas están en [Roles y privilegios](#roles-y-privilegios).

## Cómo ejecutar el backend

1. Instalar **JDK 17** o superior (el proyecto está configurado para Java 17; también corre con Java 21) y **MySQL** (por ejemplo con XAMPP) (usuario `root` sin clave, o cambiar los datos en el `application.properties` de cada servicio).
2. Clonar el repositorio [AplicacionCORPALIVBackend](https://github.com/domimoly/AplicacionCORPALIVBackend). Cada servicio es un proyecto Maven independiente.
3. Abrir una terminal en la carpeta de cada servicio y ejecutar (en Windows `mvnw.cmd spring-boot:run`):

```bash
./mvnw spring-boot:run
```

4. Se pueden encender los 4 a la vez, porque cada uno usa su propio puerto. El orden recomendado es `ms-admin`, `ms-contenidos`, `ms-catalogo` y por último `ms-vinculacion`: este solo consulta a `ms-contenidos` y `ms-catalogo` cuando una solicitud trae un programa o un producto, y si ese servicio está apagado en ese momento responde 503. Las bases de datos y los datos de ejemplo se crean solos al iniciar.
5. Probar en Swagger o Postman (ver la sección siguiente): primero `POST /auth/login` en ms-admin con `gestor@ejemplo.cl` / `Gestor2026` y usar el token en los endpoints protegidos.
6. Para el emulador, la app llama a `http://10.0.2.2:<puerto>` (así el emulador llega al computador).

### Probar los endpoints con Swagger o Postman

Cada servicio tiene su Swagger mientras está encendido:

| Servicio | Swagger |
|---|---|
| `ms-contenidos` | http://localhost:9091/doc/swagger-ui.html |
| `ms-vinculacion` | http://localhost:9092/doc/swagger-ui.html |
| `ms-admin` | http://localhost:9093/doc/swagger-ui.html |
| `ms-catalogo` | http://localhost:9094/doc/swagger-ui.html |

**Con Swagger:** los endpoints públicos se prueban con **Try it out**. Para los que piden token:

1. En `ms-admin`, `POST /auth/login` con `{"correo": "gestor@ejemplo.cl", "clave": "Gestor2026"}`.
2. Copiar el `token` de la respuesta.
3. Presionar **Authorize** y pegarlo **sin** escribir `Bearer`.

Los 4 servicios usan la misma clave secreta, así que el mismo token sirve en todos. Dura 8 horas; si responde 401, hay que volver a hacer el login.

**Con Postman:** hacer el mismo login (`POST http://localhost:9093/auth/login`, body `raw` en JSON). Después, en la pestaña **Authorization** elegir **Bearer Token** y pegar el token. Por ejemplo, para cambiar el estado de una solicitud: `PATCH http://localhost:9092/solicitudes/{id}/estado` con `{"estado": "EN_REVISION", "observacion": "Estamos revisando tu solicitud"}`.

**Cómo se reflejan los cambios:**

| Si se cambia... | Qué hacer |
|---|---|
| Código de un microservicio | Reiniciar ese servicio (no tiene recarga automática). Al volver a subir, Swagger muestra los endpoints nuevos. Un campo nuevo en una entidad crea su columna solo (`ddl-auto=update`). |
| Código de la app | Volver a presionar **Run** en Android Studio. |
| Ver el dato guardado | Abrir phpMyAdmin (XAMPP) y revisar la base del servicio, por ejemplo `bd_vinculacion`, tabla `solicitud_colaboracion`. |

Para ejecutar las pruebas de un servicio: `./mvnw test`.

## Pruebas unitarias

Se probaron los **ViewModels y Repositories** con **JUnit 4**, **MockK** (objetos falsos de la API, del DAO y del DataStore) y **kotlinx-coroutines-test**. Los tests están en `app/src/test/`.

Hay **216 pruebas en 27 archivos**. Las de roles, registro, recuperación de la clave y perfil están en `GestorViewModelTest`, `GestorRepositoryTest`, `model/RolUsuarioTest.kt` y `model/ValidacionesCuentaTest.kt`. Las funciones nuevas tienen las suyas: sesión guardada (`GestorViewModelTest`), imagen de perfil (`PerfilViewModelTest`), copia guardada (`CopiaLocalTest`), organización de las alianzas (`FormularioViewModelTest`, `RegistroRepositoryTest`), producto elegido desde Solicitar (`FormularioViewModelTest`), gestión de contenidos (`ContenidosGestionViewModelTest`, `ContenidosAdminRepositoryTest`) y administración de usuarios (`UsuariosViewModelTest`, `UsuariosRepositoryTest`).

Cobertura medida con **JaCoCo** (antes de agregar las últimas funciones; reporte en `app/build/reports/coverage/test/debug/index.html`):

| Paquete / clase | Cobertura de instrucciones |
|---|---|
| `viewmodel` (todos los ViewModels) | **92%** |
| `RegistroRepository` | **94%** |
| `GestorRepository` | **91%** |

Para ejecutarlas desde la terminal, en la carpeta del proyecto Android:

```bash
./gradlew testDebugUnitTest
./gradlew createDebugUnitTestCoverageReport
```

## Evidencia de trabajo colaborativo

El trabajo se organiza en un tablero de Trello y en dos repositorios de GitHub. Los commits de cada integrante se pueden revisar en el historial de GitHub (pestaña **Commits**) o con este comando dentro de cada repositorio:

```bash
git shortlog -sn --all
```

Commits por persona al momento de escribir esta sección:

| Repositorio | Dominga Ruiz | Javiera Faundez | Computador del laboratorio (`AV-Alumno`) |
|---|:---:|:---:|:---:|
| [AplicacionCORPALIV](https://github.com/domimoly/AplicacionCORPALIV) (app) | 43 | 1 | 1 |
| [AplicacionCORPALIVBackend](https://github.com/domimoly/AplicacionCORPALIVBackend) (backend) | 9 | 0 | 0 |

- Tablero de Trello: **[CORPALIV - DSY1105](https://trello.com/b/0xajfhos/corpaliv-dsy1105)**.
- Los commits hechos desde el computador del laboratorio de Duoc salen con el nombre `AV-Alumno`.

## APK firmado

| Elemento | Enlace o archivo |
|---|---|
| APK firmado (release) | [Descargar desde Releases](https://github.com/domimoly/AplicacionCORPALIV/releases/latest) |
| Captura de la generación del APK firmado | [`capturas/apk-firmado-resultado.png`](capturas/apk-firmado-resultado.png) |

La llave de firma (`.jks`) y sus claves no están en el repositorio. Para firmar el APK se usa una llave propia y un archivo `firma.properties` en la raíz del proyecto (ambos están en `.gitignore`):

```properties
archivo=mi-llave.jks
alias=mi-alias
claveAlmacen=...
claveLlave=...
```

Sin ese archivo la app se ejecuta igual desde Android Studio, en modo `debug`.

Generación del APK firmado en Android Studio (Build → Generate Signed App Bundle or APK), con la variante `release` y la llave `corpaliv`:

![Ventana de generación del APK firmado](capturas/apk-firmado-ventana.png)

Resultado: el aviso de que el APK se generó y el archivo `app-release.apk` en `app/release`:

![APK firmado generado](capturas/apk-firmado-resultado.png)

## Cosas que faltan por mejorar

Ya hechas:

- [x] Guardar la sesión al cerrar la app (el token se guarda en el teléfono con DataStore y se borra al cerrar sesión).
- [x] Enviar el código de recuperación de la clave por correo (el servidor lo envía si el correo está configurado en un archivo local; si no, sigue el modo demostración).
- [x] Administrar usuarios desde la app (pantalla **Usuarios**, solo administrador).
- [x] Guardar en el teléfono los programas, productos e impacto para verlos sin conexión (se guarda la última copia descargada).
- [x] Permitir al gestor crear y editar programas y productos desde la app (pantalla **Contenidos**).
- [x] Guardar la imagen del perfil al cerrar la app.
- [x] Agregar el campo "organización" en las alianzas empresariales (en la app y en el servidor).
- [x] Que el botón "Solicitar" de cada producto abra el formulario con el producto ya elegido.

Pendiente:

- [ ] Cambiar los datos de ejemplo por información real autorizada por la organización (la tiene que entregar CORPALIV).

---

<p align="center">
  <sub>Proyecto académico · DSY1105 · Duoc UC · Todos los datos son ficticios</sub>
</p>