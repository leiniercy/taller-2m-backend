package tallerM2.tallerM2.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import tallerM2.tallerM2.dto.product.ProductCreateRequest;
import tallerM2.tallerM2.dto.product.ProductResponse;
import tallerM2.tallerM2.dto.product.ProductUpdateRequest;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.model.Product;

import java.io.IOException;
import java.util.List;

/**
 * Interface del servicio para Product.
 */
public interface IProductService {

    ProductResponse findById(Long id) throws ValueNotFound, BadRequest;

    Page<ProductResponse> findAll(String taller, Pageable pageable);

    Page<ProductResponse> findAllAccesorios(String taller, Pageable pageable);

    List<ProductResponse> findAllByOrderByIdAsc();

    Page<ProductResponse> findAllCantThanCero(String taller, Pageable pageable);

    Page<ProductResponse> searchByName(String name, String taller, Pageable pageable);

    Long countByTaller(String taller);

    ProductResponse save(ProductCreateRequest request) throws Conflict, BadRequest, IOException;

    ProductResponse saveWithFiles(List<MultipartFile> files, ProductCreateRequest request) throws Conflict, BadRequest, IOException;

    ProductResponse update(Long id, ProductUpdateRequest request) throws ValueNotFound, BadRequest, IOException, Conflict;

    ProductResponse updateWithFiles(Long id, List<MultipartFile> files, ProductUpdateRequest request) throws ValueNotFound, BadRequest, IOException, Conflict;

    ProductResponse deleteById(Long id) throws ValueNotFound, BadRequest;

    List<ProductResponse> deleteAll(List<Long> ids) throws ValueNotFound, BadRequest;
}