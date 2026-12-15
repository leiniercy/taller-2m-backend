package tallerM2.tallerM2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tallerM2.tallerM2.model.Charger;

import java.util.List;

@Repository
public interface ChargerRepository extends JpaRepository<Charger, Long> {
    List<Charger> findAllByOrderByIdAsc();

    @Query("SELECT c FROM Charger c WHERE c.taller LIKE :taller ORDER BY c.name")
    List<Charger> findByTallerContaining(@Param("taller") String taller);

    @Query("SELECT c FROM Charger c WHERE c.name = :name AND c.cant = :cant AND c.price = :price AND c.taller = :taller AND c.connectorType = :connectorType AND c.compatibleDevice = :compatibleDevice")
    List<Charger> findByExactMatch(@Param("name") String name, @Param("cant") int cant, @Param("price") int price, @Param("taller") String taller, @Param("connectorType") String connectorType, @Param("compatibleDevice") String compatibleDevice);

    @Query("SELECT COALESCE(SUM(c.cant), 0) FROM Charger c WHERE c.taller LIKE :taller")
    Long sumCantByTaller(@Param("taller") String taller);
}
