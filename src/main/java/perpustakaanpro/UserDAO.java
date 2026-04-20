package perpustakaanpro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    
    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id ASC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return list;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setRole(rs.getString("role"));
                    list.add(u);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public boolean tambahUser(User user) {
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, user.getUsername());
                pstmt.setString(2, user.getPassword());
                pstmt.setString(3, user.getRole());
                return pstmt.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET username=?, password=?, role=? WHERE id=?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, user.getUsername());
                pstmt.setString(2, user.getPassword());
                pstmt.setString(3, user.getRole());
                pstmt.setInt(4, user.getId());
                return pstmt.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean hapusUser(int id) {
        String sql = "DELETE FROM users WHERE id=?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                return pstmt.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public void migratePlaintextPasswords() {
        String sqlSelect = "SELECT id, password FROM users";
        String sqlUpdate = "UPDATE users SET password=? WHERE id=?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return;
            List<User> toUpdate = new ArrayList<>();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlSelect)) {
                while (rs.next()) {
                    String pw = rs.getString("password");
                    if (pw != null && pw.length() < 64) { // SHA-256 is 64 chars
                        User u = new User();
                        u.setId(rs.getInt("id"));
                        u.setPassword(pw);
                        toUpdate.add(u);
                    }
                }
            }
            if(!toUpdate.isEmpty()) {
                try(PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
                    for(User u : toUpdate) {
                        pstmt.setString(1, PasswordUtil.hashPassword(u.getPassword()));
                        pstmt.setInt(2, u.getId());
                        pstmt.executeUpdate();
                    }
                }
                System.out.println("Migrated " + toUpdate.size() + " plaintext passwords to SHA-256.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
