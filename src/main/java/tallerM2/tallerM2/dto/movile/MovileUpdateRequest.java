package tallerM2.tallerM2.dto.movile;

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
 * DTO de solicitud para actualizar un móvil.
 * Incluye validaciones Bean Validation para los campos.
 */
@Data
@Builder
@Schema(description = "Solicitud para actualizar un móvil")
public class MovileUpdateRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Pattern(
        regexp = "^[a-zA-Z0-9À-ÿ\\u00f1\\u00d1\\s]+$",
        message = "Nombre incorrecto"
    )
    @Size(min = 1, max = 100, message = "El nombre no puede exceder 100 caracteres")
    @Schema(
        description = "Nombre del móvil",
        example = "Samsung Galaxy A10",
        minLength = 1,
        maxLength = 100
    )
    private String name;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "Precio incorrecto, valor mínimo 0")
    @Schema(
        description = "Precio del móvil",
        example = "10",
        minimum = "0"
    )
    private Integer price;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 0, message = "Cantidad incorrecta, valor mínimo 0")
    @Schema(
        description = "Cantidad en stock",
        example = "10",
        minimum = "0"
    )
    private Integer cant;

    @NotBlank(message = "El nombre del taller es obligatorio")
    @Size(min = 1, message = "Taller incorrecto, tamaño mínimo 1")
    @Schema(
        description = "Nombre del taller",
        example = "Taller 2M",
        minLength = 1
    )
    private String taller;

    @NotNull(message = "El almacenamiento es obligatorio")
    @Min(value = 0, message = "Almacenamiento incorrecto, valor mínimo 0")
    @Schema(
        description = "Capacidad de almacenamiento en GB",
        example = "128",
        minimum = "0"
    )
    private Integer sizeStorage;

    @NotNull(message = "La RAM es obligatoria")
    @Min(value = 0, message = "RAM incorrecta, valor mínimo 0")
    @Schema(
        description = "Memoria RAM en GB",
        example = "4",
        minimum = "0"
    )
    private Integer ram;

    @NotNull(message = "La cámara trasera es obligatoria")
    @Min(value = 0, message = "Cámara trasera incorrecta, valor mínimo 0")
    @Schema(
        description = "Cantidad de píxeles de la cámara trasera",
        example = "16",
        minimum = "0"
    )
    private Integer camaraTrasera;

    @NotNull(message = "La cámara frontal es obligatoria")
    @Min(value = 0, message = "Cámara frontal incorrecta, valor mínimo 0")
    @Schema(
        description = "Cantidad de píxeles de la cámara frontal",
        example = "4",
        minimum = "0"
    )
    private Integer camaraFrontal;

    @Schema(
        description = "Banda GSM (2G)",
        example = "true"
    )
    private Boolean banda2G;

    @Schema(
        description = "Banda LATAM/UMTS (3G)",
        example = "true"
    )
    private Boolean banda3G;

    @Schema(
        description = "Banda LTE/LATAM (4G)",
        example = "true"
    )
    private Boolean banda4G;

    @Schema(
        description = "Banda 5G",
        example = "false"
    )
    private Boolean banda5G;

    @NotNull(message = "La batería es obligatoria")
    @Min(value = 0, message = "Batería incorrecta, valor mínimo 0")
    @Schema(
        description = "Batería en mAh",
        example = "2400",
        minimum = "0"
    )
    private Long bateria;

    @Schema(
        description = "URLs de las imágenes del producto",
        example = "[\"https://example.com/image1.png\"]"
    )
    private List<String> imageUrls;
}
