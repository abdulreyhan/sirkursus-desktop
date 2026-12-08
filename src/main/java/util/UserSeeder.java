package util;

import config.Database;
import dao.UserDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

public final class UserSeeder {

    /**
     * Memastikan kolom profil tersedia dan akun demo ada di database.
     * Penting: jika akun sudah ada dengan hash password yang valid,
     * password TIDAK ditimpa ulang agar perubahan password dari fitur
     * Profil Saya tetap tersimpan setelah restart aplikasi.
     */
    public static void ensureDemoUsers() throws SQLException {
        new UserDAO().ensureProfileColumns();
        seedIfMissing("admin", "Admin@123", "ADMIN", "Administrator SIKURSUS", "admin@sikursus.test", "081234567890");
        seedIfMissing("operator", "Operator@123", "OPERATOR", "Operator SIKURSUS", "operator@sikursus.test", "081234567891");
    }

    private static void seedIfMissing(
            String username, String password, String role,
            String namaLengkap, String email, String noHp) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT password_hash, aktif FROM users WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    boolean hashValidFormat = storedHash != null && storedHash.split(":").length == 3;
                    if (!hashValidFormat) {
                        try (PreparedStatement up = conn.prepareStatement(
                                "UPDATE users SET password_hash=?, role=?, aktif=1 WHERE username=?")) {
                            up.setString(1, PasswordUtil.hash(password.toCharArray()));
                            up.setString(2, role);
                            up.setString(3, username);
                            up.executeUpdate();
                        }
                    }
                    return;
                }
            }
        }
        seed(username, password.toCharArray(), role, namaLengkap, email, noHp);
    }

    private UserSeeder() {}

    public static void main(String[] args) {
        try {
            ensureDemoUsers();
            System.out.println("User demo siap. Jalankan aplikasi lalu login.");
        } catch (SQLException ex) {
            System.err.println("Gagal membuat user demo: " + ex.getMessage());
        }
    }

    private static void seed(
            String username, char[] password, String role,
            String namaLengkap, String email, String noHp) throws SQLException {
        String sql = "INSERT IGNORE INTO users "
                + "(username, password_hash, role, aktif, nama_lengkap, email, no_hp) "
                + "VALUES (?, ?, ?, 1, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            ps.setString(3, role);
            ps.setString(4, namaLengkap);
            ps.setString(5, email);
            ps.setString(6, noHp);
            ps.executeUpdate();
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
