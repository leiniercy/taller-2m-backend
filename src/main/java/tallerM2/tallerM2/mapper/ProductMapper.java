package tallerM2.tallerM2.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import tallerM2.tallerM2.dto.product.ProductCreateRequest;
import tallerM2.tallerM2.dto.product.ProductResponse;
import tallerM2.tallerM2.dto.product.ProductUpdateRequest;
import tallerM2.tallerM2.model.Product;

/**
 * Mapper MapStruct para la entidad Product.
 * Convierte entre Entity y DTOs.
 */
@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);

    /**
     * Convierte de Product (entity) a ProductResponse (DTO de salida)
     */
    @Mapping(target = "imageUrls", expression = "java(product.getFiles().stream().map(f -> f.getUrl()).collect(java.util.stream.Collectors.toList()))")
    ProductResponse toResponse(Product product);

    /**
     * Convierte de ProductCreateRequest a Product (entity)
     */
    Product toEntity(ProductCreateRequest request);

    /**
     * Convierte de ProductUpdateRequest a Product (entity)
     */
    Product toEntity(ProductUpdateRequest request);

    /**
     * Actualiza parcialmente un Product existente con los datos del DTO de actualización.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "files", ignore = true)
    void updateEntityFromRequest(ProductUpdateRequest request, @MappingTarget Product product);
}