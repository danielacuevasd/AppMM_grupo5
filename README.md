# App Master Martini - Grupo 5

**Integrantes:** Diego Reyes y Daniela Cuevas
**Asignatura:** Desarrollo de Aplicaciones Móviles (DSY1105) · Ingeniería en Informática · Duoc UC

Aplicación móvil en **Kotlin** y **Jetpack Compose** para el caso de **Master Martini Chile SPA**: una plataforma de contenidos técnicos (recetas, videos y cursos) para emprendedores y profesionales de pastelería, chocolatería, panadería y heladería.

Es un **MVP académico**: todos los datos y contenidos son ficticios.

---

## Arquitectura

La entrega está formada por tres partes que se comunican con **Retrofit**:

```text
┌──────────────┐   HTTP :8081   ┌──────────────────┐
│              │ ─────────────► │  ms-usuarios      │──► H2 (data/usuarios)
│  App Android │                └──────────────────┘
│  (Compose,   │   HTTP :8082   ┌──────────────────┐
│   MVVM)      │ ─────────────► │  ms-catalogo      │──► H2 (data/catalogo)
│              │                └──────────────────┘
│              │   HTTPS        ┌──────────────────┐
│              │ ─────────────► │ TheMealDB (API    │
└──────┬───────┘                │ externa, terceros)│
       │                        └──────────────────┘
       └──► Room (perfil del negocio y encuesta, en el teléfono) y DataStore (sesión)
```

- **ms-usuarios** y **ms-catalogo** son microservicios propios en Spring Boot con base de datos H2 en modo archivo (los datos se conservan al reiniciar).
- **TheMealDB** es una API externa de terceros, solo de lectura, que usamos en la pantalla "Ideas de postres".
- El perfil del negocio y la encuesta se guardan en el teléfono con **Room**, y la sesión con **DataStore**.

---

## Funcionalidades

1. **Sesión de usuario (ms-usuarios):** registro e ingreso con validación por campo en tiempo real. La clave se guarda como hash SHA-256 en el servidor y la sesión persiste con DataStore. Si el servidor responde que el usuario ya no existe, la sesión se cierra.
2. **CRUD de la cuenta desde la app:** crear (registro), ver (sesión), **editar** (nombre, celular y clave opcional) y **eliminar** la cuenta, desde la pantalla Perfil en ajustes.
3. **Perfil del negocio:** nombre, RUT de la empresa (con dígito verificador), tipo de negocio, cantidad de personas y dirección. Foto de perfil desde la cámara o la galería.
4. **Encuesta de intereses:** intereses, objetivo y preferencia de recibir novedades.
5. **Catálogo (ms-catalogo), pantalla Aprender:** recetas, cursos y videos con filtros por tipo y por categoría, y un filtro "Guardados".
6. **Detalle de contenido y favoritos (ms-catalogo):** con opción de guardar o quitar de favoritos; los favoritos se guardan por usuario en el servidor.
7. **Ideas de postres (API externa TheMealDB):** lista de postres con imagen, buscador y detalle con categoría, origen e instrucciones.
8. **Notificaciones locales:** al guardar la encuesta con "Recibir novedades" activo, la app avisa de un contenido según los intereses elegidos.
9. **Manejo de excepciones específicas:** los repositorios usan un único bloque `try-catch` (`conManejoDeErrores` en `FallaRed.kt`). Ese bloque captura por separado `HttpException` (con su código), `SocketTimeoutException`, `UnknownHostException`, los errores de JSON (`JsonParseException`) y `IOException`. Cada caso muestra su propio mensaje en pantalla, con botón "Reintentar" donde corresponde. En los microservicios, un `@RestControllerAdvice` (`ManejadorErrores`) responde todos los errores con el mismo formato.
10. **Diseño adaptable y animaciones:** tres disposiciones de la Home (teléfono, tablet mediana y expandida) con `WindowSizeClass`, barra de navegación inferior y animaciones en el splash, las transiciones y los formularios.
11. **Recuperación de clave:** desde el Login, "¿Olvidaste tu clave?" abre una pantalla en tres pasos (correo, código de verificación con clave nueva, confirmación) con validación por campo. Es de demostración: el código se muestra en pantalla en vez de enviarse por correo.
12. **Ajustes (cuenta y accesibilidad):** desde Perfil, el botón "Ajustes" abre una pantalla con "Mi cuenta" (editar datos y eliminar la cuenta) y "Accesibilidad para público +50" (tamaño de letra Normal, Grande o Muy grande, y alto contraste). Los ajustes de accesibilidad se guardan en DataStore y se aplican a toda la app desde el tema. Son por teléfono, no por usuario.
13. **Panel del equipo (Chef y Marketing):** pestaña "Panel" visible solo para esos roles. Tiene un formulario validado por campo (tipo, título, categoría, descripción, duración y nivel) para **crear** o **editar** contenido, y la lista de contenidos publicados con botón de editar. Solo **Marketing** ve el botón de eliminar, con confirmación. La app envía el rol en la cabecera `X-Rol` y `ms-catalogo` responde 403 si no tiene permiso; el mensaje se muestra en pantalla.
14. **Roles de usuario (POO):** el registro pide elegir uno de cuatro roles. En la app, `Usuario` es una clase sellada con las subclases `Cliente`, `Chef`, `Marketing` y `Ventas`. Cada subclase sobrescribe sus permisos (`puedeCrearContenido()`, `puedeEditarContenido()`, `puedeEliminarContenido()` y `puedeVerSegmentacion()`): eso es herencia y polimorfismo. El Perfil muestra el rol con sus permisos y la barra de navegación muestra las pestañas según el rol.

