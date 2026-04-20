package perpustakaanpro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PeminjamanDAO {

    public void initTable() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("FATAL: Connection ke database gagal di initTable!");
                return;
            }
            try (Statement stmt = conn.createStatement()) {
                String sql = "CREATE TABLE IF NOT EXISTS peminjaman ("
                           + "id INT AUTO_INCREMENT PRIMARY KEY, "
                           + "username VARCHAR(50), "
                           + "buku_id INT, "
                           + "jumlah INT DEFAULT 1, "
                           + "tanggal_pinjam DATE, "
                           + "tanggal_kembali DATE, "
                           + "status VARCHAR(30))";
                stmt.executeUpdate(sql);
                System.out.println("✓ Table 'peminjaman' berhasil diinisialisasi");
            }
        } catch (Exception e) {
            System.err.println("✗ ERROR initTable: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void ajukanPinjaman(String username, int bukuId, int jumlah) {
        String sql = "INSERT INTO peminjaman (username, buku_id, jumlah, tanggal_pinjam, status) VALUES (?, ?, ?, CURDATE(), 'Menunggu')";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("FATAL: Connection ke database gagal!");
                return;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setInt(2, bukuId);
                pstmt.setInt(3, jumlah);
                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("✓ Peminjaman berhasil diajukan: user=" + username + ", bukuId=" + bukuId + ", jumlah=" + jumlah);
                } else {
                    System.err.println("✗ Insert gagal - tidak ada baris yang terpengaruh");
                }
            }
        } catch (Exception e) {
            System.err.println("✗ ERROR ajukanPinjaman: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Deprecated
    public void ajukanPinjaman(String username, int bukuId) {
        ajukanPinjaman(username, bukuId, 1);
    }

    public void updateStatus(int pinjamId, String status) {
        String sql = "UPDATE peminjaman SET status=? ";
        if(status.equals("Dikembalikan")) {
             sql += ", tanggal_kembali=CURDATE() ";
        }
        sql += "WHERE id=?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("FATAL: Connection ke database gagal di updateStatus!");
                return;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, status);
                pstmt.setInt(2, pinjamId);
                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("✓ Status peminjaman #" + pinjamId + " berhasil diubah menjadi: " + status);
                } else {
                    System.err.println("✗ Update gagal - tidak ada baris yang terpengaruh");
                }
            }
        } catch (Exception e) {
            System.err.println("✗ ERROR updateStatus: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Peminjaman> getRiwayat(String username) {
        List<Peminjaman> list = new ArrayList<>();
        // Jika username null, ambil semua (untuk Admin)
        String sql = "SELECT p.*, b.judul FROM peminjaman p LEFT JOIN buku b ON p.buku_id = b.id ";
        if (username != null) {
            sql += "WHERE p.username = ?";
        }
        sql += " ORDER BY p.id ASC";

        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("FATAL: Connection ke database gagal di getRiwayat!");
                return list;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                if (username != null) {
                    pstmt.setString(1, username);
                }
                ResultSet rs = pstmt.executeQuery();
                int count = 0;
                while (rs.next()) {
                    Peminjaman p = new Peminjaman();
                    p.setId(rs.getInt("id"));
                    p.setUsername(rs.getString("username"));
                    p.setBukuId(rs.getInt("buku_id"));
                    p.setJudulBuku(rs.getString("judul") != null ? rs.getString("judul") : "Buku terhapus");
                    p.setJumlah(rs.getInt("jumlah") > 0 ? rs.getInt("jumlah") : 1);
                    p.setTanggalPinjam(rs.getDate("tanggal_pinjam"));
                    p.setTanggalKembali(rs.getDate("tanggal_kembali"));
                    p.setStatus(rs.getString("status"));
                    list.add(p);
                    count++;
                }
                if (username == null) {
                    System.out.println("✓ getRiwayat(admin): Total records=" + count);
                } else {
                    System.out.println("✓ getRiwayat(" + username + "): Total records=" + count);
                }
            }
        } catch (Exception e) {
            System.err.println("✗ ERROR getRiwayat: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
    
    /**
     * Hitung total peminjaman dengan status "Dipinjam"
     */
    public int countActiveBorrows() {
        String sql = "SELECT COUNT(*) as cnt FROM peminjaman WHERE status = 'Dipinjam'";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return 0;
            try (Statement stmt = conn.createStatement()) {
                ResultSet rs = stmt.executeQuery(sql);
                if (rs.next()) {
                    return rs.getInt("cnt");
                }
            }
        } catch (Exception e) {
            System.err.println("✗ ERROR countActiveBorrows: " + e.getMessage());
        }
        return 0;
    }
    
    /**
     * Dapatkan bukuId dari peminjamanId
     */
    public int getBukuIdFromPeminjaman(int peminjamanId) {
        String sql = "SELECT buku_id FROM peminjaman WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("FATAL: Connection ke database gagal di getBukuIdFromPeminjaman!");
                return -1;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, peminjamanId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("buku_id");
                }
            }
        } catch (Exception e) {
            System.err.println("✗ ERROR getBukuIdFromPeminjaman: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }
    
    /**
     * Log audit untuk tracking aktivitas
     */
    public void logAudit(String username, String action, String tableName, int recordId) {
        String sql = "INSERT INTO log_audit (username, action, table_name, record_id) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("FATAL: Connection ke database gagal di logAudit!");
                return;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, action);
                pstmt.setString(3, tableName);
                pstmt.setInt(4, recordId);
                pstmt.executeUpdate();
                System.out.println("✓ Audit logged: " + action + " on " + tableName + " id=" + recordId);
            }
        } catch (Exception e) {
            System.err.println("✗ ERROR logAudit: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
