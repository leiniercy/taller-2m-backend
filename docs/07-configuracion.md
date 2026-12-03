# 07 — Configuración y Beans

## SecurityConfiguration (`@EnableGlobalMethodSecurity`)
- `filterChain`: CORS + CSRF disabled, sessionless, `/api/v1/**` permitAll, filtro JWT antes de form-login.
- `authenticationManager`, `passwordEncoder` (BCrypt), entry point jwt.

## CorsConfiguration
- Mapeo `/**` con GET/PUT/POST/DELETE.
- Orígenes: `taller2M.app.allowed.origin.local` + `.ext`.

## MinioConfig
- Crea `MinioClient` bean desde propiedades minio.url/accessKey/secretKey/bucketName.
- Fallo lanza `RuntimeException`.

## Swagger / OpenAPI
- `SwaggerConfiguration`: `@EnableSwagger2`, Docket SWAGGER_2, any path.
- `OpenApiConfiguration`: Info API "API Docs" con contacto de Leinier Caraballo Yanes.

## ApplicationStartup / TallerM2Application
- Listener `ApplicationReadyEvent` → `fillDB()`: si usuarios.count==0 crea admin/demo con `taller2M.app.secret.user/password/email` en roles ADMIN.
- Si ya hay usuarios usa DB existente sin regenerar.