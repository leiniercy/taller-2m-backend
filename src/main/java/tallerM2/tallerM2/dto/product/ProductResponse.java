package tallerM2.tallerM2.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * DTO de respuesta para producto.
 * Controla la información expuesta en la API pública.
 */
@Data
@Builder
@Schema(description = "Respuesta del endpoint de producto")
public class ProductResponse {

    @Schema(
        description = "ID único del producto",
        example = "1"
    )
    private Long id;

    @Schema(
        description = "Nombre del producto",
        example = "Samsung Galaxy A10",
        pattern = "^[a-zA-Z0-9À-ÿ\\u00f1\\u00D1\\s]+$"
    )
    private String name;

    @Schema(
        description = "Precio del producto",
        example = "100",
        minimum = "0"
    )
    private Integer price;

    @Schema(
        description = "Cantidad disponible",
        example = "10",
        minimum = "0"
    )
    private Integer cant;

    @Schema(
        description = "Nombre del taller al que pertenece",
        example = "Taller 2M",
        minLength = "1"
    )
    private String taller;

    @Schema(
        description = "Lista de URLs de imágenes del producto"
    )
    private List<String> imageUrls;
}