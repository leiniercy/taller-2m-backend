package tallerM2.tallerM2.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tallerM2.tallerM2.model.Product;

import java.util.List;

/**
 * Repository JPA para la entidad Product.
 * Incluye consultas personalizadas y paginación.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByOrderByIdAsc();

    /**
     * Busca productos por taller con paginación
     */
    @Query("SELECT p FROM Product p WHERE p.taller LIKE :taller ORDER BY p.name")
    Page<Product> findByTaller(@Param("taller") String taller, Pageable pageable);

    /**
     * Busca accesorios (productos que no son de tipo Charger, Movile, ni Reloj)
     */
    @Query("SELECT p FROM Product p WHERE p.id NOT IN (SELECT c.id FROM Charger c) " +
           "AND p.id NOT IN (SELECT m.id FROM Movile m) " +
           "AND p.id NOT IN (SELECT r.id FROM Reloj r) " +
           "AND p.taller LIKE :taller ORDER BY p.name")
    Page<Product> findAccesorios(@Param("taller") String taller, Pageable pageable);

    /**
     * Busca productos con cantidad > 0 por taller
     */
    @Query("SELECT p FROM Product p WHERE p.cant > 0 AND p.taller LIKE :taller ORDER BY p.id")
    Page<Product> findProductosConCantMayorACero(@Param("taller") String taller, Pageable pageable);

    /**
     * Busca productos por nombre (búsqueda parcial)
     */
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:name% AND p.taller LIKE :taller ORDER BY p.name")
    Page<Product> searchByName(@Param("name") String name, @Param("taller") String taller, Pageable pageable);

    /**
     * Cuenta el total de productos por taller (excluyendo accesorios)
     */
    @Query("SELECT COALESCE(SUM(p.cant), 0) FROM Product p " +
           "WHERE p.taller = :taller " +
           "AND p.id NOT IN (SELECT c.id FROM Charger c) " +
           "AND p.id NOT IN (SELECT m.id FROM Movile m) " +
           "AND p.id NOT IN (SELECT r.id FROM Reloj r)")
    Long countByTaller(@Param("taller") String taller);
}