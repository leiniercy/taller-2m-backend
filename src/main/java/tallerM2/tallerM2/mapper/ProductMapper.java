package tallerM2.tallerM2.mapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tallerM2.tallerM2.dto.product.ProductCreateRequest;
import tallerM2.tallerM2.dto.product.ProductResponse;
import tallerM2.tallerM2.model.File;
import tallerM2.tallerM2.model.Product;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper de producto (Entity <-> DTO) como componente Spring.
 * Manual para evitar el acoplamiento del procesador MapStruct a Lombok
 * (ver ADR sobre la elección de mappers manuales).
 */
@Component
public class ProductMapper {

    private static final String IMAGE_BASE_URL = "http://localhost:8080/api/v1/product/image/";

    public ProductResponse toResponse(Product product) {
        if (product == null) {
            return null;
        }
        List<ProductResponse.ProductFileResponse> files = product.getFiles() == null
                ? java.util.Collections.emptyList()
                : product.getFiles().stream()
                        .map(f -> ProductResponse.ProductFileResponse.from(f, IMAGE_BASE_URL))
                        .collect(Collectors.toList());
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getCant(),
                product.getTaller(),
                files);
    }

    public List<ProductResponse> toResponseList(List<Product> products) {
        if (products == null) {
            return null;
        }
        return products.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public Product toEntity(ProductCreateRequest request) {
        if (request == null) {
            return null;
        }
        Product product = new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice() == null ? 0 : request.getPrice());
        product.setCant(request.getCant() == null ? 0 : request.getCant());
        product.setTaller(request.getTaller());
        return product;
    }

    public File toEntity(File file) {
        return file;
    }
}
