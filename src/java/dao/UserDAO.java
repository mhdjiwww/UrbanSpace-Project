/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Jiwa
 */
import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Locale;
import model.User;
import org.mindrot.jbcrypt.BCrypt;

/** Data access untuk autentikasi dan data akun pengguna. */
public class UserDAO {

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT id, name, email, password, role, phone, points, created_at, updated_at "
                + "FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs, true) : null;
            }
        }
    }

    /**
     * Memeriksa password bcrypt. Akun demo lama yang masih plain-text dari SQL
     * tetap dapat login sekali; setelah berhasil, password langsung di-upgrade ke bcrypt.
     */
    public User authenticate(String email, String rawPassword) throws SQLException {
        String sql = "SELECT id, name, email, password, role, phone, points, created_at, updated_at "
                + "FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                String storedPassword = rs.getString("password");
                boolean bcryptHash = storedPassword != null
                        && (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$")
                        || storedPassword.startsWith("$2y$"));
                boolean valid;
                if (bcryptHash) {
                    try {
                        valid = BCrypt.checkpw(rawPassword, storedPassword);
                    } catch (IllegalArgumentException ex) {
                        valid = false;
                    }
                } else {
                    valid = storedPassword != null && storedPassword.equals(rawPassword);
                }
                if (!valid) return null;

                User user = mapUser(rs, false); // jangan masukkan hash password ke session
                if (!bcryptHash) upgradeLegacyPassword(conn, user.getId(), rawPassword);
                return user;
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Membuat akun customer baru. Role tidak diterima dari form agar tidak bisa daftar sebagai staff. */
    public User createCustomer(String name, String email, String rawPassword) throws SQLException {
        String sql = "INSERT INTO users (name, email, password, role, points, created_at, updated_at) "
                + "VALUES (?, ?, ?, 'customer', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
        String passwordHash = BCrypt.hashpw(rawPassword, BCrypt.gensalt(12));
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name.trim());
            ps.setString(2, email.trim().toLowerCase(Locale.ROOT));
            ps.setString(3, passwordHash);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("ID pengguna baru tidak berhasil dibuat.");
                User user = new User();
                user.setId(keys.getLong(1));
                user.setName(name.trim());
                user.setEmail(email.trim().toLowerCase(Locale.ROOT));
                user.setRole("customer");
                user.setPoints(0);
                return user;
            }
        }
    }

    private void upgradeLegacyPassword(Connection conn, long userId, String rawPassword) throws SQLException {
        String sql = "UPDATE users SET password = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, BCrypt.hashpw(rawPassword, BCrypt.gensalt(12)));
            ps.setLong(2, userId);
            ps.executeUpdate();
        }
    }

    private User mapUser(ResultSet rs, boolean includePassword) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(includePassword ? rs.getString("password") : null);
        user.setRole(rs.getString("role"));
        user.setPhone(rs.getString("phone"));
        user.setPoints(rs.getInt("points"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        user.setCreatedAt(createdAt);
        user.setUpdatedAt(updatedAt);
        return user;
    }
}

