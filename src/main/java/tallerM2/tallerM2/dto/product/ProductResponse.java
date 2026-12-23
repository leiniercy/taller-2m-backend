package tallerM2.tallerM2.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tallerM2.tallerM2.model.File;
import tallerM2.tallerM2.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * Response de producto. Controla el contrato de la API (CA3.1).
 * No expone la entidad directamente para no filtrar relaciones internas.
 */
@Data
@Schema(description = "Producto expuesto por la API")
public class ProductResponse {

    @Schema(description = "ID del producto", example = "1")
    private Long id;

    @Schema(description = "Nombre del producto", example = "Samsung Galaxy")
    private String name;

    @Schema(description = "Precio del producto", example = "100")
    private Integer price;

    @Schema(description = "Cantidad disponible", example = "10")
    private Integer cant;

    @Schema(description = "Nombre del taller", example = "Taller 2M")
    private String taller;

    @Schema(description = "Imágenes asociadas")
    private List<ProductFileResponse> files = new ArrayList<>();

    public ProductResponse() {
    }

    public ProductResponse(Long id, String name, Integer price, Integer cant, String taller, List<ProductFileResponse> files) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.cant = cant;
        this.taller = taller;
        this.files = files;
    }

    public static ProductResponse fromEntity(Product product) {
        List<ProductFileResponse> fileResponses = product.getFiles().stream()
                .map(f -> ProductFileResponse.from(f, "http://localhost:8080/api/v1/product/image/"))
                .toList();
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getCant(), product.getTaller(), fileResponses);
    }

    public Product toEntity() {
        Product product = new Product();
        product.setId(this.id);
        product.setName(this.name);
        product.setPrice(this.price);
        product.setCant(this.cant);
        product.setTaller(this.taller);
        // Files are handled separately in service layer
        return product;
    }

    @Data
    @Schema(description = "Imagen de producto")
    public static class ProductFileResponse {

        @Schema(description = "ID del archivo", example = "1")
        private Long id;

        @Schema(description = "Nombre del archivo", example = "foto.png")
        private String name;

        @Schema(description = "URL del archivo", example = "http://localhost:8080/api/v1/product/image/foto.png")
        private String url;

        public ProductFileResponse() {
        }

        public ProductFileResponse(Long id, String name, String url) {
            this.id = id;
            this.name = name;
            this.url = url;
        }

        public static ProductFileResponse from(File file, String baseImageUrl) {
            if (file == null) {
                return null;
            }
            return new ProductFileResponse(file.getId(), file.getName(), baseImageUrl + file.getName());
        }
    }
}
