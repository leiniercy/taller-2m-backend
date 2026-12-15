package tallerM2.tallerM2.dto.sell;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * DTO de solicitud para crear una venta.
 * Incluye validaciones Bean Validation para los campos.
 */
@Data
@Builder
@Schema(description = "Solicitud para crear una nueva venta")
public class SellCreateRequest {

    @NotBlank(message = "La descripción es obligatoria")
    @Schema(
        description = "Descripción de la venta",
        example = "Reparación de pantalla",
        minLength = 1
    )
    private String description;

    @NotNull(message = "El precio de venta es obligatorio")
    @Min(value = 0, message = "El precio de venta no puede ser negativo")
    @Schema(
        description = "Precio de venta",
        example = "121",
        minimum = "0"
    )
    private Integer salePrice;

    @NotNull(message = "El nombre del taller es obligatorio")
    @Schema(
        description = "Nombre del taller",
        example = "Taller 2M"
    )
    private String tallerName;

    @NotNull(message = "El nombre de usuario es obligatorio")
    @Schema(
        description = "Nombre del usuario que realiza la venta",
        example = "johndoe"
    )
    private String username;

    @NotNull(message = "La fecha de venta es obligatoria")
    @Schema(
        description = "Fecha de la venta",
        example = "2023-07-08"
    )
    private LocalDate sellDate;

    @Schema(
        description = "Cantidad de productos vendidos",
        example = "3",
        minimum = "0"
    )
    @Min(value = 0, message = "La cantidad de productos no puede ser negativa")
    private Integer cantProduct;
}
