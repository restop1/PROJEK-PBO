package perpustakaanpro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnggotaDAO {
    
    public void tambahAnggota(Anggota anggota) {
        String sql = "INSERT INTO anggota (nama, email, telepon, alamat) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, anggota.getNama());
            pstmt.setString(2, anggota.getEmail());
            pstmt.setString(3, anggota.getTelepon());
            pstmt.setString(4, anggota.getAlamat());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Tambah anggota error: " + e.getMessage());
        }
    }
    
    public List<Anggota> getAllAnggota() {
        List<Anggota> list = new ArrayList<>();
        String sql = "SELECT * FROM anggota ORDER BY id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                Anggota a = new Anggota();
                a.setId(rs.getInt("id"));
                a.setNama(rs.getString("nama"));
                a.setEmail(rs.getString("email"));
                a.setTelepon(rs.getString("telepon"));
                a.setAlamat(rs.getString("alamat"));
                a.setTanggalDaftar(rs.getDate("tanggal_daftar"));
                a.setStatus(rs.getString("status"));
                list.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public void updateAnggota(Anggota anggota) {
        String sql = "UPDATE anggota SET nama=?, email=?, telepon=?, alamat=?, status=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, anggota.getNama());
            pstmt.setString(2, anggota.getEmail());
            pstmt.setString(3, anggota.getTelepon());
            pstmt.setString(4, anggota.getAlamat());
            pstmt.setString(5, anggota.getStatus());
            pstmt.setInt(6, anggota.getId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void hapusAnggota(int id) {
        String sql = "DELETE FROM anggota WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}