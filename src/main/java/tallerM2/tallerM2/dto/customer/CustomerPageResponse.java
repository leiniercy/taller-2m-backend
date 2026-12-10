package tallerM2.tallerM2.dto.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * DTO de respuesta para listado paginado de clientes.
 * Envuelve la lista de clientes con información de paginación.
 */
@Data
@Builder
@Schema(description = "Respuesta paginada de listado de clientes")
public class CustomerPageResponse {

    @Schema(
        description = "Lista de clientes paginados",
        example = "[{\"id\":1,\"customerName\":\"Juan Diaz Perez\",\"customerMovile\":\"58503871\"}]"
    )
    private List<CustomerResponse> content;

    @Schema(
        description = "Número de página (0-based)",
        example = "0",
        defaultValue = "0"
    )
    private int page;

    @Schema(
        description = "Tamaño de página",
        example = "20",
        defaultValue = "20"
    )
    private long size;

    @Schema(
        description = "Número total de elementos",
        example = "100"
    )
    private long totalElements;

    @Schema(
        description = "Número total de páginas",
        example = "5"
    )
    private long totalPages;

    @Schema(
        description = "Si es la primera página",
        example = "true"
    )
    private boolean first;

    @Schema(
        description = "Si es la última página",
        example = "false"
    )
    private boolean last;
}