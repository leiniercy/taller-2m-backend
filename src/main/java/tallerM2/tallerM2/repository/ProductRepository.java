package tallerM2.tallerM2.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tallerM2.tallerM2.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByOrderByIdAsc();

    @Query("SELECT p FROM Product p WHERE p.taller LIKE :taller ORDER BY p.name ASC")
    Page<Product> findByTaller(@Param("taller") String taller, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.cant > 0 AND p.taller LIKE :taller ORDER BY p.id ASC")
    Page<Product> findCantGreaterThanZeroByTaller(@Param("taller") String taller, Pageable pageable);
}
