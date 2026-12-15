package tallerM2.tallerM2.dto.charger;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import tallerM2.tallerM2.dto.product.ProductResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de respuesta para Charger.
 */
@Data
@Builder
@Schema(description = "Respuesta de Charger")
public class ChargerResponse extends ProductResponse {

    @Schema(description = "Tipo de conector", example = "USB-C")
    private String connectorType;

    @Schema(description = "Dispositivo compatible", example = "Smartphone, Tablet")
    private String compatibleDevice;
}