| Rol | Crear contenido | Editar | Eliminar | Ver usuarios por rol |
|---|:---:|:---:|:---:|:---:|
| Cliente | – | – | – | – |
| Chef | ✓ | ✓ | – | – |
| Marketing | ✓ | ✓ | ✓ | – |
| Ventas | – | – | – | ✓ |

15. **Segmentación de usuarios para Ventas:** pantalla "Usuarios por rol", que solo ve el rol Ventas. Consume `GET /api/usuarios?rol=` con la cabecera `X-Rol` y permite filtrar por rol. Muestra un resumen por rol y solo datos no sensibles (nombre, correo y rol). Tiene estados de carga, lista vacía y error con "Reintentar".

## Recursos nativos

- **Cámara** (permiso `CAMERA`, con `FileProvider`) y **galería** de fotos.
- **Notificaciones locales** (permiso `POST_NOTIFICATIONS` en Android 13 o superior).

---

## Microservicios (endpoints)

### ms-usuarios (puerto 8081)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| POST | `/api/usuarios` | Registrar usuario. Body: `nombre`, `correo`, `telefono`, `clave`, `rol` (opcional: `CLIENTE` por defecto, `CHEF`, `MARKETING` o `VENTAS`) | 201, 400 (datos o rol inválidos), 409 (correo repetido) |
| POST | `/api/usuarios/login` | Iniciar sesión. Body: `correo`, `clave` | 200, 401 (credenciales incorrectas) |
| POST | `/api/usuarios/recuperar` | Pedir recuperación de clave. Body: `correo`. Devuelve un código de verificación de 6 dígitos (`codigoDemo`) válido por 10 minutos | 200, 400, 404 (correo no registrado) |
| POST | `/api/usuarios/restablecer` | Guardar una clave nueva. Body: `correo`, `codigo`, `clave` (mínimo 8 caracteres) | 204, 400 (código incorrecto, vencido o ya usado, o clave inválida), 404 |
| GET | `/api/usuarios?rol=` | Listar usuarios, con filtro opcional por rol. Exige la cabecera `X-Rol: VENTAS` | 200, 400 (rol inválido), 403 (cabecera ausente o de otro rol) |
| GET | `/api/usuarios/{id}` | Obtener un usuario | 200, 404 |
| PUT | `/api/usuarios/{id}` | Editar. Body: `nombre`, `telefono`, `clave` (opcional) | 200, 400, 404 |
| DELETE | `/api/usuarios/{id}` | Eliminar la cuenta | 204, 404 |


Las respuestas nunca incluyen la clave. Base de datos: `jdbc:h2:file:./data/usuarios`.

### ms-catalogo (puerto 8082)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/contenidos?tipo=&categoria=` | Listar contenidos (filtros opcionales) | 200 |
| GET | `/api/contenidos/{id}` | Obtener un contenido | 200, 404 |
| POST | `/api/contenidos` | Crear contenido. Exige la cabecera `X-Rol` con `CHEF` o `MARKETING` | 201, 400, 403 (rol sin permiso o sin cabecera) |
| PUT | `/api/contenidos/{id}` | Editar contenido. Exige `X-Rol`: `CHEF` o `MARKETING` | 200, 400, 403, 404 |
| DELETE | `/api/contenidos/{id}` | Eliminar contenido. Exige `X-Rol`: `MARKETING` | 204, 403, 404 |
| GET | `/api/favoritos/usuario/{usuarioId}` | Contenidos favoritos de un usuario | 200 |
| POST | `/api/favoritos` | Agregar favorito. Body: `usuarioId`, `contenidoId` | 201, 404 |
| DELETE | `/api/favoritos?usuarioId=&contenidoId=` | Quitar favorito | 204, 404 |

