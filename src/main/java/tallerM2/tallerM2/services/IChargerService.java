package tallerM2.tallerM2.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.model.Charger;

import java.io.IOException;
import java.util.List;

public interface IChargerService {

    Charger findById(Long id) throws ValueNotFound;

    Page<Charger> findAll(Pageable pageable);

    List<Charger> findAll(String taller);

    List<Charger> findAllByOrderByIdAsc();

    Charger save(Charger charger) throws Exception;

    Charger save(List<MultipartFile> files, String name, int price, int cant, String taller,
                 String connectorType, String compatibleDevice) throws IOException, Exception;

    Charger update(Charger charger, Long id) throws ValueNotFound;

    Charger update(List<MultipartFile> files, String name, int price, int cant, String taller,
                   String connectorType, String compatibleDevice, Long id) throws IOException, ValueNotFound;

    Charger delete(Charger charger) throws ValueNotFound;

    Charger deleteById(Long id) throws ValueNotFound;

    List<Charger> deleteAllById(List<Long> ids) throws ValueNotFound;

    long count(String taller);
}
