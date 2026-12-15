package tallerM2.tallerM2.services.servicesImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.model.Charger;
import tallerM2.tallerM2.model.File;
import tallerM2.tallerM2.repository.ChargerRepository;
import tallerM2.tallerM2.services.IChargerService;
import tallerM2.tallerM2.utils.MinioAdapter;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

@Service
public class ChargerService implements IChargerService {

    @Autowired
    private ChargerRepository chargerRepository;
    @Autowired
    MinioAdapter minioAdapter;
    @Autowired
    private FileService fileService;

    @Value("${app.base-url:http://localhost:8080/api/v1/product/image}")
    private String baseUrl;

    @Override
    public Charger findById(Long id) throws ValueNotFound {
        return chargerRepository.findById(id)
                .orElseThrow(() -> new ValueNotFound("Charger not found"));
    }

    @Override
    public Page<Charger> findAll(Pageable pageable) {
        return chargerRepository.findAll(pageable);
    }

    @Override
    public List<Charger> findAll(String taller) {
        return chargerRepository.findByTallerContaining(taller);
    }

    @Override
    public List<Charger> findAllByOrderByIdAsc() {
        return chargerRepository.findAllByOrderByIdAsc();
    }

    @Override
    public Charger save(Charger charger) throws Exception {
        List<Charger> existing = chargerRepository.findByExactMatch(
                charger.getName(), charger.getCant(), charger.getPrice(),
                charger.getTaller(), charger.getConnectorType(), charger.getCompatibleDevice());
        if (!existing.isEmpty()) {
            throw new Exception("This charger is available");
        }
        return chargerRepository.save(charger);
    }

    @Override
    public Charger save(List<MultipartFile> files, String name, int price, int cant, String taller,
            String connectorType, String compatibleDevice)
            throws IOException, Exception {
        List<Charger> existing = chargerRepository.findByExactMatch(
                name, cant, price, taller, connectorType, compatibleDevice);
        if (!existing.isEmpty()) {
            throw new Exception("This charger is available");
        }

        Charger charger = new Charger();
        charger.setName(name);
        charger.setPrice(price);
        charger.setCant(cant);
        charger.setTaller(taller);
        charger.setConnectorType(connectorType);
        charger.setCompatibleDevice(compatibleDevice);

        Charger c = chargerRepository.save(charger);
        List<File> images = uploadFiles(files, c);
        c.setFiles(images);
        return c;
    }

    @Override
    public Charger update(Charger charger, Long id) throws ValueNotFound {
        findById(id);
        charger.setId(id);
        return chargerRepository.save(charger);
    }

    @Override
    public Charger update(List<MultipartFile> files, String name, int price, int cant, String taller,
            String connectorType, String compatibleDevice, Long id)
            throws IOException, ValueNotFound {
        findById(id);
        Charger charger = chargerRepository.findById(id).orElseThrow();
        charger.setName(name);
        charger.setPrice(price);
        charger.setCant(cant);
        charger.setTaller(taller);
        charger.setConnectorType(connectorType);
        charger.setCompatibleDevice(compatibleDevice);

        Charger c = chargerRepository.save(charger);

        if (areFilesDifferent(files, c.getFiles())) {
            List<File> images = uploadFiles(files, c);
            c.setFiles(images);
            for (File file : c.getFiles()) {
                minioAdapter.deleteFile(file.getName());
                fileService.deleteById(file.getId());
            }
        }
        return c;
    }

    @Override
    public Charger delete(Charger charger) throws ValueNotFound {
        findById(charger.getId());
        List<File> files = charger.getFiles();
        for (File file : files) {
            minioAdapter.deleteFile(file.getName());
        }
        chargerRepository.deleteById(charger.getId());
        return charger;
    }

    @Override
    public Charger deleteById(Long id) throws ValueNotFound {
        Charger charger = findById(id);
        for (File file : charger.getFiles()) {
            minioAdapter.deleteFile(file.getName());
        }
        chargerRepository.deleteById(id);
        return charger;
    }

    @Override
    public List<Charger> deleteAllById(List<Long> ids) throws ValueNotFound {
        for (Long id : ids) {
            deleteById(id);
        }
        return findAllByOrderByIdAsc();
    }

    @Override
    public long count(String taller) {
        return chargerRepository.sumCantByTaller(taller);
    }

    // ---- Private helpers ----

    private List<File> uploadFiles(List<MultipartFile> files, Charger product) throws IOException {
        List<File> images = new LinkedList<>();
        for (MultipartFile file : files) {
            File f = new File();
            String nombreImagen = UUID.randomUUID().toString() + "-" + file.getOriginalFilename();
            minioAdapter.uploadFile(nombreImagen, file.getInputStream(), file.getSize());
            f.setName(nombreImagen);
            f.setUrl(baseUrl + "/" + f.getName());
            f.setProduct(product);
            images.add(fileService.save(f));
        }
        return images;
    }

    private boolean areFilesDifferent(List<MultipartFile> files, List<File> existingFiles) {
        if (files.size() != existingFiles.size()) {
            return true;
        }
        for (int i = 0; i < files.size(); i++) {
            if (!files.get(i).getOriginalFilename().equals(existingFiles.get(i).getName())) {
                return true;
            }
        }
        return false;
    }
}