Al iniciar por primera vez carga 14 contenidos de ejemplo. Base de datos: `jdbc:h2:file:./data/catalogo`.

**Formato de los errores:** en los dos servicios, todos los errores (400, 401, 403, 404, 409 y 500) los responde el manejador global `ManejadorErrores` con el mismo cuerpo:

```json
{"fecha":"2026-12-13T15:01:00","estado":409,"error":"Conflict","mensaje":"El correo ya está registrado","ruta":"/api/usuarios"}
```

Ambos servicios tienen consola H2 en `http://localhost:{puerto}/h2-console` (usuario `sa`, sin contraseña).

## API externa: TheMealDB

Servicio público de recetas (`https://www.themealdb.com/api/json/v1/1/`), consumido con Retrofit en `MealApiService`:

| Método | Ruta | Uso |
|---|---|---|
| GET | `filter.php?c=Dessert` | Lista de postres (id, nombre, imagen) |
| GET | `lookup.php?i={id}` | Detalle de un postre (categoría, origen, instrucciones) |

**Diferencia con un microservicio propio:** TheMealDB es de terceros, solo lectura, no controlamos su contrato (por eso los campos son nulables y `meals` puede venir `null`) y no tiene base de datos nuestra. Los microservicios son nuestros: tienen CRUD, base de datos propia y un contrato que definimos nosotras.

---

## Tecnologías

- Kotlin 2.0.21 y Jetpack Compose con Material 3 (BOM 2024.09.00)
- Arquitectura MVVM con repositorios
- Retrofit 2.11 + Gson, OkHttp (logging) y Coil para imágenes
- Navigation Compose 2.8.5, con transiciones animadas
- Room 2.6.1 (con KSP) y DataStore Preferences 1.1.1
- Corrutinas y StateFlow
- Microservicios: Spring Boot 4.1 (Java 17), Spring Data JPA, Validation y H2
- Pruebas de la app: JUnit 4, MockK, kotlinx-coroutines-test, y Compose UI Test con Robolectric
- Pruebas de los microservicios: JUnit 5 y Mockito

## Flujo de datos

Pantalla → ViewModel → Repositorio → Retrofit → microservicio → H2 (usuarios y catálogo), o bien Pantalla → ViewModel → Repositorio → DAO → Room (perfil y encuesta). Las pantallas no contienen reglas: piden al ViewModel que valide y reaccionan al estado. Cada repositorio traduce los códigos HTTP (201, 401, 404, 409, etc.) y los errores de red a un resultado que la pantalla sabe mostrar.

## Estructura del código

```text
app/src/main/java/com/example/appmm_grupo5/
├── data/           # Room (DAOs de perfil y encuesta, AppDatabase), SesionDataStore
├── model/          # Entidades, estados de interfaz y jerarquía de roles (Usuario, Cliente, Chef, Marketing, Ventas)
├── navigation/     # NavGraph, Screen, NavigationEvent y pestañas según el rol (NavegacionPorRol)
├── network/        # Retrofit: UsuarioRetrofit, CatalogoRetrofit, MealRetrofit, UsuarioApi, CatalogoApi, MealApiService y DTOs
├── notificaciones/ # Canal y envío de notificaciones
├── repository/     # Repositorios (usuarios, catálogo, perfil, recuperación, API externa) y FallaRed (excepciones)
├── ui/             # Componentes, pantallas y tema
├── validation/     # Reglas de validación (correo, celular, RUT, clave, etc.)
└── viewmodel/      # ViewModels
ms-usuarios/        # Microservicio de usuarios (Spring Boot), con exception/ManejadorErrores
ms-catalogo/        # Microservicio de catálogo y favoritos (Spring Boot), con exception/ManejadorErrores
```

---

## Cómo ejecutar

**Requisitos:** Android Studio reciente (compatible con AGP 8.13), JDK 17 o superior, `compileSdk` 36, `minSdk` 24 y `targetSdk` 36. Las notificaciones se prueban mejor en Android 13 o superior.

**JDK para las pruebas:** en Android Studio, ve a *Settings → Build, Execution, Deployment → Build Tools → Gradle* y elige **OpenJDK 21** como *Gradle JDK*. Con el JDK que trae Android Studio (JBR) las pruebas de interfaz con Robolectric pueden fallar con `java.lang.VerifyError`; con OpenJDK 21 pasan todas.

### 1. Encender los microservicios

En dos terminales distintas, desde la raíz del proyecto:

