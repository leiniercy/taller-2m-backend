package tallerM2.tallerM2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tallerM2.tallerM2.exceptions.ErrorObject;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.model.Sell;
import tallerM2.tallerM2.services.servicesImpl.SellService;
import tallerM2.tallerM2.utils.PdfReports;
import tallerM2.tallerM2.utils.dto.SellMonthRequest;
import tallerM2.tallerM2.utils.dto.SellRequest;

import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping(value = "/api/v1/sell")
@CrossOrigin("*")
@Tag(name = "sell", description = "The movile API")
public class SellController {

    @Autowired
    SellService service;

    @Operation(summary = "Find all sales", description = "Find all sales", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Sell.class)))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(path = {"/all"}, produces = "application/json")
    ResponseEntity<?> all() {
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(summary = "Find all sales order by id", description = "Find all sales order by id", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Sell.class)))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(path = {"/all-sorted"}, produces = "application/json")
    ResponseEntity<?> allOrderById() {
        return ResponseEntity.ok(service.findAllOrderByIdAsc());
    }

    @Operation(summary = "Find all sales by date", description = "Find all sales by date order by id", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Sell.class)))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @GetMapping(path = {"/all/date/{sellDate}/{taller}"}, produces = "application/json")
    ResponseEntity<?> allByDate(
            @PathVariable(value = "sellDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sellDate,
            @PathVariable(value = "taller") String taller
    ) throws BadRequest {
        try {
            List<Sell> ventas = service.findAllByDate(sellDate, taller);
            return ResponseEntity.ok(ventas);
        } catch (Exception ex) {
            throw new BadRequest("Bad request");
        }
    }

    @Operation(summary = "Find all sales by week", description = "Find all sales by week", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Sell.class)))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @GetMapping(path = {"/all/date/week/{taller}"}, produces = "application/json")
    ResponseEntity<?> allByWeek(@PathVariable(value = "taller") String taller) throws BadRequest {
        try {
            return ResponseEntity.ok(service.getSalesByCurrentWeek(taller));
        } catch (Exception ex) {
            throw new BadRequest("Bad request");
        }
    }

    @Operation(summary = "Find all sales by month", description = "Find all sales by month", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Sell.class)))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @GetMapping(path = {"/all/date/month/{taller}"}, produces = "application/json")
    ResponseEntity<?> allByMonth(@PathVariable(value = "taller") String taller) throws BadRequest {
        try {
            List<Long> list = new LinkedList<>();
            for (int i = 0; i < 12; i++) {
                list.add(service.countSellByMonth(i + 1, taller));
            }
            return ResponseEntity.ok(list);
        } catch (Exception ex) {
            throw new BadRequest("Bad request");
        }
    }

    @Operation(summary = "Find all sales by month and product", description = "Find all sales by month and product", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Sell.class)))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('MODERATOR')")
    @GetMapping(path = {"/all/date/month/product/{taller}"}, produces = "application/json")
    ResponseEntity<?> allByMonthAndProduct(@PathVariable(value = "taller") String taller) throws BadRequest {
        try {
            SellMonthRequest sellMonthRequest = new SellMonthRequest();
            List<Long> accesorios = new LinkedList<>();
            for (int i = 0; i < 12; i++) {
                accesorios.add(service.countSellByMonthAndAccesorio(i + 1, taller));
            }
            sellMonthRequest.setAccesorios(accesorios);
            List<Long> charges = new LinkedList<>();
            for (int i = 0; i < 12; i++) {
                charges.add(service.countSellByMonthAndCharger(i + 1, taller));
            }
            sellMonthRequest.setChargers(charges);
            List<Long> moviles = new LinkedList<>();
            for (int i = 0; i < 12; i++) {
                moviles.add(service.countSellByMonthAndMovile(i + 1, taller));
            }
            sellMonthRequest.setMoviles(moviles);
            List<Long> relojes = new LinkedList<>();
            for (int i = 0; i < 12; i++) {
                relojes.add(service.countSellByMonthAndReloj(i + 1, taller));
            }
            sellMonthRequest.setRelojes(relojes);
            return ResponseEntity.ok(sellMonthRequest);
        } catch (Exception ex) {
            throw new BadRequest("Bad request: " + ex.getMessage());
        }
    }

    @Operation(summary = "Get daily report", description = "Get daily report", tags = "sell")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @PostMapping(value = "/pdf/diario/{taller}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<?> generarPDFReporteDiario(
            HttpServletResponse response,
            @PathVariable(value = "taller") String taller,
            @RequestBody List<Sell> sales
    ) throws IOException {
        byte[] pdf = PdfReports.dailyReport(taller, sales);
        response.setHeader("Content-Disposition", "attachment; filename=reporte.pdf");
        response.setContentType("application/pdf");
        response.setContentLength(pdf.length);
        return ResponseEntity.ok(pdf);
    }

    @Operation(summary = "Return info of sale", description = "Return info of sale", tags = "sell")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @PostMapping(value = "/pdf/venta/{taller}/{name}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<?> generarPDfVenta(
            HttpServletResponse response,
            @PathVariable(value = "taller") String taller,
            @PathVariable(value = "name") String name,
            @RequestBody List<Sell> sales
    ) throws IOException {
        byte[] pdf = PdfReports.saleReceipt(taller, name, sales);
        response.setHeader("Content-Disposition", "attachment; filename=venta.pdf");
        response.setContentType("application/pdf");
        response.setContentLength(pdf.length);
        return ResponseEntity.ok(pdf);
    }

    @Operation(summary = "Find a sell by ID", description = "Search sell by the id", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = Sell.class))),
            @ApiResponse(responseCode = "404", description = "Sell not found", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @GetMapping(value = "/get/{id}", produces = "application/json")
    public ResponseEntity<?> byId(@PathVariable(value = "id") Long id) throws ValueNotFound, BadRequest {
        try {
            return ResponseEntity.ok(service.findById(id));
        } catch (ValueNotFound vn) {
            throw new ValueNotFound(vn.getMessage());
        } catch (BadRequest br) {
            throw new BadRequest("Bad request");
        }
    }

    @Operation(summary = "Create new sell", description = "Create a new sell", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = Sell.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "409", description = "This sell already exists", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @PostMapping(path = {"/save"}, consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> save(@RequestBody SellRequest sellRequest) throws Conflict, BadRequest {
        try {
            return ResponseEntity.ok(service.save(sellRequest));
        } catch (Conflict conflict) {
            throw new Conflict(conflict.getMessage());
        } catch (BadRequest badRequest) {
            throw new BadRequest("Bad request");
        }
    }

    @Operation(summary = "Delete a sale by id", description = "Delete a sale", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = Sell.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "404", description = "Sell not found", content = @Content(schema = @Schema(implementation = ErrorObject.class)))
    })
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR')")
    @DeleteMapping(value = "/delete/{id}", produces = "application/json")
    public ResponseEntity<?> delete(@PathVariable(value = "id") Long id) throws ValueNotFound, BadRequest {
        try {
            return ResponseEntity.ok(service.deleteById(id));
        } catch (ValueNotFound vn) {
            throw new ValueNotFound(vn.getMessage());
        } catch (BadRequest br) {
            throw new BadRequest("Bad request");
        }
    }

    @Operation(summary = "Delete sales", description = "Delete list of sales", tags = "sell")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = Sell.class))),
            @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema(implementation = ErrorObject.class))),
            @ApiResponse(responseCode = "404", description = "Sell not found", content = @Content(schema = @Schema(implementation = ErrorObject.class))
            )}
    )
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping(value = "/deleteAll", produces = "application/json")
    public ResponseEntity<?> deleteAll(@RequestBody List<Sell> sales) throws ValueNotFound, BadRequest {
        try {
            return ResponseEntity.ok(service.deleteAll(sales));
        } catch (ValueNotFound vn) {
            throw new ValueNotFound("Sell not found");
        } catch (BadRequest br) {
            throw new BadRequest("Bad request");
        }
    }

}
