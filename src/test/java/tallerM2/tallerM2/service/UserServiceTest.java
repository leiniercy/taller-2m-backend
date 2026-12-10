package tallerM2.tallerM2.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import tallerM2.tallerM2.dto.user.UserCreateRequest;
import tallerM2.tallerM2.dto.user.UserResponse;
import tallerM2.tallerM2.dto.user.UserUpdateRequest;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.mapper.UserMapper;
import tallerM2.tallerM2.model.ERole;
import tallerM2.tallerM2.model.Role;
import tallerM2.tallerM2.model.User;
import tallerM2.tallerM2.repository.UserRepository;
import tallerM2.tallerM2.services.servicesImpl.UserService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para UserService usando Mockito.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        Role roleUser = new Role();
        roleUser.setId(1L);
        roleUser.setName(ERole.ROLE_USER);

        Set<Role> roles = new HashSet<>();
        roles.add(roleUser);

        user = User.builder()
                .id(1L)
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .password("password123")
                .roles(roles)
                .build();

        userResponse = UserResponse.builder()
                .id(1L)
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .roles(Set.of("ROLE_USER"))
                .build();
    }

    @Test
    void shouldFindUserById() throws ValueNotFound, BadRequest {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(userResponse);

        // When
        UserResponse result = userService.findById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("johndoe");
        verify(userRepository).findById(1L);
        verify(userMapper).toResponse(user);
    }

    @Test
    void shouldThrowValueNotFoundWhenUserNotExist() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.findById(1L))
                .isInstanceOf(ValueNotFound.class)
                .hasMessage("User not found with id: 1");
    }

    @Test
    void shouldFindAllUsers() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<User> users = new ArrayList<>();
        users.add(user);
        Page<User> page = new PageImpl<>(users, pageable, 1);

        when(userRepository.findAllOrderByIdAsc(pageable)).thenReturn(page);
        when(userMapper.toResponse(user)).thenReturn(userResponse);

        // When
        Page<UserResponse> result = userService.findAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(userRepository).findAllOrderByIdAsc(pageable);
    }

    @Test
    void shouldFindAllUsersOrdered() {
        // Given
        when(userRepository.findAllByOrderByIdAsc()).thenReturn(new ArrayList<>(List.of(user)));
        when(userMapper.toResponse(user)).thenReturn(userResponse);

        // When
        List<UserResponse> result = userService.findAllByOrderByIdAsc();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsername()).isEqualTo("johndoe");
        verify(userRepository).findAllByOrderByIdAsc();
    }

    @Test
    void shouldFindByUsername() throws ValueNotFound {
        // Given
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(userResponse);

        // When
        UserResponse result = userService.findByUsername("johndoe");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("johndoe");
        verify(userRepository).findByUsername("johndoe");
    }

    @Test
    void shouldThrowValueNotFoundWhenUserNotExistByUsername() {
        // Given
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.findByUsername("unknown"))
                .isInstanceOf(ValueNotFound.class)
                .hasMessage("User not found with username: unknown");
    }

    @Test
    void shouldCreateUser() throws Conflict, BadRequest {
        // Given
        UserCreateRequest request = UserCreateRequest.builder()
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .password("password123")
                .role("ROLE_USER")
                .build();

        when(userRepository.existsByUsername("johndoe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(userMapper.toEntity(request)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(userResponse);

        // When
        UserResponse result = userService.save(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("johndoe");
        verify(userRepository).existsByUsername("johndoe");
        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowConflictWhenUsernameExists() throws Conflict, BadRequest {
        // Given
        UserCreateRequest request = UserCreateRequest.builder()
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .password("password123")
                .role("ROLE_USER")
                .build();

        when(userRepository.existsByUsername("johndoe")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.save(request))
                .isInstanceOf(Conflict.class)
                .hasMessage("Username already exists");
    }

    @Test
    void shouldThrowConflictWhenEmailExists() throws Conflict, BadRequest {
        // Given
        UserCreateRequest request = UserCreateRequest.builder()
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .password("password123")
                .role("ROLE_USER")
                .build();

        when(userRepository.existsByUsername("johndoe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.save(request))
                .isInstanceOf(Conflict.class)
                .hasMessage("Email already exists");
    }

    @Test
    void shouldUpdateUser() throws ValueNotFound, BadRequest {
        // Given
        Long id = 1L;
        UserUpdateRequest request = UserUpdateRequest.builder()
                .username("johndoe_updated")
                .email("john.updated@example.com")
                .taller("Taller 3M")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(userResponse);

        // When
        UserResponse result = userService.update(id, request);

        // Then
        assertThat(result).isNotNull();
        verify(userRepository).findById(id);
        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowValueNotFoundWhenUpdatingNonExistentUser() throws BadRequest {
        // Given
        Long id = 999L;
        UserUpdateRequest request = UserUpdateRequest.builder()
                .username("johndoe_updated")
                .email("john.updated@example.com")
                .taller("Taller 3M")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.update(id, request))
                .isInstanceOf(ValueNotFound.class)
                .hasMessage("User not found with id: " + id);
    }

    @Test
    void shouldDeleteUser() throws ValueNotFound, BadRequest {
        // Given
        Long id = 1L;
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(userResponse);

        // When
        UserResponse result = userService.deleteById(id);

        // Then
        assertThat(result).isNotNull();
        verify(userRepository).findById(id);
        verify(userRepository).deleteById(id);
    }

    @Test
    void shouldThrowValueNotFoundWhenDeletingNonExistentUser() throws BadRequest {
        // Given
        Long id = 999L;
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.deleteById(id))
                .isInstanceOf(ValueNotFound.class)
                .hasMessage("User not found with id: " + id);
    }
}