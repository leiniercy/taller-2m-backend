# 04 — Controladores y Endpoints REST

Base path: `/api/v1`

| Recurso | Ruta base | Métodos principales | Seguridad |
|---|---|---|---|
| **Auth** | `/api/v1/auth` | POST `/signin` (JWT), POST `/signup`, GET `/get/{email}`, GET `/email/{email}` (reset pass) | público |
| **User** | `/api/v1/user` | GET all/sorted/get/{id}/get/name/{username}; POST save; PUT update/{id}, change/password/{id}/{username}; DELETE delete/{id}, deleteAll | USER/MODERATOR |
| **Product** | `/api/v1/product` | GET all/{taller}, all/product/cant/{taller}, all/accesorio/{taller}; POST save; PUT update/{id}; DELETE delete/{id}, deleteAll | USER/MODERATOR |
| **Movile** | `/api/v1/movile` | GET all/{taller}, all-sorted, get/{id}, getCant/{taller}; POST save; PUT update/{id}; DELETE delete/{id}, deleteAll | USER/MODERATOR |
| **Charger** | `/api/v1/charger` | GET all/{taller}, all-sorted, get/{id}, getCant/{taller}; POST save; PUT update/{id}; DELETE delete/{id}, deleteAll | USER/MODERATOR |
| **Reloj** | `/api/v1/reloj` | GET all/{taller}, all-sorted, get/{id}, getCant/{taller}; POST save; PUT update/{id}; DELETE delete/{id}, deleteAll | USER/MODERATOR |
| **Customer** | `/api/v1/customer` | GET all, all-sorted, get/{id}; POST save; PUT update; DELETE delete/{id}, deleteAll | USER/MODERATOR |
| **Sell** | `/api/v1/sell` | GET all, all-sorted, all/date/{sellDate}/{taller}, all/date/week/{taller}, all/date/month/{taller}, all/date/month/{taller}/{accesorio}/{charger}/{movile}/{reloj}; POST save; PUT update/{id}; DELETE delete/{id}, deleteAll; GET reportDailyPDF, reportSalePDF | USER/MODERATOR |

## DTOs de Auth
- `SignInRequest {username, password}` → `JwtResponse {token}`
- `SignUpRequest {username, email, taller, password}`
- `UserSaveRequest / UserEditRequest / SellRequest / SellMonthRequest`

## Notas sobre seguridad
- `@PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")` domina endpoints de lectura/escritura.
- `/api/v1/test/**` y `/api/v1/auth/**` están en `permitAll()`.
- Filtro `AuthTokenFilter` inyectado antes de `UsernamePasswordAuthenticationFilter`.
- Entry point: `AuthEntryPointJwt`.

## Product hierarchy (Product JOINED inheritance)
- `Product` (abstract JPA) → `Movile`, `Charger`, `Reloj` (subclasses con columnas propias).
- Repositorios específicos (`ChargerRepository`, `RelojRepository`, `MovileRepository`) extienden `JpaRepository` propio.