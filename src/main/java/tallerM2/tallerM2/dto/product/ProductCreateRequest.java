package tallerM2.tallerM2.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Request para crear un producto. Validación Bean Validation (CA3.2).
 */
@Data
@Schema(description = "Request para crear un producto")
public class ProductCreateRequest {

    @Schema(description = "Nombre del producto", example = "Samsung Galaxy", required = true)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 1, max = 100, message = "El nombre debe tener entre 1 y 100 caracteres")
    private String name;

    @Schema(description = "Precio del producto", example = "100", required = true)
    @Min(value = 0, message = "El precio debe ser mayor o igual a 0")
    @Max(value = Integer.MAX_VALUE, message = "El precio supera el máximo permitido")
    private Integer price;

    @Schema(description = "Cantidad disponible", example = "10", required = true)
    @Min(value = 0, message = "La cantidad debe ser mayor o igual a 0")
    private Integer cant;

    @Schema(description = "Nombre del taller", example = "Taller 2M", required = true)
    @NotBlank(message = "El taller es obligatorio")
    @Size(min = 1, max = 50, message = "El taller debe tener entre 1 y 50 caracteres")
    private String taller;
}
