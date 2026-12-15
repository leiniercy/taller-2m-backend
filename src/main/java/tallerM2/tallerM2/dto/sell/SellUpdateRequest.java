package tallerM2.tallerM2.dto.sell;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * DTO de solicitud para actualizar una venta.
 * Todos los campos son opcionales (excepto id en la URL).
 */
@Data
@Builder
@Schema(description = "Solicitud para actualizar una venta existente")
public class SellUpdateRequest {

    @NotBlank(message = "La descripción es obligatoria")
    @Schema(
        description = "Descripción de la venta",
        example = "Reparación de pantalla",
        minLength = 1
    )
    private String description;

    @Min(value = 0, message = "El precio de venta no puede ser negativo")
    @Schema(
        description = "Precio de venta",
        example = "121",
        minimum = "0"
    )
    private Integer salePrice;

    @Schema(
        description = "Nombre del taller",
        example = "Taller 2M"
    )
    private String tallerName;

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

    @Min(value = 0, message = "La cantidad de productos no puede ser negativa")
    @Schema(
        description = "Cantidad de productos vendidos",
        example = "3",
        minimum = "0"
    )
    private Integer cantProduct;
}