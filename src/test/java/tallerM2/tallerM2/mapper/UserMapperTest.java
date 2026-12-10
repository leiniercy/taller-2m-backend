package tallerM2.tallerM2.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.junit.jupiter.MockitoExtension;
import tallerM2.tallerM2.dto.user.UserCreateRequest;
import tallerM2.tallerM2.dto.user.UserResponse;
import tallerM2.tallerM2.dto.user.UserUpdateRequest;
import tallerM2.tallerM2.model.Role;
import tallerM2.tallerM2.model.User;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitarios para UserMapper.
 */
@ExtendWith(MockitoExtension.class)
class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    void shouldMapUserToResponse() {
        // Given
        Role roleUser = new Role();
        roleUser.setId(1L);
        roleUser.setName(tallerM2.tallerM2.model.ERole.ROLE_USER);

        Set<Role> roles = new HashSet<>();
        roles.add(roleUser);

        User user = User.builder()
                .id(1L)
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .roles(roles)
                .build();

        // When
        UserResponse response = mapper.toResponse(user);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUsername()).isEqualTo("johndoe");
        assertThat(response.getEmail()).isEqualTo("john@example.com");
        assertThat(response.getTaller()).isEqualTo("Taller 2M");
        assertThat(response.getRoles()).contains("ROLE_USER");
    }

    @Test
    void shouldMapCreateRequestToUser() {
        // Given
        UserCreateRequest request = UserCreateRequest.builder()
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .password("password123")
                .role("ROLE_USER")
                .build();

        // When
        User user = mapper.toEntity(request);

        // Then
        assertThat(user).isNotNull();
        assertThat(user.getUsername()).isEqualTo("johndoe");
        assertThat(user.getEmail()).isEqualTo("john@example.com");
        assertThat(user.getTaller()).isEqualTo("Taller 2M");
    }

    @Test
    void shouldMapUpdateRequestToUser() {
        // Given
        UserUpdateRequest request = UserUpdateRequest.builder()
                .username("johndoe_updated")
                .email("john.updated@example.com")
                .taller("Taller 3M")
                .build();

        // When
        User user = mapper.toEntity(request);

        // Then
        assertThat(user).isNotNull();
        assertThat(user.getUsername()).isEqualTo("johndoe_updated");
        assertThat(user.getEmail()).isEqualTo("john.updated@example.com");
        assertThat(user.getTaller()).isEqualTo("Taller 3M");
    }

    @Test
    void shouldUpdateUserFromUpdateRequest() {
        // Given
        UserUpdateRequest request = UserUpdateRequest.builder()
                .username("johndoe_updated")
                .email("john.updated@example.com")
                .taller("Taller 3M")
                .build();

        User existingUser = User.builder()
                .id(1L)
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .build();

        // When
        mapper.updateEntityFromRequest(request, existingUser);

        // Then
        assertThat(existingUser.getUsername()).isEqualTo("johndoe_updated");
        assertThat(existingUser.getEmail()).isEqualTo("john.updated@example.com");
        assertThat(existingUser.getTaller()).isEqualTo("Taller 3M");
        assertThat(existingUser.getId()).isEqualTo(1L); // No debería cambiar
    }
}