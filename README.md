MUSEO DE LOS MUSEOS
====================
Evaluación Parcial 4 (Encargo) · README del proyecto

  ---------------------------------------------------------------------------------------------------
  Dato                        Detalle
  --------------------------- -----------------------------------------------------------------------
  Asignatura                  Desarrollo de Aplicaciones Móviles

  Sigla                       DSY1105

  Caso de estudio             Museo de los Museos: app móvil que reúne museos de Chile y
                              Latinoamérica (mapa, escáner QR, obras de arte y tienda de cursos,
                              libros y materiales patrimoniales)

  Institución                 Duoc UC

  Repositorio GitHub          https://github.com/AnderOvan/MuseoDeLosMuseos

  Tablero Trello              https://trello.com/b/fNeKSqfx/museo-de-los-museos-dsy1105
  ---------------------------------------------------------------------------------------------------

Integrantes

  ---------------------------------------------------------------------------------------------------
  Nombre y apellidos                  RUT                   Rol en el proyecto
  ----------------------------------- --------------------- -----------------------------------------
  Anderson Ovando                     21.616.199-8          Backend Spring Boot (controladores,
                                                            servicios, entidades y manejo de
                                                            errores), pruebas de interfaz, README y
                                                            Trello

  Cristóbal Pizarro                   22.232.772-5          App móvil (Retrofit, API externa,
                                                            repositorios, ViewModels, pantallas,
                                                            pruebas unitarias), firma del APK y
                                                            migración del backend a microservicios
  ---------------------------------------------------------------------------------------------------

Los datos que usa la aplicación son ficticios, por normativa (Leyes N.º 21.719 y N.º 19.628). No se
ingresan RUT, correos ni direcciones reales.

1. Descripción del proyecto

El proyecto tiene dos partes:

-   App Android en Kotlin y Jetpack Compose, con arquitectura MVVM, persistencia local con Room y
    consumo de servicios REST con Retrofit.

-   Backend distribuido con 4 microservicios Spring Boot, Eureka (descubrimiento de servicios), API
    Gateway, comunicación entre servicios con OpenFeign y PostgreSQL, orquestado con Docker Compose.

Roles de usuario: Cliente, Investigador y Administrador. Según el rol cambian el menú y las opciones
disponibles.

2. Pantallas desarrolladas

La aplicación tiene 17 pantallas:

  ----------------------------------------------------------------------------------------------------
  N.º    Pantalla                     Descripción
  ------ ---------------------------- ----------------------------------------------------------------
  1      Bienvenida                   Introducción animada antes del inicio de sesión.

  2      Registro                     Nombre, RUT (validado con dígito verificador), correo, dirección
                                      de despacho, contraseña y avatar. Registra al usuario en el
                                      backend.

  3      Inicio de sesión             Autenticación contra el backend, con el rol elegido.

  4      Inicio (Dashboard)           Accesos al mapa, catálogo, escáner, obras, favoritos e
                                      historial, según el rol.

  5      Mapa de museos               Mapa OpenStreetMap con los museos del backend, filtros por país
                                      y proyecto y distancia al centro de Santiago.

  6      Detalle de museo             Ficha del museo, con favoritos y enlace a la visita virtual.

  7      Catálogo                     Cursos, libros y materiales que vienen del backend, con filtro
                                      por categoría.

  8      Detalle de producto          Descripción, precio, stock y botón para agregar al carrito.

  9      Formulario de producto       Crear y editar productos (solo Administrador).

  10     Carrito y cotizador          Calcula el envío (nacional o internacional) y crea el pedido en
                                      el backend.

  11     Historial de pedidos         El cliente ve sus pedidos; el administrador ve todos y cambia su
                                      estado.

  12     Escáner QR                   Lee códigos QR con CameraX y ML Kit, también desde una imagen de
                                      la galería.

  13     Resultado QR                 Muestra la ficha de la pieza leída, o el error si el código no
                                      es válido.

  14     Obras                        Obras de arte de la API externa del Art Institute of Chicago,
                                      con búsqueda.

  15     Favoritos                    Museos y productos marcados por el usuario.

  16     Notificaciones               Avisos del usuario (bienvenida, pedidos).

  17     Perfil                       Datos del usuario, permisos (cámara y ubicación) y cierre de
                                      sesión.
  ----------------------------------------------------------------------------------------------------

