package tallerM2.tallerM2.dto.reloj;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import tallerM2.tallerM2.dto.product.ProductResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de respuesta para Reloj.
 */
@Data
@Builder
@Schema(description = "Respuesta de Reloj")
public class RelojResponse extends ProductResponse {

    @Schema(description = "Característica especial", example = "Resistente al agua hasta 50m")
    private String specialFeature;

    @Schema(description = "Dispositivo compatible", example = "iPhone, Android")
    private String compatibleDevice;

    @Schema(description = "Duración de la batería en horas", example = "18")
    private Integer bateryLife;
}