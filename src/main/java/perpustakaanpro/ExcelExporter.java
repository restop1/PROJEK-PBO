package perpustakaanpro;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.util.List;

public class ExcelExporter {
    public static void exportBukuToExcel(List<Buku> listBuku, String filePath) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Data Buku");
            
            // Header Row
            Row headerRow = sheet.createRow(0);
            String[] columns = {"ID", "Judul", "Penulis", "Penerbit", "Tahun Terbit", "ISBN", "Stok", "Harga", "Status"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }
            
            // Content Rows
            int rowNum = 1;
            for (Buku b : listBuku) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(b.getId());
                row.createCell(1).setCellValue(b.getJudul());
                row.createCell(2).setCellValue(b.getPenulis());
                row.createCell(3).setCellValue(b.getPenerbit());
                row.createCell(4).setCellValue(b.getTahunTerbit());
                row.createCell(5).setCellValue(b.getIsbn());
                row.createCell(6).setCellValue(b.getStok());
                row.createCell(7).setCellValue(b.getHarga());
                row.createCell(8).setCellValue(b.getStatus());
            }
            
            // Write to file
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void exportPeminjamanToExcel(List<Peminjaman> listPeminjaman, String filePath) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Data Peminjaman");
            
            // Header Row
            Row headerRow = sheet.createRow(0);
            String[] columns = {"ID", "Username", "Judul Buku", "Tgl Pinjam", "Tgl Kembali", "Status"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }
            
            // Content Rows
            int rowNum = 1;
            for (Peminjaman p : listPeminjaman) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(p.getId());
                row.createCell(1).setCellValue(p.getUsername());
                row.createCell(2).setCellValue(p.getJudulBuku());
                row.createCell(3).setCellValue(p.getTanggalPinjam() != null ? p.getTanggalPinjam().toString() : "");
                row.createCell(4).setCellValue(p.getTanggalKembali() != null ? p.getTanggalKembali().toString() : "");
                row.createCell(5).setCellValue(p.getStatus());
            }
            
            // Write to file
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
