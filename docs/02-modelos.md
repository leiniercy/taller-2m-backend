# 02 — Modelos de Datos y Repositorios

## Entidades JPA

| Entidad | Tabla | Campos clave | Relaciones |
|---|---|---|---|
| **User** | `users` | id, username, email, taller, password | `@ManyToMany` EAGER → Role (tabla `users_to_roles`) |
| **Role** | `roles` | id, name (ERole) | ← User |
| **ERole** | enum | ROLE_USER, ROLE_ADMIN, ROLE_MODERATOR | — |
| **Product** | `product` | id, name, price, cant, taller | `@Inheritance(strategy=JOINED)`, `@OneToMany` → File, Sell |
| **Movile** extends Product | `movile` | sizeStorage, ram, camaraTrasera/Frontal, bandas 2G-5G, bateria | producto telefónico |
| **Charger** extends Product | `charger` | connectorType, compatibleDevice | producto cargador |
| **Reloj** extends Product | `reloj` | specialFeature, compatibleDevice, bateryLife | producto reloj |
| **Customer** | `customer` | id, customerName, customerMovile | `@OneToMany` → Sell |
| **Sell** | `sell` | id, description, salePrice, tallerName, username, sellDate, cantProduct | `@ManyToOne` → Customer, Product |
| **File** | `file` | id, name, url | `@ManyToOne` → Product (MinIO) |

## Relaciones principales
```
User ──N:M── Role
Product (base class JPA JOINED) ──┬── Movile
                                   ├── Charger
                                   └── Reloj
Product ──1:N── File
Product ──1:N── Sell (lazy, @JsonIgnoreProperties)
Customer ──1:N── Sell
Sell ──N:1── Product
Sell ──N:1── Customer (nullable)
```

## Repositorios (`JpaRepository`)
- `UserRepository` → findByUsername, findByEmail, existsByUsername/Email
- `RoleRepository` → findByName(ERole)
- `ProductRepository` → findAllByOrderByIdAsc
- `MovileRepository` → findAllByOrderByIdAsc + `countByName` (native) + `findByPriceLessThan` (native)
- `ChargerRepository / RelojRepository` → findAllByOrderByIdAsc
- `SellRepository / CustomerRepository / FileRepository` → derivados básicos; FileRepository tiene `eliminarPorId` @Modifying

## DTOs existentes
- `SignInRequest {username, password}`
- `SignUpRequest {username, email, taller, password}`
- `JwtResponse {token}`
- `UserResponse`, `UserSaveRequest`, `UserEditRequest`
- `SellRequest`, `SellMonthRequest`