package tallerM2.tallerM2.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * DTO de solicitud para crear un usuario.
 * Incluye validaciones Bean Validation para los campos.
 */
@Data
@Builder
@Schema(description = "Solicitud para crear un nuevo usuario")
public class UserCreateRequest {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    @Pattern(
        regexp = "^[a-zA-Z0-9_]+$",
        message = "El nombre de usuario solo debe contener letras, números y guiones bajos"
    )
    @Schema(
        description = "Nombre de usuario único",
        example = "johndoe",
        minLength = "3",
        maxLength = "50"
    )
    private String username;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico debe tener un formato válido")
    @Size(max = 100, message = "El correo electrónico no puede exceder 100 caracteres")
    @Schema(
        description = "Correo electrónico único",
        example = "john@example.com",
        maxLength = "100"
    )
    private String email;

    @NotBlank(message = "El nombre del taller es obligatorio")
    @Size(min = 1, max = 50, message = "El nombre del taller debe tener entre 1 y 50 caracteres")
    @Schema(
        description = "Nombre del taller al que pertenece",
        example = "Taller 2M",
        minLength = "1",
        maxLength = "50"
    )
    private String taller;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    @Schema(
        description = "Contraseña del usuario",
        example = "MiContraseñaSegura123",
        minLength = "8",
        maxLength = "100"
    )
    private String password;

    @NotNull(message = "El rol es obligatorio")
    @Schema(
        description = "Rol del usuario (ROLE_USER, ROLE_MODERATOR, ROLE_ADMIN)",
        example = "ROLE_USER"
    )
    private String role;
}