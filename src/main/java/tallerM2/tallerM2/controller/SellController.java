package tallerM2.tallerM2.controller;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tallerM2.tallerM2.dto.sell.SellCreateRequest;
import tallerM2.tallerM2.dto.sell.SellPageResponse;
import tallerM2.tallerM2.dto.sell.SellResponse;
import tallerM2.tallerM2.dto.sell.SellUpdateRequest;
import tallerM2.tallerM2.exceptions.ErrorObject;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.mapper.SellMapper;
import tallerM2.tallerM2.model.Sell;
import tallerM2.tallerM2.services.ISellService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/sell")
@CrossOrigin("*")
@Tag(name = "sell", description = "The sell API")
@RequiredArgsConstructor
@Validated
public class SellController {

    private final ISellService sellService;
    private final SellMapper sellMapper;

    @Operation(summary = "Find all sales", description = "Find all sales with pagination", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = SellPageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(produces = "application/json")
    public ResponseEntity<SellPageResponse> findAll(Pageable pageable) {
        Page<Sell> ventas = sellService.findAll(pageable);
        return ResponseEntity.ok(sellMapper.toResponse(ventas));
    }

    @Operation(summary = "Find all sales order by id", description = "Find all sales order by id", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = SellPageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(path = {"/all-sorted"}, produces = "application/json")
    public ResponseEntity<SellPageResponse> allOrderById(Pageable pageable) {
        Page<Sell> ventas = sellService.findAllOrderByIdAsc(pageable);
        return ResponseEntity.ok(sellMapper.toResponse(ventas));
    }

    @Operation(summary = "Find all sales by date", description = "Find all sales by date", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = SellPageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "404", description = "No sales found for the given criteria", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @GetMapping(path = {"/all/date/{sellDate}/{taller}"}, produces = "application/json")
    public ResponseEntity<SellPageResponse> allByDate(
            @PathVariable(value = "sellDate") LocalDate sellDate,
            @PathVariable(value = "taller") String taller,
            Pageable pageable
    ) {
        Page<Sell> page = sellService.findAllByDate(sellDate, taller, pageable);
        if (page.isEmpty()) {
            return ResponseEntity.not().build();
        }
        return ResponseEntity.ok(sellMapper.toResponse(page));
    }

    @Operation(summary = "Get daily report PDF", description = "Get daily report PDF", tags = "sell")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @PostMapping(value = "/pdf/diario/{taller}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generarPDFReporteDiario(
            @PathVariable(value = "taller") String taller,
            @RequestBody List<SellResponse> sales
    ) throws IOException, DocumentException {

        if (sales == null || sales.isEmpty()) {
            throw new BadRequest("No hay ventas para generar el reporte diario");
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(document, baos);
        document.open();

        Paragraph header = new Paragraph(taller + "\nReporte de diario\n\n", new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 18, com.itextpdf.text.Font.BOLD));
        header.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        document.add(header);
        document.add(reportSaleTable(sales));
        document.close();

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=reporte.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(baos.toByteArray());
    }

    private com.itextpdf.text.pdf.PdfPTable reportSaleTable(List<SellResponse> sales) {
        com.itextpdf.text.pdf.PdfPTable table = new com.itextpdf.text.pdf.PdfPTable(new float[]{2, 2, 1, 1, 2, 1});
        table.setWidthPercentage(100);

        com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Nombre del cliente"));
        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        table.addCell(cell);

        cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Producto"));
        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        table.addCell(cell);

        cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Cantidad"));
        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        table.addCell(cell);

        cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Usuario"));
        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        table.addCell(cell);

        cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Descripción"));
        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        table.addCell(cell);

        cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Precio de venta"));
        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        table.addCell(cell);

        int total = 0;
        for (SellResponse sell : sales) {
            cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(sell.getCustomerName()));
            cell.setPadding(5);
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            table.addCell(cell);

            cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(sell.getProductName()));
            cell.setPadding(5);
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            table.addCell(cell);

            cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(Integer.toString(sell.getCantProduct())));
            cell.setPadding(5);
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            table.addCell(cell);

            cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(sell.getUsername()));
            cell.setPadding(5);
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            table.addCell(cell);

            cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(sell.getDescription()));
            cell.setPadding(5);
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            table.addCell(cell);

            cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(Integer.toString(sell.getSalePrice())));
            cell.setPadding(5);
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            table.addCell(cell);

            total += sell.getSalePrice();
        }

        cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Total", new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.BOLD)));
        cell.setColspan(5);
        cell.setPadding(5);
        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
        table.addCell(cell);

        cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(Integer.toString(total)));
        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        cell.setPadding(5);
        table.addCell(cell);

        return table;
    }

    @Operation(summary = "Get venta PDF", description = "Get venta PDF", tags = "sell")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @PostMapping(value = "/pdf/venta/{taller}/{name}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generarPDfVenta(
            @PathVariable(value = "taller") String taller,
            @PathVariable(value = "name") String name,
            @RequestBody List<SellResponse> sales
    ) throws IOException, DocumentException {

        if (sales == null || sales.isEmpty()) {
            throw new BadRequest("No hay ventas para generar el PDF de la venta");
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        com.itextpdf.text.Rectangle carta = new com.itextpdf.text.Rectangle(612, 792);
        com.itextpdf.text.Document document = new com.itextpdf.text.Document(carta, 72, 72, 72, 72);
        PdfWriter.getInstance(document, baos);
        document.open();
        String tallerName = "";
        if (taller.equals("Taller 2M")) {
            tallerName = "Taller T2";
        } else {
            tallerName = "Taller TM";
        }
        Paragraph header = new Paragraph(tallerName + "\n", new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 16, com.itextpdf.text.Font.BOLD));
        header.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        document.add(header);

        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
        String dateStr = dateFormat.format(new java.util.Date());

        java.text.SimpleDateFormat dateOnlyFormat = new java.text.SimpleDateFormat("dd/MM/yyyy");
        String date = dateOnlyFormat.format(dateFormat.parse(dateStr));

        java.text.SimpleDateFormat timeOnlyFormat = new java.text.SimpleDateFormat("HH:mm");
        String time = timeOnlyFormat.format(dateFormat.parse(dateStr));

        Paragraph customerInfo = new Paragraph("Usuario: " + name + "\nCliente: " + sales.get(0).getCustomerName() + "\nFecha: " + date + "  Hora: " + time + "\n\n", new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12));
        customerInfo.setAlignment(com.itextpdf.text.Element.ALIGN_JUSTIFIED);
        document.add(customerInfo);

        document.add(reporteVenta(sales));

        double total = sales.stream().mapToDouble(SellResponse::getSalePrice).sum();
        Paragraph totalInfo = new Paragraph("\n\nSALDO TOTAL: $" + String.format("%.2f", total), new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.BOLD));
        totalInfo.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
        document.add(totalInfo);

        Paragraph garantia = new Paragraph("Garantía: 7 días \nNota: La garantía no incluye daños causados como: golpes, caídas, que se moje, etc.", new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12));
        garantia.setAlignment(com.itextpdf.text.Element.ALIGN_JUSTIFIED);
        document.add(garantia);

        Paragraph saludo = new Paragraph("\n\nCOPIA DEL CLIENTE\nGracias por su visita", new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10));
        saludo.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        document.add(saludo);

        document.close();

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=venta.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(baos.toByteArray());
    }

    private com.itextpdf.text.pdf.PdfPTable reporteVenta(List<SellResponse> sales) throws com.itextpdf.text.DocumentException {
        com.itextpdf.text.pdf.PdfPTable table = new com.itextpdf.text.pdf.PdfPTable(3);
        table.setWidthPercentage(100);
        table.setWidths(new int[]{2, 1, 1});
        com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Servicio"));
        cell.setPadding(5);
        cell.setBorderColor(com.itextpdf.text.BaseColor.WHITE);
        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_JUSTIFIED);
        table.addCell(cell);

        cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Cantidad"));
        cell.setPadding(5);
        cell.setBorderColor(com.itextpdf.text.BaseColor.WHITE);
        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
        table.addCell(cell);

        cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Precio"));
        cell.setPadding(5);
        cell.setBorderColor(com.itextpdf.text.BaseColor.WHITE);
        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
        table.addCell(cell);

        for (SellResponse sell : sales) {
            cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(String.valueOf(sell.getProductName())));
            cell.setPadding(5);
            cell.setBorderColor(com.itextpdf.text.BaseColor.WHITE);
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_JUSTIFIED);
            table.addCell(cell);

            cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(String.valueOf(sell.getCantProduct())));
            cell.setBorderColor(com.itextpdf.text.BaseColor.WHITE);
            cell.setPadding(5);
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            table.addCell(cell);

            cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(String.valueOf(sell.getSalePrice())));
            cell.setBorderColor(com.itextpdf.text.BaseColor.WHITE);
            cell.setPadding(5);
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            table.addCell(cell);
        }

        return table;
    }

    @Operation(summary = "Find a sell by ID", description = "Search sell by the id", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = SellResponse.class))),
            @ApiResponse(responseCode = "404", description = "Sell not found", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(value = "/get/{id}", produces = "application/json")
    public ResponseEntity<SellResponse> findById(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(sellMapper.toResponse(sellService.findById(id)));
    }

    @Operation(summary = "Create new sell", description = "Create a new sell", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = SellResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "409", description = "This sell already exists", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @PostMapping(path = {"/save"}, consumes = "application/json", produces = "application/json")
    public ResponseEntity<SellResponse> save(@Valid @RequestBody SellCreateRequest sellRequest) {
        return ResponseEntity.ok(sellMapper.toResponse(sellService.save(sellRequest)));
    }

    @Operation(summary = "Delete a sale by id", description = "Delete a sale", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = SellResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "404", description = "Sell not found", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @DeleteMapping(value = "/delete/{id}", produces = "application/json")
    public ResponseEntity<SellResponse> delete(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(sellMapper.toResponse(sellService.deleteById(id)));
    }

    @Operation(summary = "Delete sales", description = "Delete list of sales", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = SellResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "404", description = "Sell not found", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @DeleteMapping(value = "/deleteAll", produces = "application/json")
    public ResponseEntity<List<SellResponse>> deleteAll(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BadRequest("IDs list cannot be null or empty");
        }
        List<Sell> deletedSells = sellService.deleteAllById(ids);
        return ResponseEntity.ok(sellMapper.toResponseList(deletedSells));
    }
}
