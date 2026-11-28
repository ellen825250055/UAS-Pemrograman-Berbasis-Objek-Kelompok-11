package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import main.java.model.Admin;
import org.mindrot.jbcrypt.BCrypt;

public class ApartemenDAO {
    private static final Admin DEFAULT_ADMIN = new Admin(
            1,
            "Kelompok10",
            BCrypt.hashpw("12345", BCrypt.gensalt(12)),
            "Pengelola Apartemen"
    );

    public boolean testConnection() throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            return conn != null && !conn.isClosed();
        }
    }

    public Admin authenticateLogin(String username, String plainPassword) throws SQLException {
        if (username == null || username.isBlank() || plainPassword == null || plainPassword.isBlank()) {
            return null;
        }

        String trimmedUser = username.trim();

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            if (conn == null || conn.isClosed()) {
                return null;
            }

            Admin dbAdmin = findAdminFromDatabase(conn, trimmedUser);
            if (dbAdmin != null) {
                return dbAdmin.verifyPassword(plainPassword) ? dbAdmin : null;
            }

            if (trimmedUser.equalsIgnoreCase(DEFAULT_ADMIN.getUsername())
                    && DEFAULT_ADMIN.verifyPassword(plainPassword)) {
                return DEFAULT_ADMIN;
            }

            return null;
        }
    }

    private Admin findAdminFromDatabase(Connection conn, String username) {
        String sql = "SELECT \"Admin_id\", username, password FROM public.\"Admin\" WHERE LOWER(username) = LOWER(?) LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("Admin_id");
                    String dbUser = rs.getString("username");
                    String storedPass = rs.getString("password");
                    return new Admin(id, dbUser, storedPass, dbUser);
                }
            }
        } catch (SQLException ignored) {
            // Jika tabel public."Admin" belum ada atau kosong, lanjut ke fallback DEFAULT_ADMIN
        }
        return null;
    }
}