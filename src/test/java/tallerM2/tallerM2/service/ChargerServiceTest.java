package tallerM2.tallerM2.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.model.Charger;
import tallerM2.tallerM2.repository.ChargerRepository;
import tallerM2.tallerM2.services.servicesImpl.ChargerService;
import tallerM2.tallerM2.services.servicesImpl.FileService;
import tallerM2.tallerM2.utils.MinioAdapter;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para ChargerService usando Mockito.
 */
@ExtendWith(MockitoExtension.class)
class ChargerServiceTest {

    @Mock
    private ChargerRepository chargerRepository;

    @Mock
    private FileService fileService;

    @Mock
    private MinioAdapter minioAdapter;

    @InjectMocks
    private ChargerService chargerService;

    private Charger charger;

    @BeforeEach
    void setUp() {
        charger = new Charger();
        charger.setId(1L);
        charger.setName("Cargador USB-C 18W");
        charger.setPrice(1200);
        charger.setCant(10);
        charger.setTaller("Taller 2M");
        charger.setConnectorType("USB-C");
        charger.setCompatibleDevice("Samsung Galaxy A10");
        charger.setFiles(Collections.emptyList());
    }

    @Test
    void shouldFindChargerById() throws Exception {
        // Given
        when(chargerRepository.findById(1L)).thenReturn(Optional.of(charger));

        // When
        Charger result = chargerService.findById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Cargador USB-C 18W");
        assertThat(result.getConnectorType()).isEqualTo("USB-C");
    }

    @Test
    void shouldFindChargerByIdThrowsWhenNotFound() {
        // Given
        when(chargerRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> chargerService.findById(99L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessageContaining("Charger not found");
    }

    @Test
    void shouldFindAllByOrderByIdAsc() {
        // Given
        when(chargerRepository.findAllByOrderByIdAsc()).thenReturn(List.of(charger));

        // When
        List<Charger> result = chargerService.findAllByOrderByIdAsc();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCompatibleDevice()).isEqualTo("Samsung Galaxy A10");
    }

    @Test
    void shouldUpdateCharger() throws Exception {
        // Given
        when(chargerRepository.findById(1L)).thenReturn(Optional.of(charger));
        when(chargerRepository.save(any(Charger.class))).thenAnswer(inv -> inv.getArgument(0));

        // When — sin imágenes nuevas (lista vacía) para no depender de MinIO
        Charger result = chargerService.update(Collections.emptyList(), "Cargador USB-C 25W",
                1800, 8, "Taller 2M", "USB-C PD", "Samsung Galaxy A50", 1L);

        // Then
        assertThat(result.getName()).isEqualTo("Cargador USB-C 25W");
        assertThat(result.getPrice()).isEqualTo(1800);
        assertThat(result.getConnectorType()).isEqualTo("USB-C PD");
        verify(chargerRepository).save(any(Charger.class));
    }

    @Test
    void shouldUpdateChargerThrowsWhenNotFound() {
        // Given
        when(chargerRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> chargerService.update(Collections.emptyList(), "X", 1, 1,
                "Taller 2M", "USB", "Dev", 99L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessageContaining("Charger not found");
    }

    @Test
    void shouldDeleteChargerById() throws Exception {
        // Given
        when(chargerRepository.findById(1L)).thenReturn(Optional.of(charger));
        when(chargerRepository.getById(1L)).thenReturn(charger);
        charger.setFiles(Collections.emptyList());

        // When
        Charger result = chargerService.deleteById(1L);

        // Then
        assertThat(result.getId()).isEqualTo(1L);
        verify(chargerRepository).deleteById(1L);
    }

    @Test
    void shouldDeleteChargerByIdThrowsWhenNotFound() {
        // Given
        when(chargerRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> chargerService.deleteById(99L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessageContaining("Charger not found");
    }
}
