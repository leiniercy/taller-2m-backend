package tallerM2.tallerM2.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.junit.jupiter.MockitoExtension;
import tallerM2.tallerM2.dto.product.ProductCreateRequest;
import tallerM2.tallerM2.dto.product.ProductResponse;
import tallerM2.tallerM2.dto.product.ProductUpdateRequest;
import tallerM2.tallerM2.model.File;
import tallerM2.tallerM2.model.Product;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitarios para ProductMapper.
 */
@ExtendWith(MockitoExtension.class)
class ProductMapperTest {

    private final ProductMapper mapper = Mappers.getMapper(ProductMapper.class);

    @Test
    void shouldMapProductToResponse() {
        // Given
        Product product = Product.builder()
                .id(1L)
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .files(new ArrayList<>())
                .build();

        // When
        ProductResponse response = mapper.toResponse(product);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Samsung Galaxy A10");
        assertThat(response.getPrice()).isEqualTo(100);
        assertThat(response.getCant()).isEqualTo(10);
        assertThat(response.getTaller()).isEqualTo("Taller 2M");
        assertThat(response.getImageUrls()).isEmpty();
    }

    @Test
    void shouldMapProductToResponseWithFiles() {
        // Given
        File file1 = new File();
        file1.setId(1L);
        file1.setName("image1.png");
        file1.setUrl("http://localhost:8080/api/v1/product/image/image1.png");

        File file2 = new File();
        file2.setId(2L);
        file2.setName("image2.png");
        file2.setUrl("http://localhost:8080/api/v1/product/image/image2.png");

        List<File> files = new ArrayList<>();
        files.add(file1);
        files.add(file2);

        Product product = Product.builder()
                .id(1L)
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .files(files)
                .build();

        // When
        ProductResponse response = mapper.toResponse(product);

        // Then
        assertThat(response.getImageUrls()).hasSize(2);
        assertThat(response.getImageUrls()).containsExactly(
                "http://localhost:8080/api/v1/product/image/image1.png",
                "http://localhost:8080/api/v1/product/image/image2.png"
        );
    }

    @Test
    void shouldMapCreateRequestToProduct() {
        // Given
        ProductCreateRequest request = ProductCreateRequest.builder()
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();

        // When
        Product product = mapper.toEntity(request);

        // Then
        assertThat(product).isNotNull();
        assertThat(product.getName()).isEqualTo("Samsung Galaxy A10");
        assertThat(product.getPrice()).isEqualTo(100);
        assertThat(product.getCant()).isEqualTo(10);
        assertThat(product.getTaller()).isEqualTo("Taller 2M");
    }

    @Test
    void shouldMapUpdateRequestToProduct() {
        // Given
        ProductUpdateRequest request = ProductUpdateRequest.builder()
                .name("Samsung Galaxy A10 Updated")
                .price(150)
                .cant(20)
                .taller("Taller 3M")
                .build();

        // When
        Product product = mapper.toEntity(request);

        // Then
        assertThat(product).isNotNull();
        assertThat(product.getName()).isEqualTo("Samsung Galaxy A10 Updated");
        assertThat(product.getPrice()).isEqualTo(150);
        assertThat(product.getCant()).isEqualTo(20);
        assertThat(product.getTaller()).isEqualTo("Taller 3M");
    }

    @Test
    void shouldUpdateProductFromUpdateRequest() {
        // Given
        ProductUpdateRequest request = ProductUpdateRequest.builder()
                .name("Samsung Galaxy A10 Updated")
                .price(150)
                .cant(20)
                .taller("Taller 3M")
                .build();

        Product existingProduct = Product.builder()
                .id(1L)
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();

        // When
        mapper.updateEntityFromRequest(request, existingProduct);

        // Then
        assertThat(existingProduct.getName()).isEqualTo("Samsung Galaxy A10 Updated");
        assertThat(existingProduct.getPrice()).isEqualTo(150);
        assertThat(existingProduct.getCant()).isEqualTo(20);
        assertThat(existingProduct.getTaller()).isEqualTo("Taller 3M");
        assertThat(existingProduct.getId()).isEqualTo(1L); // No debería cambiar
    }
}