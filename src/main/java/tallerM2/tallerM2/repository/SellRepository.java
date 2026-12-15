package tallerM2.tallerM2.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tallerM2.tallerM2.model.Sell;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface SellRepository extends JpaRepository<Sell,Long> {

    @Query("SELECT s FROM Sell s ORDER BY s.id")
    List<Sell> findAllOrderByIdAsc();

    @Query("SELECT s FROM Sell s ORDER BY s.id")
    Page<Sell> findAllByOrderByIdAsc(Pageable pageable);

    @Query("SELECT s FROM Sell s WHERE s.sellDate = :fecha AND s.product.taller LIKE :taller ORDER BY s.id")
    Page<Sell> findAllByDate(@Param("fecha") LocalDate sellDate, @Param("taller") String taller, Pageable pageable);

    @Query("SELECT s FROM Sell s WHERE s.sellDate = :fecha AND s.product.taller LIKE :taller")
    List<Sell> findAllByDateNative(LocalDate sellDate, String taller);

    @Query("SELECT COALESCE(SUM(s.salePrice),0) FROM Sell s WHERE s.product.taller LIKE :taller AND EXTRACT(year FROM s.sellDate) = :year AND EXTRACT(MONTH FROM s.sellDate) = :month")
    Long countSellByMonth(String taller, int year, int month);

    @Query("SELECT COALESCE(SUM(s.cantProduct),0) FROM Sell s JOIN Product p ON s.product.id = p.id WHERE EXTRACT(year FROM s.sellDate) = :year AND EXTRACT(MONTH FROM s.sellDate) = :month AND p.id NOT IN (SELECT c.id FROM Charger c) AND p.id NOT IN (SELECT m.id FROM Movile m) AND p.id NOT IN (SELECT r.id FROM Reloj r) AND p.taller LIKE :taller")
    Long countSellByMonthAndAccesorio(String taller, int year, int month);

    @Query("SELECT COALESCE(SUM(s.cantProduct),0) FROM Sell s JOIN Charger c ON s.product.id = c.id WHERE EXTRACT(year FROM s.sellDate) = :year AND EXTRACT(MONTH FROM s.sellDate) = :month AND s.product.taller LIKE :taller")
    Long countSellByMonthAndCharger(String taller, int year, int month);

    @Query("SELECT COALESCE(SUM(s.cantProduct),0) FROM Sell s JOIN Movile m ON s.product.id = m.id WHERE EXTRACT(year FROM s.sellDate) = :year AND EXTRACT(MONTH FROM s.sellDate) = :month AND s.product.taller LIKE :taller")
    Long countSellByMonthAndMovile(String taller, int year, int month);

    @Query("SELECT COALESCE(SUM(s.cantProduct),0) FROM Sell s JOIN Reloj r ON s.product.id = r.id WHERE EXTRACT(year FROM s.sellDate) = :year AND EXTRACT(MONTH FROM s.sellDate) = :month AND s.product.taller LIKE :taller")
    Long countSellByMonthAndReloj(String taller, int year, int month);

    @Query("SELECT COALESCE(SUM(s.salePrice),0) FROM Sell s JOIN Product p ON s.product.id = p.id WHERE s.sellDate = :date AND s.product.taller like :taller")
    Long countSellByDayOfWeek(LocalDate date, String taller);
}