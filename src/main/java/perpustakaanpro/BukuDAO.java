package perpustakaanpro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;

public class BukuDAO {
    
    public void tambahBuku(Buku buku) {
        String sql = "INSERT INTO buku (judul, penulis, penerbit, tahun_terbit, isbn, stok, harga) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, buku.getJudul());
            pstmt.setString(2, buku.getPenulis());
            pstmt.setString(3, buku.getPenerbit());
            pstmt.setInt(4, buku.getTahunTerbit());
            pstmt.setString(5, buku.getIsbn());
            pstmt.setInt(6, buku.getStok());
            pstmt.setDouble(7, buku.getHarga());
            
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    buku.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Tambah error: " + e.getMessage());
        }
    }
    
    public List<Buku> getAllBuku() {
        List<Buku> list = new ArrayList<>();
        String sql = "SELECT * FROM buku ORDER BY id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                Buku b = new Buku();
                b.setId(rs.getInt("id"));
                b.setJudul(rs.getString("judul"));
                b.setPenulis(rs.getString("penulis"));
                b.setPenerbit(rs.getString("penerbit"));
                b.setTahunTerbit(rs.getInt("tahun_terbit"));
                b.setIsbn(rs.getString("isbn"));
                b.setStok(rs.getInt("stok"));
                b.setHarga(rs.getDouble("harga"));
                b.setStatus(rs.getString("status"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Buku getBukuById(int id) {
        String sql = "SELECT * FROM buku WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Buku b = new Buku();
                    b.setId(rs.getInt("id"));
                    b.setJudul(rs.getString("judul"));
                    b.setPenulis(rs.getString("penulis"));
                    b.setPenerbit(rs.getString("penerbit"));
                    b.setTahunTerbit(rs.getInt("tahun_terbit"));
                    b.setIsbn(rs.getString("isbn"));
                    b.setStok(rs.getInt("stok"));
                    b.setHarga(rs.getDouble("harga"));
                    b.setStatus(rs.getString("status"));
                    return b;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Buku> cariBuku(String keyword) {
        List<Buku> list = new ArrayList<>();
        String sql = "SELECT * FROM buku WHERE judul LIKE ? OR penulis LIKE ? OR isbn LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            String param = "%" + keyword + "%";
            pstmt.setString(1, param);
            pstmt.setString(2, param);
            pstmt.setString(3, param);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Buku b = new Buku();
                b.setId(rs.getInt("id"));
                b.setJudul(rs.getString("judul"));
                b.setPenulis(rs.getString("penulis"));
                b.setPenerbit(rs.getString("penerbit"));
                b.setTahunTerbit(rs.getInt("tahun_terbit"));
                b.setIsbn(rs.getString("isbn"));
                b.setStok(rs.getInt("stok"));
                b.setHarga(rs.getDouble("harga"));
                b.setStatus(rs.getString("status"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public void updateBuku(Buku buku) {
        String sql = "UPDATE buku SET judul=?, penulis=?, penerbit=?, tahun_terbit=?, isbn=?, stok=?, harga=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, buku.getJudul());
            pstmt.setString(2, buku.getPenulis());
            pstmt.setString(3, buku.getPenerbit());
            pstmt.setInt(4, buku.getTahunTerbit());
            pstmt.setString(5, buku.getIsbn());
            pstmt.setInt(6, buku.getStok());
            pstmt.setDouble(7, buku.getHarga());
            pstmt.setInt(8, buku.getId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void hapusBuku(int id) {
        String sql = "DELETE FROM buku WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Kurangi stok buku saat dipinjam
     */
    public boolean kurangiStok(int bukuId) {
        String sql = "UPDATE buku SET stok = stok - 1 WHERE id = ? AND stok > 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bukuId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0; // Return true jika berhasil dikurangi
        } catch (SQLException e) {
            System.err.println("✗ ERROR kurangiStok: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Dapatkan stok buku saat ini
     */
    public int getStok(int bukuId) {
        String sql = "SELECT stok FROM buku WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bukuId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("stok");
            }
        } catch (SQLException e) {
            System.err.println("✗ ERROR getStok: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
    
    /**
     * Tambah stok buku saat dikembalikan
     */
    public boolean tambahStok(int bukuId) {
        String sql = "UPDATE buku SET stok = stok + 1 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bukuId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0; // Return true jika berhasil ditambah
        } catch (SQLException e) {
            System.err.println("✗ ERROR tambahStok: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Cek apakah stok buku tersedia (stok > 0)
     */
    public boolean cekStokTersedia(int bukuId) {
        return getStok(bukuId) > 0;
    }
    
    /**
     * Pencarian lanjutan buku dengan filter
     */
    public List<Buku> searchBukuAdvanced(String keyword, String kategori, String status) {
        List<Buku> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM buku WHERE 1=1");
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (judul LIKE ? OR penulis LIKE ? OR isbn LIKE ?)");
        }
        if (kategori != null && !kategori.trim().isEmpty()) {
            sql.append(" AND penerbit LIKE ?");
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND status = ?");
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
             
            int paramIndex = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String param = "%" + keyword + "%";
                pstmt.setString(paramIndex++, param);
                pstmt.setString(paramIndex++, param);
                pstmt.setString(paramIndex++, param);
            }
            if (kategori != null && !kategori.trim().isEmpty()) {
                pstmt.setString(paramIndex++, "%" + kategori + "%");
            }
            if (status != null && !status.trim().isEmpty()) {
                pstmt.setString(paramIndex++, status);
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Buku b = new Buku();
                b.setId(rs.getInt("id"));
                b.setJudul(rs.getString("judul"));
                b.setPenulis(rs.getString("penulis"));
                b.setPenerbit(rs.getString("penerbit"));
                b.setTahunTerbit(rs.getInt("tahun_terbit"));
                b.setIsbn(rs.getString("isbn"));
                b.setStok(rs.getInt("stok"));
                b.setHarga(rs.getDouble("harga"));
                b.setStatus(rs.getString("status"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    /**
     * Generate QR Code untuk buku
     */
    public String generateQRCode(int bukuId) {
        String isbn = getIsbnById(bukuId);
        String qrData = (isbn != null && !isbn.isBlank()) ? isbn : "BK-" + bukuId;
        String filePath = "qr_codes/" + qrData + ".png";
        
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(qrData, BarcodeFormat.QR_CODE, 200, 200);
            
            // Buat folder jika belum ada
            File dir = new File("qr_codes");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            Path path = FileSystems.getDefault().getPath(filePath);
            MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
            
            // Update database dengan qr_code
            updateQRCode(bukuId, qrData);
            
            return filePath;
        } catch (WriterException | IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getIsbnById(int bukuId) {
        String sql = "SELECT isbn FROM buku WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bukuId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("isbn");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Update QR Code di database
     */
    private void updateQRCode(int bukuId, String qrCode) {
        String sql = "UPDATE buku SET qr_code = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, qrCode);
            pstmt.setInt(2, bukuId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Get buku by QR Code
     */
    public Buku getBukuByQR(String qrCode) {
        String sql = "SELECT * FROM buku WHERE qr_code = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, qrCode);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Buku b = new Buku();
                b.setId(rs.getInt("id"));
                b.setJudul(rs.getString("judul"));
                b.setPenulis(rs.getString("penulis"));
                b.setPenerbit(rs.getString("penerbit"));
                b.setTahunTerbit(rs.getInt("tahun_terbit"));
                b.setIsbn(rs.getString("isbn"));
                b.setStok(rs.getInt("stok"));
                b.setHarga(rs.getDouble("harga"));
                b.setStatus(rs.getString("status"));
                return b;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
