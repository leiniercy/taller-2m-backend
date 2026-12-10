package tallerM2.tallerM2.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * DTO de respuesta para listado paginado de usuarios.
 * Envuelve la lista de usuarios con información de paginación.
 */
@Data
@Builder
@Schema(description = "Respuesta paginada de listado de usuarios")
public class UserPageResponse {

    @Schema(
        description = "Lista de usuarios paginados",
        example = "[{\"id\":1,\"username\":\"johndoe\",\"email\":\"john@example.com\"}]"
    )
    private List<UserResponse> content;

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