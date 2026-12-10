package tallerM2.tallerM2.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.junit.jupiter.MockitoExtension;
import tallerM2.tallerM2.dto.customer.CustomerCreateRequest;
import tallerM2.tallerM2.dto.customer.CustomerResponse;
import tallerM2.tallerM2.dto.customer.CustomerUpdateRequest;
import tallerM2.tallerM2.model.Customer;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitarios para CustomerMapper.
 */
@ExtendWith(MockitoExtension.class)
class CustomerMapperTest {

    private final CustomerMapper mapper = Mappers.getMapper(CustomerMapper.class);

    @Test
    void shouldMapCustomerToResponse() {
        // Given
        Customer customer = Customer.builder()
                .id(1L)
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();

        // When
        CustomerResponse response = mapper.toResponse(customer);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getCustomerName()).isEqualTo("Juan Diaz Perez");
        assertThat(response.getCustomerMovile()).isEqualTo("58503871");
    }

    @Test
    void shouldMapCreateRequestToCustomer() {
        // Given
        CustomerCreateRequest request = CustomerCreateRequest.builder()
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();

        // When
        Customer customer = mapper.toEntity(request);

        // Then
        assertThat(customer).isNotNull();
        assertThat(customer.getCustomerName()).isEqualTo("Juan Diaz Perez");
        assertThat(customer.getCustomerMovile()).isEqualTo("58503871");
    }

    @Test
    void shouldMapUpdateRequestToCustomer() {
        // Given
        CustomerUpdateRequest request = CustomerUpdateRequest.builder()
                .customerName("Maria Rodriguez")
                .customerMovile("58503872")
                .build();

        // When
        Customer customer = mapper.toEntity(request);

        // Then
        assertThat(customer).isNotNull();
        assertThat(customer.getCustomerName()).isEqualTo("Maria Rodriguez");
        assertThat(customer.getCustomerMovile()).isEqualTo("58503872");
    }

    @Test
    void shouldUpdateCustomerFromUpdateRequest() {
        // Given
        CustomerUpdateRequest request = CustomerUpdateRequest.builder()
                .customerName("Maria Rodriguez")
                .customerMovile("58503872")
                .build();

        Customer existingCustomer = Customer.builder()
                .id(1L)
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();

        // When
        mapper.updateEntityFromRequest(request, existingCustomer);

        // Then
        assertThat(existingCustomer.getCustomerName()).isEqualTo("Maria Rodriguez");
        assertThat(existingCustomer.getCustomerMovile()).isEqualTo("58503872");
        assertThat(existingCustomer.getId()).isEqualTo(1L); // No debería cambiar
    }
}