```bash
cd ms-usuarios
./mvnw spring-boot:run        # en Windows: .\mvnw.cmd spring-boot:run
```

```bash
cd ms-catalogo
./mvnw spring-boot:run
```

Quedan en `http://localhost:8081` (usuarios) y `http://localhost:8082` (catálogo). Las bases de datos se crean solas en la carpeta `data/` de cada servicio.

### 2. Ejecutar la app

1. Abre la carpeta raíz del proyecto con **Open** en Android Studio.
2. Espera la sincronización de Gradle (**Sync Project with Gradle Files**).
3. Elige un emulador y pulsa **Run** (▶) con la configuración `app`.

La app llama a los servicios en `10.0.2.2`, que desde el emulador es el computador anfitrión. La pantalla "Ideas de postres" necesita internet en el emulador.

No hay usuarios precargados: en la pantalla de Login usa **Regístrate** para crear una cuenta.

**Recorrido sugerido:** crear cuenta → completar el perfil y la encuesta → explorar el catálogo y usar los filtros → abrir un contenido y guardarlo como favorito → ver "Guardados" → abrir "Postres" y ver el detalle de uno → editar los datos de la cuenta → cerrar sesión → eliminar la cuenta. Para ver los roles, crea cuentas con rol **Marketing** (aparece la pestaña "Panel" para crear, editar y eliminar contenido) y **Ventas** (aparece la pestaña "Ventas" con los usuarios filtrados por rol).

## Pruebas

```bash
./gradlew :app:testDebugUnitTest          # pruebas unitarias y de interfaz (no necesitan emulador)
./gradlew :app:connectedDebugAndroidTest  # prueba de la base de datos (con emulador encendido)
cd ms-usuarios && ./mvnw test             # pruebas del microservicio de usuarios
cd ms-catalogo && ./mvnw test             # pruebas del microservicio de catálogo
```

- **App: 295 pruebas** con **JUnit + MockK**. La red, DataStore y Room van mockeados, así que no necesitan servidores.
- **Pruebas de interfaz con Compose** (`LoginScreenTest` y `RegistroScreenTest`). Se ejecutan con **Robolectric** como pruebas locales, sin emulador. Revisan que los errores se vean en pantalla, que el rol sea obligatorio y que los mensajes del servidor lleguen al usuario.
- **Microservicios:** ms-usuarios 21 y ms-catalogo 16 pruebas con JUnit 5 + Mockito, incluido el manejador global de errores (`ManejadorErroresTest`).

**Cobertura de la lógica** (medida con *Run with Coverage*, en líneas): `repository` 98 %, `validation` 99 %, `model` 99 % y `viewmodel` 93 %. En conjunto la lógica tiene 96 % de cobertura.

![Cobertura de pruebas unitarias](docs/capturas/cobertura.png)

### Pruebas para mostrar en vivo

Se ejecutan en Android Studio con la flecha verde que aparece al lado de cada prueba.

| Prueba | Qué se prueba | Qué se mockea | Qué se espera |
|---|---|---|---|
| `LoginScreenTest` › `ingresar_con_campos_vacios_muestra_los_errores_y_no_llama_al_servidor` | La pantalla de Login real dibujada con Compose: se presiona **Ingresar** sin datos | Nada: se usa el `UsuarioViewModel` real y la llamada al servidor se reemplaza por un contador | Aparece la ventana "Revisa el formulario" con "El correo es obligatorio" e "Ingresa tu clave", y el contador del servidor queda en 0 |
| `UsuarioRepositoryTest` › `login_con_timeout_devuelve_TiempoAgotado` | Que el repositorio capture `SocketTimeoutException` por separado | `UsuarioApi` (MockK) lanza `SocketTimeoutException` | El resultado es `ErrorRed(FallaRed.TiempoAgotado)`, que se muestra como "ms-usuarios tardó demasiado en responder" |
| `VentasViewModelTest` › `un_rol_sin_permiso_no_llama_al_servidor` | Que un Cliente no pueda ver la segmentación de usuarios | `UsuarioRepository` (MockK) | Error "Solo el rol Ventas puede ver esta información", lista vacía y `coVerify(exactly = 0)`: el servidor nunca se llamó |

---

## APK firmado

El APK de entrega está en `app/release/app-release.apk` y la llave con la que se firmó en `app/keystore/mastermartini.jks`. La llave se creó solo para este curso y no se usa en ningún otro proyecto.

| Dato de la llave | Valor |
|---|---|
| Archivo | `app/keystore/mastermartini.jks` |
| Alias | `mastermartini` |
| Contraseña del almacén y de la clave | `MasterMartini2026` |
| Algoritmo | RSA 2048, válida por 10.000 días |

