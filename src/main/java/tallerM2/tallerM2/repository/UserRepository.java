package tallerM2.tallerM2.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import tallerM2.tallerM2.model.User;

/**
 * Repository JPA para la entidad User.
 * Incluye consultas personalizadas y paginación.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);

    Page<User> findAllOrderByIdAsc(Pageable pageable);
    List<User> findAllByOrderByIdAsc();
}