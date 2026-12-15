package tallerM2.tallerM2.dto.sell;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * DTO de respuesta paginada para ventas.
 */
@Data
@Builder
@Schema(description = "Respuesta paginada de ventas")
public class SellPageResponse {

    @Schema(
        description = "Lista de ventas en la página actual"
    )
    private List<SellResponse> content;

    @Schema(
        description = "Número de página (0-indexed)",
        example = "0"
    )
    private Integer page;

    @Schema(
        description = "Tamaño de página",
        example = "20"
    )
    private Integer size;

    @Schema(
        description = "Número total de elementos",
        example = "100"
    )
    private Long totalElements;

    @Schema(
        description = "Número total de páginas",
        example = "5"
    )
    private Integer totalPages;

    @Schema(
        description = "Si es la primera página",
        example = "true"
    )
    private Boolean first;

    @Schema(
        description = "Si es la última página",
        example = "false"
    )
    private Boolean last;
}
