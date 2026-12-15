package tallerM2.tallerM2.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.model.File;
import tallerM2.tallerM2.model.Movile;
import tallerM2.tallerM2.repository.MovileRepository;
import tallerM2.tallerM2.services.servicesImpl.FileService;
import tallerM2.tallerM2.services.servicesImpl.MovileService;
import tallerM2.tallerM2.utils.MinioAdapter;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para MovileService usando Mockito.
 */
@ExtendWith(MockitoExtension.class)
class MovileServiceTest {

    @Mock
    private MovileRepository movileRepository;

    @Mock
    private FileService fileService;

    @Mock
    private MinioAdapter minioAdapter;

    @InjectMocks
    private MovileService movileService;

    private Movile movile;

    @BeforeEach
    void setUp() {
        movile = new Movile();
        movile.setId(1L);
        movile.setName("Samsung Galaxy A10");
        movile.setPrice(15000);
        movile.setCant(5);
        movile.setTaller("Taller 2M");
        movile.setSizeStorage(128);
        movile.setRam(4);
        movile.setCamaraTrasera(16);
        movile.setCamaraFrontal(8);
        movile.setBanda2G(true);
        movile.setBanda3G(true);
        movile.setBanda4G(true);
        movile.setBanda5G(false);
        movile.setBateria(2400L);
    }

    @Test
    void shouldFindMovileById() throws Exception {
        // Given
        when(movileRepository.findById(1L)).thenReturn(Optional.of(movile));

        // When
        Movile result = movileService.findById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Samsung Galaxy A10");
        assertThat(result.getSizeStorage()).isEqualTo(128);
    }

    @Test
    void shouldFindMovileByIdThrowsWhenNotFound() {
        // Given
        when(movileRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> movileService.findById(99L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessageContaining("Movile not found");
    }

    @Test
    void shouldFindAllByOrderByIdAsc() {
        // Given
        when(movileRepository.findAllByOrderByIdAsc()).thenReturn(List.of(movile));

        // When
        List<Movile> result = movileService.findAllByOrderByIdAsc();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Samsung Galaxy A10");
    }

    @Test
    void shouldUpdateMovile() throws Exception {
        // Given
        when(movileRepository.findById(1L)).thenReturn(Optional.of(movile));
        when(movileRepository.save(any(Movile.class))).thenAnswer(inv -> inv.getArgument(0));

        // When — sin imágenes nuevas (lista vacía) para no depender de MinIO
        Movile result = movileService.update(Collections.emptyList(), "Samsung Galaxy A50",
                20000, 3, "Taller 2M", 256, 6, 48, 24, true, true, true, true, 3000L, 1L);

        // Then
        assertThat(result.getName()).isEqualTo("Samsung Galaxy A50");
        assertThat(result.getPrice()).isEqualTo(20000);
        assertThat(result.getRam()).isEqualTo(6);
        verify(movileRepository).save(any(Movile.class));
    }

    @Test
    void shouldUpdateMovileThrowsWhenNotFound() {
        // Given
        when(movileRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> movileService.update(Collections.emptyList(), "X", 1, 1,
                "Taller 2M", 1, 1, 1, 1, false, false, false, false, 1L, 99L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessageContaining("Movile not found");
    }

    @Test
    void shouldDeleteMovileById() throws Exception {
        // Given
        when(movileRepository.findById(1L)).thenReturn(Optional.of(movile));
        when(movileRepository.getById(1L)).thenReturn(movile);
        movile.setFiles(Collections.emptyList());

        // When
        Movile result = movileService.deleteById(1L);

        // Then
        assertThat(result.getId()).isEqualTo(1L);
        verify(movileRepository).deleteById(1L);
    }

    @Test
    void shouldDeleteMovileByIdThrowsWhenNotFound() {
        // Given
        when(movileRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> movileService.deleteById(99L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessageContaining("Movile not found");
    }

    @Test
    void shouldCountByName() {
        // Given
        when(movileRepository.countByName("Samsung")).thenReturn(3L);

        // When
        Long result = movileService.countByName("Samsung");

        // Then
        assertThat(result).isEqualTo(3L);
        verify(movileRepository).countByName("Samsung");
    }
}
