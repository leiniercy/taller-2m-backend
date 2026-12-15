package tallerM2.tallerM2.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import tallerM2.tallerM2.dto.sell.SellCreateRequest;
import tallerM2.tallerM2.dto.sell.SellPageResponse;
import tallerM2.tallerM2.dto.sell.SellResponse;
import tallerM2.tallerM2.dto.sell.SellUpdateRequest;
import tallerM2.tallerM2.model.Sell;

import java.util.List;

/**
 * Mapper MapStruct para la entidad Sell.
 */
@Mapper(componentModel = "spring")
public interface SellMapper {
    SellMapper INSTANCE = Mappers.getMapper(SellMapper.class);

    @Mapping(target = "customerName", expression = "java(sell.getCustomer() != null ? sell.getCustomer().getCustomerName() : null)")
    @Mapping(target = "productName", expression = "java(sell.getProduct() != null ? sell.getProduct().getName() : null)")
    SellResponse toResponse(Sell sell);

    List<SellResponse> toResponseList(List<Sell> sells);

    default SellPageResponse toResponse(Page<Sell> page) {
        return SellPageResponse.builder()
                .content(toResponseList(page.getContent()))
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    Sell toEntity(SellCreateRequest request);

    Sell toEntity(SellUpdateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "product", ignore = true)
    void updateEntityFromRequest(SellUpdateRequest request, @MappingTarget Sell sell);
}