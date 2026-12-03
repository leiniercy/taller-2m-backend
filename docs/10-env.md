# 10 — Variables de Entorno y Configuración

## application.properties

| Propiedad | Valor | Descripción |
|---|---|---|
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/tallerM2` | PostgreSQL DB |
| `spring.datasource.username` | `postgres` | Usuario BD |
| `spring.datasource.password` | `1234` | Contraseña BD |
| `spring.jpa.hibernate.ddl-auto` | `update` | Schema auto-update (dev) |
| `spring.jpa.show-sql` | `false` | No logs SQL |
| `spring.jpa.properties.hibernate.format_sql` | `true` | Formatear SQL |
| `spring.jpa.properties.hibernate.dialect` | `org.hibernate.dialect.PostgreSQL81Dialect` | Dialecto PostgreSQL |
| `server.port` | `8080` | Puerto HTTP |

## Email (Nauta CU)
| Propiedad | Valor | Descripción |
|---|---|---|
| `spring.mail.host` | `smtp.nauta.cu` | Servidor SMTP |
| `spring.mail.port` | `25` | Puerto SMTP |
| `spring.mail.username` | `EMAIL` (placeholder) | Usuario SMTP |
| `spring.mail.password` | `PASSWORD` (placeholder) | Contraseña SMTP |
| `spring.mail.properties.mail.smtp.auth` | `true` | Auth enable |
| `spring.mail.properties.mail.smtp.starttls.enable` | `true` | TLS enable |

## Variables de entorno del taller
| Propiedad | Valor | Descripción |
|---|---|---|
| `taller2M.app.allowed.origin.local` | `http://localhost:3000` | CORS local |
| `taller2M.app.allowed.origin.ext` | `https://d63a-152-207-150-89.ngrok-free.app` | CORS ngrok |
| `taller2M.app.jwtSecret` | `taller2M` | Secret JWT |
| `taller2M.app.jwtExpirationMs` | `86400000` (24h) | Expiración token |
| `taller2M.app.secret.user` | `USER` | User demo (fillDB) |
| `taller2M.app.secret.password` | `PASSWORD` | Password demo |
| `taller2M.app.secret.email` | `EMAIL` | Email demo |

## MinIO
| Propiedad | Valor | Descripción |
|---|---|---|
| `minio.url` | `http://127.0.0.1:9099` | MinIO endpoint |
| `minio.accessKey` | `minio` | Access key |
| `minio.secretKey` | `minio1234` | Secret key |
| `minio.bucketName` | `prueba` | Bucket files |

## Lombok
- `@Data` (getter/setter/toString/equals/hashCode)
- `@NoArgsConstructor` (constructor sin args)
- `@AllArgsConstructor` (constructor args)
- `@Getter/@Setter` (selective)

## Swagger
- `springfox 2.9.2` + `springdoc-openapi 1.2.30`
- UI disponible en `/swagger-ui.html` y `/v3/api-docs`