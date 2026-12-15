package tallerM2.tallerM2.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import tallerM2.tallerM2.model.Sell;
import tallerM2.tallerM2.model.Product;

import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class SellRepositoryTest {

    @Autowired
    private SellRepository sellRepository;

    @Test
    void shouldSaveSell() {
        // Given
        Product product = Product.builder()
                .name("Test Product")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();

        Sell sell = Sell.builder()
                .description("Test sell")
                .salePrice(150)
                .tallerName("Taller 2M")
                .username("testUser")
                .sellDate(LocalDate.now())
                .cantProduct(2)
                .product(product)
                .build();

        // When
        Sell savedSell = sellRepository.save(sell);

        // Then
        assertThat(savedSell.getId()).isNotNull();
        assertThat(savedSell.getDescription()).isEqualTo("Test sell");
        assertThat(savedSell.getSalePrice()).isEqualTo(150);
        assertThat(savedSell.getTallerName()).isEqualTo("Taller 2M");
        assertThat(savedSell.getUsername()).isEqualTo("testUser");
        assertThat(savedSell.getSellDate()).isEqualTo(LocalDate.now());
        assertThat(savedSell.getCantProduct()).isEqualTo(2);
    }

    @Test
    void shouldFindSellById() {
        // Given
        Product product = Product.builder()
                .name("Test Product")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();

        Sell sell = Sell.builder()
                .description("Test sell")
                .salePrice(150)
                .tallerName("Taller 2M")
                .username("testUser")
                .sellDate(LocalDate.now())
                .cantProduct(2)
                .product(product)
                .build();

        Sell savedSell = sellRepository.save(sell);

        // When
        Sell foundSell = sellRepository.findById(savedSell.getId()).orElse(null);

        // Then
        assertThat(foundSell).isNotNull();
        assertThat(foundSell.getId()).isEqualTo(savedSell.getId());
    }

    @Test
    void shouldFindAllByDate() {
        // Given
        Product product = Product.builder()
                .name("Test Product")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();

        Sell sell1 = Sell.builder()
                .description("Test sell 1")
                .salePrice(150)
                .tallerName("Taller 2M")
                .username("testUser")
                .sellDate(LocalDate.now())
                .cantProduct(2)
                .product(product)
                .build();

        Sell sell2 = Sell.builder()
                .description("Test sell 2")
                .salePrice(200)
                .tallerName("Taller 2M")
                .username("testUser")
                .sellDate(LocalDate.now())
                .cantProduct(3)
                .product(product)
                .build();

        sellRepository.save(sell1);
        sellRepository.save(sell2);

        // When
        Page<Sell> sells = sellRepository.findAllByDate(LocalDate.now(), "Taller 2M", PageRequest.of(0, 10));

        // Then
        assertThat(sells.getContent()).hasSize(2);
    }

    @Test
    void shouldFindAllOrderByIdAsc() {
        // Given
        Product product = Product.builder()
                .name("Test Product")
                .price(100)
                .cant(10)
                .taller("Taller 2M")
                .build();

        Sell sell1 = Sell.builder()
                .description("Test sell 1")
                .salePrice(150)
                .tallerName("Taller 2M")
                .username("testUser")
                .sellDate(LocalDate.now())
                .cantProduct(2)
                .product(product)
                .build();

        Sell sell2 = Sell.builder()
                .description("Test sell 2")
                .salePrice(200)
                .tallerName("Taller 2M")
                .username("testUser")
                .sellDate(LocalDate.now())
                .cantProduct(3)
                .product(product)
                .build();

        sellRepository.save(sell2);
        sellRepository.save(sell1);

        // When
        var sells = sellRepository.findAllOrderByIdAsc();

        // Then
        assertThat(sells).hasSize(2);
        // La primera debe ser la que tiene ID menor (sell1 si se guardó en orden)
    }
}