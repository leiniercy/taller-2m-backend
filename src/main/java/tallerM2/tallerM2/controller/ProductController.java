package tallerM2.tallerM2.controller;

import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tallerM2.tallerM2.dto.product.ProductCreateRequest;
import tallerM2.tallerM2.dto.product.ProductResponse;
import tallerM2.tallerM2.exceptions.ErrorObject;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.services.IProductService;
import tallerM2.tallerM2.utils.MinioAdapter;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;
import java.io.IOException;
import java.util.List;

/**
 * Controller de productos.
 * Criterios de aceptación CA3.1 (DTOs), CA3.2 (validación), CA3.3 (paginación), CA3.4 (error handling).
 */
@RestController
@RequestMapping(value = "/api/v1/product")
@CrossOrigin("*")
@Tag(name = "product", description = "API de productos")
public class ProductController {

    @Autowired
    private IProductService productService;

    @Autowired
    private MinioAdapter minioAdapter;

    @Operation(summary = "Lista todos los productos paginados", description = "Lista todos los productos paginados por taller", tags = "product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(path = {"/all/{taller}"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> all(
            @PathVariable(value = "taller") String taller,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name,asc") String sort
    ) {
        Sort.Direction direction = sort.contains(",desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        String[] sortParams = sort.split(",");
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        Page<ProductResponse> result = productService.findAll(taller, pageable);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Lista productos con cantidad > 0", description = "Lista productos con cantidad > 0 paginados", tags = "product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(path = {"/all/product/cant/{taller}"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> allCantThanCero(
            @PathVariable(value = "taller") String taller,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<ProductResponse> result = productService.findAllCantThanCero(taller, pageable);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Crea un nuevo producto", description = "Crea un nuevo producto con validación Bean Validation", tags = "product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Created", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "409", description = "Product already exists", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping(path = {"/save"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(
            @Valid
            @RequestParam("name") String name,
            @RequestParam("price") @Min(0) @Max(Integer.MAX_VALUE) int price,
            @RequestParam("cant") @Min(0) @Max(Integer.MAX_VALUE) int cant,
            @RequestParam("taller") @Size(min = 1, max = 50) String taller,
            @RequestParam("files") List<MultipartFile> files
    ) throws Conflict, BadRequest, IOException {

        try {
            ProductCreateRequest request = new ProductCreateRequest();
            request.setName(name);
            request.setPrice(price);
            request.setCant(cant);
            request.setTaller(taller);

            ProductResponse result = productService.save(files, request);
            return new ResponseEntity<>(result, HttpStatus.CREATED);
        } catch (Conflict c) {
            throw new Conflict(c.getMessage());
        } catch (BadRequest br) {
            throw new BadRequest(br.getMessage());
        } catch (Exception e) {
            throw new BadRequest("Error processing request: " + e.getMessage());
        }
    }

    @Operation(summary = "Actualiza un producto", description = "Actualiza un producto existente", tags = "product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @PutMapping(path = {"/update/{id}"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(
            @Valid
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam("name") String name,
            @RequestParam("price") @Min(0) @Max(Integer.MAX_VALUE) int price,
            @RequestParam("cant") @Min(0) @Max(Integer.MAX_VALUE) int cant,
            @RequestParam("taller") @Size(min = 1, max = 50) String taller,
            @PathVariable(value = "id") Long id
    ) throws ValueNotFound, BadRequest, IOException {

        try {
            ProductCreateRequest request = new ProductCreateRequest();
            request.setName(name);
            request.setPrice(price);
            request.setCant(cant);
            request.setTaller(taller);

            ProductResponse result = productService.update(files, request, id);
            return ResponseEntity.ok(result);
        } catch (ValueNotFound vn) {
            throw new ValueNotFound(vn.getMessage());
        } catch (BadRequest br) {
            throw new BadRequest(br.getMessage());
        } catch (Exception e) {
            throw new BadRequest("Error processing request: " + e.getMessage());
        }
    }

    @Operation(summary = "Elimina un producto por ID", description = "Elimina un producto", tags = "product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> delete(@PathVariable(value = "id") Long id) throws ValueNotFound, BadRequest {
        try {
            productService.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (ValueNotFound vn) {
            throw new ValueNotFound(vn.getMessage());
        } catch (BadRequest br) {
            throw new BadRequest(br.getMessage());
        } catch (Exception e) {
            throw new BadRequest("Error processing request: " + e.getMessage());
        }
    }

    @Operation(summary = "Elimina una lista de productos", description = "Elimina una lista de productos", tags = "product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping(value = "/deleteAll", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deleteAll(@RequestBody List<ProductResponse> products) throws ValueNotFound, BadRequest {
        try {
            productService.deleteAll(products);
            return ResponseEntity.ok().build();
        } catch (ValueNotFound vn) {
            throw new ValueNotFound(vn.getMessage());
        } catch (BadRequest br) {
            throw new BadRequest(br.getMessage());
        } catch (Exception e) {
            throw new BadRequest("Error processing request: " + e.getMessage());
        }
    }

    @Operation(summary = "Obtiene imagen por nombre", description = "Obtiene imagen del servidor", tags = "product")
    @GetMapping(path = "/image/{name}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<?> obtenerImagen(@PathVariable(value = "name") String name) throws IOException {
        if (name == null || name.isBlank() || name.contains("..") || name.contains("/") || name.contains("\\")) {
            return ResponseEntity.badRequest().body("Nombre de archivo no válido");
        }
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.valueOf("image/png"))
                .body(minioAdapter.getFile(name));
    }
}
