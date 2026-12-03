# Documentación del Proyecto — tallerM2 Backend

**Stack:** Spring Boot 2.5.4 · Java 11 · PostgreSQL · JWT (jjwt 0.9.1) · MinIO · Flyway · Swagger · Mail (Nauta) · Lombok · Hibernate

## Índice

| # | Archivo / Módulo | Descripción |
|---|---|---|
| 01 | [Arquitectura General](01-arquitectura.md) | Capas, paquetes, flujo petición→respuesta |
| 02 | [Modelos de Datos](02-modelos.md) | Entidades JPA, relaciones, DTOs |
| 03 | [Autenticación y Seguridad](03-seguridad.md) | JWT, filtros, roles, UserDetails |
| 04 | [Controladores (Endpoints)](04-controladores.md) | Todos los endpoints REST con métodos y DTOs |
| 05 | [Servicios y Lógica de Negocio](05-servicios.md) | Implementaciones clave (Sell, Product, User…) |
| 06 | [Repositorios](06-repositorios.md) | Interfaces JpaRepository |
| 07 | [Configuración](07-configuracion.md) | CORS, MinIO, Swagger, OpenAPI, Security, Mail |
| 08 | [Utilidades y Excepciones](08-utilidades.md) | EmailSender, MinioAdapter,骨架 de errores |
| 09 | [Base de Datos — Flyway](09-flyway.md) | Migraciones V1–V4 |
| 10 | [Variables de Entorno y Configuración](10-env.md) | application.properties |
| 11 | [Tests](11-tests.md) | Cubierta actual |

---

_Estudio de ingeniería inversa realizado 2026-12-03. Actualizar cada vez que se modifique el código._