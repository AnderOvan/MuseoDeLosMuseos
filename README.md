# Museo de los Museos

Aplicación móvil nativa para Android que reúne museos de Chile y Latinoamérica en un solo lugar: permite explorarlos en un mapa, escanear códigos QR de las piezas, consultar obras de arte de una colección internacional y comprar cursos, libros y materiales patrimoniales.

El proyecto tiene dos partes:

- **App Android** en **Kotlin + Jetpack Compose** con arquitectura **MVVM**, persistencia local con **Room** y consumo de servicios REST con **Retrofit**.
- **Backend distribuido** con **4 microservicios Spring Boot**, **Eureka** (descubrimiento de servicios), **API Gateway**, comunicación entre servicios con **OpenFeign** y **PostgreSQL**, todo orquestado con **Docker Compose**.

| | |
|---|---|
| **Asignatura** | Desarrollo de Aplicaciones Móviles |
| **Sigla** | DSY1105 |
| **Caso de estudio** | Museo de los Museos |
| **Evaluación** | Evaluación Parcial 4 (6%) |
| **Institución** | Duoc UC |

> **Datos ficticios:** por normativa (Leyes N.º 21.719 y N.º 19.628) el sistema solo usa datos simulados. No ingreses RUT, correos ni direcciones reales.

### Flujo de usuario

1. **Bienvenida:** pantalla de introducción animada, antes del inicio de sesión.
2. **Registro:** nombre completo, **RUT** (validado con dígito verificador), correo, **dirección de despacho**, contraseña y avatar. El usuario se registra en el backend (`ms-usuarios`) y se guarda también en Room para iniciar sesión sin conexión.
3. **Inicio de sesión** contra el backend. Según el rol (**Cliente**, **Investigador** o **Administrador**) cambian las opciones del menú y de la barra de navegación.
4. **Inicio (dashboard):** accesos al mapa, catálogo, escáner, obras, favoritos e historial.
5. **Mapa de museos:** mapa OpenStreetMap con los museos del backend, filtros por país y por proyecto, y distancia de cada museo al centro de Santiago.
6. **Catálogo:** cursos, libros y materiales que vienen del backend. El administrador puede crear, editar, desactivar y eliminar productos.
7. **Carrito y cotizador:** el cliente agrega productos, el cotizador calcula el envío (nacional o internacional) y se crea el pedido en el backend.
8. **Historial de pedidos:** el cliente ve sus pedidos; el administrador ve todos y cambia su estado.
9. **Escáner QR:** lee los códigos QR de las piezas con **CameraX + ML Kit**, también desde una imagen de la **galería**, y muestra la ficha de la pieza.
10. **Obras:** obras de arte de la **API externa** del Art Institute of Chicago, con búsqueda.

---

## Integrantes del equipo

| Nombres | Apellidos | RUT | Rol y módulos trabajados |
|---|---|---|---|
| Cristóbal | Pizarro | 22.232.772-5 | App móvil: conexión con Retrofit (`ApiService`, `RetrofitInstance`), API externa, repositorios remotos, ViewModels con `StateFlow` (carga, error y reintentar), pantallas, pruebas unitarias (JUnit 4 + MockK), firma del APK y migración del backend a microservicios (Eureka, API Gateway, OpenFeign y Docker). |
| Anderson | Ovando | 21.616.199-8 | Backend Spring Boot (controladores, servicios, entidades y manejo de errores), pruebas de interfaz (Compose UI Test), README y Trello. |

### Planificación y evidencia colaborativa

