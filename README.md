# 🏛️ Museo de los Museos

![Android](https://img.shields.io/badge/Android-Kotlin%20%2B%20Compose-3DDC84?logo=android&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.14-6DB33F?logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)

Aplicación móvil nativa para Android que reúne museos de Chile y Latinoamérica: permite explorarlos en un mapa, escanear códigos QR de las piezas, consultar obras de arte de una colección internacional y comprar cursos, libros y materiales patrimoniales.

| | |
|---|---|
| **Asignatura** | Desarrollo de Aplicaciones Móviles |
| **Sigla** | DSY1105 |
| **Caso de estudio** | Museo de los Museos |
| **Evaluación** | Evaluación Parcial 4 (6%) |
| **Institución** | Duoc UC |

> **Datos ficticios:** por normativa (Leyes N.º 21.719 y N.º 19.628) el sistema solo usa datos simulados. No ingreses RUT, correos ni direcciones reales en la aplicación.

## Contenido

1. [Integrantes](#integrantes)
2. [Entregables](#entregables)
3. [Arquitectura](#arquitectura)
4. [Pantallas desarrolladas](#pantallas-desarrolladas)
5. [Endpoints](#endpoints)
6. [Ejecutar el backend](#ejecutar-el-backend)
7. [Ejecutar la app Android](#ejecutar-la-app-android)
8. [Pruebas](#pruebas)
9. [APK firmada y KeyStore](#apk-firmada-y-keystore)
10. [Planificación: Trello y GitHub](#planificación-trello-y-github)

---

## Integrantes

| Nombres | Apellidos | RUT | Responsabilidad |
|---|---|---|---|
| Cristóbal | Pizarro `[2.º apellido]` | `[RUT]` | App móvil: Retrofit, API externa, repositorios, ViewModels, pantallas, pruebas unitarias, firma del APK y migración del backend a microservicios (Eureka, API Gateway, OpenFeign y Docker) |
| Anderson | Ovando `[2.º apellido]` | `[RUT]` | Backend Spring Boot (controladores, servicios, entidades y manejo de errores), pruebas de interfaz (Compose UI Test), README y Trello |

## Entregables

| Entregable | Ubicación |
|---|---|
| Código fuente de la app móvil | [`app/`](app) y archivos Gradle de la raíz |
| Código fuente del backend Spring Boot con microservicios | [`backend/`](backend) |
| Base de datos creada y poblada al iniciar Spring Boot | Las bases se crean con [`backend/docker-init/01-crear-bases.sql`](backend/docker-init/01-crear-bases.sql); JPA genera las tablas (`ddl-auto: update`) y la clase `DataLoader` de cada microservicio inserta los datos iniciales al arrancar, sin duplicar |
| APK firmada | [`app/release/app-release.apk`](app/release/app-release.apk) |
| KeyStore | [`keystore/museo.jks`](keystore/museo.jks) |

---

## Arquitectura

El proyecto tiene dos partes:

- **App Android** en **Kotlin + Jetpack Compose**, arquitectura **MVVM**, persistencia local con **Room** y consumo REST con **Retrofit**.
- **Backend distribuido** con **4 microservicios Spring Boot**, **Eureka** (descubrimiento), **API Gateway** (único punto de entrada), **OpenFeign** (comunicación entre servicios) y **PostgreSQL**, orquestado con **Docker Compose**.

```mermaid
flowchart TD
    APP["App Android (MVVM)<br/>ui/screens → viewmodel → repository<br/>Retrofit + Room"]
    EXT["API Art Institute of Chicago"]
    GW["api-gateway :8080"]
    EU["Eureka :8761"]
    U["ms-usuarios :9001"]
    M["ms-museos :9002"]
    P["ms-productos :9003"]
    PE["ms-pedidos :9004"]
    DU[("BD usuarios")]
    DM[("BD museos")]
    DP[("BD productos")]
    DPE[("BD pedidos")]

    APP -->|"HTTP localhost:8080<br/>(adb reverse)"| GW
    APP -->|HTTPS| EXT
    GW -.->|consulta| EU
    GW --> U & M & P & PE
    PE -->|OpenFeign| U
    U --> DU
    M --> DM
    P --> DP
    PE --> DPE
```

| Módulo | Puerto | Responsabilidad | Base de datos |
|---|---|---|---|
| `eureka` | 8761 | Service Discovery | — |
| `api-gateway` | 8080 | Enrutamiento centralizado (`lb://<servicio>`) | — |
| `ms-usuarios` | 9001 | Registro, login (BCrypt) y CRUD de usuarios | `usuarios` |
| `ms-museos` | 9002 | Catálogo de museos del mapa | `museos` |
| `ms-productos` | 9003 | Productos, cursos y stock | `productos` |
| `ms-pedidos` | 9004 | Pedidos (`MDM-00001`, estados) y notificaciones | `pedidos` |

**Comunicación entre microservicios.** `ms-pedidos` consulta a `ms-usuarios` con OpenFeign. Si `ms-usuarios` está apagado, `ms-pedidos` responde **503** en lugar de caerse.

**Persistencia híbrida.** Room guarda la sesión, favoritos, historial de QR, notificaciones y una caché del catálogo; PostgreSQL guarda los datos compartidos (usuarios, museos, productos y pedidos).

**Recursos nativos.** Cámara (CameraX + ML Kit para QR), galería (`PickVisualMedia`), mapa (osmdroid) y permisos de cámara y ubicación.

| Componente | Tecnología |
|---|---|
| Backend | Java 21, Spring Boot 3.5.14, Spring Cloud 2025.0.0 |
| Descubrimiento y enrutamiento | Netflix Eureka, Spring Cloud Gateway |
| Base de datos | PostgreSQL 16 (una base por microservicio) |
| Contenedores | Docker + Docker Compose (7 contenedores con healthcheck) |
| App | Kotlin, Jetpack Compose, Room, Retrofit, CameraX, ML Kit, osmdroid |

---

## Pantallas desarrolladas

La app tiene **17 pantallas** en Jetpack Compose (`app/src/main/java/com/example/museodelosmuseos/ui/screens`). Las opciones del menú cambian según el rol: **Cliente**, **Investigador** o **Administrador**.

| N° | Pantalla | Ruta de navegación | Archivo |
|---|---|---|---|
| 1 | Bienvenida | `bienvenida` | `BienvenidaScreen` |
| 2 | Registro | `registro` | `RegistroScreen` |
| 3 | Inicio de sesión (Login) | `login` | `LoginScreen` |
| 4 | Dashboard (Inicio) | `dashboard` | `HomeScreen` |
| 5 | Mapa de museos | `mapa` | `MapaScreen` |
| 6 | Detalle de museo | `detalle_museo/{codigo}` | `DetalleMuseoScreen` |
| 7 | Escáner QR | `escaner_qr` | `EscanerScreen` |
| 8 | Resultado QR | `resultado_qr/{estado}/{contenido}` | `ResultadoQrScreen` |
| 9 | Catálogo | `catalogo` | `CatalogoScreen` |
| 10 | Detalle de producto | `detalle_producto/{tipo}/{codigo}` | `DetalleProductoScreen` |
| 11 | Formulario de producto (administrador) | `formulario_producto` | `FormularioProductoScreen` |
| 12 | Favoritos | `favoritos` | `FavoritosScreen` |
| 13 | Carrito y cotizador | `carrito` | `CotizadorScreen` |
| 14 | Historial de pedidos | `historial` | `HistorialScreen` |
| 15 | Notificaciones | `notificaciones` | `NotificacionesScreen` |
| 16 | Obras (API externa) | `obras` | `ObrasScreen` |
| 17 | Perfil | `perfil` | `PerfilScreen` |

---

## Endpoints

Todas las rutas se consumen **a través del API Gateway**: `http://localhost:8080`. La columna **App** indica los endpoints que usa la aplicación móvil.

### ms-usuarios (9001)

| Método | Ruta | Descripción | App |
|---|---|---|:---:|
| `POST` | `/api/usuarios` | Registra un usuario (409 si el correo o RUT ya existe) | ✅ |
| `POST` | `/api/auth/login` | Inicia sesión (401 si las credenciales son incorrectas) | ✅ |
| `GET` | `/api/usuarios` | Lista los usuarios (sin contraseña) | |
| `GET` | `/api/usuarios/{id}` | Obtiene un usuario (lo usa `ms-pedidos` por OpenFeign) | |
| `PUT` | `/api/usuarios/{id}` | Actualiza un usuario | |
| `DELETE` | `/api/usuarios/{id}` | Elimina un usuario | |

### ms-museos (9002)

| Método | Ruta | Descripción | App |
|---|---|---|:---:|
| `GET` | `/api/museos` (`?categoria=`) | Lista los museos, opcionalmente por categoría | ✅ |
| `GET` | `/api/museos/{id}` | Detalle de un museo | ✅ |
| `POST` | `/api/museos` | Crea un museo (409 si el id ya existe) | |
| `PUT` | `/api/museos/{id}` | Actualiza un museo | |
| `DELETE` | `/api/museos/{id}` | Elimina un museo | |

### ms-productos (9003)

| Método | Ruta | Descripción | App |
|---|---|---|:---:|
| `GET` | `/api/productos` (`?categoria=`) | Lista los productos (caché en Room) | ✅ |
| `GET` | `/api/productos/{id}` | Detalle y stock de un producto | ✅ |
| `POST` | `/api/productos` | Crea un producto (administrador) | ✅ |
| `PUT` | `/api/productos/{id}` | Edita o desactiva un producto (administrador) | ✅ |
| `DELETE` | `/api/productos/{id}` | Elimina un producto (administrador) | ✅ |

### ms-pedidos (9004)

| Método | Ruta | Descripción | App |
|---|---|---|:---:|
| `GET` | `/api/pedidos` (`?usuarioId=`) | Lista todos los pedidos (administrador) o los de un cliente | ✅ |
| `POST` | `/api/pedidos` | Crea un pedido: nace `PENDIENTE` con número `MDM-xxxxx` | ✅ |
| `PATCH` | `/api/pedidos/{id}/estado` | Cambia el estado del pedido (administrador) | ✅ |
| `DELETE` | `/api/pedidos/{id}` | Elimina un pedido | ✅ |
| `GET` | `/api/pedidos/{id}` | Obtiene un pedido | |
| `GET` | `/api/pedidos/{id}/cliente` | Pedido + datos del cliente (**OpenFeign → ms-usuarios**) | |
| `PUT` | `/api/pedidos/{id}` | Actualiza un pedido | |
| `GET` | `/api/notificaciones` (`?usuarioId=`) | Lista las notificaciones | |
| `GET` | `/api/notificaciones/{id}` | Obtiene una notificación | |
| `POST` | `/api/notificaciones` | Crea una notificación (valida el usuario con OpenFeign) | |
| `PUT` | `/api/notificaciones/{id}` | Actualiza una notificación | |
| `PATCH` | `/api/notificaciones/{id}/leida` | Marca la notificación como leída | |
| `DELETE` | `/api/notificaciones/{id}` | Elimina una notificación | |

### Formato de errores

Todos los microservicios responden los errores con el mismo JSON:

```json
{ "status": 404, "mensaje": "Museo MU99 no encontrado", "detalles": { } }
```

| Código | Cuándo ocurre |
|---|---|
| **400** | Datos inválidos (con `detalles` por campo) o JSON mal formado |
| **401** | Correo o contraseña incorrectos |
| **404** | El recurso no existe |
| **409** | Dato duplicado (id, correo o RUT) |
| **503** | Otro microservicio no responde (por ejemplo, `ms-usuarios` apagado) |

### API externa: Art Institute of Chicago

Se usa solo en la pantalla **Obras**, con su propia instancia de Retrofit. Sus datos no se guardan en Room ni en los microservicios.

| Endpoint | Uso |
|---|---|
| `GET https://api.artic.edu/api/v1/artworks?fields=id,title,artist_display,date_display,image_id&limit=20` | Lista de obras |
| `GET https://api.artic.edu/api/v1/artworks/search?q={texto}&fields=…&limit=20` | Búsqueda de obras |

Documentación: <https://api.artic.edu/docs/>

---

## Ejecutar el backend

**Requisitos:** Docker Desktop encendido. No hace falta instalar Maven ni Java por separado: el proyecto incluye Maven Wrapper (`mvnw`).

1. Clonar el repositorio y abrir una terminal en la carpeta `backend`:

   ```powershell
   git clone https://github.com/AnderOvan/MuseoDeLosMuseos.git
   cd MuseoDeLosMuseos/backend
   ```

2. Compilar y levantar los 7 contenedores:

   ```powershell
   .\docker-up.bat
   ```

3. Comprobar que todos queden en estado `healthy` (tardan 1 a 2 minutos en registrarse en Eureka):

   ```powershell
   docker compose ps
   ```

4. Verificar:
   - Panel de Eureka: <http://localhost:8761> (servicios en **UP**)
   - A través del gateway: <http://localhost:8080/api/museos> (12 museos)

Docker Compose arranca primero PostgreSQL (crea las bases `usuarios`, `museos`, `productos` y `pedidos`), luego Eureka, los 4 microservicios y por último el API Gateway. Al iniciar, cada microservicio crea sus tablas y carga los datos iniciales.

### Datos iniciales (se cargan al iniciar Spring Boot)

| Microservicio | Datos |
|---|---|
| `ms-usuarios` | `admin@museo.cl` / `Admin123` (Administrador) e `investigador@museo.cl` / `Invest123` (Investigador) |
| `ms-museos` | 12 museos (`MU01` a `MU12`) |
| `ms-productos` | 10 productos (`C001`–`C004`, `L001`–`L003`, `M001`–`M003`) |

### Alternativa sin Docker

Con PostgreSQL en `localhost:5433` (usuario `postgres`, clave `123`) y las 4 bases creadas, ejecutar `backend\launch.bat` y elegir la opción **1**.

### Comandos útiles

| Comando | Qué hace |
|---|---|
| `docker compose up -d` | Enciende todo sin recompilar |
| `docker compose stop ms-museos` | Apaga un solo microservicio |
| `docker compose logs -f ms-pedidos` | Muestra los logs en vivo |
| `docker compose down` | Apaga todo (los datos de PostgreSQL se conservan) |

---

## Ejecutar la app Android

**Requisitos:** Android Studio, JDK 21 y un emulador o celular con Android 7.0 (API 24) o superior.

1. Levantar el backend (sección anterior).
2. Abrir la carpeta raíz del proyecto en Android Studio y esperar la sincronización de Gradle.
3. Revisar la URL base en `network/RetrofitInstance.kt` (debe terminar en `/`):

   ```kotlin
   private const val URL_BACKEND = "http://localhost:8080/"
   ```

4. Con el emulador o el celular conectado por USB, ejecutar:

   ```powershell
   adb reverse tcp:8080 tcp:8080
   ```

5. Presionar **Run ▶**.
6. Iniciar sesión con `admin@museo.cl` / `Admin123` o registrar un usuario nuevo.

| Dispositivo | Configuración |
|---|---|
| **Celular por USB o emulador** (recomendado) | Dejar `localhost` y usar `adb reverse`. Hay que repetirlo al reconectar el cable o reiniciar el emulador |
| **Emulador sin `adb reverse`** | Cambiar la URL a `http://10.0.2.2:8080/` |
| **Celular por Wi-Fi** | Cambiar la URL a la IP del PC (por ejemplo `http://192.168.1.50:8080/`). Deben estar en la misma red y el firewall debe permitir el puerto 8080 |

> El manifiesto usa `android:usesCleartextTraffic="true"` porque el backend local funciona con HTTP. Debe quitarse antes de publicar la app.

---

## Pruebas

**App Android**

```powershell
.\gradlew.bat testDebugUnitTest            # 65 pruebas unitarias (sin emulador)
.\gradlew.bat connectedDebugAndroidTest    # pruebas de interfaz (con emulador o celular)
```

| Carpeta | Clase | Pruebas | Qué prueba |
|---|---|---|---|
| `app/src/test` | `RepositoryTest` | 16 | Repositorios con `ApiService` simulado (MockK): éxito, sin internet, errores HTTP y reintentos |
| `app/src/test` | `ViewModelTest` | 18 | Estado de la pantalla: `isLoading`, datos y mensaje de error |
| `app/src/test` | `ValidacionProductoTest`, `CotizadorEnviosTest`, `GeoUtilsTest`, `ValidadorQrTest`, `ExampleUnitTest` | 31 | Lógica pura sin mocks |
| `app/src/androidTest` | `ComposeUITest` | 6 | Interfaz con Compose UI Test: carga, lista, error, Reintentar y barra según el rol |

**Backend** (JUnit 5 + Mockito, sin base de datos):

```powershell
cd backend
.\mvnw.cmd clean install
```

| Microservicio | Clase | Pruebas |
|---|---|---|
| `ms-usuarios` | `UsuarioServiceTest` | 7 |
| `ms-museos` | `MuseoServiceTest` | 3 |
| `ms-productos` | `ProductoServiceTest` | 3 |
| `ms-pedidos` | `PedidoServiceTest` | 3 |

---

## APK firmada y KeyStore

| Elemento | Ubicación | Detalle |
|---|---|---|
| APK firmada | [`app/release/app-release.apk`](app/release/app-release.apk) | Variante **release**, optimizada con **R8**, versión 1.0 |
| KeyStore | [`keystore/museo.jks`](keystore/museo.jks) | Alias `museo`, validez **25 años**, país **CL** |
| Reglas de R8 | [`app/src/main/keepRules/rules.keep`](app/src/main/keepRules/rules.keep) | Clases que R8 no debe eliminar ni ofuscar |

**Proceso de firma**

1. **Build → Generate Signed App Bundle or APK → APK**.
2. **Create new…** para crear el KeyStore `museo.jks` (alias `museo`, validez de 25 años y datos del certificado, con organización Duoc UC y país CL).
3. Seleccionar la variante **release** → **Create**.

El KeyStore guarda la llave privada con la que se firma la app: prueba quién la desarrolló, que no fue modificada y permite publicar actualizaciones, porque Android solo acepta una actualización firmada con la misma llave.

Instalar en un celular:

```powershell
adb install -r app/release/app-release.apk
```

![APK firmada](docs/apk-firmado.png)

![Archivo keystore .jks](docs/keystore.png)

---

## Planificación: Trello y GitHub

- **Tablero Trello:** [Museo de los Museos - DSY1105](https://trello.com/b/fNeKSqfx/museo-de-los-museos-dsy1105)
- **Repositorio:** [AnderOvan/MuseoDeLosMuseos](https://github.com/AnderOvan/MuseoDeLosMuseos)

![Tablero Trello](docs/trello.png)

![Commits del equipo](docs/commits-equipo.png)
