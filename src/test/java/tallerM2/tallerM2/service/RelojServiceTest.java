package tallerM2.tallerM2.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.model.Reloj;
import tallerM2.tallerM2.repository.RelojRepository;
import tallerM2.tallerM2.services.servicesImpl.FileService;
import tallerM2.tallerM2.services.servicesImpl.RelojService;
import tallerM2.tallerM2.utils.MinioAdapter;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para RelojService usando Mockito.
 */
@ExtendWith(MockitoExtension.class)
class RelojServiceTest {

    @Mock
    private RelojRepository relojRepository;

    @Mock
    private FileService fileService;

    @Mock
    private MinioAdapter minioAdapter;

    @InjectMocks
    private RelojService relojService;

    private Reloj reloj;

    @BeforeEach
    void setUp() {
        reloj = new Reloj();
        reloj.setId(1L);
        reloj.setName("Smartwatch Fit 2");
        reloj.setPrice(3500);
        reloj.setCant(7);
        reloj.setTaller("Taller 2M");
        reloj.setSpecialFeature("Monitor cardíaco");
        reloj.setCompatibleDevice("Android/iOS");
        reloj.setBateryLife(7);
        reloj.setFiles(Collections.emptyList());
    }

    @Test
    void shouldFindRelojById() throws Exception {
        // Given
        when(relojRepository.findById(1L)).thenReturn(Optional.of(reloj));

        // When
        Reloj result = relojService.findById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Smartwatch Fit 2");
        assertThat(result.getSpecialFeature()).isEqualTo("Monitor cardíaco");
    }

    @Test
    void shouldFindRelojByIdThrowsWhenNotFound() {
        // Given
        when(relojRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> relojService.findById(99L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessageContaining("Reloj not found");
    }

    @Test
    void shouldFindAllByOrderByIdAsc() {
        // Given
        when(relojRepository.findAllByOrderByIdAsc()).thenReturn(List.of(reloj));

        // When
        List<Reloj> result = relojService.findAllByOrderByIdAsc();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCompatibleDevice()).isEqualTo("Android/iOS");
    }

    @Test
    void shouldUpdateReloj() throws Exception {
        // Given
        when(relojRepository.findById(1L)).thenReturn(Optional.of(reloj));
        when(relojRepository.save(any(Reloj.class))).thenAnswer(inv -> inv.getArgument(0));

        // When — sin imágenes nuevas (lista vacía) para no depender de MinIO
        Reloj result = relojService.update(Collections.emptyList(), "Smartwatch Fit 3",
                4200, 5, "Taller 2M", "GPS + Oxímetro", "Android/iOS", 10, 1L);

        // Then
        assertThat(result.getName()).isEqualTo("Smartwatch Fit 3");
        assertThat(result.getPrice()).isEqualTo(4200);
        assertThat(result.getSpecialFeature()).isEqualTo("GPS + Oxímetro");
        assertThat(result.getBateryLife()).isEqualTo(10);
        verify(relojRepository).save(any(Reloj.class));
    }

    @Test
    void shouldUpdateRelojThrowsWhenNotFound() {
        // Given
        when(relojRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> relojService.update(Collections.emptyList(), "X", 1, 1,
                "Taller 2M", "F", "D", 1, 99L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessageContaining("Reloj not found");
    }

    @Test
    void shouldDeleteRelojById() throws Exception {
        // Given
        when(relojRepository.findById(1L)).thenReturn(Optional.of(reloj));
        when(relojRepository.getById(1L)).thenReturn(reloj);
        reloj.setFiles(Collections.emptyList());

        // When
        Reloj result = relojService.deleteById(1L);

        // Then
        assertThat(result.getId()).isEqualTo(1L);
        verify(relojRepository).deleteById(1L);
    }

    @Test
    void shouldDeleteRelojByIdThrowsWhenNotFound() {
        // Given
        when(relojRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> relojService.deleteById(99L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessageContaining("Reloj not found");
    }
}
