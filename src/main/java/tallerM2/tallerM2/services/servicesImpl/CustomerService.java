package tallerM2.tallerM2.services.servicesImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tallerM2.tallerM2.dto.customer.CustomerCreateRequest;
import tallerM2.tallerM2.dto.customer.CustomerResponse;
import tallerM2.tallerM2.dto.customer.CustomerUpdateRequest;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.mapper.CustomerMapper;
import tallerM2.tallerM2.model.Customer;
import tallerM2.tallerM2.repository.CustomerRepository;
import tallerM2.tallerM2.services.ICustomerService;

/**
 * Servicio de negocio para Customer.
 */
@Service
public class CustomerService implements ICustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerMapper customerMapper;

    @Override
    public CustomerResponse findById(Long id) throws ValueNotFound, BadRequest {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ValueNotFound("Customer not found with id: " + id));
        return customerMapper.toResponse(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> findAll(Pageable pageable) {
        Page<Customer> customers = customerRepository.findAllOrderByIdAsc(pageable);
        return customers.map(customerMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> findAllByOrderByIdAsc() {
        return customerRepository.findAllByOrderByIdAsc().stream()
                .map(customerMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CustomerResponse save(CustomerCreateRequest request) throws Conflict, BadRequest {
        // Verificar si el cliente ya existe por número de móvil
        if (customerRepository.findByCustomerMovile(request.getCustomerMovile()).isPresent()) {
            throw new Conflict("Customer with this mobile number already exists");
        }

        Customer customer = customerMapper.toEntity(request);
        Customer savedCustomer = customerRepository.save(customer);
        return customerMapper.toResponse(savedCustomer);
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, CustomerUpdateRequest request)
            throws ValueNotFound, BadRequest {
        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new ValueNotFound("Customer not found with id: " + id));

        customerMapper.updateEntityFromRequest(request, existingCustomer);
        Customer updatedCustomer = customerRepository.save(existingCustomer);
        return customerMapper.toResponse(updatedCustomer);
    }

    @Override
    @Transactional
    public CustomerResponse deleteById(Long id) throws ValueNotFound, BadRequest {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ValueNotFound("Customer not found with id: " + id));
        customerRepository.deleteById(id);
        return customerMapper.toResponse(customer);
    }

    @Override
    @Transactional
    public List<CustomerResponse> deleteAll(List<Long> ids) throws ValueNotFound, BadRequest {
        if (ids == null || ids.isEmpty()) {
            throw new BadRequest("Customer IDs list cannot be null or empty");
        }

        List<Customer> customers = new ArrayList<>();
        for (Long id : ids) {
            Customer customer = customerRepository.findById(id)
                    .orElseThrow(() -> new ValueNotFound("Customer not found with id: " + id));
            customers.add(customer);
        }

        customerRepository.deleteAll(customers);
        return customers.stream()
                .map(customerMapper::toResponse)
                .collect(Collectors.toList());
    }
}