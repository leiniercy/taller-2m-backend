package tallerM2.tallerM2.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import tallerM2.tallerM2.dto.user.UserCreateRequest;
import tallerM2.tallerM2.dto.user.UserResponse;
import tallerM2.tallerM2.dto.user.UserUpdateRequest;
import tallerM2.tallerM2.model.User;

/**
 * Mapper MapStruct para la entidad User.
 * Convierte entre Entity y DTOs.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    /**
     * Convierte de User (entity) a UserResponse (DTO de salida)
     */
    @Mapping(target = "roles", expression = "java(user.getRoles().stream().map(r -> r.getName().toString()).collect(java.util.stream.Collectors.toSet()))")
    UserResponse toResponse(User user);

    /**
     * Convierte de UserCreateRequest a User (entity)
     */
    User toEntity(UserCreateRequest request);

    /**
     * Convierte de UserUpdateRequest a User (entity)
     */
    User toEntity(UserUpdateRequest request);

    /**
     * Actualiza parcialmente un User existente con los datos del DTO de actualización.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    void updateEntityFromRequest(UserUpdateRequest request, @MappingTarget User user);
}