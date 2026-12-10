package tallerM2.tallerM2.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tallerM2.tallerM2.dto.customer.CustomerCreateRequest;
import tallerM2.tallerM2.dto.customer.CustomerResponse;
import tallerM2.tallerM2.dto.customer.CustomerUpdateRequest;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;

import java.util.List;

/**
 * Interface del servicio para Customer.
 */
public interface ICustomerService {

    CustomerResponse findById(Long id) throws ValueNotFound, BadRequest;

    Page<CustomerResponse> findAll(Pageable pageable);

    List<CustomerResponse> findAllByOrderByIdAsc();

    CustomerResponse save(CustomerCreateRequest request) throws Conflict, BadRequest;

    CustomerResponse update(Long id, CustomerUpdateRequest request) throws ValueNotFound, BadRequest;

    CustomerResponse deleteById(Long id) throws ValueNotFound, BadRequest;

    List<CustomerResponse> deleteAll(List<Long> ids) throws ValueNotFound, BadRequest;
}