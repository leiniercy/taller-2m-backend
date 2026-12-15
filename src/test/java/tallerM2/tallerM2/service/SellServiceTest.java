package tallerM2.tallerM2.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.model.Product;
import tallerM2.tallerM2.model.Sell;
import tallerM2.tallerM2.repository.ProductRepository;
import tallerM2.tallerM2.repository.SellRepository;
import tallerM2.tallerM2.services.servicesImpl.SellService;
import tallerM2.tallerM2.utils.dto.SellRequest;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para SellService usando Mockito.
 */
@ExtendWith(MockitoExtension.class)
class SellServiceTest {

    @Mock
    private SellRepository sellRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private SellService sellService;

    private Sell sell;
    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(100);
        product.setCant(10);
        product.setTaller("Taller 2M");

        sell = new Sell();
        sell.setId(1L);
        sell.setDescription("Test sell");
        sell.setSalePrice(150);
        sell.setTallerName("Taller 2M");
        sell.setUsername("testUser");
        sell.setSellDate(LocalDate.now());
        sell.setCantProduct(2);
        sell.setProduct(product);
    }

    @Test
    void shouldFindSellById() throws Exception {
        // Given
        when(sellRepository.findById(1L)).thenReturn(Optional.of(sell));

        // When
        Sell result = sellService.findById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDescription()).isEqualTo("Test sell");
    }

    @Test
    void shouldFindSellByIdThrowsWhenNotFound() {
        // Given
        when(sellRepository.findById(1L)).thenReturn(Optional.empty());

        // Then
        assertThatThrownBy(() -> sellService.findById(1L))
                .isInstanceOf(ValueNotFound.class);
    }

    @Test
    void shouldFindAll() {
        // Given
        when(sellRepository.findAll()).thenReturn(Collections.singletonList(sell));

        // When
        var result = sellService.findAll();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsername()).isEqualTo("testUser");
    }

    @Test
    void shouldCount() {
        // Given
        when(sellRepository.count()).thenReturn(5L);

        // When
        long result = sellService.count();

        // Then
        assertThat(result).isEqualTo(5L);
    }

    @Test
    void shouldDeleteSellById() throws Exception {
        // Given
        when(sellRepository.findById(1L)).thenReturn(Optional.of(sell));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        Sell result = sellService.deleteById(1L);

        // Then
        verify(sellRepository, times(1)).deleteById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void shouldDeleteSellByIdThrowsWhenNotFound() {
        // Given
        when(sellRepository.findById(1L)).thenReturn(Optional.empty());

        // Then
        assertThatThrownBy(() -> sellService.deleteById(1L))
                .isInstanceOf(ValueNotFound.class);
    }

    @Test
    void shouldSaveSellRestoresProductStock() throws Exception {
        // Given
        SellRequest request = new SellRequest();
        request.setTallerName("Taller 2M");
        request.setDate(LocalDate.now());
        request.setUsername("testUser");
        request.setProducts(Collections.singletonList(product));
        request.setQuantities(Collections.singletonList(2));
        request.setPrices(Collections.singletonList(75.0));
        request.setDescriptions(Collections.singletonList("Test sell"));

        when(sellRepository.save(any(Sell.class))).thenAnswer(inv -> inv.getArgument(0));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        var result = sellService.save(request);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSalePrice()).isEqualTo(150);
        assertThat(result.get(0).getProduct().getCant()).isEqualTo(8);
    }
}