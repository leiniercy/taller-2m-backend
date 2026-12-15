package tallerM2.tallerM2.dto.charger;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * DTO de respuesta paginada para Charger.
 */
@Data
@Builder
public class ChargerPageResponse {
    private List<ChargerResponse> content;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean last;
}