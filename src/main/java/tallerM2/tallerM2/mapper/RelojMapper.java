package tallerM2.tallerM2.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import tallerM2.tallerM2.dto.reloj.RelojCreateRequest;
import tallerM2.tallerM2.dto.reloj.RelojPageResponse;
import tallerM2.tallerM2.dto.reloj.RelojResponse;
import tallerM2.tallerM2.dto.reloj.RelojUpdateRequest;
import tallerM2.tallerM2.model.Reloj;

import java.util.List;

/**
 * Mapper MapStruct para la entidad Reloj.
 */
@Mapper(componentModel = "spring")
public interface RelojMapper {
    RelojMapper INSTANCE = Mappers.getMapper(RelojMapper.class);

    @Mapping(target = "imageUrls", expression = "java(reloj.getFiles().stream().map(f -> f.getUrl()).collect(java.util.stream.Collectors.toList()))")
    RelojResponse toResponse(Reloj reloj);

    List<RelojResponse> toResponseList(List<Reloj> relojes);

    default RelojPageResponse toResponse(Page<Reloj> page) {
        return RelojPageResponse.builder()
                .content(toResponseList(page.getContent()))
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    Reloj toEntity(RelojCreateRequest request);

    Reloj toEntity(RelojUpdateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "files", ignore = true)
    void updateEntityFromRequest(RelojUpdateRequest request, @MappingTarget Reloj reloj);
}