3. Arquitectura

App Android (MVVM)

Flujo de datos: pantalla (Compose) → ViewModel (StateFlow) → Repository → Retrofit (backend o API
externa) y Room (copia local).

-   ui/screens, ui/components, ui/navigation: interfaz en Jetpack Compose.

-   viewmodel: un ViewModel por pantalla, con estado de carga, datos y error.

-   repository: repositorios remotos (museos, productos, pedidos, usuarios, obras) y local.

-   network: servicios de Retrofit, DTO y mapeadores.

-   repository/local: base de datos Room (sesión, favoritos, historial QR, notificaciones y caché
    del catálogo).

Backend (microservicios)

  ----------------------------------------------------------------------------------------------------
  Módulo                   Puerto    Responsabilidad                            Base de datos
  ------------------------ --------- ------------------------------------------ ----------------------
  eureka                   8761      Registro y descubrimiento de servicios     —

  api-gateway              8080      Único punto de entrada; enruta a cada      —
                                     microservicio con lb://                    

  ms-usuarios              9001      Registro, login (contraseñas con BCrypt) y PostgreSQL usuarios
                                     CRUD de usuarios                           

  ms-museos                9002      Catálogo de museos del mapa                PostgreSQL museos

  ms-productos             9003      Productos, cursos y stock                  PostgreSQL productos

  ms-pedidos               9004      Pedidos y notificaciones                   PostgreSQL pedidos
  ----------------------------------------------------------------------------------------------------

ms-pedidos consulta a ms-usuarios con OpenFeign. Cada microservicio sigue el patrón Controller →
Service → Repository y responde los errores con el mismo JSON:

  { "status": 404, "mensaje": "Museo MU99 no encontrado", "detalles": { } }

4. Endpoints

Todas las rutas se consumen a través del API Gateway: http://localhost:8080. La columna "App" indica
los que usa la aplicación móvil.

ms-usuarios (puerto 9001)

  ----------------------------------------------------------------------------------------------------
  Método       Ruta                              Descripción                                   App
  ------------ --------------------------------- --------------------------------------------- -------
  POST         /api/usuarios                     Registra un usuario (409 si el correo o RUT   Sí
                                                 ya existe)                                    

  POST         /api/auth/login                   Inicia sesión (401 si las credenciales son    Sí
                                                 incorrectas)                                  

  GET          /api/usuarios                     Lista los usuarios (sin contraseña)           

  GET          /api/usuarios/{id}                Obtiene un usuario (lo usa ms-pedidos por     
                                                 OpenFeign)                                    

  PUT          /api/usuarios/{id}                Actualiza un usuario                          

  DELETE       /api/usuarios/{id}                Elimina un usuario                            
  ----------------------------------------------------------------------------------------------------

ms-museos (puerto 9002)

  ----------------------------------------------------------------------------------------------------
  Método       Ruta                              Descripción                                   App
  ------------ --------------------------------- --------------------------------------------- -------
  GET          /api/museos (?categoria=)         Lista los museos, opcionalmente por categoría Sí

  GET          /api/museos/{id}                  Detalle de un museo                           Sí

  POST         /api/museos                       Crea un museo (409 si el id ya existe)        

  PUT          /api/museos/{id}                  Actualiza un museo                            

  DELETE       /api/museos/{id}                  Elimina un museo                              
  ----------------------------------------------------------------------------------------------------

ms-productos (puerto 9003)

  ----------------------------------------------------------------------------------------------------
  Método       Ruta                              Descripción                                   App
  ------------ --------------------------------- --------------------------------------------- -------
  GET          /api/productos (?categoria=)      Lista los productos (se guardan en caché en   Sí
                                                 Room)                                         

  GET          /api/productos/{id}               Detalle y stock de un producto                Sí

  POST         /api/productos                    Crea un producto (administrador)              Sí

  PUT          /api/productos/{id}               Edita o desactiva un producto (administrador) Sí

  DELETE       /api/productos/{id}               Elimina un producto (administrador)           Sí
  ----------------------------------------------------------------------------------------------------

