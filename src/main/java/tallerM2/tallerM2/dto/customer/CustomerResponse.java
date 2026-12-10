package tallerM2.tallerM2.dto.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * DTO de respuesta para cliente.
 * Controla la información expuesta en la API pública.
 */
@Data
@Builder
@Schema(description = "Respuesta del endpoint de cliente")
public class CustomerResponse {

    @Schema(
        description = "ID único del cliente",
        example = "1"
    )
    private Long id;

    @Schema(
        description = "Nombre del cliente",
        example = "Juan Diaz Perez",
        pattern = "^[a-zA-ZÀ-ÿ\\u00f1\\u00D1\\s]+$"
    )
    private String customerName;

    @Schema(
        description = "Número de móvil del cliente",
        example = "58503871",
        pattern = "^[0-9]{8}$"
    )
    private String customerMovile;
}