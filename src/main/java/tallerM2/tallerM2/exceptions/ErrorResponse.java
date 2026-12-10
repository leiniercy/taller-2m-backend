package tallerM2.tallerM2.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Formato estándar de respuesta de error para la API.
 * Usado por el GlobalExceptionHandler para todas las excepciones.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Formato estándar de respuesta de error")
public class ErrorResponse {

    @Schema(
        description = "Timestamp de cuando ocurrió el error",
        example = "2026-12-10T10:00:00Z"
    )
    private Instant timestamp;

    @Schema(
        description = "Código HTTP del error",
        example = "400",
        defaultValue = "400"
    )
    private int status;

    @Schema(
        description = "Error técnico (BAD_REQUEST, NOT_FOUND, etc.)",
        example = "BAD_REQUEST"
    )
    private String error;

    @Schema(
        description = "Mensaje descriptivo del error",
        example = "Validation errors: El nombre del producto solo debe contener letras"
    )
    private String message;

    @Schema(
        description = "Path de la petición que causó el error",
        example = "/api/v1/product"
    )
    private String path;

    @Schema(
        description = "Código de negocio para errores específicos",
        example = "PRODUCT_NOT_FOUND"
    )
    private String businessCode;
}