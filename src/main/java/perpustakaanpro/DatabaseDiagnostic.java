package perpustakaanpro;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Diagnostic tool untuk check database configuration
 * Run ini sebelum menjalankan aplikasi utama
 */
public class DatabaseDiagnostic {
    
    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("  DATABASE DIAGNOSTIC TOOL - Pinjam.in Library");
        System.out.println("═══════════════════════════════════════════════════════════\n");
        
        // Step 1: Check configuration
        System.out.println("📋 STEP 1: Database Configuration");
        System.out.println("─────────────────────────────────────");
        System.out.println("URL:      jdbc:mysql://localhost:3306/perpustakaann");
        System.out.println("User:     root");
        System.out.println("Password: (empty)");
        System.out.println("Driver:   com.mysql.cj.jdbc.Driver\n");
        
        // Step 2: Try connection
        System.out.println("📋 STEP 2: Connection Test");
        System.out.println("─────────────────────────────────────");
        Connection conn = DatabaseConnection.getConnection();
        
        if (conn == null) {
            System.out.println("FAILED TO CONNECT!");
            System.out.println("\nPossible solutions:");
            System.out.println("1. Start MySQL service:");
            System.out.println("   - Windows: Open Services, find MySQL, right-click 'Start'");
            System.out.println("   - Or run: net start MySQL57 (in Administrator Command Prompt)");
            System.out.println("2. Check if MySQL is on port 3306");
            System.out.println("3. Check if username/password is correct");
            System.out.println("4. Check firewall settings");
            return;
        }
        
        System.out.println("Connection successful!\n");
        
        // Step 3: Check database
        System.out.println("📋 STEP 3: Database & Tables");
        System.out.println("─────────────────────────────────────");
        
        try {
            DatabaseMetaData meta = conn.getMetaData();
            String databaseName = conn.getCatalog();
            System.out.println("Active Database: " + databaseName);
            
            // Check for tables
            ResultSet tables = meta.getTables(databaseName, null, "%", new String[]{"TABLE"});
            System.out.println("\nTables in database:");
            
            boolean hasBukuTable = false;
            boolean hasPeminjamanTable = false;
            
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("  • " + tableName);
                
                if (tableName.equals("buku")) hasBukuTable = true;
                if (tableName.equals("peminjaman")) hasPeminjamanTable = true;
            }
            
            if (!hasBukuTable) {
                System.out.println("\n⚠️  WARNING: 'buku' table not found!");
                System.out.println("   Please run the SQL script to create tables");
            }
            
            if (!hasPeminjamanTable) {
                System.out.println("\n⚠️  WARNING: 'peminjaman' table not found!");
                System.out.println("   Running initTable() will create it automatically");
            }
            
            // Step 4: Check buku table structure
            if (hasBukuTable) {
                System.out.println("\n📋 STEP 4: Table Structures");
                System.out.println("─────────────────────────────────────");
                
                System.out.println("\nBuku table columns:");
                ResultSet bukuColumns = meta.getColumns(databaseName, null, "buku", null);
                while (bukuColumns.next()) {
                    System.out.println("  • " + bukuColumns.getString("COLUMN_NAME") + " (" + 
                                     bukuColumns.getString("TYPE_NAME") + ")");
                }
                
                // Count buku
                try (Statement stmt = conn.createStatement()) {
                    ResultSet bukuCount = stmt.executeQuery("SELECT COUNT(*) as cnt FROM buku");
                    if (bukuCount.next()) {
                        int count = bukuCount.getInt("cnt");
                        System.out.println("\nTotal books in database: " + count);
                        if (count == 0) {
                            System.out.println("⚠️  WARNING: No books! Please add books first");
                        }
                    }
                }
            }
            
            // Step 5: Check peminjaman table
            if (hasPeminjamanTable) {
                System.out.println("\nPeminjaman table columns:");
                ResultSet peminjamanColumns = meta.getColumns(databaseName, null, "peminjaman", null);
                while (peminjamanColumns.next()) {
                    System.out.println("  • " + peminjamanColumns.getString("COLUMN_NAME") + " (" + 
                                     peminjamanColumns.getString("TYPE_NAME") + ")");
                }
                
                // Count peminjaman
                try (Statement stmt = conn.createStatement()) {
                    ResultSet peminjamanCount = stmt.executeQuery("SELECT COUNT(*) as cnt FROM peminjaman");
                    if (peminjamanCount.next()) {
                        int count = peminjamanCount.getInt("cnt");
                        System.out.println("\nTotal loan requests in database: " + count);
                    }
                }
            }
            
            // Step 6: Test data
            System.out.println("\n📋 STEP 5: Data Contents");
            System.out.println("─────────────────────────────────────");
            
            if (hasBukuTable) {
                System.out.println("\nBooks (sample):");
                try (Statement stmt = conn.createStatement()) {
                    ResultSet rs = stmt.executeQuery("SELECT id, judul FROM buku LIMIT 5");
                    int count = 0;
                    while (rs.next()) {
                        System.out.println("  ID " + rs.getInt("id") + ": " + rs.getString("judul"));
                        count++;
                    }
                    if (count == 0) {
                        System.out.println("  (No books)");
                    }
                }
            }
            
            if (hasPeminjamanTable) {
                System.out.println("\nLoan requests (all):");
                try (Statement stmt = conn.createStatement()) {
                    ResultSet rs = stmt.executeQuery("SELECT p.id, p.username, p.status, b.judul FROM peminjaman p LEFT JOIN buku b ON p.buku_id = b.id");
                    int count = 0;
                    while (rs.next()) {
                        System.out.println("  ID " + rs.getInt("id") + ": " + 
                                         rs.getString("username") + " → [" + 
                                         rs.getString("status") + "] " + 
                                         rs.getString("judul"));
                        count++;
                    }
                    if (count == 0) {
                        System.out.println("  (No loan requests yet)");
                    }
                }
            }
            
            conn.close();
            
        } catch (Exception e) {
            System.err.println("ERROR during diagnostic:");
            System.err.println(e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("Diagnostic complete!");
        System.out.println("═══════════════════════════════════════════════════════════");
    }
}
