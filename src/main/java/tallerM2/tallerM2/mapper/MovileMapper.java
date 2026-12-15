package tallerM2.tallerM2.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.data.domain.Page;
import tallerM2.tallerM2.dto.movile.MovileCreateRequest;
import tallerM2.tallerM2.dto.movile.MovilePageResponse;
import tallerM2.tallerM2.dto.movile.MovileResponse;
import tallerM2.tallerM2.dto.movile.MovileUpdateRequest;
import tallerM2.tallerM2.model.Movile;

import java.util.List;

/**
 * Mapper MapStruct para la entidad Movile.
 */
@Mapper(componentModel = "spring")
public interface MovileMapper {

    @Mapping(target = "imageUrls", expression = "java(movile.getFiles().stream().map(f -> f.getUrl()).collect(java.util.stream.Collectors.toList()))")
    MovileResponse toResponse(Movile movile);

    List<MovileResponse> toResponseList(List<Movile> moviles);

    default MovilePageResponse toResponse(Page<Movile> page) {
        return MovilePageResponse.builder()
                .content(toResponseList(page.getContent()))
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    Movile toEntity(MovileCreateRequest request);

    Movile toEntity(MovileUpdateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "files", ignore = true)
    void updateEntityFromRequest(MovileUpdateRequest request, @MappingTarget Movile movile);
}
