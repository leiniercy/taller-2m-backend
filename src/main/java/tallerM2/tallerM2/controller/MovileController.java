package tallerM2.tallerM2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tallerM2.tallerM2.dto.movile.MovileCreateRequest;
import tallerM2.tallerM2.dto.movile.MovilePageResponse;
import tallerM2.tallerM2.dto.movile.MovileResponse;
import tallerM2.tallerM2.dto.movile.MovileUpdateRequest;
import tallerM2.tallerM2.exceptions.ErrorResponse;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.model.Movile;
import tallerM2.tallerM2.mapper.MovileMapper;
import tallerM2.tallerM2.services.IMovileService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/movile")
@CrossOrigin("*")
@Tag(name = "movile", description = "The movile API")
@RequiredArgsConstructor
public class MovileController {

    private final IMovileService movileService;
    private final MovileMapper movileMapper;

    @Operation(summary = "Find all moviles", description = "Find all moviles with pagination", tags = "movile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = MovilePageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(produces = "application/json")
    public ResponseEntity<MovilePageResponse> findAll(Pageable pageable) {
        Page<Movile> moviles = movileService.findAll(pageable);
        return ResponseEntity.ok(movileMapper.toResponse(moviles));
    }

    @Operation(summary = "Find movile by ID", description = "Search movile by the id", tags = "movile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = MovileResponse.class))),
            @ApiResponse(responseCode = "404", description = "movile not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(value = "/{id}", produces = "application/json")
    public ResponseEntity<MovileResponse> findById(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(movileMapper.toResponse(movileService.findById(id)));
    }

    @Operation(summary = "Create new movile", description = "Create a new movile", tags = "movile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = MovileResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "This movile already exists", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping(path = {"/save"}, produces = "application/json")
    public ResponseEntity<MovileResponse> save(@Valid @RequestBody MovileCreateRequest request) {
        return ResponseEntity.ok(movileMapper.toResponse(movileService.save(movileMapper.toEntity(request))));
    }

    @Operation(summary = "Update movile info", description = "Update movile info", tags = "movile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = MovileResponse.class))),
            @ApiResponse(responseCode = "404", description = "movile not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @PutMapping(path = {"/update/{id}"}, produces = "application/json")
    public ResponseEntity<MovileResponse> update(@Valid @RequestBody MovileUpdateRequest request, @PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(movileMapper.toResponse(movileService.update(movileMapper.toEntity(request), id)));
    }

    @Operation(summary = "Delete a movile by id", description = "Delete a movile", tags = "movile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = MovileResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "movile not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping(value = "/delete/{id}", produces = "application/json")
    public ResponseEntity<MovileResponse> delete(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(movileMapper.toResponse(movileService.deleteById(id)));
    }

    @Operation(summary = "Delete moviles", description = "Delete list of moviles", tags = "movile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = MovileResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "movile not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping(value = "/deleteAll", produces = "application/json")
    public ResponseEntity<List<MovileResponse>> deleteAll(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BadRequest("IDs list cannot be null or empty");
        }
        List<Movile> deletedMoviles = movileService.deleteAllById(ids);
        return ResponseEntity.ok(movileMapper.toResponseList(deletedMoviles));
    }
}
