# 09 — Base de Datos — Flyway

## Migraciones (V1–V4)

| Versión | Descripción |
|---|---|
| **V1__create_roles_table.sql** | Crea tabla `roles` (`id` serial PK, `name` text UNIQUE) |
| **V2__create_users_table.sql** | Crea tabla `users` (`id` serial PK, `username`, `email`, `taller`, `password`) |
| **V3__create_users_to_roles_table.sql** | Tabla de relación many-to-many: `user_id` FK users, `role_id` FK roles |
| **V4__insert_roles.sql** | Inserta roles: `ROLE_USER`, `ROLE_ADMIN`, `ROLE_MODERATOR` |

## Estructura final
```
users (id PK, username, email, taller, password)
roles (id PK, name UNIQUE)
users_to_roles (user_id FK → users.id, role_id FK → roles.id, PK(user_id, role_id))
```

## Relaciones en JPA
- `User.roles` → `@ManyToMany(fetch=EAGER)` + `@JoinTable(name="users_to_roles")`
- `Role` → inversa implícita (no mapping necesario)

## Configuración Flyway en `pom.xml`
- `org.flywaydb:flyway-core` como dependencia runtime.
- `spring.jpa.hibernate.ddl-auto=update` (solo para dev).
- Migraciones ejecutan al arranque si `application.properties` apunta a BD accesible.

## Connection pooling
- Usa HikariCP por defecto (Spring Boot).
- `spring.datasource.url=jdbc:postgresql://localhost:5432/tallerM2`
- `spring.datasource.username=postgres`
- `spring.datasource.password=1234`