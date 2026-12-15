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
import tallerM2.tallerM2.dto.charger.ChargerCreateRequest;
import tallerM2.tallerM2.dto.charger.ChargerPageResponse;
import tallerM2.tallerM2.dto.charger.ChargerResponse;
import tallerM2.tallerM2.dto.charger.ChargerUpdateRequest;
import tallerM2.tallerM2.mapper.ChargerMapper;
import tallerM2.tallerM2.services.IChargerService;

@RestController
@RequestMapping(value = "/api/v1/charger")
@CrossOrigin("*")
@Tag(name = "charger", description = "The charger API")
@RequiredArgsConstructor
@Validated
public class ChargerController {

    private final IChargerService chargerService;
    private final ChargerMapper chargerMapper;

    @Operation(summary = "Find all chargers", description = "Find all charger with pagination", tags = "charger")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = ChargerResponse.class))),
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(produces = "application/json")
    public ResponseEntity<ChargerPageResponse> findAll(Pageable pageable) {
        Page<ChargerResponse> chargers = chargerService.findAll(pageable);
        ChargerPageResponse response = new ChargerPageResponse();
        response.setContent(chargers.getContent());
        response.setTotalPages(chargers.getTotalPages());
        response.setTotalElements(chargers.getTotalElements());
        response.setSize(chargers.getSize());
        response.setNumber(chargers.getNumber());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Find charger by ID", description = "Search charger by the id", tags = "charger")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = ChargerResponse.class))),
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(value = "/{id}", produces = "application/json")
    public ResponseEntity<ChargerResponse> findById(@PathVariable(value = "id") Long id) {
        ChargerResponse response = chargerMapper.toResponse(chargerService.findById(id));
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Create new charger", description = "Create a new charger", tags = "charger")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = ChargerResponse.class))),
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping(path = {"/save"}, produces = "application/json")
    public ResponseEntity<ChargerResponse> save(@Valid @RequestBody ChargerCreateRequest request) {
        ChargerResponse response = chargerMapper.toResponse(chargerService.save(chargerMapper.toEntity(request)));
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update charger info", description = "Update charger info", tags = "charger")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = ChargerResponse.class))),
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @PutMapping(path = {"/update/{id}"}, produces = "application/json")
    public ResponseEntity<ChargerResponse> update(@Valid @RequestBody ChargerUpdateRequest request, @PathVariable(value = "id") Long id) {
        ChargerResponse response = chargerMapper.toResponse(chargerService.update(chargerMapper.toEntity(request), id));
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete a charger by id", description = "Delete a charger", tags = "charger")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "successful deletion"),
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long id) {
        chargerService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete chargers", description = "Delete list of chargers", tags = "charger")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation"),
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping(value = "/deleteAll")
    public ResponseEntity<Void> deleteAll(@RequestBody java.util.List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new RuntimeException("IDs list cannot be null or empty");
        }
        chargerService.deleteAllById(ids);
        return ResponseEntity.ok().build();
    }
}
