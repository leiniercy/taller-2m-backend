# 12 — Revisión de arquitectura del backend

Estado de `taller-m2-backend` (rama `master`, commit `eb4398b`).

## 1. Mapa de capas

```
Cliente HTTP
    │
    ▼
Controller (tallerM2.tallerM2.controller)  — 8 REST controllers
    │  @RequestMapping("/api/v1/<recurso>")
    │  @PreAuthorize por método (Spring Security)
    ▼
Service (tallerM2.tallerM2.services.servicesImpl)  — 8 servicios + interfaces IS*Service
    │  @Service, lógica de negocio, transacciones implícitas
    ▼
Repository (tallerM2.tallerM2.repository)  — 9 JpaRepository
    │  Spring Data JPA, queries derivadas + JPQL nativas
    ▼
PostgreSQL (Flyway V1–V4)
```

### Cruces de frontera evidenciados

| Frontera | Donde | Línea | Qué cruza |
|----------|-------|-------|-----------|
| Controller → Service | `AuthController.java` | 106, 152 | `userService.findByEmail`, `service.changePassword` |
| Controller → Service | `UserController.java` | 43–194 | `service.findAll`, `service.changePassword(id, ...)` (L154) |
| Controller → Service | `ProductController.java` | 60–182 | `service.findAll`, `service.save`, `minioAdapter.getFile` |
| Service → Repository | `UserService.java` | 178–188 | `repository.findById`, `repository.saveAndFlush` |
| Controller → util | `ProductController.obtenerImagen` | 218 | `minioAdapter.getFile(name)` |
| Security filtro → contexto | `AuthTokenFilter.doFilterInternal` | 43–47 | JWT → `SecurityContextHolder` |

## 2. Patrones vigentes y excepciones

**Patrones vigentes**
- Capa Controller / Service / Repository (arquitectura en capas clásica).
- `@RestController` + `ResponseEntity<?>` en todos los endpoints.
- JWT stateless: `AuthTokenFilter` valida token, `UserDetailsImpl` como principal.
- `@PreAuthorize` por método para autorización (modelo vigente, no `permitAll` global + whitelist).
- Herencia JPA JOINED: `Product` → `Movile` / `Charger` / `Reloj`.
- Excepciones custom: `ValueNotFound` (404), `BadRequest` (400), `Conflict` (409), `ErrorHandler` (`@RestControllerAdvice`).
- DTOs para entrada/salida (`UserSaveRequest`, `UserEditRequest`, `SellRequest`, etc.).

**Excepciones / deuda**
- `ProductController`, `MovileController`, `ChargerController`, `RelojController` duplican ~1200 líneas de CRUD+imágenes idéntico (candidato a Strategy — ver CA1.3).
- `TallerM2Application.fillDB()` eliminada en esta tarea (seed de admin con credenciales commiteadas — C3).
- `SecurityConfiguration.filterChain` usa `antMatchers("/api/v1/**").permitAll()` + `@PreAuthorize` por método; no hay deny-by-default. Rediseño pendiente (tarea hija).

## 3. Tabla de roles por endpoint

| Endpoint | Método | Roles permitidos | Notas |
|----------|--------|------------------|-------|
| `/api/v1/auth/email/{email}` | GET | ADMIN, MODERATOR | C1 — ya no devuelve la clave en el body |
| `/api/v1/user/change/password/{id}` | PUT | USER (solo propio), ADMIN, MODERATOR | C2 — identidad validada, `username` retirado del path |
| `/api/v1/product/image/{name}` | GET | Público (asset) | C4 — `name` validado, 400 si `..`, `/`, `\` |
| `/api/v1/user/all` | GET | MODERATOR, ADMIN | — |
| `/api/v1/user/all/sorted` | GET | ADMIN | — |
| `/api/v1/user/get/{id}` | GET | USER, MODERATOR, ADMIN | — |
| `/api/v1/user/save` | POST | ADMIN | — |
| `/api/v1/user/update/{id}` | PUT | ADMIN | — |
| `/api/v1/user/delete/{id}` | DELETE | ADMIN | — |
| `/api/v1/user/deleteAll` | DELETE | ADMIN | — |
| `/api/v1/product/*` | todos | USER, MODERATOR | — |
| `/api/v1/movile/*` | todos | USER, MODERATOR | — |
| `/api/v1/charger/*` | todos | USER, MODERATOR | — |
| `/api/v1/reloj/*` | todos | USER, MODERATOR | — |
| `/api/v1/customer/*` | todos | USER, MODERATOR | — |
| `/api/v1/sell/*` | todos | USER, MODERATOR | — |

## 4. Estrategia de pruebas por nivel

| Nivel | Herramienta | Qué cubre | CAs de esta ola |
|-------|-------------|-----------|-----------------|
| Unidad | JUnit 5 + Mockito | Servicios (`UserService.changePassword`) | C2 (mutación aplicable) |
| MockMvc | `@WebMvcTest` / `@SpringBootTest` | Controllers, seguridad por método | C1, C2, C4 |
| Integración | Testcontainers (documentado, no implementado) | PostgreSQL + MinIO end-to-end | — (tarea hija) |
| e2e | — | — | — (no aplicable, sin frontend) |

## 5. Backlog de tareas hijas (priorizado)

1. **ADR `2026-12-04-secrets-fuera-del-repo`**: rotar credenciales ya expuestas (canal infra, fuera del repo).
2. **ADR `2026-12-04-reset-contrasena-sin-exponer-clave`**: reset por token (reemplazar `sendEmail` con clave aleatoria).
3. **Refactor Strategy**: los 4 services de producto (CRUD+imágenes duplicado, ~1200 líneas) → patrón Strategy.
4. **Security rediseño**: `permitAll` global → deny-by-default + whitelist explícita.
5. **Testcontainers**: integración PostgreSQL/MinIO.
6. **Regenerar diagrama de clases** tras cualquier cambio de modelo JPA.

---

### ADR vigentes que gobiernan esta área

- `2026-11-19-metricas-calidad-iso-25010-sqore` — NFRs verificables con ISO 25010 (usado en HU3 y NFRs).
- `2026-11-19-segmentacion-errores-iso-27001` — hallazgos de seguridad clasificados crítico/alto/medio/bajo (ISO 27001).
- `2026-11-26-adopcion-ub-mode-como-tecnica-del-spine` — ub-mode, puertas crapper/dryer/mutator (CRAP < 10, duplicación < 0.82).

### ADR nuevas de esta tarea

- `2026-12-04-secrets-fuera-del-repo` — placeholders + `.env.defaults` + eliminación del seed + fail fast al arranque.
- `2026-12-04-reset-contrasena-sin-exponer-clave` — reset no público, sin clave en body, identidad validada; reset por token como tarea hija.
