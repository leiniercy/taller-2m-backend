package tallerM2.tallerM2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tallerM2.tallerM2.dto.customer.CustomerCreateRequest;
import tallerM2.tallerM2.dto.customer.CustomerPageResponse;
import tallerM2.tallerM2.dto.customer.CustomerResponse;
import tallerM2.tallerM2.dto.customer.CustomerUpdateRequest;
import tallerM2.tallerM2.exceptions.ErrorResponse;
import tallerM2.tallerM2.services.ICustomerService;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

/**
 * Controlador REST para la entidad Customer.
 * Exponen los endpoints de la API usando DTOs para el contrato público.
 */
@RestController
@RequestMapping(value = "/api/v1/customer")
@CrossOrigin("*")
@Tag(name = "customer", description = "Customer API endpoints")
@Validated
public class CustomerController {

    @Autowired
    private ICustomerService customerService;

    @Operation(summary = "Find all customers (paginated)", description = "Find all customers with pagination support", tags = "customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(schema = @Schema(implementation = CustomerPageResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    @GetMapping(path = {"/all"})
    public ResponseEntity<CustomerPageResponse> all(
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CustomerResponse> customers = customerService.findAll(pageable);

        CustomerPageResponse response = CustomerPageResponse.builder()
                .content(customers.getContent())
                .page(customers.getNumber())
                .size(customers.getSize())
                .totalElements(customers.getTotalElements())
                .totalPages(customers.getTotalPages())
                .first(customers.isFirst())
                .last(customers.isLast())
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Find all customers ordered by id", description = "Find all customers ordered by id", tags = "customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CustomerResponse.class)))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    @GetMapping(path = {"/all-sorted"})
    public ResponseEntity<List<CustomerResponse>> allSortedById() {
        return ResponseEntity.ok(customerService.findAllByOrderByIdAsc());
    }

    @Operation(summary = "Find a customer by ID", description = "Search customer by the id", tags = "customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successful operation", content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "404", description = "Customer not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CustomerResponse> byId(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    @Operation(summary = "Create new customer", description = "Create a new customer", tags = "customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "This customer already exists", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    @PostMapping(path = {"/save"}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CustomerResponse> save(@Validated @RequestBody CustomerCreateRequest customer) {
        return ResponseEntity.ok(customerService.save(customer));
    }

    @Operation(summary = "Update customer", description = "Update customer info", tags = "customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "404", description = "Customer not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(path = {"/update/{id}"}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CustomerResponse> update(@Validated @RequestBody CustomerUpdateRequest customerRequest,
            @PathVariable Long id) {
        return ResponseEntity.ok(customerService.update(id, customerRequest));
    }

    @Operation(summary = "Delete a customer by id", description = "Delete a customer", tags = "customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Customer not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CustomerResponse> delete(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.deleteById(id));
    }

    @Operation(summary = "Delete customers", description = "Delete list of customers", tags = "customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Customer not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping(value = "/deleteAll", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CustomerResponse>> deleteAll(@RequestBody List<Long> ids) {
        return ResponseEntity.ok(customerService.deleteAll(ids));
    }
}