ms-pedidos (puerto 9004)

  ----------------------------------------------------------------------------------------------------
  Método       Ruta                              Descripción                                   App
  ------------ --------------------------------- --------------------------------------------- -------
  GET          /api/pedidos (?usuarioId=)        Lista todos los pedidos (administrador) o los Sí
                                                 de un cliente                                 

  POST         /api/pedidos                      Crea un pedido: nace PENDIENTE con número     Sí
                                                 MDM-xxxxx                                     

  PATCH        /api/pedidos/{id}/estado          Cambia el estado del pedido (administrador)   Sí

  DELETE       /api/pedidos/{id}                 Elimina un pedido                             Sí

  GET          /api/pedidos/{id}                 Obtiene un pedido                             

  GET          /api/pedidos/{id}/cliente         Pedido con datos del cliente (OpenFeign a     
                                                 ms-usuarios)                                  

  PUT          /api/pedidos/{id}                 Actualiza un pedido                           

  GET          /api/notificaciones (?usuarioId=) Lista las notificaciones                      

  GET          /api/notificaciones/{id}          Obtiene una notificación                      

  POST         /api/notificaciones               Crea una notificación (valida el usuario con  
                                                 OpenFeign)                                    

  PUT          /api/notificaciones/{id}          Actualiza una notificación                    

  PATCH        /api/notificaciones/{id}/leida    Marca la notificación como leída              

  DELETE       /api/notificaciones/{id}          Elimina una notificación                      
  ----------------------------------------------------------------------------------------------------

API externa: Art Institute of Chicago

  -----------------------------------------------------------------------------------------------------------
  Elemento                           Valor
  ---------------------------------- ------------------------------------------------------------------------
  URL base                           https://api.artic.edu/api/v1/

  Lista de obras                     GET
                                     artworks?fields=id,title,artist_display,date_display,image_id&limit=20

  Búsqueda                           GET artworks/search?q={texto}&fields=…&limit=20

  Documentación                      https://api.artic.edu/docs/
  -----------------------------------------------------------------------------------------------------------

La API externa usa su propia instancia de Retrofit, separada de la del backend propio. Sus datos se
muestran solo en la pantalla Obras y no se guardan en Room ni en los microservicios.

Códigos de respuesta

  ---------------------------------------------------------------------------------------------------
  Código         Cuándo ocurre
  -------------- ------------------------------------------------------------------------------------
  400            Datos inválidos (con detalle por campo) o JSON mal formado

  401            Correo o contraseña incorrectos

  404            El recurso no existe

  409            Dato duplicado (id, correo o RUT)

  503            Otro microservicio no responde (por ejemplo, ms-usuarios apagado)
  ---------------------------------------------------------------------------------------------------

5. Pasos para ejecutar el proyecto

5.1 Levantar el backend (Docker)

Requisitos: Docker Desktop encendido y JDK 21 instalado, con JAVA_HOME configurado. No hace falta
instalar Maven: se usa mvnw.

1.  Abrir PowerShell en la carpeta backend.

2.  Ejecutar .\docker-up.bat. Compila los .jar con mvnw y levanta los 7 contenedores.

3.  Esperar 1 a 2 minutos y comprobar con docker compose ps que los 7 estén en estado healthy.

4.  Verificar el panel de Eureka en http://localhost:8761 (5 servicios en UP).

5.  Verificar el gateway en http://localhost:8080/api/museos (debe mostrar 12 museos).

Comandos útiles:

  docker compose up -d # enciende todo (sin recompilar)

  docker compose stop # pausa el backend

  docker compose down # apaga todo (los datos de Postgres se conservan)

  docker compose logs -f ms-pedidos # logs en vivo de un servicio

Alternativa sin Docker: con PostgreSQL local en el puerto 5433 (usuario postgres, clave 123) y las 4
bases creadas, ejecutar backend\launch.bat y elegir la opción 1.

Base de datos creada y poblada al iniciar

