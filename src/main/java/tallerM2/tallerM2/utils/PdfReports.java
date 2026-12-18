package tallerM2.tallerM2.utils;

import org.apache.commons.lang3.builder.CompareToBuilder;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import tallerM2.tallerM2.model.Sell;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * Genera los reportes PDF de ventas (reporte diario y recibo de venta) con PDFBox.
 * Reemplaza a iText 5, cuya licencia AGPL no era compatible con el proyecto (ADR
 * 2026-12-18-sustituir-itextpor-pdfbox).
 */
public final class PdfReports {

    private static final PDFont FONT = PDType1Font.HELVETICA;
    private static final PDFont FONT_BOLD = PDType1Font.HELVETICA_BOLD;
    private static final float MARGIN = 50f;
    private static final float LINE_HEIGHT = 16f;

    private PdfReports() {
    }

    /** Reporte diario de ventas: tabla completa con total por usuario. */
    public static byte[] dailyReport(String taller, List<Sell> sales) throws IOException {
        ordenarVentas(sales);
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.LETTER);
            doc.addPage(page);
            float y = page.getMediaBox().getHeight() - MARGIN;
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                y = drawCentered(cs, taller, FONT_BOLD, 18, page.getMediaBox().getWidth(), y);
                y = drawCentered(cs, "Reporte de diario", FONT_BOLD, 14, page.getMediaBox().getWidth(), y);
                y -= LINE_HEIGHT;

                float[] colWidths = {110, 110, 50, 80, 140, 60};
                String[] headers = {"Nombre del cliente", "Producto", "Cantidad", "Usuario", "Descripción", "Precio de venta"};
                y = drawRow(cs, MARGIN, y, colWidths, headers, FONT_BOLD);

                int total = 0;
                for (Sell sell : sales) {
                    y = drawRow(cs, MARGIN, y, colWidths, new String[]{
                            safe(sell.getCustomer() == null ? null : sell.getCustomer().getCustomerName()),
                            safe(sell.getProduct() == null ? null : sell.getProduct().getName()),
                            String.valueOf(sell.getCantProduct()),
                            safe(sell.getUsername()),
                            safe(sell.getDescription()),
                            String.valueOf(sell.getSalePrice())
                    }, FONT);
                    total += sell.getSalePrice();
                }

