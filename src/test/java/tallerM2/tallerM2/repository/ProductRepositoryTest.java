package tallerM2.tallerM2.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import tallerM2.tallerM2.model.Product;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de integración para ProductRepository con H2.
 */
@ExtendWith(SpringExtension.class)
@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldSaveProduct() {
        // Given
        Product product = Product.builder()
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();

        // When
        Product savedProduct = productRepository.save(product);

        // Then
        assertThat(savedProduct.getId()).isNotNull();
        assertThat(savedProduct.getName()).isEqualTo("Samsung Galaxy A10");
        assertThat(savedProduct.getPrice()).isEqualTo(100);
        assertThat(savedProduct.getCant()).isEqualTo(10);
        assertThat(savedProduct.getTaller()).isEqualTo("Taller 2M");
    }

    @Test
    void shouldFindProductById() {
        // Given
        Product product = Product.builder()
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();
        Product savedProduct = productRepository.save(product);

        // When
        Product found = productRepository.findById(savedProduct.getId()).orElse(null);

        // Then
        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(savedProduct.getId());
        assertThat(found.getName()).isEqualTo("Samsung Galaxy A10");
    }

    @Test
    void shouldFindAllProducts() {
        // Given
        productRepository.save(Product.builder().name("Product 1").price(100).cant(10).taller("Taller 2M").build());
        productRepository.save(Product.builder().name("Product 2").price(200).cant(20).taller("Taller 2M").build());

        // When
        var products = productRepository.findAllByOrderByIdAsc();

        // Then
        assertThat(products).hasSize(2);
    }

    @Test
    void shouldPaginateProductsByTaller() {
        // Given
        for (int i = 1; i <= 25; i++) {
            productRepository.save(Product.builder()
                    .name("Product " + i)
                    .price(i * 10)
                    .cant(i)
                    .taller("Taller 2M")
                    .build());
        }

        // When
        Page<Product> page = productRepository.findByTaller("Taller 2M", PageRequest.of(0, 10));

        // Then
        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
    }

    @Test
    void shouldUpdateProduct() {
        // Given
        Product product = Product.builder()
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();
        Product savedProduct = productRepository.save(product);

        // When
        savedProduct.setPrice(150);
        Product updatedProduct = productRepository.save(savedProduct);

        // Then
        assertThat(updatedProduct.getPrice()).isEqualTo(150);
    }

    @Test
    void shouldDeleteProduct() {
        // Given
        Product product = Product.builder()
                .name("Samsung Galaxy A10")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();
        Product savedProduct = productRepository.save(product);

        // When
        productRepository.deleteById(savedProduct.getId());

        // Then
        assertThat(productRepository.findById(savedProduct.getId())).isEmpty();
    }
}