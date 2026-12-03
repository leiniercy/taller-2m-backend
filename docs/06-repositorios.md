# 06 — Repositorios y Capa de Datos

## Repositorios JPA (Spring Data)
| Repositorio | Entidad | Métodos especiales |
|---|---|---|
| `UserRepository` | User | `findByUsername`, `findByEmail`, `existsByUsername/Email` |
| `RoleRepository` | Role | `findByName(ERole)` |
| `ProductRepository` | Product | `findAllByOrderByIdAsc` |
| `MovileRepository` | Movile | `findAllByOrderByIdAsc`, `countByName` (native), `findByPriceLessThan` (native) |
| `ChargerRepository` | Charger | `findAllByOrderByIdAsc` |
| `RelojRepository` | Reloj | `findAllByOrderByIdAsc` |
| `SellRepository`, `CustomerRepository`, `FileRepository` | Sell / Customer / File | Base (`findAll`, `findById`, `deleteById`) |
| `FileRepository` | File | `findByName / findByNameEquals`, `eliminarPorId` (native @Modifying) |

## Migraciones Flyway
- **V1**: tabla `roles` (id, name UNIQUE)
- **V2**: tabla `users` (id, username, email, taller, password)
- **V3**: tabla `users_to_roles` (user_id, role_id FK)
- **V4**: insert `ROLE_USER`, `ROLE_ADMIN`, `ROLE_MODERATOR`

## Configuración BD (`application.properties`)
- PostgreSQL `jdbc:postgresql://localhost:5432/tallerM2`, user `postgres`, pwd `1234`.
- `ddl-auto=update`, dialect `PostgreSQL81Dialect`, show-sql=false.

## MinIO
- `minio.url=http://127.0.0.1:9099`, accessKey `minio`, secretKey `minio1234`, bucket `prueba`.