                float tableWidth = sum(colWidths);
                String totalLabel = "Total";
                String totalValue = Integer.toString(total);
                float totalX = MARGIN + tableWidth - widthOf(totalValue, FONT, 12) - 4;
                y = drawTextAt(cs, MARGIN + tableWidth - 100, y, totalLabel, FONT_BOLD, 12);
                drawTextAt(cs, totalX, y, totalValue, FONT, 12);
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.save(baos);
            return baos.toByteArray();
        }
    }

    /** Recibo de venta individual con encabezado, detalles y garantía. */
    public static byte[] saleReceipt(String taller, String name, List<Sell> sales) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.LETTER);
            doc.addPage(page);
            float pageWidth = page.getMediaBox().getWidth();
            float y = page.getMediaBox().getHeight() - 72;
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                String tallerName = "Taller 2M".equals(taller) ? "Taller T2" : "Taller TM";
                y = drawCentered(cs, tallerName, FONT_BOLD, 16, pageWidth, y);

                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                String[] parts = dateFormat.format(new Date()).split(" ");
                String info = "Usuario: " + name
                        + "\nCliente: " + (sales.isEmpty() || sales.get(0).getCustomer() == null ? "" : sales.get(0).getCustomer().getCustomerName())
                        + "\nFecha: " + parts[0] + "  Hora: " + parts[1];
                y = drawMultiline(cs, MARGIN, y, info, FONT, 12, pageWidth);

                y = drawRow(cs, MARGIN, y, new float[]{250, 100, 100},
                        new String[]{"Servicio", "Cantidad", "Precio"}, FONT_BOLD);
                double total = 0;
                for (Sell sell : sales) {
                    y = drawRow(cs, MARGIN, y, new float[]{250, 100, 100}, new String[]{
                            safe(sell.getProduct() == null ? null : sell.getProduct().getName()),
                            String.valueOf(sell.getCantProduct()),
                            String.valueOf(sell.getSalePrice())
                    }, FONT);
                    total += sell.getSalePrice();
                }

                y = drawMultiline(cs, MARGIN, y - LINE_HEIGHT,
                        "SALDO TOTAL: $" + String.format("%.2f", total), FONT_BOLD, 12, pageWidth);
                y = drawMultiline(cs, MARGIN, y - LINE_HEIGHT,
                        "Garantía: 7 días\nNota: La garantía no incluye daños causados como: golpes, caídas, que se moje, etc.",
                        FONT, 12, pageWidth);
                drawMultiline(cs, MARGIN, y - LINE_HEIGHT,
                        "COPIA DEL CLIENTE\nGracias por su visita", FONT, 10, pageWidth);
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.save(baos);
            return baos.toByteArray();
        }
    }

    private static void ordenarVentas(List<Sell> sales) {
        Collections.sort(sales, Comparator.comparing(
                        (Sell o) -> safe(o.getUsername()))
                .thenComparing(o -> safe(o.getCustomer() == null ? "" : o.getCustomer().getCustomerName()))
                .thenComparing(o -> safe(o.getProduct() == null ? "" : o.getProduct().getName())));
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static float sum(float[] values) {
        float total = 0;
        for (float v : values) {
            total += v;
        }
        return total;
    }

    private static float widthOf(String text, PDFont font, float size) throws IOException {
        return font.getStringWidth(text) / 1000 * size;
    }

    private static float drawTextAt(PDPageContentStream cs, float x, float y, String text,
                                    PDFont font, float size) throws IOException {
        cs.beginText();
        cs.setFont(font, size);
        cs.newLineAtOffset(x, y - size);
        cs.showText(text);
        cs.endText();
        return y - size;
    }

    private static float drawCentered(PDPageContentStream cs, String text, PDFont font,
                                      float size, float pageWidth, float y) throws IOException {
        float x = (pageWidth - widthOf(text, font, size)) / 2;
        return drawTextAt(cs, x, y, text, font, size);
    }

    private static float drawMultiline(PDPageContentStream cs, float x, float y, String text,
                                       PDFont font, float size, float pageWidth) throws IOException {
        for (String line : text.split("\n")) {
            y = drawTextAt(cs, x, y, line, font, size);
        }
        return y;
    }

    /** Dibuja una fila de tabla con celdas separadas por líneas verticales y horizontales. */
    private static float drawRow(PDPageContentStream cs, float x, float y, float[] colWidths,
                                 String[] cells, PDFont font) throws IOException {
        float size = 10f;
        float rowHeight = LINE_HEIGHT + 6;
        float tableWidth = sum(colWidths);

        cs.setLineWidth(0.5f);
        cs.moveTo(x, y);
        cs.lineTo(x + tableWidth, y);
        cs.stroke();

        float cursor = x;
        for (int i = 0; i < colWidths.length; i++) {
            cs.moveTo(cursor, y);
            cs.lineTo(cursor, y - rowHeight);
            cs.stroke();
            String value = i < cells.length ? cells[i] : "";
            drawTextAt(cs, cursor + 4, y - 4, truncate(value, font, size, colWidths[i] - 8), font, size);
            cursor += colWidths[i];
        }
        cs.moveTo(cursor, y);
        cs.lineTo(cursor, y - rowHeight);
        cs.stroke();
        return y - rowHeight;
    }

    /** Recorta el texto para que quepa en el ancho de la celda. */
    private static String truncate(String text, PDFont font, float size, float maxWidth) {
        try {
            if (widthOf(text, font, size) <= maxWidth) {
                return text;
            }
            int length = text.length();
            while (length > 0 && widthOf(text.substring(0, length) + "…", font, size) > maxWidth) {
                length--;
            }
            return text.substring(0, length) + "…";
        } catch (IOException ex) {
            return text;
        }
    }
}
