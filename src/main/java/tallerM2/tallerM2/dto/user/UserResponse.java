package tallerM2.tallerM2.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.Set;

/**
 * DTO de respuesta para usuario.
 * Controla la información expuesta en la API pública.
 */
@Data
@Builder
@Schema(description = "Respuesta del endpoint de usuario")
public class UserResponse {

    @Schema(
        description = "ID único del usuario",
        example = "1"
    )
    private Long id;

    @Schema(
        description = "Nombre de usuario",
        example = "johndoe"
    )
    private String username;

    @Schema(
        description = "Correo electrónico del usuario",
        example = "john@example.com"
    )
    private String email;

    @Schema(
        description = "Nombre del taller al que pertenece",
        example = "Taller 2M"
    )
    private String taller;

    @Schema(
        description = "Roles asignados al usuario",
        example = "[\"ROLE_USER\"]"
    )
    private Set<String> roles;
}