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
import tallerM2.tallerM2.dto.reloj.RelojCreateRequest;
import tallerM2.tallerM2.dto.reloj.RelojPageResponse;
import tallerM2.tallerM2.dto.reloj.RelojResponse;
import tallerM2.tallerM2.dto.reloj.RelojUpdateRequest;
import tallerM2.tallerM2.exceptions.ErrorResponse;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.model.Reloj;
import tallerM2.tallerM2.mapper.RelojMapper;
import tallerM2.tallerM2.services.IRelojService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/reloj")
@CrossOrigin("*")
@Tag(name = "reloj", description = "The reloj API")
@RequiredArgsConstructor
public class RelojController {

    private final IRelojService relojService;
    private final RelojMapper relojMapper;

    @Operation(summary = "Find all relojes", description = "Find all relojes with pagination", tags = "reloj")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = RelojPageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(produces = "application/json")
    public ResponseEntity<RelojPageResponse> findAll(Pageable pageable) {
        Page<Reloj> relojes = relojService.findAll(pageable);
        return ResponseEntity.ok(relojMapper.toResponse(relojes));
    }

    @Operation(summary = "Find reloj by ID", description = "Search reloj by the id", tags = "reloj")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = RelojResponse.class))),
            @ApiResponse(responseCode = "404", description = "Reloj not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(value = "/{id}", produces = "application/json")
    public ResponseEntity<RelojResponse> findById(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(relojMapper.toResponse(relojService.findById(id)));
    }

    @Operation(summary = "Create new reloj", description = "Create a new reloj", tags = "reloj")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = RelojResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "This Reloj already exists", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping(path = {"/save"}, produces = "application/json")
    public ResponseEntity<RelojResponse> save(@Valid @RequestBody RelojCreateRequest request) {
        return ResponseEntity.ok(relojMapper.toResponse(relojService.save(relojMapper.toEntity(request))));
    }

    @Operation(summary = "Update reloj info", description = "Update reloj info", tags = "reloj")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = RelojResponse.class))),
            @ApiResponse(responseCode = "404", description = "Reloj not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @PutMapping(path = {"/update/{id}"}, produces = "application/json")
    public ResponseEntity<RelojResponse> update(@Valid @RequestBody RelojUpdateRequest request, @PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(relojMapper.toResponse(relojService.update(relojMapper.toEntity(request), id)));
    }

    @Operation(summary = "Delete a reloj by id", description = "Delete a reloj", tags = "reloj")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = RelojResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Reloj not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping(value = "/delete/{id}", produces = "application/json")
    public ResponseEntity<RelojResponse> delete(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(relojMapper.toResponse(relojService.deleteById(id)));
    }

    @Operation(summary = "Delete relojes", description = "Delete list of relojes", tags = "reloj")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = RelojResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Reloj not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping(value = "/deleteAll", produces = "application/json")
    public ResponseEntity<List<RelojResponse>> deleteAll(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BadRequest("IDs list cannot be null or empty");
        }
        List<Reloj> deletedRelojes = relojService.deleteAllById(ids);
        return ResponseEntity.ok(relojMapper.toResponseList(deletedRelojes));
    }
}
