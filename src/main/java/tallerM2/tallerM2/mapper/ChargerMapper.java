package tallerM2.tallerM2.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import tallerM2.tallerM2.dto.charger.ChargerCreateRequest;
import tallerM2.tallerM2.dto.charger.ChargerPageResponse;
import tallerM2.tallerM2.dto.charger.ChargerResponse;
import tallerM2.tallerM2.dto.charger.ChargerUpdateRequest;
import tallerM2.tallerM2.model.Charger;

import java.util.List;

/**
 * Mapper MapStruct para la entidad Charger.
 */
@Mapper(componentModel = "spring")
public interface ChargerMapper {
    ChargerMapper INSTANCE = Mappers.getMapper(ChargerMapper.class);

    @Mapping(target = "imageUrls", expression = "java(charger.getFiles().stream().map(f -> f.getUrl()).collect(java.util.stream.Collectors.toList()))")
    ChargerResponse toResponse(Charger charger);

    List<ChargerResponse> toResponseList(List<Charger> chargers);

    default ChargerPageResponse toResponse(Page<Charger> page) {
        return ChargerPageResponse.builder()
                .content(toResponseList(page.getContent()))
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    Charger toEntity(ChargerCreateRequest request);

    Charger toEntity(ChargerUpdateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "files", ignore = true)
    void updateEntityFromRequest(ChargerUpdateRequest request, @MappingTarget Charger charger);
}