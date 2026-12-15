package tallerM2.tallerM2.dto.reloj;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * DTO de respuesta paginada para Reloj.
 */
@Data
@Builder
public class RelojPageResponse {
    private List<RelojResponse> content;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean last;
}