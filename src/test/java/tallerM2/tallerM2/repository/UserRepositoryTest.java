package tallerM2.tallerM2.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import tallerM2.tallerM2.model.Role;
import tallerM2.tallerM2.model.ERole;
import tallerM2.tallerM2.model.User;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de integración para UserRepository con H2.
 */
@ExtendWith(SpringExtension.class)
@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveUser() {
        // Given
        Role role = new Role();
        role.setName(ERole.ROLE_USER);

        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = User.builder()
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .password("password123")
                .roles(roles)
                .build();

        // When
        User savedUser = userRepository.save(user);

        // Then
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("johndoe");
        assertThat(savedUser.getEmail()).isEqualTo("john@example.com");
    }

    @Test
    void shouldFindByUsername() {
        // Given
        Role role = new Role();
        role.setName(ERole.ROLE_USER);

        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = User.builder()
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .password("password123")
                .roles(roles)
                .build();
        userRepository.save(user);

        // When
        User found = userRepository.findByUsername("johndoe").orElse(null);

        // Then
        assertThat(found).isNotNull();
        assertThat(found.getUsername()).isEqualTo("johndoe");
    }

    @Test
    void shouldFindByEmail() {
        // Given
        Role role = new Role();
        role.setName(ERole.ROLE_USER);

        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = User.builder()
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .password("password123")
                .roles(roles)
                .build();
        userRepository.save(user);

        // When
        User found = userRepository.findByEmail("john@example.com").orElse(null);

        // Then
        assertThat(found).isNotNull();
        assertThat(found.getEmail()).isEqualTo("john@example.com");
    }

    @Test
    void shouldCheckExistsByUsername() {
        // Given
        Role role = new Role();
        role.setName(ERole.ROLE_USER);

        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = User.builder()
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .password("password123")
                .roles(roles)
                .build();
        userRepository.save(user);

        // When
        Boolean exists = userRepository.existsByUsername("johndoe");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void shouldCheckExistsByEmail() {
        // Given
        Role role = new Role();
        role.setName(ERole.ROLE_USER);

        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = User.builder()
                .username("johndoe")
                .email("john@example.com")
                .taller("Taller 2M")
                .password("password123")
                .roles(roles)
                .build();
        userRepository.save(user);

        // When
        Boolean exists = userRepository.existsByEmail("john@example.com");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void shouldPaginateUsers() {
        // Given
        Role role = new Role();
        role.setName(ERole.ROLE_USER);

        for (int i = 1; i <= 25; i++) {
            Set<Role> roles = new HashSet<>();
            roles.add(role);

            User user = User.builder()
                    .username("user" + i)
                    .email("user" + i + "@example.com")
                    .taller("Taller 2M")
                    .password("password123")
                    .roles(roles)
                    .build();
            userRepository.save(user);
        }

        // When
        Page<User> page = userRepository.findAllOrderByIdAsc(PageRequest.of(0, 10));

        // Then
        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
    }
}