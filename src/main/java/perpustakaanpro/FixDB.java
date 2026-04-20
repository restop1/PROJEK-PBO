package perpustakaanpro;

import java.sql.Connection;
import java.sql.Statement;

public class FixDB {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            if(conn == null) {
                System.out.println("Koneksi gagal.");
                return;
            }
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("ALTER TABLE peminjaman ADD COLUMN jumlah INT DEFAULT 1");
            System.out.println("SUKSES: Kolom 'jumlah' berhasil ditambahkan ke tabel peminjaman!");
            stmt.close();
            conn.close();
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
