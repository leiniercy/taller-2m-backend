package tallerM2.tallerM2.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tallerM2.tallerM2.dto.user.UserCreateRequest;
import tallerM2.tallerM2.dto.user.UserResponse;
import tallerM2.tallerM2.dto.user.UserUpdateRequest;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.model.User;

import java.util.List;

/**
 * Interface del servicio para User.
 */
public interface IUserService {

    UserResponse findById(Long id) throws ValueNotFound, BadRequest;

    Page<UserResponse> findAll(Pageable pageable);

    List<UserResponse> findAllByOrderByIdAsc();

    UserResponse findByUsername(String username) throws ValueNotFound, BadRequest;

    UserResponse findByEmail(String email) throws ValueNotFound, BadRequest;

    UserResponse save(UserCreateRequest request) throws Conflict, BadRequest;

    UserResponse update(Long id, UserUpdateRequest request) throws ValueNotFound, BadRequest;

    UserResponse deleteById(Long id) throws ValueNotFound, BadRequest;

    List<UserResponse> deleteAll(List<Long> ids) throws ValueNotFound, BadRequest;

    long count();
}