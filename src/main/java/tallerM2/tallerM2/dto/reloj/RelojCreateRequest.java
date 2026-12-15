package tallerM2.tallerM2.dto.reloj;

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
 * DTO de solicitud para crear un Reloj.
 */
@Data
@Builder
@Schema(description = "Solicitud para crear un nuevo reloj")
public class RelojCreateRequest {

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Pattern(
        regexp = "^[a-zA-Z0-9À-ÿ\\u00f1\\u00D1\\s]+$",
        message = "El nombre del producto solo debe contener letras, números y espacios"
    )
    @Size(max = 100, message = "El nombre del producto no puede exceder 100 caracteres")
    @Schema(
        description = "Nombre del producto",
        example = "Reloj Inteligente Series 7",
        maxLength = 100
    )
    private String name;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    @Schema(
        description = "Precio del producto",
        example = "250",
        minimum = "0"
    )
    private Integer price;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    @Schema(
        description = "Cantidad disponible",
        example = "15",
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

    @NotBlank(message = "La característica especial es obligatoria")
    @Size(max = 200, message = "La característica especial no puede exceder 200 caracteres")
    @Schema(
        description = "Característica especial del reloj",
        example = "Resistente al agua hasta 50m",
        maxLength = 200
    )
    private String specialFeature;

    @NotBlank(message = "El dispositivo compatible es obligatorio")
    @Pattern(
        regexp = "^[,.a-zA-ZÀ-ÿ\\u00f1\\u00d1\\s]+$",
        message = "El dispositivo compatible solo debe contener letras, números, comas, puntos y espacios"
    )
    @Size(max = 100, message = "El dispositivo compatible no puede exceder 100 caracteres")
    @Schema(
        description = "Dispositivo compatible",
        example = "iPhone, Android",
        maxLength = 100
    )
    private String compatibleDevice;

    @NotNull(message = "La duración de la batería es obligatoria")
    @Min(value = 0, message = "La duración de la batería no puede ser negativa")
    @Schema(
        description = "Duración de la batería en horas",
        example = "18",
        minimum = "0"
    )
    private Integer bateryLife;

    @Schema(
        description = "Lista de URLs de imágenes (opcional para creación)",
        example = "['https://ejemplo.com/img1.jpg', 'https://ejemplo.com/img2.jpg']"
    )
    private List<String> imageUrls;
}