/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Tools -> Templates
 * and open the template in the editor.
 */
package tallerM2.tallerM2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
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
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tallerM2.tallerM2.dto.product.ProductCreateRequest;
import tallerM2.tallerM2.dto.product.ProductPageResponse;
import tallerM2.tallerM2.dto.product.ProductResponse;
import tallerM2.tallerM2.dto.product.ProductUpdateRequest;
import tallerM2.tallerM2.exceptions.ErrorResponse;
import tallerM2.tallerM2.services.IProductService;

import java.io.IOException;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;

/**
 * Controlador REST para la entidad Product.
 * Exponen los endpoints de la API usando DTOs para el contrato público.
 */
@RestController
@RequestMapping(value = "/api/v1/product")
@CrossOrigin("*")
@Tag(name = "product", description = "Product API endpoints")
@Validated
public class ProductController {

    @Autowired
    private IProductService productService;

    @Operation(summary = "Find all products (paginated)", description = "Find all products by taller with pagination support", tags = "product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(schema = @Schema(implementation = ProductPageResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(path = {"/all/{taller}"})
    public ResponseEntity<ProductPageResponse> all(
            @Parameter(description = "Taller name to filter products") @PathVariable String taller,
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sorting property (e.g., name, id)") @RequestParam(defaultValue = "id") String sort,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String dir
    ) {
        Sort.Direction direction = dir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));

        Page<ProductResponse> products = productService.findAll(taller, pageable);
        ProductPageResponse response = ProductPageResponse.builder()
                .content(products.getContent())
                .page(products.getNumber())
                .size(products.getSize())
                .totalElements(products.getTotalElements())
                .totalPages(products.getTotalPages())
                .first(products.isFirst())
                .last(products.isLast())
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Find all accessories", description = "Find all accessories (non-charger, non-movile, non-clock products)", tags = "product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductResponse.class)))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(path = {"/all/accesorio/{taller}"})
    public ResponseEntity<ProductPageResponse> allAccesorios(
            @Parameter(description = "Taller name to filter accessories") @PathVariable String taller,
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductResponse> products = productService.findAllAccesorios(taller, pageable);

        ProductPageResponse response = ProductPageResponse.builder()
                .content(products.getContent())
                .page(products.getNumber())
                .size(products.getSize())
                .totalElements(products.getTotalElements())
                .totalPages(products.getTotalPages())
                .first(products.isFirst())
                .last(products.isLast())
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Find products with stock > 0", description = "Find products with quantity greater than 0", tags = "product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductResponse.class)))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(path = {"/all/product/cant/{taller}"})
    public ResponseEntity<ProductPageResponse> allProductsThanCero(
            @Parameter(description = "Taller name to filter products") @PathVariable String taller,
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductResponse> products = productService.findAllCantThanCero(taller, pageable);

        ProductPageResponse response = ProductPageResponse.builder()
                .content(products.getContent())
                .page(products.getNumber())
                .size(products.getSize())
                .totalElements(products.getTotalElements())
                .totalPages(products.getTotalPages())
                .first(products.isFirst())
                .last(products.isLast())
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Count products", description = "Get total stock count of products (excluding chargers, mobiles, clocks)", tags = "product")
    @GetMapping(value = "/getCant/{taller}")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    public ResponseEntity<Long> getCant(@PathVariable String taller) {
        Long count = productService.countByTaller(taller);
        return ResponseEntity.ok(count);
    }

    @Operation(summary = "Find product by ID", description = "Search product by the id", tags = "product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
        @ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(value = "/get/{id}", produces = "application/json")
    public ResponseEntity<ProductResponse> byId(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @Operation(summary = "Create new product", description = "Create a new product", tags = "product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "This product already exists", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping(path = {"/save"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProductResponse> save(
            @Valid @Parameter(description = "Product data") @RequestPart("product") ProductCreateRequest request,
            @Parameter(description = "Product images (optional)") @RequestPart(value = "files", required = false) List<MultipartFile> files
    ) throws IOException {
        ProductResponse response = files != null && !files.isEmpty()
                ? productService.saveWithFiles(files, request)
                : productService.save(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update product", description = "Update product info", tags = "product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
        @ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @PutMapping(path = {"/update/{id}"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProductResponse> update(
            @PathVariable Long id,
            @Valid @Parameter(description = "Product data") @RequestPart("product") ProductUpdateRequest request,
            @Parameter(description = "Product images (optional)") @RequestPart(value = "files", required = false) List<MultipartFile> files
    ) throws IOException {
        return ResponseEntity.ok(files != null && !files.isEmpty()
                ? productService.updateWithFiles(id, files, request)
                : productService.update(id, request));
    }

    @Operation(summary = "Delete a product by id", description = "Delete a product", tags = "product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProductResponse> delete(@PathVariable Long id) {
        return ResponseEntity.ok(productService.deleteById(id));
    }

    @Operation(summary = "Delete products", description = "Delete list of products", tags = "product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping(value = "/deleteAll", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ProductResponse>> deleteAll(@RequestBody List<Long> ids) {
        return ResponseEntity.ok(productService.deleteAll(ids));
    }

    @Operation(summary = "Get image by name", description = "Get image by name from the server", tags = "product")
    @GetMapping(path = "/image/{name}", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> obtenerImagen(@PathVariable String name) throws IOException {
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.IMAGE_PNG)
                .body(null);
    }
}