package tallerM2.tallerM2.services.servicesImpl;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tallerM2.tallerM2.dto.product.ProductCreateRequest;
import tallerM2.tallerM2.dto.product.ProductResponse;
import tallerM2.tallerM2.dto.product.ProductUpdateRequest;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.mapper.ProductMapper;
import tallerM2.tallerM2.model.File;
import tallerM2.tallerM2.model.Product;
import tallerM2.tallerM2.repository.ProductRepository;
import tallerM2.tallerM2.services.IProductService;
import tallerM2.tallerM2.utils.MinioAdapter;
import tallerM2.tallerM2.utils.FileService;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

/**
 * Servicio de negocio para Product.
 */
@Service
public class ProductService implements IProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private FileService fileService;

    @Autowired
    private MinioAdapter minioAdapter;

    @Autowired
    private ProductMapper productMapper;

    @Override
    public ProductResponse findById(Long id) throws ValueNotFound, BadRequest {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ValueNotFound("Product not found with id: " + id));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(String taller, Pageable pageable) {
        Page<Product> products = productRepository.findByTaller(taller, pageable);
        return products.map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findAllAccesorios(String taller, Pageable pageable) {
        Page<Product> products = productRepository.findAccesorios(taller, pageable);
        return products.map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> findAllByOrderByIdAsc() {
        return productRepository.findAllByOrderByIdAsc()
                .stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findAllCantThanCero(String taller, Pageable pageable) {
        Page<Product> products = productRepository.findProductosConCantMayorACero(taller, pageable);
        return products.map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchByName(String name, String taller, Pageable pageable) {
        Page<Product> products = productRepository.searchByName(name, taller, pageable);
        return products.map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countByTaller(String taller) {
        return productRepository.countByTaller(taller);
    }

    @Override
    @Transactional
    public ProductResponse save(ProductCreateRequest request) throws Conflict, BadRequest, IOException {
        return saveWithFiles(null, request);
    }

    @Override
    @Transactional
    public ProductResponse saveWithFiles(List<MultipartFile> files, ProductCreateRequest request)
            throws Conflict, BadRequest, IOException {

        // Verificar si el producto ya existe
        List<Product> existingProducts = productRepository.stream()
                .filter(p -> p.getName().equalsIgnoreCase(request.getName()))
                .filter(p -> p.getPrice() == request.getPrice())
                .filter(p -> p.getCant() == request.getCant())
                .filter(p -> p.getTaller().equalsIgnoreCase(request.getTaller()))
                .collect(Collectors.toList());

        if (!existingProducts.isEmpty()) {
            throw new Conflict("Product already exists");
        }

        Product product = productMapper.toEntity(request);
        Product savedProduct = productRepository.save(product);

        // Subir archivos si los hay
        if (files != null && !files.isEmpty()) {
            uploadProductImages(files, savedProduct);
        }

        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductUpdateRequest request)
            throws ValueNotFound, BadRequest, IOException, Conflict {
        return updateWithFiles(id, null, request);
    }

    @Override
    @Transactional
    public ProductResponse updateWithFiles(Long id, List<MultipartFile> files, ProductUpdateRequest request)
            throws ValueNotFound, BadRequest, IOException, Conflict {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ValueNotFound("Product not found with id: " + id));

        productMapper.updateEntityFromRequest(request, existingProduct);
        Product savedProduct = productRepository.save(existingProduct);

        // Subir archivos si se proporcionan
        if (files != null && !files.isEmpty()) {
            uploadProductImages(files, savedProduct);
        }

        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional
    public ProductResponse deleteById(Long id) throws ValueNotFound, BadRequest {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ValueNotFound("Product not found with id: " + id));

        // Eliminar archivos asociados
        if (product.getFiles() != null) {
            for (File file : product.getFiles()) {
                minioAdapter.deleteFile(file.getName());
                fileService.deleteById(file.getId());
            }
        }

        productRepository.delete(product);
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public List<ProductResponse> deleteAll(List<Long> ids) throws ValueNotFound, BadRequest {
        if (ids == null || ids.isEmpty()) {
            throw new BadRequest("Product IDs list cannot be null or empty");
        }

        List<Product> products = ids.stream()
                .map(id -> productRepository.findById(id)
                        .orElseThrow(() -> new ValueNotFound("Product not found with id: " + id)))
                .collect(Collectors.toList());

        for (Product product : products) {
            if (product.getFiles() != null) {
                for (File file : product.getFiles()) {
                    minioAdapter.deleteFile(file.getName());
                    fileService.deleteById(file.getId());
                }
            }
        }

        productRepository.deleteAll(products);

        return products.stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Sube las imágenes del producto a MinIO y actualiza la relación
     */
    private void uploadProductImages(List<MultipartFile> files, Product product) throws IOException {
        List<File> images = new java.util.ArrayList<>();

        for (MultipartFile file : files) {
            String imageName = java.util.UUID.randomUUID().toString() + "-" + file.getOriginalFilename();
            minioAdapter.uploadFile(imageName, file.getInputStream(), file.getSize());

            File image = new File();
            image.setName(imageName);
            image.setUrl("http://localhost:8080/api/v1/product/image/" + image.getName());
            image.setProduct(product);

            images.add(fileService.save(image));
        }

        product.setFiles(images);
        productRepository.save(product);
    }
}