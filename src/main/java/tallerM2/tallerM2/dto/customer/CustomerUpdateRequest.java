package tallerM2.tallerM2.dto.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * DTO de solicitud para actualizar un cliente.
 * Incluye validaciones Bean Validation para los campos.
 */
@Data
@Builder
@Schema(description = "Solicitud para actualizar un cliente existente")
public class CustomerUpdateRequest {

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Pattern(
        regexp = "^[a-zA-ZÀ-ÿ\\u00f1\\u00D1\\s]+$",
        message = "El nombre del cliente solo debe contener letras y espacios"
    )
    @Size(min = 3, max = 100, message = "El nombre del cliente debe tener entre 3 y 100 caracteres")
    @Schema(
        description = "Nombre del cliente",
        example = "Juan Diaz Perez",
        minLength = "3",
        maxLength = "100"
    )
    private String customerName;

    @NotBlank(message = "El número de móvil es obligatorio")
    @Pattern(
        regexp = "^[0-9]{8}$",
        message = "El número de móvil debe tener exactamente 8 dígitos"
    )
    @Schema(
        description = "Número de móvil del cliente (8 dígitos)",
        example = "58503871",
        minLength = "8",
        maxLength = "8"
    )
    private String customerMovile;
}