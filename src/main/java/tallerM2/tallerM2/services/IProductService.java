package tallerM2.tallerM2.services;

import java.io.IOException;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import tallerM2.tallerM2.dto.product.ProductCreateRequest;
import tallerM2.tallerM2.dto.product.ProductResponse;
import tallerM2.tallerM2.model.Product;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;

public interface IProductService {

    ProductResponse findById(Long id) throws ValueNotFound, BadRequest;

    Page<ProductResponse> findAll(String taller, Pageable pageable);

    Page<ProductResponse> findAllAccesorios(String taller, Pageable pageable);

    List<ProductResponse> findAllByOrderByIdAsc();

    Page<ProductResponse> findAllCantThanCero(String taller, Pageable pageable);

    ProductResponse save(List<MultipartFile> files, ProductCreateRequest request) throws Conflict, BadRequest, IOException;

    ProductResponse update(List<MultipartFile> files, ProductCreateRequest request, Long id) throws ValueNotFound, BadRequest, IOException, Conflict;

    ProductResponse delete(Product p) throws ValueNotFound, BadRequest;

    ProductResponse deleteById(Long id) throws ValueNotFound, BadRequest;

    List<ProductResponse> deleteAll(List<ProductResponse> products) throws ValueNotFound, BadRequest;

    long count(String taller);
}
