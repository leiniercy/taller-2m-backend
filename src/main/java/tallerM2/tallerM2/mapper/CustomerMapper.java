package tallerM2.tallerM2.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import tallerM2.tallerM2.dto.customer.CustomerCreateRequest;
import tallerM2.tallerM2.dto.customer.CustomerResponse;
import tallerM2.tallerM2.dto.customer.CustomerUpdateRequest;
import tallerM2.tallerM2.model.Customer;

/**
 * Mapper MapStruct para la entidad Customer.
 * Convierte entre Entity y DTOs.
 */
@Mapper(componentModel = "spring")
public interface CustomerMapper {

    CustomerMapper INSTANCE = Mappers.getMapper(CustomerMapper.class);

    /**
     * Convierte de Customer (entity) a CustomerResponse (DTO de salida)
     */
    CustomerResponse toResponse(Customer customer);

    /**
     * Convierte de CustomerCreateRequest a Customer (entity)
     */
    Customer toEntity(CustomerCreateRequest request);

    /**
     * Convierte de CustomerUpdateRequest a Customer (entity)
     */
    Customer toEntity(CustomerUpdateRequest request);

    /**
     * Actualiza parcialmente un Customer existente con los datos del DTO de actualización.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sales", ignore = true)
    void updateEntityFromRequest(CustomerUpdateRequest request, @MappingTarget Customer customer);
}