# AutoRegistro API — Backend Oficial (Lemac DataLab)

Backend REST desarrollado en **Spring Boot 3.5 (Java 21)** con persistencia en **PostgreSQL (Supabase)** y despliegue continuo mediante **Docker en Render**. Está diseñado para operar de forma compatible 1:1 con la aplicación móvil Android **AutoRegistroApp** (escala común `0..4`, 4 ámbitos de seguimiento, sincronización *offline-first* y detección automática de niveles críticos).

> **Aviso importante:** Esta plataforma es una herramienta de apoyo y seguimiento personal. No diagnostica, no prescribe tratamientos ni atiende urgencias clínicas.

---

## 1. Enlaces de Producción (Render)

* **URL Base de la API:** `https://lemac-datalab.onrender.com`
* **Health Check (Estado del servicio):** `https://lemac-datalab.onrender.com/api/health`
* **Documentación Interactiva (Swagger UI):** `https://lemac-datalab.onrender.com/swagger-ui.html`
* **Especificación OpenAPI (JSON):** `https://lemac-datalab.onrender.com/v3/api-docs`

*(Nota: Al utilizar el plan gratuito de Render, el servicio entra en reposo tras 15 minutos de inactividad y tarda ~40–50 segundos en despertar ante la primera petición).*

---

## 2. Arquitectura y Stack Tecnológico

* **Framework:** Spring Boot `3.5.7` (Web, Data JPA, Security, OAuth2 Resource Server JWT, Validation).
* **Lenguaje y Runtime:** Java `21` (Eclipse Temurin JRE en contenedor Docker multi-etapa).
* **Base de Datos en la Nube:** PostgreSQL en **Supabase** (conectado mediante *Session Pooler* IPv4).
* **Documentación:** SpringDoc OpenAPI / Swagger UI `2.8.14`.
* **Pruebas Automatizadas:** JUnit 5 + Spring MockMvc + H2 en memoria (`AutoRegistroApiTests.java`).

---

## 3. Configuración en la Nube (Supabase + Render)

### Base de Datos en Supabase
El proyecto se conecta al **Session Pooler** de Supabase (`aws-2-us-east-1.pooler.supabase.com`, puerto `5432`) para garantizar compatibilidad IPv4 con Render y estabilidad en las transacciones de Hibernate/JPA.

### Variables de Entorno en Render (`Environment`)
Para desplegar el servicio en Render con runtime **Docker**, se utilizan las siguientes variables de entorno:

| Variable | Descripción / Valor configurado |
| :--- | :--- |
| `DB_URL` | `jdbc:postgresql://aws-2-us-east-1.pooler.supabase.com:5432/postgres?sslmode=disable` |
| `DB_USER` | `postgres.rxnnzcshtwowwrbkigtj` |
| `DB_PASSWORD` | *(Contraseña de la base de datos configurada en Supabase)* |
| `SPRING_JPA_DATABASE_PLATFORM` | `org.hibernate.dialect.PostgreSQLDialect` |
| `SPRING_JPA_PROPERTIES_HIBERNATE_TEMP_USE_JDBC_METADATA_DEFAULTS` | `false` |
| `JWT_SECRET` | Clave secreta HMAC-SHA256 de al menos 32 caracteres |
| `CORS_ORIGIN` | `*` |
| `SEED_ADMIN_EMAIL` | `admin@lemac.test` |
| `SEED_ADMIN_PASSWORD` | `ClaveAdminSegura123!` |

---

## 4. Credenciales Precargadas (`DataSeeder`)

Al iniciar por primera vez contra una base de datos vacía, el sistema crea automáticamente los catálogos base (`NEURODESARROLLO`, `DBT`, `ADICCIONES`) y dos cuentas de prueba:

* **Usuario Estándar (Demo):**
  * **Email:** `demo@lemac.test`
  * **Contraseña:** `Demo1234!`
  * **Rol:** `USUARIO`
* **Administrador:**
  * **Email:** `admin@lemac.test`
  * **Contraseña:** `ClaveAdminSegura123!`
  * **Rol:** `ADMIN`

---

## 5. Endpoints Principales de la API

### Públicos (Sin Token)
* `GET /api/health` — Verifica que el servidor esté activo y retorna el aviso no clínico.
* `GET /api/catalogos` — Retorna la versión del catálogo y las listas de opciones/acciones por ámbito.
* `POST /api/auth/registro` — Registra una nueva cuenta de usuario (`nombre`, `email`, `password` mínimo 8 caracteres).
* `POST /api/auth/login` — Autentica al usuario y entrega `token` (JWT access, 1 hora) y `refreshToken` (7 días).
* `POST /api/auth/refresh` — Renueva el token de acceso usando `refreshToken`.

### Protegidos (Requieren header `Authorization: Bearer <token>`)
* `GET /api/registros` — Lista los registros activos (`eliminado = false`) del usuario autenticado. Permite filtrar con `?ambito=ESTADO_ANIMO|NEURODESARROLLO|DBT|ADICCIONES`.
* `POST /api/registros` — Crea o actualiza un registro con ID determinista (`usuario|fechaDia|AMBITO`). Evalúa niveles críticos (`nivel >= 4`, `nivelElevacion >= 4`, `riesgoAlto` o `psicosis`) y devuelve `avisoApoyo` con líneas de ayuda gratuitas (`*4141`, `600 360 7777`, `131`).
* `POST /api/registros/sync` — Sincronización por lotes desde Android Room aplicando resolución de conflictos *Last-Write-Wins* mediante `modificadoUtc`.
* `DELETE /api/registros/{id}` — Realiza borrado lógico (`eliminado = true`) del registro indicado.
* `PUT /api/admin/catalogos/{ambito}` — *(Solo rol `ADMIN`)* Actualiza opciones y acciones de un ámbito.

---

## 6. Conexión desde la App Android (`RetrofitClient.kt`)

Para conectar la aplicación móvil Android al entorno desplegado en Render, configurar `BASE_URL` en `RetrofitClient.kt`:

```kotlin
private const val BASE_URL = "[https://lemac-datalab.onrender.com/](https://lemac-datalab.onrender.com/)"