Las bases usuarios, museos, productos y pedidos se crean con docker-init/01-crear-bases.sql, y
Hibernate crea las tablas (ddl-auto: update). Cada microservicio carga sus datos iniciales al
arrancar con un DataLoader, sin duplicar si se reinicia:

-   ms-usuarios: admin@museo.cl / Admin123 (Administrador) e investigador@museo.cl / Invest123
    (Investigador).

-   ms-museos: 12 museos (MU01 a MU12).

-   ms-productos: 10 productos (C001 a C004, L001 a L003, M001 a M003).

5.2 Ejecutar la app Android

Requisitos: Android Studio, y un emulador o celular con Android 7.0 (API 24) o superior.

La URL del backend está en network/RetrofitInstance.kt:

  private const val URL_BACKEND = "http://localhost:8080/"

  ---------------------------------------------------------------------------------------------------
  Dispositivo                   Configuración
  ----------------------------- ---------------------------------------------------------------------
  Celular por USB               Dejar localhost y ejecutar adb reverse tcp:8080 tcp:8080. Hay que
                                repetirlo cada vez que se reconecta el cable.

  Emulador                      Funciona igual con adb reverse. Sin él, cambiar la URL a
                                http://10.0.2.2:8080/.

  Celular por Wi-Fi             Cambiar la URL a la IP del PC (por ejemplo
                                http://192.168.1.50:8080/), en la misma red y con el puerto 8080
                                permitido en el firewall.
  ---------------------------------------------------------------------------------------------------

1.  Levantar el backend (sección 5.1).

2.  Si se usa un celular físico, conectarlo por USB y ejecutar adb reverse tcp:8080 tcp:8080.

3.  Abrir el proyecto en Android Studio, esperar el Gradle Sync y presionar Run.

4.  Iniciar sesión con admin@museo.cl / Admin123, o registrar un usuario nuevo.

5.3 Pruebas

-   App: 65 pruebas unitarias (JUnit 4, MockK, kotlinx-coroutines-test) con .\gradlew.bat
    testDebugUnitTest, y 6 pruebas de interfaz (Compose UI Test) con .\gradlew.bat
    connectedDebugAndroidTest.

-   Backend: 16 pruebas (JUnit 5 y Mockito, sin base de datos) con .\mvnw.cmd clean install dentro
    de backend.

6. APK firmado y KeyStore

  ---------------------------------------------------------------------------------------------------
  Elemento                 Ubicación                           Detalle
  ------------------------ ----------------------------------- --------------------------------------
  APK firmado              app/release/app-release.apk         Variante release, optimizada con R8

  KeyStore                 keystore/museo.jks                  Alias museo, validez de 25 años

  Reglas de R8             app/src/main/keepRules/rules.keep   Clases que R8 no debe eliminar
  ---------------------------------------------------------------------------------------------------

Proceso de firma:

1.  En Android Studio: Build → Generate Signed App Bundle or APK → APK.

2.  Create new… para crear el KeyStore museo.jks (contraseña, alias museo, validez de 25 años y
    datos del certificado).

3.  Seleccionar la variante release y presionar Create.

Instalar el APK en un celular: adb install -r app/release/app-release.apk.

[PENDIENTE: insertar la captura del asistente Generate Signed Bundle or APK, con la ruta del keystore y el
alias visibles y las contraseñas ocultas]

(Imagen: docs/keystore.png)
Figura 1. Archivo KeyStore museo.jks dentro del proyecto

(Imagen: docs/apk-firmado.png)
Figura 2. APK release firmado (app-release.apk) abierto en Android Studio

7. Planificación y trabajo en equipo

Tablero de Trello con la distribución de tareas entre los integrantes (CA: Cristóbal, AG: Anderson):

(Imagen: docs/trello.png)
Figura 3. Tablero Trello "Museo de los Museos - DSY1105"

Commits de cada integrante en el repositorio de GitHub:

(Imagen: docs/commits-equipo.png)
Figura 4. Historial de commits del equipo en GitHub


Nota: las capturas de pantalla (Figuras 1 a 4) están en la carpeta docs/ del proyecto y en la versión README.docx.