**Cómo se creó la llave** (una sola vez):

```bash
keytool -genkeypair -v -keystore app/keystore/mastermartini.jks -alias mastermartini -keyalg RSA -keysize 2048 -validity 10000
```

**Cómo se firma el APK:** el bloque `signingConfigs` de `app/build.gradle.kts` apunta a esa llave y el tipo de compilación `release` lo usa (`signingConfig = signingConfigs.getByName("release")`).

**Cómo generar el APK:**

```bash
./gradlew :app:assembleRelease
```

El resultado queda en `app/build/outputs/apk/release/app-release.apk` (la carpeta `build/` no se sube a git), así que se copia a `app/release/`. El `.gitignore` bloquea `*.apk` y `*.jks`, y por eso tiene las excepciones `!app/release/*.apk` y `!app/keystore/*.jks` al final.

**Cómo verificar la firma:**

```bash
apksigner verify --verbose --print-certs app/release/app-release.apk
```

Debe responder `Verifies` y mostrar el certificado `CN=Master Martini Grupo 5`.

**Cómo instalarlo y probarlo en el emulador:**

1. Desinstala antes la versión de desarrollo, porque está firmada con otra llave y Android no permite actualizar entre firmas distintas.
2. Enciende `ms-usuarios` (puerto 8081) y `ms-catalogo` (puerto 8082) como se indica en "Cómo ejecutar".
3. Instala el APK con `adb install app/release/app-release.apk`, o arrástralo sobre el emulador.
4. La app llama a los servicios en `10.0.2.2`. En un celular físico no funcionaría sin cambiar esa URL (`UsuarioRetrofit.kt y CatalogoRetrofit.kt`) por la IP del computador y volver a generar el APK.

### Evidencia de la llave y del APK

![APK verificado con apksigner](docs/capturas/apk-verificado.png)

![Llave y APK dentro del repositorio](docs/capturas/jks-y-apk.png)

---

## Decisiones y límites del MVP

- Los datos y contenidos son ficticios. Los microservicios corren en el computador y la app se prueba en el emulador.
- La clave se guarda con SHA-256 sin sal en el servidor; en un producto real se usaría un algoritmo para claves (bcrypt o Argon2) y se protegería la API con autenticación.
- La recuperación de clave es de demostración: no se envía correo y el servidor devuelve el código en la respuesta (`codigoDemo`); en un producto real llegaría por correo. Los códigos viven en memoria (se pierden al reiniciar), no limitan los intentos fallidos y el 404 revela si un correo está registrado.
- Los roles (`CLIENTE`, `CHEF`, `MARKETING`, `VENTAS`) se envían en la cabecera `X-Rol` y los servidores confían en ella (`ms-usuarios` para el listado de usuarios y `ms-catalogo` para crear, editar y eliminar contenidos). Es una solución de MVP; en un producto real el rol saldría de un token firmado (JWT).
- El rol se elige al registrarse y no se puede cambiar desde la edición de perfil.
- La app usa HTTP (`usesCleartextTraffic`) porque los servicios son locales; en producción serían HTTPS.
- Los favoritos no verifican contra `ms-usuarios` que el usuario exista: se mantuvo cada microservicio independiente.
- La notificación es local y de demostración.
- Mientras se desarrolla, si cambia el esquema de Room la base local se recrea (`fallbackToDestructiveMigration`).
- **Mejoras futuras:** eventos e inscripción, GPS, "Mis creaciones" y roles firmados con JWT.

## Flujo de trabajo

GitHub con `main` estable, `develop` de integración y ramas `feature/*` con Pull Requests revisados por el otro integrante. Tareas y responsables en un tablero de Trello ("Proyecto MM - Desarrollo de aplicaciones móviles (Grupo 5)").

### Evidencia de commits por persona

Commits propios (sin contar los merges), medidos en `develop` el 13-12-2026:

| Integrante | Usuario de GitHub | Commits | Principales aportes |
|---|---|---:|---|
| Diego Reyes | `Neif275` | 58 | ms-catalogo (CRUD, favoritos y BD), Retrofit base, integración del catálogo, pruebas del catálogo, APK firmado, roles en la app (POO), segmentación para Ventas, excepciones específicas, pruebas de interfaz y cobertura, entrega final |
| Daniela Cuevas | `danielacuevasd` | 59 | ms-usuarios (CRUD, login y BD), integración de usuarios, API externa TheMealDB, clientes Retrofit separados, roles en ms-usuarios y ms-catalogo, recuperación de clave, accesibilidad, panel del equipo, README |

Para revisarlo en el repositorio:

```bash
git shortlog -sn --no-merges develop
```