- **Tablero Trello:** [Museo de los Museos - DSY1105](https://trello.com/b/fNeKSqfx/museo-de-los-museos-dsy1105)
- **Repositorio GitHub:** [AnderOvan/MuseoDeLosMuseos](https://github.com/AnderOvan/MuseoDeLosMuseos)

![Tablero Trello](docs/trello.png)

![Commits GitHub](docs/commits-equipo.png)

---

## Entregables

| Entregable | Ubicación |
|---|---|
| Código fuente de la app móvil | [`app/`](app) y archivos Gradle de la raíz |
| Código fuente del backend Spring Boot con microservicios | [`backend/`](backend) |
| Base de datos creada y poblada al iniciar Spring Boot | Las bases se crean con [`backend/docker-init/01-crear-bases.sql`](backend/docker-init/01-crear-bases.sql); JPA genera las tablas (`ddl-auto: update`) y la clase `DataLoader` de cada microservicio inserta los datos iniciales al arrancar, sin duplicar |
| APK firmada | [`app/release/app-release.apk`](app/release/app-release.apk) |
| KeyStore | [`keystore/museo.jks`](keystore/museo.jks) |

---

## Pantallas desarrolladas

La app tiene **17 pantallas** en Jetpack Compose (`ui/screens`), conectadas con Navigation Compose.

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

## Arquitectura y funcionalidades implementadas

```
┌───────────────────────── App Android (MVVM) ─────────────────────────┐
│ ui/screens (Compose) → viewmodel (StateFlow) → repository            │
│                                                  ├─ network (Retrofit)│
│                                                  └─ local (Room)      │
└────────────────┬───────────────────────────────────────┬─────────────┘
                 │ HTTP  localhost:8080                   │ HTTPS
                 ▼ (adb reverse tcp:8080 tcp:8080)        ▼
        api-gateway :8080                       API Art Institute of Chicago
                 │  (consulta a Eureka :8761)
   ┌─────────────┼──────────────┬───────────────┐
   ▼             ▼              ▼               ▼
ms-usuarios   ms-museos    ms-productos     ms-pedidos ──OpenFeign──► ms-usuarios
  :9001         :9002         :9003            :9004
   │             │              │               │
   ▼             ▼              ▼               ▼
BD usuarios   BD museos    BD productos     BD pedidos      (PostgreSQL)
```

### Frontend (App Android)

| Paquete | Contenido |
|---|---|
| `ui/screens` | Pantallas en Jetpack Compose (Bienvenida, Login, Registro, Home, Mapa, Detalle de museo, Catálogo, Detalle de producto, Carrito/Cotizador, Historial, Escáner QR, Resultado QR, Obras, Favoritos, Notificaciones, Perfil, Formulario de producto) |
| `ui/components` | Componentes reutilizables: barra de navegación por rol y tarjeta de error con **Reintentar** (`MensajeErrorRed`) |
| `ui/navigation` | Rutas de Navigation Compose |
| `viewmodel` | Un ViewModel por pantalla; exponen el estado con `StateFlow` (`isLoading`, datos y `error`) |
| `model` | Modelos de dominio (`Museo`, `Obra`, `Usuario`, `Rol`, `EstadoPedido`…) |
| `repository` | Única puerta a los datos. Remotos (`MuseoRepositoryRemoto`, `ProductoRepositoryRemoto`, `PedidoRepositoryRemoto`, `UsuarioRepositoryRemoto`, `ObrasRepository`) y local (`LocalRepository`) |
| `repository/local` | Base de datos **Room** (`museo_db`): entidades, DAOs, sesión y cifrado de contraseñas |
| `network` | Retrofit: `ArteApiService` (API externa), `MicroserviciosApiService` y `UsuarioApiService` (backend propio), DTO y mapeadores |
| `util` | Lógica pura: validación de RUT y formularios, cotizador de envíos, distancias (`GeoUtils`) y validador de QR |

**Manejo de estados y errores**

- Cada llamada al backend pasa por `llamadaSegura`, que devuelve un `Result` y **reintenta 2 veces** ante fallas de red (`IOException`). Un error HTTP (404, 500) no se reintenta.
- El ViewModel traduce el error a un mensaje (`mensajeDeError`) y la pantalla muestra la tarjeta con **Reintentar**. La app nunca se cierra por falta de conexión.

**Persistencia híbrida**

- **Room (local):** sesión activa, favoritos, historial de lecturas QR, notificaciones y una caché del catálogo para usar sin internet.
- **PostgreSQL (backend):** datos compartidos entre usuarios: usuarios, museos, productos y pedidos.

**Animaciones propias**

- Bienvenida: entrada con `AnimatedVisibility` (`fadeIn` + `slideInVertically`).
- Resultado del QR: el ícono "rebota" con `animateFloatAsState` y `spring`.
- Cambios de color animados con `animateColorAsState` (estado del pedido y botones).

**Recursos nativos**

- **Cámara:** CameraX con análisis de imagen en vivo + **ML Kit** para leer códigos QR.
- **Galería:** `PickVisualMedia` para escanear un QR desde una foto guardada.
- **Mapa:** osmdroid (OpenStreetMap) con marcadores por museo.
- **Permisos:** cámara y ubicación, revisados desde el Perfil, con acceso directo a los Ajustes del teléfono.

### Backend (Microservicios Spring Boot + Docker)

La estructura se generó con la plantilla **CGV-TOOLS** del curso: un **proyecto padre Maven multimódulo** que centraliza las versiones de Spring Boot y Spring Cloud.

| Módulo | Puerto | Responsabilidad | Base de datos |
|---|---|---|---|
| `eureka` | **8761** | **Service Discovery**: cada microservicio se registra al arrancar | — |
| `api-gateway` (`com-museodelosmuseos-gateway`) | **8080** | **Enrutamiento centralizado**: único punto de entrada. Enruta con `lb://<servicio>` consultando a Eureka | — |
| `ms-usuarios` | **9001** | Registro, inicio de sesión (contraseñas con BCrypt) y CRUD de usuarios | PostgreSQL `usuarios` |
| `ms-museos` | **9002** | Catálogo de museos del mapa | PostgreSQL `museos` |
| `ms-productos` | **9003** | Productos, cursos y stock | PostgreSQL `productos` |
| `ms-pedidos` | **9004** | Pedidos (número `MDM-00001`, estados) y notificaciones | PostgreSQL `pedidos` |

**Comunicación entre microservicios.** `ms-pedidos` le pide datos a `ms-usuarios` con **OpenFeign** (`@FeignClient(name = "ms-usuarios")`), buscándolo por su nombre en Eureka:

- `POST /api/notificaciones` valida que el usuario exista.
- `GET /api/pedidos/{id}/cliente` devuelve el pedido junto con los datos del cliente.
- Si `ms-usuarios` está apagado, `ms-pedidos` responde **503** en lugar de caerse.

**Aislamiento de fallas.** Cada microservicio tiene su propia base y su propio proceso. Si se apaga `ms-museos`, solo el Mapa muestra error; el catálogo, el inicio de sesión y los pedidos siguen funcionando.

**Cada microservicio** sigue el patrón **Controller → Service → Repository** y responde los errores con el mismo JSON, que la app lee para mostrar el mensaje:

```json
{ "status": 404, "mensaje": "Museo MU99 no encontrado", "detalles": { } }
```

| Componente | Tecnología |
|---|---|
| Lenguaje y framework | Java 21, Spring Boot 3.5.14, Spring Cloud 2025.0.0 |
| Descubrimiento y enrutamiento | Netflix Eureka, Spring Cloud Gateway (Web MVC) |
| Comunicación entre servicios | OpenFeign |
| Base de datos | PostgreSQL 16 (una base por microservicio) |
| Contenedores | Docker + Docker Compose (7 contenedores con *healthcheck*) |

---

## Endpoints utilizados

Todas las rutas se consumen **a través del API Gateway**: `http://localhost:8080`. La columna "App" indica los endpoints que usa la aplicación móvil.

### ms-usuarios (puerto 9001)

| Método | Ruta | Descripción | App |
|---|---|---|---|
| `POST` | `/api/usuarios` | Registra un usuario (409 si el correo o RUT ya existe) | ✅ |
| `POST` | `/api/auth/login` | Inicia sesión (401 si las credenciales son incorrectas) | ✅ |
| `GET` | `/api/usuarios` | Lista los usuarios (sin contraseña) | |
| `GET` | `/api/usuarios/{id}` | Obtiene un usuario (lo usa `ms-pedidos` por OpenFeign) | |
| `PUT` | `/api/usuarios/{id}` | Actualiza un usuario | |
| `DELETE` | `/api/usuarios/{id}` | Elimina un usuario | |

### ms-museos (puerto 9002)

| Método | Ruta | Descripción | App |
|---|---|---|---|
| `GET` | `/api/museos` (`?categoria=`) | Lista los museos, opcionalmente filtrados por categoría | ✅ |
| `GET` | `/api/museos/{id}` | Detalle de un museo | ✅ |
| `POST` | `/api/museos` | Crea un museo (409 si el id ya existe) | |
| `PUT` | `/api/museos/{id}` | Actualiza un museo | |
| `DELETE` | `/api/museos/{id}` | Elimina un museo | |

### ms-productos (puerto 9003)

| Método | Ruta | Descripción | App |
|---|---|---|---|
| `GET` | `/api/productos` (`?categoria=`) | Lista los productos (se guardan en caché en Room) | ✅ |
| `GET` | `/api/productos/{id}` | Detalle y stock de un producto | ✅ |
| `POST` | `/api/productos` | Crea un producto (administrador) | ✅ |
| `PUT` | `/api/productos/{id}` | Edita o desactiva un producto (administrador) | ✅ |
| `DELETE` | `/api/productos/{id}` | Elimina un producto (administrador) | ✅ |

### ms-pedidos (puerto 9004)

| Método | Ruta | Descripción | App |
|---|---|---|---|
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

### Códigos de respuesta

| Código | Cuándo ocurre |
|---|---|
| **400** | Datos inválidos (con `detalles` por campo) o JSON mal formado |
| **401** | Correo o contraseña incorrectos |
| **404** | El recurso no existe |
| **409** | Dato duplicado (id, correo o RUT) |
| **503** | Otro microservicio no responde (por ejemplo, `ms-usuarios` apagado) |

### API externa: Art Institute of Chicago

| Elemento | Valor |
|---|---|
| URL base | `https://api.artic.edu/api/v1/` |
| `GET artworks?fields=id,title,artist_display,date_display,image_id&limit=20` | Lista de obras |
| `GET artworks/search?q={texto}&fields=…&limit=20` | Búsqueda de obras |
| Imágenes (IIIF) | `https://www.artic.edu/iiif/2/{image_id}/full/843,/0/default.jpg` |
| Documentación | https://api.artic.edu/docs/ |

**Cómo se integra sin interferir:** la API externa tiene su **propia instancia de Retrofit** (`arteApi`, con su URL base y una cabecera `AIC-User-Agent`), separada de la del backend propio. Sus datos se muestran **solo en la pantalla Obras** y **no se guardan en Room ni en los microservicios**. Si no hay internet, la pantalla muestra el error con **Reintentar** sin afectar al resto de la app.

---

## Pasos para ejecutar el proyecto

### 1. Levantar el backend (Docker)

Requisitos: **Docker Desktop** encendido. No hace falta instalar Maven ni Java aparte para el backend: se usa `mvnw`.

```powershell
cd backend
.\docker-up.bat           # compila los .jar (mvnw) y levanta los 7 contenedores
docker compose ps         # los 7 deben quedar "(healthy)"
```

Docker Compose levanta los servicios en este orden:

1. `postgres-museo`: crea las bases `usuarios`, `museos`, `productos` y `pedidos` (`docker-init/01-crear-bases.sql`).
2. `eureka`.
3. `ms-usuarios`, `ms-museos`, `ms-productos` y `ms-pedidos`, cuando Postgres y Eureka están *healthy*.
4. `api-gateway`, cuando los 4 microservicios están *healthy*.

Verificar:

- Panel de Eureka: **http://localhost:8761** (5 servicios en **UP**)
- A través del gateway: **http://localhost:8080/api/museos** (12 museos)

Solo se publican al PC el **8080** (gateway), el **8761** (Eureka) y el **5434** (Postgres). Los microservicios quedan accesibles únicamente dentro de la red de Docker.

| Comando | Qué hace |
|---|---|
| `docker compose up -d` | Enciende todo (sin recompilar) |
| `docker compose stop ms-museos` | Apaga solo un microservicio |
| `docker compose start ms-museos` | Lo vuelve a encender |
| `docker compose logs -f ms-pedidos` | Muestra los logs en vivo |
| `docker compose stop` / `docker compose start` | Pausa y reanuda todo el backend |
| `docker compose down` | Apaga todo (los datos de Postgres se conservan) |

**Alternativa sin Docker:** con PostgreSQL en `localhost:5433` (usuario `postgres`, clave `123`) y las 4 bases creadas, ejecutar `backend\launch.bat` → opción **1**.

**Datos iniciales** (cada microservicio los carga al arrancar, sin duplicar):

- `ms-usuarios`: `admin@museo.cl` / `Admin123` (Administrador) e `investigador@museo.cl` / `Invest123` (Investigador)
- `ms-museos`: 12 museos (`MU01` a `MU12`)
- `ms-productos`: 10 productos (`C001`–`C004`, `L001`–`L003`, `M001`–`M003`)

### 2. Ejecutar la app Android

Requisitos: Android Studio, JDK 21 y un emulador o celular con Android 7.0 (API 24) o superior.

**URL base del backend** (`network/RetrofitInstance.kt`):

```kotlin
private const val URL_BACKEND = "http://localhost:8080/"   // debe terminar en "/"
```

| Dispositivo | Configuración |
|---|---|
| **Celular físico por USB** (recomendado) | Dejar `localhost` y ejecutar `adb reverse tcp:8080 tcp:8080`. Hay que repetirlo cada vez que se reconecta el cable |
| **Emulador** | Funciona igual con `adb reverse`. Sin `adb reverse`, cambiar la URL a `http://10.0.2.2:8080/` (el emulador ve al PC como `10.0.2.2`) |
| **Celular por Wi-Fi** | Cambiar la URL a la IP del PC (`ipconfig`), por ejemplo `http://192.168.1.50:8080/`. El PC y el celular deben estar en la misma red y el firewall debe permitir el puerto 8080 |

El manifiesto incluye el permiso `INTERNET` y `android:usesCleartextTraffic="true"`, necesario porque el backend local usa HTTP sin certificado. Debe quitarse antes de publicar la app.

Pasos:

1. Levantar el backend (sección anterior).
2. Conectar el celular y ejecutar `adb reverse tcp:8080 tcp:8080`.
3. Abrir el proyecto en Android Studio y presionar **Run ▶**.
4. Iniciar sesión con `admin@museo.cl` / `Admin123` o registrar un usuario nuevo.

### 3. Ejecutar las pruebas

**App Android**

| Carpeta | Clase | Pruebas | Qué prueba |
|---|---|---|---|
| `app/src/test` | `RepositoryTest` | 16 | Repositorios con el `ApiService` simulado (`mockk`, `coEvery`, `coVerify`): éxito, sin internet, errores HTTP y reintentos |
| `app/src/test` | `ViewModelTest` | 18 | Estado de la pantalla: `isLoading` true → false, datos y mensaje de error (`StandardTestDispatcher`, `advanceUntilIdle`) |
| `app/src/test` | `ValidacionProductoTest`, `CotizadorEnviosTest`, `GeoUtilsTest`, `ValidadorQrTest`, `ExampleUnitTest` | 31 | Lógica pura sin mocks |
| `app/src/androidTest` | `ComposeUITest` | 6 | Interfaz con `createComposeRule()` y `onNodeWithTag`: carga, lista, error, Reintentar y barra según el rol |

Herramientas: **JUnit 4, MockK, kotlinx-coroutines-test y Compose UI Test**.

- **En Android Studio:** clic derecho en la carpeta `test` → **Run 'Tests in…'** (65 pruebas). Para las de interfaz, con el emulador abierto, clic derecho en `ComposeUITest` → **Run**.
- **En la terminal:**

```powershell
.\gradlew.bat testDebugUnitTest            # 65 pruebas unitarias (sin emulador)
.\gradlew.bat connectedDebugAndroidTest    # pruebas de interfaz (con emulador o celular)
```

**Backend** (JUnit 5 + Mockito, patrón Given-When-Then, sin base de datos):

```powershell
cd backend
.\mvnw.cmd clean install
```

| Microservicio | Clase | Pruebas |
|---|---|---|
| ms-usuarios | `UsuarioServiceTest` | 7: correo y RUT duplicados, contraseña cifrada, login correcto e incorrecto |
| ms-museos | `MuseoServiceTest` | 3: filtro por categoría, 404 y 409 |
| ms-productos | `ProductoServiceTest` | 3: 409, id de la URL al actualizar y 404 |
| ms-pedidos | `PedidoServiceTest` | 3: pedido `PENDIENTE` con número `MDM-xxxxx`, datos del cliente vía Feign y 503 |

---

## Compilación de producción, APK firmado y KeyStore

| Elemento | Ubicación | Detalle |
|---|---|---|
| APK firmado | `app/release/app-release.apk` | Variante **release**, optimizada con **R8** |
| KeyStore | `keystore/museo.jks` | Alias `museo`, validez **25 años**, país **CL** |
| Reglas de R8 | `app/src/main/keepRules/rules.keep` | Clases que R8 no debe eliminar ni ofuscar |

**Proceso de firma**

1. **Build → Generate Signed App Bundle or APK → APK**.
2. **Create new…** para crear el KeyStore `museo.jks` (contraseña, alias `museo`, validez 25 años y datos del certificado: nombre, unidad, organización Duoc UC, ciudad y país CL).
3. Seleccionar la variante **release** → **Create**.

**Para qué sirve:** el KeyStore guarda la **llave privada** con la que se firma la app. La firma prueba quién la desarrolló y que no fue modificada, y permite publicar **actualizaciones**: Android solo acepta una actualización firmada con la misma llave.

**R8 (release):** reduce, optimiza y ofusca el código. Al probar el APK firmado aparecieron dos fallas que no existían en *debug*, y se corrigieron con `logcat` y el `mapping.txt`:

- La app se cerraba al crear la base de Room → se quitó la opción `packageScope` de la optimización.
- El escáner QR se cerraba porque R8 había optimizado clases internas de ML Kit → se agregó la regla `-keep class com.google.mlkit.** { *; }` en `rules.keep`.

**Instalar el APK en un celular:**

```powershell
adb install -r app/release/app-release.apk
```

![APK Firmado](docs/apk-firmado.png)

![Archivo Keystore .jks](docs/keystore.png)
