package perpustakaanpro;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;

public class DumpDB {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            if(conn == null) {
                System.out.println("Gagal konek DB");
                System.exit(1);
            }
            Statement stmt = conn.createStatement();
            
            // Check peminjaman table schema
            System.out.println("--- SCHEMA PEMINJAMAN ---");
            ResultSet rs1 = stmt.executeQuery("DESCRIBE peminjaman");
            while(rs1.next()) {
                System.out.println(rs1.getString("Field") + " | " + rs1.getString("Type") + " | " + rs1.getString("Null"));
            }
            rs1.close();
            
            // Check data in peminjaman
            System.out.println("\n--- DATA PEMINJAMAN ---");
            ResultSet rs2 = stmt.executeQuery("SELECT * FROM peminjaman");
            ResultSetMetaData meta = rs2.getMetaData();
            int colCount = meta.getColumnCount();
            int rowCount = 0;
            while(rs2.next()) {
                rowCount++;
                StringBuilder sb = new StringBuilder();
                for(int i=1; i<=colCount; i++) {
                    sb.append(meta.getColumnName(i)).append("=").append(rs2.getString(i)).append(", ");
                }
                System.out.println("Row " + rowCount + ": " + sb.toString());
            }
            rs2.close();
            System.out.println("Total records: " + rowCount);
            
            stmt.close();
            conn.close();
        } catch(Exception e) {
            e.printStackTrace();
        } finally {
            System.exit(0);
        }
    }
}
