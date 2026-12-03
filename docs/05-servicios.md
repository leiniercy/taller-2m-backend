# 05 — Servicios y Lógica de Negocio

## Estructura
`IS*Service` (interfaces) + `servicesImpl/*Service` (implementaciones). Todas anotadas con `@Service`.

## SellService (la más compleja — 370 líneas)
- `findById`, `findAll`, `findAllOrderByIdAsc`, `findAllByDate(sellDate, taller)`
- `save(SellRequest)` — crea la venta validando producto/existencia.
- `delete(Sell)`, `deleteById`, `deleteAll`
- `count()`, `countSellByMonth(month, taller)` y variante por accesorio/cargador/móvil/reloj.
- `getSalesByCurrentWeek(taller)`, `countSellByDayOfWeek(date, taller)`.
- **Reportes PDF iText**: `reportDiarioPDF(taller)` y `reportVentaPDF(taller, name)` (endpoint `POST /pdf/...` en `SellController`).

## ProductService (305 líneas)
- `findById`, `findAll(taller)`, `findAllAccesorios`, `findAllCantThanCero`, `findAllByOrderByIdAsc`.
- `save(List<MultipartFile>, name, price, cant, taller)` — sube imágenes a MinIO via `MinioAdapter` y persiste `Product`.
- `update`, `delete`, `deleteById`, `deleteAll`, `count`.

## MovileService / ChargerService / RelojService / CustomerService / UserService
- Patrón idéntico: CRUD + `findAll(taller)`, `byId`, `save`, `update`, `delete`, `deleteAll`.
- `UserService` maneja `changePassword`, `findByEmail`, `byUsername`.
- `CustomerService` — CRUD simple de cliente.

## Persistencia
- Transacciones implícitas en `@Service` (Spring).
- `EntityManager` usado para queries JPQL personalizadas (SellService, MovileRepository).