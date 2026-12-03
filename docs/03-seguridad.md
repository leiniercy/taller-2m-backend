# 03 — Autenticación y Seguridad

## Flujo JWT
1. `POST /api/v1/auth/signin` → `AuthenticationManager` autentica username/password → `JwtUtil.generateJwtToken` → `JwtResponse {token}`.
2. Cliente incluye header `Authorization: Bearer <token>` en peticiones siguientes.
3. `AuthTokenFilter` (extiende `OncePerRequestFilter`) intercepta, valida token y setea `SecurityContext`.

## Config (`SecurityConfiguration`)
- `@EnableWebSecurity` + `@EnableGlobalMethodSecurity(prePostEnabled = true)`.
- CSRF desactivado, session `STATELESS`.
- `antMatchers("/api/v1/**").permitAll()` (todos los endpoints públicos por defecto; el filtro JWT cubre los que lo requieren).
- `AuthEntryPointJwt` maneja errores 401/403.
- `PasswordEncoder`: BCrypt.

## UserDetails
- `UserDetailsServiceImpl` carga `User` por username → `UserDetailsImpl` wrapper.
- Roles persistidos en `roles` + `users_to_roles` (JOINED con `ERole`).

## Endpoints públicos vs protegidos
- `/api/v1/auth/**` — público.
- `/api/v1/test/**` — público.
- Resto: anotado con `@PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")` (lectura/escritura de productos, ventas, clientes, etc.).

## Token
- Variable `taller2M.app.jwtSecret=taller2M`, `taller2M.app.jwtExpirationMs=86400000` (24h).
- Librería: `io.jsonwebtoken:jjwt:0.9.1`.