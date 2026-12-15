package tallerM2.tallerM2.dto.charger;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * DTO de solicitud para actualizar un cargador.
 * Incluye validaciones Bean Validation para los campos.
 */
@Data
@Builder
@Schema(description = "Solicitud para actualizar un cargador existente")
public class ChargerUpdateRequest {

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Pattern(
        regexp = "^[a-zA-Z0-9À-ÿ\\u00f1\\u00D1\\s]+$",
        message = "El nombre del producto solo debe contener letras, números y espacios"
    )
    @Size(max = 100, message = "El nombre del producto no puede exceder 100 caracteres")
    @Schema(
        description = "Nombre del producto",
        example = "Cargador USB Type C",
        maxLength = 100
    )
    private String name;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    @Schema(
        description = "Precio del producto",
        example = "100",
        minimum = "0"
    )
    private Integer price;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    @Schema(
        description = "Cantidad disponible",
        example = "10",
        minimum = "0"
    )
    private Integer cant;

    @NotBlank(message = "El nombre del taller es obligatorio")
    @Size(min = 1, max = 50, message = "El nombre del taller debe tener entre 1 y 50 caracteres")
    @Schema(
        description = "Nombre del taller al que pertenece",
        example = "Taller 2M",
        minLength = 1,
        maxLength = 50
    )
    private String taller;

    @NotBlank(message = "El tipo de conector es obligatorio")
    @Pattern(
        regexp = "^[a-zA-Z0-9À-ÿ\\u00f1\\u00D1\\s]+$",
        message = "El tipo de conector solo debe contener letras, números y espacios"
    )
    @Schema(
        description = "Tipo de conector del cargador",
        example = "USB Type C"
    )
    private String connectorType;

    @NotBlank(message = "El dispositivo compatible es obligatorio")
    @Pattern(
        regexp = "^[,.a-zA-ZÀ-ÿ\\u00f1\\u00d1\\s]+$",
        message = "El dispositivo compatible solo debe contener caracteres alfanuméricos y espacios"
    )
    @Schema(
        description = "Dispositivos compatibles con el cargador",
        example = "Samsung, iPhone"
    )
    private String compatibleDevice;

    @Schema(
        description = "Lista de URLs de imágenes (opcional para actualización)",
        example = "[\"http://localhost:8080/api/v1/charger/image/image1.png\"]"
    )
    private List<String> imageUrls;
}