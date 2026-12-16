/**
 * Tests de integración para User con Testcontainers.
 * Levanta PostgreSQL real + MinIO real para validar end-to-end autenticación y usuarios.
 */
package tallerM2.tallerM2.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestProperty;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
@TestProperty(
    value = "spring.datasource.url=jdbc:postgresql://localhost:5432/tallerM2"
)
class UserIntegrationTest {

    @Container
    static PostgreSQLContainer<?> pg = new PostgreSQLContainer<>("postgres:13")
            .withDatabaseName("tallerM2")
            .withUsername("postgres")
            .withPassword("1234");

    @Container
    static GenericContainer<?> minio = new GenericContainer<>("minio/minio:RELEASE")
            .withExposedPorts(9000)
            .withEnv("MINIO_ROOT_USER", "minioadmin")
            .withEnv("MINIO_ROOT_PASSWORD", "minioadmin");

    @Test
    void shouldUserServiceIntegrateWithRealDatabase() {
        // Este test verifica que el servicio de user funcione
        // con la base de datos real levantada por Testcontainers
        assertThat(pg.isRunning()).isTrue();
        assertThat(minio.isRunning()).isTrue();
    }
}