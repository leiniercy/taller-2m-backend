package tallerM2.tallerM2.dto.movile;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import tallerM2.tallerM2.dto.product.ProductResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de respuesta para Movile.
 */
@Data
@Builder
@Schema(description = "Respuesta de Movile")
public class MovileResponse extends ProductResponse {

    @Schema(description = "Tamaño de almacenamiento en GB", example = "128")
    private Integer sizeStorage;

    @Schema(description = "RAM en GB", example = "6")
    private Integer ram;

    @Schema(description = "Cámara trasera en MP", example = "48")
    private Integer camaraTrasera;

    @Schema(description = "Cámara frontal en MP", example = "12")
    private Integer camaraFrontal;

    @Schema(description = "Soporta banda 2G", example = "true")
    private Boolean banda2G;

    @Schema(description = "Soporta banda 3G", example = "true")
    private Boolean banda3G;

    @Schema(description = "Soporta banda 4G", example = "true")
    private Boolean banda4G;

    @Schema(description = "Soporta banda 5G", example = "true")
    private Boolean banda5G;

    @Schema(description = "Capacidad de batería en mAh", example = "4000")
    private Long bateria;
}