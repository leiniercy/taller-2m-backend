package tallerM2.tallerM2.dto.sell;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/**
 * DTO de respuesta para la entidad Sell.
 */
@Data
@Builder
@Schema(description = "Respuesta con datos de una venta")
public class SellResponse {

    @Schema(
        description = "ID de la venta",
        example = "1"
    )
    private Long id;

    @Schema(
        description = "Descripción de la venta",
        example = "Reparación de pantalla"
    )
    private String description;

    @Schema(
        description = "Precio de venta",
        example = "121"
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

    @Schema(
        description = "Fecha de la venta",
        example = "2023-07-08"
    )
    private LocalDate sellDate;

    @Schema(
        description = "Cantidad de productos vendidos",
        example = "3"
    )
    private Integer cantProduct;

    @Schema(
        description = "Nombre del cliente de la venta",
        example = "Juan Diaz Perez"
    )
    private String customerName;

    @Schema(
        description = "Nombre del producto vendido",
        example = "Cargador Samsung"
    )
    private String productName;
}
