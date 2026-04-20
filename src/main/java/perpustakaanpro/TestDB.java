package perpustakaanpro;

import java.util.List;

public class TestDB {
    public static void main(String[] args) {
        DatabaseConnection.getConnection();
        PeminjamanDAO dao = new PeminjamanDAO();
        System.out.println("Semua riwayat peminjaman:");
        List<Peminjaman> list = dao.getRiwayat(null);
        for(Peminjaman p : list) {
            System.out.println("ID: " + p.getId() + " - User: " + p.getUsername() + " - Buku: " + p.getJudulBuku() + " - Status: " + p.getStatus());
        }
    }
}
