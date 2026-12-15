package tallerM2.tallerM2.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tallerM2.tallerM2.dto.sell.SellCreateRequest;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.model.Sell;
import tallerM2.tallerM2.utils.dto.SellRequest;

import java.time.LocalDate;
import java.util.List;

public interface ISellService {
    public Sell findById(Long id) throws ValueNotFound, BadRequest;

    public List<Sell> findAll();

    public Page<Sell> findAll(Pageable pageable);

    public List<Sell> findAllOrderByIdAsc();

    public Page<Sell> findAllOrderByIdAsc(Pageable pageable);

    public List<Sell> findAllByDate(LocalDate sellDate, String taller);

    public Page<Sell> findAllByDate(LocalDate sellDate, String taller, Pageable pageable);

    public List<Sell> save(SellRequest sellRequest) throws Conflict, BadRequest;

    public Sell save(SellCreateRequest sellRequest) throws Conflict, BadRequest;

    public Sell delete(Sell sell) throws ValueNotFound, BadRequest;

    public Sell deleteById(Long id) throws ValueNotFound, BadRequest;

    public List<Sell> deleteAllById(List<Long> ids) throws ValueNotFound, BadRequest;

    public long count();
}
