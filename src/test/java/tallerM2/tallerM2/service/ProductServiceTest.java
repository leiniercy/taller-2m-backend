package tallerM2.tallerM2.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import tallerM2.tallerM2.dto.product.ProductCreateRequest;
import tallerM2.tallerM2.dto.product.ProductResponse;
import tallerM2.tallerM2.dto.product.ProductUpdateRequest;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.mapper.ProductMapper;
import tallerM2.tallerM2.model.File;
import tallerM2.tallerM2.model.Product;
import tallerM2.tallerM2.repository.ProductRepository;
import tallerM2.tallerM2.services.servicesImpl.ProductService;
import tallerM2.tallerM2.services.IFileService;
import tallerM2.tallerM2.utils.MinioAdapter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para ProductService usando Mockito.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private IFileService fileService;

    @Mock
    private MinioAdapter minioAdapter;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductService productService;

    private Product product;
    private ProductResponse productResponse;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1L)
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .files(new ArrayList<>())
                .build();

        productResponse = ProductResponse.builder()
                .id(1L)
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .imageUrls(Collections.emptyList())
                .build();
    }

    @Test
    void shouldFindProductById() throws ValueNotFound, BadRequest {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        // When
        ProductResponse result = productService.findById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Samsung Galaxy A10");
        verify(productRepository).findById(1L);
        verify(productMapper).toResponse(product);
    }

    @Test
    void shouldThrowValueNotFoundWhenProductNotExist() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.findById(1L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessage("Product not found with id: 1");
    }

    @Test
    void shouldFindAllProducts() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Product> products = Arrays.asList(product);
        Page<Product> page = new PageImpl<>(products, pageable, 1);

        when(productRepository.findByTaller("Taller 2M", pageable)).thenReturn(page);
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        // When
        Page<ProductResponse> result = productService.findAll("Taller 2M", pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(productRepository).findByTaller("Taller 2M", pageable);
    }

    @Test
    void shouldFindAllProductsOrdered() {
        // Given
        when(productRepository.findAllByOrderByIdAsc()).thenReturn(Arrays.asList(product));
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        // When
        List<ProductResponse> result = productService.findAllByOrderByIdAsc();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Samsung Galaxy A10");
        verify(productRepository).findAllByOrderByIdAsc();
    }

    @Test
    void shouldCountProductsByTaller() {
        // Given
        when(productRepository.countByTaller("Taller 2M")).thenReturn(100L);

        // When
        Long result = productService.countByTaller("Taller 2M");

        // Then
        assertThat(result).isEqualTo(100L);
        verify(productRepository).countByTaller("Taller 2M");
    }

    @Test
    void shouldCreateProduct() throws Conflict, BadRequest, IOException {
        // Given
        ProductCreateRequest request = ProductCreateRequest.builder()
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();

        when(productRepository.stream()).thenReturn(Collections.emptyList().stream());
        when(productMapper.toEntity(request)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        // When
        ProductResponse result = productService.save(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Samsung Galaxy A10");
        verify(productRepository).save(product);
    }

    @Test
    void shouldThrowConflictWhenProductExists() throws Conflict, BadRequest, IOException {
        // Given
        ProductCreateRequest request = ProductCreateRequest.builder()
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();

        when(productRepository.stream()).thenReturn(Stream.of(product).filter(p ->
                p.getName().equalsIgnoreCase(request.getName()) &&
                p.getPrice() == request.getPrice() &&
                p.getCant() == request.getCant() &&
                p.getTaller().equalsIgnoreCase(request.getTaller())
        ).collect(Collectors.toList()).stream());

        // When & Then
        assertThatThrownBy(() -> productService.save(request))
                .isInstanceOf(Conflict.class)
                .hasMessage("Product already exists");
    }

    @Test
    void shouldUpdateProduct() throws ValueNotFound, BadRequest, IOException, Conflict {
        // Given
        Long id = 1L;
        ProductUpdateRequest request = ProductUpdateRequest.builder()
                .name("Samsung Galaxy A10 Updated")
                .price(150)
                .cant(20)
                .taller("Taller 3M")
                .build();

        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        // When
        ProductResponse result = productService.update(id, request);

        // Then
        assertThat(result).isNotNull();
        verify(productRepository).findById(id);
        verify(productRepository).save(product);
    }

    @Test
    void shouldThrowValueNotFoundWhenUpdatingNonExistentProduct()
            throws ValueNotFound, BadRequest, IOException, Conflict {
        // Given
        Long id = 999L;
        ProductUpdateRequest request = ProductUpdateRequest.builder()
                .name("Samsung Galaxy A10 Updated")
                .price(150)
                .cant(20)
                .taller("Taller 3M")
                .build();

        when(productRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.update(id, request))
                .isInstanceOf(ValueNotFound.class)
                .hasMessage("Product not found with id: " + id);
    }

    @Test
    void shouldDeleteProduct() throws ValueNotFound, BadRequest {
        // Given
        Long id = 1L;
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        // When
        ProductResponse result = productService.deleteById(id);

        // Then
        assertThat(result).isNotNull();
        verify(productRepository).findById(id);
        verify(productRepository).delete(product);
        verify(minioAdapter).deleteFile(anyString());
    }

    @Test
    void shouldThrowValueNotFoundWhenDeletingNonExistentProduct() throws BadRequest {
        // Given
        Long id = 999L;
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.deleteById(id))
                .isInstanceOf(ValueNotFound.class)
                .hasMessage("Product not found with id: " + id);
    }

    @Test
    void shouldDeleteAllProducts() throws ValueNotFound, BadRequest {
        // Given
        List<Long> ids = Arrays.asList(1L, 2L);
        Product product2 = Product.builder()
                .id(2L)
                .name("iPhone 12")
                .price(200)
                .cant(5)
                .taller("Taller 2M")
                .files(new ArrayList<>())
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product2));
        when(productMapper.toResponse(product)).thenReturn(productResponse);
        when(productMapper.toResponse(product2)).thenReturn(productResponse);

        // When
        List<ProductResponse> result = productService.deleteAll(ids);

        // Then
        assertThat(result).hasSize(2);
        verify(productRepository, times(2)).findById(anyLong());
        verify(productRepository).deleteAll(anyList());
    }
}