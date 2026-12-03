# 11 — Tests

## Estado actual
- Solo existe `TallerM2ApplicationTests.java` (clase de prueba básica).
- Test unitario `contextLoads()` verifica que el contexto Spring arranca sin errores.
- **Cobertura actual**: 0% tests de lógica de negocio, 0% tests de controllers, 0% tests de repositorios.

## Recomendaciones para tests
1. **Controladores**: `@WebMvcTest` + `MockMvc` para validar endpoints, status codes, validaciones.
2. **Servicios**: `@ExtendWith(MockitoExtension.class)` + `@Mock` repositorios, testear lógica de `save`, `delete`, `findByDate`, reportes PDF.
3. **Repositorios**: `@DataJpaTest` + `@Autowired` repositorios, testear queries custom (`findByPriceLessThan`, `countByName`).
4. **Security**: `@WithMockUser` / `@WithUserDetails` para endpoints protegidos.
5. **Integración**: `@SpringBootTest` + `Testcontainers` PostgreSQL/MinIO para end-to-end.

## Herramientas
- JUnit 5 (actual)
- Mockito (mocks)
- AssertJ / Hamcrest (assertions)
- Testcontainers (BD/MinIO en tests de integración)

## Próximos pasos
Agregar tests a `src/test/java/tallerM2/tallerM2/` por capa:
- `controller/`
- `service/`
- `repository/`
- `configuration/` (security filters)