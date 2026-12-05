# taller-2m-backend

API REST para la gestión de un taller de teléfonos móviles. Spring Boot con autenticación JWT,
gestión de usuarios (roles USER/MODERATOR/ADMIN), clientes, productos, facturas (ventas) y logs del sistema.

## Tabla de contenidos

- [Características](#características)
- [Stack técnico](#stack-técnico)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Requisitos e instalación](#requisitos-e-instalación)
- [Variables de entorno](#variables-de-entorno)
- [Endpoints](#endpoints)
- [Roles y permisos](#roles-y-permisos)
- [Testing](#testing)
- [API Explorer](#api-explorer)
- [Convenciones de trabajo](#convenciones-de-trabajo)
- [Documentación](#documentación)
- [Licencia](#licencia)

## Características

- **Autenticación JWT** con roles (USER, MODERATOR, ADMIN)
- **Gestión de usuarios** con verificación por email
- **Clientes** con validaciones de campos y ordenación paginada
- **Productos** con tipos (accesorio, repuesto, etc.)
- **Móviles** (teléfonos) con seguimiento de taller
- **Cargadores** para manejo de stock
- **Ventas** con generación de PDFs de reportes
- **Reloj** (repertorio) para control de préstamo/rastreo de dispositivos
- **Subida de imágenes** para productos (vía MinIO)
- **Logs del sistema** y endpoint de configuración
- **OpenAPI 3 (Swagger)** para explorar la API

## Stack técnico

| Componente | Tecnología |
|------------|-----------|
| Framework  | Spring Boot 2.5.4 |
| Lenguaje   | Java 11 |
| ORM        | Spring Data JPA (Hibernate) |
| Base de datos | PostgreSQL 13 |
| Migrations | Flyway |
| Almacén de archivos | MinIO/S3 |
| Seguridad  | Spring Security + JWT |
| Documentación API | Springdoc OpenAPI 3 |
| Tests      | JUnit 5 + Mockito + Testcontainers |

## Estructura del proyecto

```
src/main/java/tallerM2/tallerM2/
├── configuration/    # Security, Swagger, MinIO, CORS, JWT
│   ├── configuration/
│   ├── dto/
│   ├── filters/
│   ├── jwt/
│   └── service/
├── controller/       # Endpoints REST (6+ controladores + auth)
├── model/            # Entidades JPA (User, Customer, Product, Customer, Movile, Reloj, Charge, Sell, File, Role)
├── repository/       # Interfaces JPA (spring-data-jpa)
├── services/         # Lógica de negocio (interfaz + implementación)
│   ├── IService.java
│   └── servicesImpl/
└── exceptions/       # Global handler, custom exceptions, ErrorObject

src/main/resources/
└── db/migration/     # Migraciones Flyway (V1__...V4__insert_roles.sql)

src/test/             # Tests JUnit + Mockito + Testcontainers
```

## Requisitos e instalación

### 1. Requisitos previos

- Java 11+
- Maven 3.8+ (o usar `./mvnw`)
- PostgreSQL 13+
- MinIO (u otro S3) - opcional para imágenes

### 2. Clonar e instalar

```bash
git clone https://github.com/leiniercy/taller-2m-backend.git
cd taller-2m-backend

# Copiar variables de entorno
cp .env.defaults .env
# Editar .env y completar los valores requeridos

# Compilar
mvn clean install
```

### 3. Levantar servicios de apoyo (Docker)

```bash
# Fetch/Start PostgreSQL en puerto 5432, MinIO en 9000/9090
docker-compose up -d

# Aplicar migraciones y seed de roles
mvn flyway:migrate
mvn flyway:repeat -Dflyway.url=jdbc:postgresql://localhost:5432/taller_m2
```

### 4. Ejecutar

```bash
mvn spring-boot:run
```

La API queda en `http://localhost:8080/api/v1`.

## Variables de entorno

Ver `.env.defaults` para la plantilla completa. Copiarla a `.env` y rellenar los valores.

| Variable | Descripción | Valor por defecto |
|----------|-------------|-------------------|
| `SPRING_DATASOURCE_URL` | URL de PostgreSQL | `jdbc:postgresql://localhost:5432/tallerM2` |
| `SPRING_DATASOURCE_USERNAME` | Usuario DB | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | Password DB | *(requerido)* |
| `SERVER_PORT` | Puerto HTTP | `8080` |
| `TALLER2M_APP_ALLOWED_ORIGIN_LOCAL` | Origen CORS local | `http://localhost:3000` |
| `TALLER2M_APP_JWT_SECRET` | Secreto JWT | *(requerido)* |
| `TALLER2M_APP_JWT_EXPIRATION_MS` | Expiración JWT | `86400000` (24h) |
| `MINIO_URL` | URL MinIO/S3 | `http://127.0.0.1:9099` |
| `MINIO_ACCESS_KEY` | Access key MinIO | *(requerido)* |
| `MINIO_SECRET_KEY` | Secret key MinIO | *(requerido)* |
| `MINIO_BUCKET_NAME` | Bucket S3 | `prueba` |
| `SPRING_MAIL_HOST` | SMTP host | `smtp.nauta.cu` |
| `SPRING_MAIL_PORT` | SMTP port | `25` |

> ⚠️ Nunca subir `.env` al repositorio. Contiene secretos.

## Endpoints

### Autenticación

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/v1/auth/signup` | Registrar usuario nuevo |
| POST | `/api/v1/auth/signin` | Login → JWT token |
| GET  | `/api/v1/auth/get/{email}` | Obtener usuario por email |
| GET  | `/api/v1/auth/email/{email}` | Verificar email |

### Usuarios

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET  | `/api/v1/user/all` | Listar usuarios (ADMIN/MODERATOR) |
| GET  | `/api/v1/user/all/sorted` | Usuarios ordenados |
| GET  | `/api/v1/user/get/{id}` | Detalle usuario |
| GET  | `/api/v1/user/get/name/{username}` | Buscar por username |
| POST | `/api/v1/user/save` | Crear usuario |
| PUT  | `/api/v1/user/update/{id}` | Actualizar usuario |
| PUT  | `/api/v1/user/change/password/{id}/{username}` | Cambiar password |
| DELETE | `/api/v1/user/delete/{id}` | Eliminar usuario |
| DELETE | `/api/v1/user/deleteAll` | Eliminar todos |

### Clientes

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET  | `/api/v1/customer/all` | Listar clientes |
| GET  | `/api/v1/customer/all-sorted` | Ordenados |
| GET  | `/api/v1/customer/get/{id}` | Detalle |
| POST | `/api/v1/customer/save` | Crear |
| PUT  | `/api/v1/customer/update` | Actualizar |
| DELETE | `/api/v1/customer/delete/{id}` | Eliminar |
| DELETE | `/api/v1/customer/deleteAll` | Eliminar todos |

### Productos

(Siguiendo el mismo patrón: `/all/{taller}`, `/get/{id}`, `/save`, `/update`, `/delete`, `/deleteAll`, `/image/{name}`)

- GET `/api/v1/product/all/{taller}`, `/all/product/cant/{taller}`, `/all/accesorio/{taller}`, `/getCant/{taller}`, `/get/{id}`, `/image/{name}`
- POST `/api/v1/product/save`, PUT `/api/v1/product/update/{id}`, DELETE `/api/v1/product/delete/{id}`, DELETE `/api/v1/product/deleteAll`

### Moviles (dispositivos)

- GET `/api/v1/movile/all/{taller}`, `/all-sorted`, `/get/{id}`, `/getCant/{taller}`
- POST `/api/v1/movile/save`, PUT `/api/v1/movile/update/{id}`
- DELETE `/api/v1/movile/delete/{id}`, `/api/v1/movile/deleteAll`

### Cargadores

- GET `/api/v1/charger/all/{taller}`, `/all-sorted`, `/get/{id}`, `/getCant/{taller}`
- POST `/api/v1/charger/save`, PUT `/api/v1/charger/update/{id}`
- DELETE `/api/v1/charger/delete/{id}`, `/api/v1/charger/deleteAll`

### Ventas (Facturación)

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/v1/sell/all` | Listar ventas |
| GET | `/api/v1/sell/all-sorted` | Ordenadas |
| GET | `/api/v1/sell/all/date/{sellDate}/{taller}` | Ventas por día |
| GET | `/api/v1/sell/all/date/week/{taller}` | Ventas por semana |
| GET | `/api/v1/sell/all/date/month/{taller}` | Ventas por mes |
| GET | `/api/v1/sell/all/date/month/product/{taller}` | Ventas por mes y producto |
| GET | `/api/v1/sell/get/{id}` | Detalle |
| POST | `/api/v1/sell/save` | Crear venta |
| POST | `/api/v1/sell/pdf/diario/{taller}` | PDF reporte diario |
| POST | `/api/v1/sell/pdf/venta/{taller}/{name}` | PDF por venta |
| DELETE | `/api/v1/sell/delete/{id}`, `/api/v1/sell/deleteAll` | Eliminar |

### Repertorio (Reloj - tracking)

- GET `/api/v1/reloj/all/{taller}`, `/all-sorted`, `/get/{id}`, `/getCant/{taller}`
- POST `/api/v1/reloj/save`, PUT `/api/v1/reloj/update/{id}`
- DELETE `/api/v1/reloj/delete/{id}`, `/api/v1/reloj/deleteAll`

> Para el listado completo y estructuras de respuesta, usar el **Swagger UI** (ver sección siguiente).

## Roles y permisos

| Rol | Permisos |
|-----|----------|
| `ROLE_USER` | Acceso a recursos básicos (cliente, productos) |
| `ROLE_MODERATOR` | Además: ver usuarios, logs, modificar pedidos |
| `ROLE_ADMIN` | Todo: usuarios, logs, configuración, etc. |

El token JWT se envía en el header `Authorization: Bearer <token>`.

## Testing

| Comando | Descripción |
|---------|-------------|
| `mvn test` | Tests unitarios + integración |
| `mvn verify` | Corre tests y hace package |
| `mvn checkstyle:check` | Verificación de estilo |
| `mvn spotless:apply` | Añade/remueve imports, formatea código |

Los tests usan Testcontainers (PostgreSQL real en contenedor) y Mockito para mocks.

## API Explorer

Cuando la app está corriendo:

```text
http://localhost:8080/swagger-ui.html
http://localhost:8080/v3/api-docs
```

Swing UI permite probar endpoints directamente desde el navegador.

## Convenciones de trabajo

- **Commits**: `<type>: <subject>` (types: feat, fix, refactor, docs, test, chore, perf, ci)
- **Validación**: input validado en los boundaries; falla rápido con mensajes claros
- **Inmutabilidad**: no mutar objetos, crear copias nuevas con el cambio
- **Archivos pequeños**: 200-400 líneas típico, 800 máximo
- **No secrets**: usar solo variables de entorno; nunca hardcodear

> Ver `docs/` para datos completos de arquitectura, seguridad y flujos.

## Documentación

- [`docs/01-arquitectura.md`](./docs/01-arquitectura.md) - Arquitectura general
- [`docs/02-modelos.md`](./docs/02-modelos.md) - Modelos de datos
- [`docs/03-seguridad.md`](./docs/03-seguridad.md) - Autenticación, JWT y CORS
- [`docs/04-controladores.md`](./docs/04-controladores.md) - Detalle de endpoints
- [`docs/05-servicios.md`](./docs/05-servicios.md) - Servicios e interfaces
- [`docs/06-repositorios.md`](./docs/06-repositorios.md) - Repositorios JPA
- [`docs/07-configuracion.md`](./docs/07-configuracion.md) - Configuración avanzada
- [`docs/09-flyway.md`](./docs/09-flyway.md) - Migraciones
- [`docs/11-tests.md`](./docs/11-tests.md) - Estrategia de testing

## Licencia

Este repo es código interno (sin licencia pública específica).
