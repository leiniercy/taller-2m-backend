package tallerM2.tallerM2.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tallerM2.tallerM2.model.Customer;

import java.util.Optional;

/**
 * Repository JPA para la entidad Customer.
 * Incluye consultas personalizadas y paginación.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCustomerMovile(String customerMovile);

    Page<Customer> findAllOrderByIdAsc(Pageable pageable);
}