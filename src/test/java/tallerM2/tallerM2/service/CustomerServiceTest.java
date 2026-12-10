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
import tallerM2.tallerM2.dto.customer.CustomerCreateRequest;
import tallerM2.tallerM2.dto.customer.CustomerResponse;
import tallerM2.tallerM2.dto.customer.CustomerUpdateRequest;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.mapper.CustomerMapper;
import tallerM2.tallerM2.model.Customer;
import tallerM2.tallerM2.repository.CustomerRepository;
import tallerM2.tallerM2.services.servicesImpl.CustomerService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para CustomerService usando Mockito.
 */
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;
    private CustomerResponse customerResponse;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();

        customerResponse = CustomerResponse.builder()
                .id(1L)
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();
    }

    @Test
    void shouldFindCustomerById() throws ValueNotFound, BadRequest {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerMapper.toResponse(customer)).thenReturn(customerResponse);

        // When
        CustomerResponse result = customerService.findById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCustomerName()).isEqualTo("Juan Diaz Perez");
        verify(customerRepository).findById(1L);
        verify(customerMapper).toResponse(customer);
    }

    @Test
    void shouldThrowValueNotFoundWhenCustomerNotExist() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> customerService.findById(1L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessage("Customer not found with id: 1");
    }

    @Test
    void shouldFindAllCustomers() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Customer> customers = new ArrayList<>();
        customers.add(customer);
        Page<Customer> page = new PageImpl<>(customers, pageable, 1);

        when(customerRepository.findAllOrderByIdAsc(pageable)).thenReturn(page);
        when(customerMapper.toResponse(customer)).thenReturn(customerResponse);

        // When
        Page<CustomerResponse> result = customerService.findAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(customerRepository).findAllOrderByIdAsc(pageable);
    }

    @Test
    void shouldFindAllCustomersOrdered() {
        // Given
        when(customerRepository.findAllByOrderByIdAsc()).thenReturn(new ArrayList<>(List.of(customer)));
        when(customerMapper.toResponse(customer)).thenReturn(customerResponse);

        // When
        List<CustomerResponse> result = customerService.findAllByOrderByIdAsc();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCustomerName()).isEqualTo("Juan Diaz Perez");
        verify(customerRepository).findAllByOrderByIdAsc();
    }

    @Test
    void shouldCreateCustomer() throws Conflict, BadRequest {
        // Given
        CustomerCreateRequest request = CustomerCreateRequest.builder()
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();

        when(customerRepository.findByCustomerMovile("58503871")).thenReturn(Optional.empty());
        when(customerMapper.toEntity(request)).thenReturn(customer);
        when(customerRepository.save(customer)).thenReturn(customer);
        when(customerMapper.toResponse(customer)).thenReturn(customerResponse);

        // When
        CustomerResponse result = customerService.save(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCustomerName()).isEqualTo("Juan Diaz Perez");
        verify(customerRepository).findByCustomerMovile("58503871");
        verify(customerRepository).save(customer);
    }

    @Test
    void shouldThrowConflictWhenCustomerExists() throws Conflict, BadRequest {
        // Given
        CustomerCreateRequest request = CustomerCreateRequest.builder()
                .customerName("Juan Diaz Perez")
                .customerMovile("58503871")
                .build();

        when(customerRepository.findByCustomerMovile("58503871")).thenReturn(Optional.of(customer));

        // When & Then
        assertThatThrownBy(() -> customerService.save(request))
                .isInstanceOf(Conflict.class)
                .hasMessage("Customer with this mobile number already exists");
    }

    @Test
    void shouldUpdateCustomer() throws ValueNotFound, BadRequest {
        // Given
        Long id = 1L;
        CustomerUpdateRequest request = CustomerUpdateRequest.builder()
                .customerName("Maria Rodriguez")
                .customerMovile("58503872")
                .build();

        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);
        when(customerMapper.toResponse(customer)).thenReturn(customerResponse);

        // When
        CustomerResponse result = customerService.update(id, request);

        // Then
        assertThat(result).isNotNull();
        verify(customerRepository).findById(id);
        verify(customerRepository).save(customer);
    }

    @Test
    void shouldThrowValueNotFoundWhenUpdatingNonExistentCustomer() throws BadRequest {
        // Given
        Long id = 999L;
        CustomerUpdateRequest request = CustomerUpdateRequest.builder()
                .customerName("Maria Rodriguez")
                .customerMovile("58503872")
                .build();

        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> customerService.update(id, request))
                .isInstanceOf(ValueNotFound.class)
                .hasMessage("Customer not found with id: " + id);
    }

    @Test
    void shouldDeleteCustomer() throws ValueNotFound, BadRequest {
        // Given
        Long id = 1L;
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));
        when(customerMapper.toResponse(customer)).thenReturn(customerResponse);

        // When
        CustomerResponse result = customerService.deleteById(id);

        // Then
        assertThat(result).isNotNull();
        verify(customerRepository).findById(id);
        verify(customerRepository).deleteById(id);
    }

    @Test
    void shouldThrowValueNotFoundWhenDeletingNonExistentCustomer() throws BadRequest {
        // Given
        Long id = 999L;
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> customerService.deleteById(id))
                .isInstanceOf(ValueNotFound.class)
                .hasMessage("Customer not found with id: " + id);
    }

    @Test
    void shouldDeleteAllCustomers() throws ValueNotFound, BadRequest {
        // Given
        List<Long> ids = new ArrayList<>(List.of(1L, 2L));

        Customer customer2 = Customer.builder()
                .id(2L)
                .customerName("Maria Rodriguez")
                .customerMovile("58503872")
                .build();

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer2));
        when(customerMapper.toResponse(customer)).thenReturn(customerResponse);
        when(customerMapper.toResponse(customer2)).thenReturn(customerResponse);

        // When
        List<CustomerResponse> result = customerService.deleteAll(ids);

        // Then
        assertThat(result).hasSize(2);
        verify(customerRepository, times(2)).findById(anyLong());
        verify(customerRepository).deleteAll(anyList());
    }
}