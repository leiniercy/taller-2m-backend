# 01 — Arquitectura General

## Stack
| Componente | Versión / Detalle |
|---|---|
| Framework | Spring Boot 2.5.4 |
| JDK | 11 (target), runtime Java 27 |
| Build | Maven (`mvnw` + `.mvn/wrapper`) |
| Base de datos | PostgreSQL 2 (Spring Data JPA + Flyway) |
| Seguridad | Spring Security + JWT (jjwt 0.9.1) |
| Almacenamiento archivos | MinIO 6.0.8 |
| PDF | iText 5.5.13 |
| Mail | spring-boot-starter-mail (Nauta CU SMTP) |
| Swagger | springfox 2.9.2 + springdoc-openapi 1.2.30 |
| DTOs / Validation | Lombok, Hibernate Validator |

## Estructura de paquetes
```
tallerM2.tallerM2
├── TallerM2Application.java      # Entry point + fillDB() demo
├── configuration/                 # Security, JWT, CORS, Swagger, MinIO, OpenAPI
│   ├── dto/                       # SignInRequest, SignUpRequest, JwtResponse, UserResponse
│   ├── filters/                   # AuthTokenFilter, TimeAccessFilter
│   ├── jwt/                       # JwtUtil
│   ├── service/                   # UserDetailsServiceImpl, AuthEntryPointJwt
│   └── service/                   # UserDetailsImpl
├── controller/                    # 8 REST controllers
├── model/                         # 10 entidades JPA
├── repository/                    # 9 JpaRepository
├── services/                      # I*Service (interfaces) + servicesImpl/*
├── utils/                         # EmailSenderService, MinioAdapter, Util, DTOs
├── exceptions/                    # ErrorObject, BadRequest, Conflict, ValueNotFound, ErrorHandler
└── resources/
    ├── application.properties
    └── db/migration/V1__…V4__…sql (Flyway)
```

## Flujo típico de una petición
```
HTTP → Controller → Service → Repository → DB
                ↕         ↕
         DTO/Entity   ExceptionHandler → ErrorObject
```
- `@RestController` + `@RequestMapping("/api/v1/<resource>")`.
- Cada endpoint devuelve `ResponseEntity<?>`.
- Seguridad global: `antMatchers("/api/v1/**").permitAll()` (stateeless, filtro JWT).

## Observaciones de graphify (723 nodos, 2427 aristas, 26 comunidades)
- **God nodes** (mayor conectividad): `ValueNotFound(95)`, `ErrorObject(72)`, `BadRequest(71)`, `Product(58)`, `User(52)`, `Movile(46)`, `Sell(43)`.
- **Surprises**: `TallerM2Application → RoleRepository / UserRepository`; `SecurityConfiguration → AuthTokenFilter / AuthEntryPointJwt / UserDetailsServiceImpl`.
- Import cycles: ninguno detectado.

## Propósito del taller
Aplicación Spring Boot de un taller técnico que gestiona productos (teléfonos, cargadores, relojes), clientes, ventas y reportes en PDF; con auth JWT, subida a MinIO y roles ROLE_USER / MODERATOR / ADMIN.