package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kelas utilitas untuk membuka koneksi JDBC ke database MySQL urbanspace.
 */
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/urbanspace"
            + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Sesuaikan jika MySQL kamu memakai password

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver JDBC MySQL tidak ditemukan! Pastikan mysql-connector-java sudah ada di Libraries.", e);
        }
    }

    /**
     * Mengembalikan objek Connection baru ke database urbanspace.
     * Gunakan dengan try-with-resources agar koneksi selalu tertutup otomatis.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Jalankan file ini (Run File di NetBeans) untuk menguji koneksi ke MySQL.
     */
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Koneksi ke database urbanspace BERHASIL!");
        } catch (SQLException e) {
            System.err.println("Koneksi GAGAL: " + e.getMessage());
        }
    }
}
