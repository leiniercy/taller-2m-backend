package tallerM2.tallerM2.dto.movile;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * DTO de respuesta paginada para Movile.
 */
@Data
@Builder
public class MovilePageResponse {
    private List<MovileResponse> content;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean last;
}