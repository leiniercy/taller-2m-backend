package tallerM2.tallerM2.services.servicesImpl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
import tallerM2.tallerM2.repository.RoleRepository;
import tallerM2.tallerM2.repository.UserRepository;
import tallerM2.tallerM2.services.IUserService;

/**
 * Servicio de negocio para User.
 */
@Service
public class UserService implements IUserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserMapper userMapper;

    @Override
    public UserResponse findById(Long id) throws ValueNotFound, BadRequest {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ValueNotFound("User not found with id: " + id));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> findAll(Pageable pageable) {
        Page<User> users = userRepository.findAllOrderByIdAsc(pageable);
        return users.map(userMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> findAllByOrderByIdAsc() {
        return userRepository.findAllByOrderByIdAsc().stream()
                .map(userMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findByUsername(String username) throws ValueNotFound, BadRequest {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ValueNotFound("User not found with username: " + username));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) throws ValueNotFound, BadRequest {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ValueNotFound("User not found with email: " + email));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse save(UserCreateRequest request) throws Conflict, BadRequest {
        // Verificar si el usuario ya existe
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new Conflict("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new Conflict("Email already exists");
        }

        // Convertir a entidad
        User user = userMapper.toEntity(request);

        // Asignar rol
        Role role = findRoleByName(request.getRole());
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        // Encriptar contraseña
        user.setPassword(encryptPassword(user.getPassword()));

        // Guardar
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request)
            throws ValueNotFound, BadRequest {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ValueNotFound("User not found with id: " + id));

        userMapper.updateEntityFromRequest(request, existingUser);

        // Mantener la contraseña original
        // Note: En una implementación real, se debería permitir cambiar contraseña

        // Guardar
        User updatedUser = userRepository.save(existingUser);
        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional
    public UserResponse deleteById(Long id) throws ValueNotFound, BadRequest {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ValueNotFound("User not found with id: " + id));
        userRepository.deleteById(id);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public List<UserResponse> deleteAll(List<Long> ids) throws ValueNotFound, BadRequest {
        if (ids == null || ids.isEmpty()) {
            throw new BadRequest("User IDs list cannot be null or empty");
        }

        List<User> users = new ArrayList<>();
        for (Long id : ids) {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new ValueNotFound("User not found with id: " + id));
            users.add(user);
        }

        userRepository.deleteAll(users);
        return users.stream()
                .map(userMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public long count() {
        return userRepository.count();
    }

    /**
     * Busca un rol por su nombre
     */
    private Role findRoleByName(String roleName) {
        Role role;
        try {
            role = roleRepository.findByName(ERole.valueOf(roleName)).orElse(null);
        } catch (IllegalArgumentException e) {
            role = roleRepository.findByName(ERole.ROLE_USER).orElse(null);
        }
        return role;
    }

    /**
     * Encripta la contraseña (placeholder - en producción usar BCrypt)
     */
    private String encryptPassword(String password) {
        // TODO: Implementar BCrypt en producción
        // return BCryptPasswordEncoder().encode(password);
        return password; // Placeholder para tests
    }
}