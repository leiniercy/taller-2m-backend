package tallerM2.tallerM2.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import tallerM2.tallerM2.model.Customer;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de integración para CustomerRepository con H2.
 */
@ExtendWith(SpringExtension.class)
@DataJpaTest
class CustomerRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void shouldSaveCustomer() {
        // Given
        Customer customer = Customer.builder()
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();

        // When
        Customer savedCustomer = customerRepository.save(customer);

        // Then
        assertThat(savedCustomer.getId()).isNotNull();
        assertThat(savedCustomer.getCustomerName()).isEqualTo("Juan Diaz Perez");
        assertThat(savedCustomer.getCustomerMovile()).isEqualTo("58503871");
    }

    @Test
    void shouldFindCustomerById() {
        // Given
        Customer customer = Customer.builder()
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();
        Customer savedCustomer = customerRepository.save(customer);

        // When
        Customer found = customerRepository.findById(savedCustomer.getId()).orElse(null);

        // Then
        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(savedCustomer.getId());
    }

    @Test
    void shouldFindByCustomerMovile() {
        // Given
        Customer customer = Customer.builder()
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();
        customerRepository.save(customer);

        // When
        Customer found = customerRepository.findByCustomerMovile("58503871").orElse(null);

        // Then
        assertThat(found).isNotNull();
        assertThat(found.getCustomerMovile()).isEqualTo("58503871");
    }

    @Test
    void shouldPaginateCustomers() {
        // Given
        for (int i = 1; i <= 25; i++) {
            Customer customer = Customer.builder()
                    .customerName("Customer " + i)
                    .customerMovile(String.format("%08d", 10000000 + i))
                    .build();
            customerRepository.save(customer);
        }

        // When
        Page<Customer> page = customerRepository.findAllOrderByIdAsc(PageRequest.of(0, 10));

        // Then
        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
    }

    @Test
    void shouldUpdateCustomer() {
        // Given
        Customer customer = Customer.builder()
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();
        Customer savedCustomer = customerRepository.save(customer);

        // When
        savedCustomer.setCustomerName("Maria Rodriguez");
        Customer updatedCustomer = customerRepository.save(savedCustomer);

        // Then
        assertThat(updatedCustomer.getCustomerName()).isEqualTo("Maria Rodriguez");
    }

    @Test
    void shouldDeleteCustomer() {
        // Given
        Customer customer = Customer.builder()
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();
        Customer savedCustomer = customerRepository.save(customer);

        // When
        customerRepository.deleteById(savedCustomer.getId());

        // Then
        assertThat(customerRepository.findById(savedCustomer.getId())).isEmpty();
    }
}