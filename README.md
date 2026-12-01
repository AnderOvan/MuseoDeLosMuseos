# Backend: microservicios (Spring Boot + Spring Cloud)

El backend está dividido en **4 microservicios**, cada uno con **su propia base de datos PostgreSQL**, más un servidor **Eureka** (registro de servicios) y un **API Gateway**, que es el único punto de entrada para la app. La estructura se generó con la plantilla **CGV-TOOLS** del curso (proyecto padre multimódulo).

> **Datos ficticios:** el sistema solo usa datos simulados.

## Arquitectura

```
App Android (Retrofit → http://localhost:8080, adb reverse tcp:8080 tcp:8080)
        │
        ▼
 api-gateway :8080 ──(consulta a Eureka :8761 dónde está cada servicio: lb://ms-…)
        │
        ├── /api/usuarios/**, /api/auth/**          → ms-usuarios  :9001 → BD usuarios
        ├── /api/museos/**                          → ms-museos    :9002 → BD museos
        ├── /api/productos/**                       → ms-productos :9003 → BD productos
        └── /api/pedidos/**, /api/notificaciones/** → ms-pedidos   :9004 → BD pedidos
                                                          │
                                                          └── OpenFeign → ms-usuarios
```

| Módulo         | Puerto   | Responsabilidad                                          | Base de datos |
| -------------- | -------- | -------------------------------------------------------- | ------------- |
| `eureka`       | 8761     | Registro y descubrimiento de servicios                   | —             |
| `api-gateway`  | **8080** | Punto único de entrada; enruta con `lb://` usando Eureka | —             |
| `ms-usuarios`  | 9001     | Registro, login (BCrypt) y CRUD de usuarios              | `usuarios`    |
| `ms-museos`    | 9002     | Catálogo de museos del mapa                              | `museos`      |
| `ms-productos` | 9003     | Productos, cursos y stock                                | `productos`   |
| `ms-pedidos`   | 9004     | Pedidos (número `MDM-00001`) y notificaciones            | `pedidos`     |

**Comunicación entre microservicios:** `ms-pedidos` le pide datos a `ms-usuarios` con **OpenFeign** (`@FeignClient(name = "ms-usuarios")`), buscándolo por su nombre en Eureka:

- `POST /api/notificaciones`: valida que el usuario exista.
- `GET /api/pedidos/{id}/cliente`: devuelve el pedido junto con los datos del cliente.
- Si `ms-usuarios` está apagado, `ms-pedidos` responde **503** en lugar de caerse.

Cada microservicio sigue el patrón **Controller → Service → Repository** y responde los errores con el mismo JSON: `{ "status": 404, "mensaje": "...", "detalles": {...} }`.

## Tecnologías

| Componente     | Detalle                                                |
| -------------- | ------------------------------------------------------ |
| Lenguaje       | Java 21                                                |
| Framework      | Spring Boot 3.5.14, Spring Cloud 2025.0.0              |
| Descubrimiento | Netflix Eureka                                         |
| Gateway        | Spring Cloud Gateway (Web MVC)                         |
| Comunicación   | OpenFeign                                              |
| Base de datos  | PostgreSQL 16 (una base por microservicio)             |
| Seguridad      | `spring-security-crypto` (BCrypt)                      |
| Pruebas        | JUnit 5 + Mockito (capa Service de cada microservicio) |
| Contenedores   | Docker + Docker Compose                                |
| Build          | Maven multimódulo (`mvnw` incluido)                    |

## Cómo ejecutar

### Opción A: Docker (recomendada)

Requisito: Docker Desktop encendido. Desde la carpeta `backend/`:

```powershell
.\docker-up.bat            # compila los .jar y levanta los 7 contenedores
docker compose ps          # los 7 deben quedar "(healthy)"
```

Docker crea Postgres con las 4 bases (`docker-init/01-crear-bases.sql`) y enciende los servicios en orden: **Postgres → Eureka → microservicios → gateway**. Solo se publican al PC el **8080** (gateway), el **8761** (panel de Eureka) y el **5434** (Postgres); los microservicios quedan accesibles únicamente dentro de la red de Docker.

| Comando                             | Qué hace                                                   |
| ----------------------------------- | ---------------------------------------------------------- |
| `docker compose up -d`              | Enciende todo (sin recompilar)                             |
| `docker compose stop ms-museos`     | Apaga solo un microservicio (los demás siguen funcionando) |
| `docker compose start ms-museos`    | Lo vuelve a encender                                       |
| `docker compose logs -f ms-pedidos` | Logs en vivo                                               |
| `docker compose down`               | Apaga todo (los datos se conservan)                        |

