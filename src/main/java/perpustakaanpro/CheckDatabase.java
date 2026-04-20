package perpustakaanpro;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;

public class CheckDatabase {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            if(conn == null) {
                System.out.println("Gagal konek DB");
                return;
            }
            Statement stmt = conn.createStatement();
            
            System.out.println("--- ISI TABEL PEMINJAMAN ---");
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
        }
    }
}
