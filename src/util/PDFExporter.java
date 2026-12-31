package util;

import model.Order;
import model.OrderDetail;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Utility class for exporting borrowing reports to PDF files.
 * Uses iTextPDF library for professional PDF generation.
 */
public class PDFExporter {

    private static final Font TITLE_FONT = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.DARK_GRAY);
    private static final Font HEADER_FONT = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.BLACK);
    private static final Font NORMAL_FONT = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, BaseColor.BLACK);
    private static final Font SMALL_FONT = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.GRAY);
    private static final Font BOLD_FONT = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.BLACK);

    private static final BaseColor PRIMARY_COLOR = new BaseColor(41, 128, 185);
    private static final BaseColor LIGHT_GRAY = new BaseColor(245, 245, 245);

    public static boolean exportPeminjaman(Order order, List<OrderDetail> details, String filePath) {
        if (order == null || details == null || isBlank(filePath)) {
            System.err.println("Invalid input for exportPeminjaman: order, details, or filePath is null/empty.");
            return false;
        }

        File targetFile = ensurePdfExtension(new File(filePath.trim()));
        ensureParentDirectory(targetFile);

        FileOutputStream fos = null;
        PdfWriter writer = null;
        Document document = new Document(PageSize.A4, 50, 50, 50, 50);
        boolean success = false;

        try {
            fos = new FileOutputStream(targetFile);
            writer = PdfWriter.getInstance(document, fos);
            document.open();

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy, HH:mm");
            SimpleDateFormat dateOnlyFormat = new SimpleDateFormat("dd MMMM yyyy");

            Paragraph header = new Paragraph();
            header.setAlignment(Element.ALIGN_CENTER);
            header.add(new Chunk("TANDA BUKTI PEMINJAMAN", TITLE_FONT));
            header.setSpacingAfter(5);
            document.add(header);

            Paragraph subtitle = new Paragraph("Perpustakaan TechnoLite", SMALL_FONT);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);
            document.add(subtitle);

            addDividerLine(document);

            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingBefore(15);
            infoTable.setSpacingAfter(15);
            infoTable.setWidths(new float[] { 1, 2 });

            addInfoRow(infoTable, "ID Peminjaman", "#" + order.getId());
            addInfoRow(infoTable, "Tanggal Pinjam", formatDate(order.getTanggalPinjam(), dateFormat));
            addInfoRow(infoTable, "Tanggal Kembali", formatDate(order.getTanggalKembali(), dateOnlyFormat));
            addInfoRow(infoTable, "Status", safeUpper(order.getStatus()));

            document.add(infoTable);

            Paragraph booksHeader = new Paragraph("BUKU YANG DIPINJAM", HEADER_FONT);
            booksHeader.setSpacingBefore(10);
            booksHeader.setSpacingAfter(10);
            document.add(booksHeader);

            PdfPTable booksTable = new PdfPTable(4);
            booksTable.setWidthPercentage(100);
            booksTable.setWidths(new float[] { 0.5f, 2.5f, 1.5f, 0.5f });

            addTableHeader(booksTable, "No");
            addTableHeader(booksTable, "Judul Buku");
            addTableHeader(booksTable, "Penulis");
            addTableHeader(booksTable, "Qty");

            int no = 1;
            for (OrderDetail detail : details) {
                if (detail == null) {
                    continue;
                }
                addTableCell(booksTable, String.valueOf(no++), Element.ALIGN_CENTER);
                addTableCell(booksTable, safeText(detail.getBukuJudul()), Element.ALIGN_LEFT);
                addTableCell(booksTable, safeText(detail.getBukuPenulis()), Element.ALIGN_LEFT);
                addTableCell(booksTable, String.valueOf(detail.getJumlah()), Element.ALIGN_CENTER);
            }

            document.add(booksTable);

            addDividerLine(document);

            Paragraph footer = new Paragraph();
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(20);
            footer.add(new Chunk("Harap kembalikan buku tepat waktu!", BOLD_FONT));
            footer.add(Chunk.NEWLINE);
            footer.add(new Chunk("Terima kasih telah menggunakan layanan kami.", SMALL_FONT));
            document.add(footer);

            success = true;
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(document, writer, fos);
            if (!success && targetFile.exists()) {
                // Hindari file PDF korup tertinggal jika export gagal
                targetFile.delete();
            }
        }
    }

    public static boolean exportReport(List<Order> orders, String filePath) {
        if (orders == null || isBlank(filePath)) {
            System.err.println("Invalid input for exportReport: orders or filePath is null/empty.");
            return false;
        }

        File targetFile = ensurePdfExtension(new File(filePath.trim()));
        ensureParentDirectory(targetFile);

        FileOutputStream fos = null;
        PdfWriter writer = null;
        Document document = new Document(PageSize.A4.rotate(), 40, 40, 40, 40);
        boolean success = false;

        try {
            fos = new FileOutputStream(targetFile);
            writer = PdfWriter.getInstance(document, fos);
            document.open();

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
            SimpleDateFormat reportDateFormat = new SimpleDateFormat("dd MMMM yyyy, HH:mm");

            Paragraph header = new Paragraph();
            header.setAlignment(Element.ALIGN_CENTER);
            header.add(new Chunk("LAPORAN PEMINJAMAN PERPUSTAKAAN", TITLE_FONT));
            header.setSpacingAfter(5);
            document.add(header);

            Paragraph genDate = new Paragraph("Digenerate pada: " + reportDateFormat.format(new Date()), SMALL_FONT);
            genDate.setAlignment(Element.ALIGN_CENTER);
            genDate.setSpacingAfter(20);
            document.add(genDate);

            addDividerLine(document);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setSpacingBefore(15);
            table.setWidths(new float[] { 0.8f, 2.5f, 1.5f, 1.5f, 1.2f });

            addTableHeader(table, "ID");
            addTableHeader(table, "Peminjam");
            addTableHeader(table, "Tgl Pinjam");
            addTableHeader(table, "Tgl Kembali");
            addTableHeader(table, "Status");

            int totalPinjam = 0;
            int totalKembali = 0;
            int validOrderCount = 0;

            for (Order order : orders) {
                if (order == null) {
                    continue;
                }
                validOrderCount++;
                addTableCell(table, String.valueOf(order.getId()), Element.ALIGN_CENTER);

                String userName = order.getUserName() != null ? order.getUserName() : "-";
                if (userName.length() > 20) {
                    userName = userName.substring(0, 20) + "...";
                }
                addTableCell(table, userName, Element.ALIGN_LEFT);
                addTableCell(table, formatDate(order.getTanggalPinjam(), dateFormat), Element.ALIGN_CENTER);
                addTableCell(table, formatDate(order.getTanggalKembali(), dateFormat), Element.ALIGN_CENTER);

                String status = order.getStatus() != null ? order.getStatus() : "-";
                PdfPCell statusCell = new PdfPCell(new Phrase(status, NORMAL_FONT));
                statusCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                statusCell.setPadding(8);
                if ("dipinjam".equalsIgnoreCase(status)) {
                    statusCell.setBackgroundColor(new BaseColor(255, 243, 205));
                    totalPinjam++;
                } else if ("dikembalikan".equalsIgnoreCase(status)) {
                    statusCell.setBackgroundColor(new BaseColor(212, 237, 218));
                    totalKembali++;
                }
                table.addCell(statusCell);
            }

            document.add(table);

            addDividerLine(document);

            Paragraph summaryHeader = new Paragraph("RINGKASAN", HEADER_FONT);
            summaryHeader.setSpacingBefore(15);
            summaryHeader.setSpacingAfter(10);
            document.add(summaryHeader);

            PdfPTable summaryTable = new PdfPTable(2);
            summaryTable.setWidthPercentage(40);
            summaryTable.setHorizontalAlignment(Element.ALIGN_LEFT);
            summaryTable.setWidths(new float[] { 2, 1 });

            addSummaryRow(summaryTable, "Total Peminjaman", String.valueOf(validOrderCount));
            addSummaryRow(summaryTable, "Sedang Dipinjam", String.valueOf(totalPinjam));
            addSummaryRow(summaryTable, "Sudah Dikembalikan", String.valueOf(totalKembali));

            document.add(summaryTable);

            success = true;
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(document, writer, fos);
            if (!success && targetFile.exists()) {
                targetFile.delete();
            }
        }
    }

    private static void closeResources(Document document, PdfWriter writer, FileOutputStream fos) {
        try {
            if (document != null && document.isOpen()) {
                document.close();
            }
        } catch (Exception ignored) {
        }

        try {
            if (writer != null) {
                writer.close();
            }
        } catch (Exception ignored) {
        }

        try {
            if (fos != null) {
                fos.close();
            }
        } catch (IOException ignored) {
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String safeText(String value) {
        return value != null ? value : "-";
    }

    private static String safeUpper(String value) {
        return value != null ? value.toUpperCase() : "-";
    }

    private static String formatDate(Date date, SimpleDateFormat formatter) {
        return date != null ? formatter.format(date) : "-";
    }

    private static File ensurePdfExtension(File file) {
        String name = file.getName().toLowerCase();
        if (!name.endsWith(".pdf")) {
            return new File(file.getParentFile(), file.getName() + ".pdf");
        }
        return file;
    }

    private static void ensureParentDirectory(File file) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    private static void addDividerLine(Document document) throws DocumentException {
        Paragraph line = new Paragraph();
        line.add(new Chunk(new LineSeparator(1, 100, PRIMARY_COLOR, Element.ALIGN_CENTER, -2)));
        line.setSpacingBefore(10);
        line.setSpacingAfter(10);
        document.add(line);
    }

    private static void addInfoRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, BOLD_FONT));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, NORMAL_FONT));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(5);
        table.addCell(valueCell);
    }

    private static void addTableHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, HEADER_FONT));
        cell.setBackgroundColor(PRIMARY_COLOR);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(10);
        cell.setBorderColor(BaseColor.WHITE);

        Font whiteHeaderFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.WHITE);
        cell.setPhrase(new Phrase(text, whiteHeaderFont));

        table.addCell(cell);
    }

    private static void addTableCell(PdfPTable table, String text, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, NORMAL_FONT));
        cell.setHorizontalAlignment(alignment);
        cell.setPadding(8);
        cell.setBorderColor(LIGHT_GRAY);
        table.addCell(cell);
    }

    private static void addSummaryRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, NORMAL_FONT));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);
        labelCell.setBackgroundColor(LIGHT_GRAY);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, BOLD_FONT));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(5);
        valueCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        valueCell.setBackgroundColor(LIGHT_GRAY);
        table.addCell(valueCell);
    }
}