### Opción B: sin Docker (`launch.bat`)

1. Postgres en `localhost:5433` (usuario `postgres`, clave `123`) con las bases `usuarios`, `museos`, `productos` y `pedidos`.
2. En `backend/`, ejecuta `launch.bat` → opción **1**. Abre Eureka, los 4 microservicios y el gateway en ventanas separadas. Las opciones 5 a 10 encienden cada servicio por separado.

### Comprobar

- Panel de Eureka: http://localhost:8761 (5 servicios en **UP**)
- A través del gateway: http://localhost:8080/api/museos

### Datos iniciales

Cada microservicio carga sus datos al arrancar con su `DataLoader` (no duplica si se reinicia):

- `ms-usuarios`: `admin@museo.cl` / `Admin123` (ADMINISTRADOR) e `investigador@museo.cl` / `Invest123` (INVESTIGADOR)
- `ms-museos`: 12 museos (`MU01` a `MU12`)
- `ms-productos`: 10 productos (`C001`–`C004` cursos, `L001`–`L003` libros, `M001`–`M003` materiales)

## Endpoints (a través del gateway, puerto 8080)

| Microservicio | Recurso                                                                             | Métodos                           |
| ------------- | ----------------------------------------------------------------------------------- | --------------------------------- |
| ms-usuarios   | `/api/usuarios`, `/api/usuarios/{id}`                                               | GET, POST, PUT, DELETE            |
| ms-usuarios   | `/api/auth/login`                                                                   | POST                              |
| ms-museos     | `/api/museos` (`?categoria=`), `/api/museos/{id}`                                   | GET, POST, PUT, DELETE            |
| ms-productos  | `/api/productos` (`?categoria=`), `/api/productos/{id}`                             | GET, POST, PUT, DELETE            |
| ms-pedidos    | `/api/pedidos` (`?usuarioId=`), `/api/pedidos/{id}`                                 | GET, POST, PUT, DELETE            |
| ms-pedidos    | `/api/pedidos/{id}/estado`                                                          | PATCH                             |
| ms-pedidos    | `/api/pedidos/{id}/cliente`                                                         | GET (usa OpenFeign → ms-usuarios) |
| ms-pedidos    | `/api/notificaciones`, `/api/notificaciones/{id}`, `/api/notificaciones/{id}/leida` | GET, POST, PUT, PATCH, DELETE     |

| Código  | Cuándo ocurre                                                     |
| ------- | ----------------------------------------------------------------- |
| **400** | Datos inválidos (con `detalles` por campo) o JSON mal formado     |
| **401** | Correo o contraseña incorrectos en el login                       |
| **404** | El recurso no existe                                              |
| **409** | Dato duplicado (id, correo o RUT)                                 |
| **503** | Otro microservicio no responde (por ejemplo, ms-usuarios apagado) |

## Pruebas

```powershell
.\mvnw.cmd clean install      # compila los 7 módulos y corre las pruebas
```

Las pruebas usan **JUnit 5 + Mockito** con el patrón Given-When-Then y no necesitan base de datos:

| Microservicio | Clase                 | Qué prueba                                                                                               |
| ------------- | --------------------- | -------------------------------------------------------------------------------------------------------- |
| ms-usuarios   | `UsuarioServiceTest`  | Correo y RUT duplicados, contraseña con hash, login correcto e incorrecto                                |
| ms-museos     | `MuseoServiceTest`    | Filtro por categoría, museo inexistente (404), id repetido (409)                                         |
| ms-productos  | `ProductoServiceTest` | Id repetido (409), el id de la URL manda al actualizar, eliminar inexistente (404)                       |
| ms-pedidos    | `PedidoServiceTest`   | Pedido nace PENDIENTE con número `MDM-xxxxx`, datos del cliente vía Feign, 503 si ms-usuarios está caído |

## Estructura

```
backend/
├── pom.xml                  proyecto padre (versiones de Spring Boot y Spring Cloud)
├── docker-compose.yml       los 7 contenedores
├── docker-up.bat            compila y levanta todo en Docker
├── launch.bat               menú para levantar sin Docker
├── docker-init/             script que crea las 4 bases
├── eureka/
├── api-gateway/
├── ms-usuarios/             config, controller, dto, exception, model, repository, service
├── ms-museos/
├── ms-productos/
└── ms-pedidos/              + client/UsuarioClient (OpenFeign)
```
