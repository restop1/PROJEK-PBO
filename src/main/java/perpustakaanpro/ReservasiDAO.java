package perpustakaanpro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservasiDAO {
    
    public void tambahReservasi(Reservasi reservasi) {
        String sql = "INSERT INTO reservasi (anggota_id, buku_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, reservasi.getAnggotaId());
            pstmt.setInt(2, reservasi.getBukuId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Tambah reservasi error: " + e.getMessage());
        }
    }
    
    public List<Reservasi> getAllReservasi() {
        List<Reservasi> list = new ArrayList<>();
        String sql = "SELECT r.*, a.nama as anggota_nama, b.judul as buku_judul FROM reservasi r " +
                     "LEFT JOIN anggota a ON r.anggota_id = a.id " +
                     "LEFT JOIN buku b ON r.buku_id = b.id ORDER BY r.id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                Reservasi r = new Reservasi();
                r.setId(rs.getInt("id"));
                r.setAnggotaId(rs.getInt("anggota_id"));
                r.setBukuId(rs.getInt("buku_id"));
                r.setTanggalReservasi(rs.getDate("tanggal_reservasi"));
                r.setStatus(rs.getString("status"));
                r.setAnggotaNama(rs.getString("anggota_nama"));
                r.setBukuJudul(rs.getString("buku_judul"));
                list.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public void updateStatusReservasi(int id, String status) {
        String sql = "UPDATE reservasi SET status=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void hapusReservasi(int id) {
        String sql = "DELETE FROM reservasi WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}