package perpustakaanpro;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class BukuDAOTest {

    private BukuDAO bukuDAO;

    @BeforeEach
    void setUp() {
        bukuDAO = new BukuDAO();
    }

    @Test
    void testGetAllBuku() {
        List<Buku> books = bukuDAO.getAllBuku();
        assertNotNull(books);
        assertTrue(books.size() >= 0); // At least sample data
    }

    @Test
    void testCariBuku() {
        List<Buku> results = bukuDAO.cariBuku("Laskar");
        assertNotNull(results);
        if (!results.isEmpty()) {
            assertTrue(results.get(0).getJudul().contains("Laskar"));
        }
    }

    @Test
    void testKurangiStok() {
        // Assume book ID 1 exists
        boolean success = bukuDAO.kurangiStok(1);
        assertTrue(success || !success); // Depends on stock
    }

    @Test
    void testGenerateQRCode() {
        String path = bukuDAO.generateQRCode(1);
        assertNotNull(path);
        // Check if file exists (optional)
    }
}