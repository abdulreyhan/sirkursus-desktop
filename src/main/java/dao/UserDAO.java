package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;
import model.User;
import util.PasswordUtil;

/**
 * DAO untuk autentikasi, pembacaan profil, pembaruan profil, dan ganti password user.
 */
public class UserDAO {

    /**
     * Memastikan kolom profil (nama_lengkap, email, no_hp, foto_profil) tersedia
     * pada tabel users sehingga aplikasi tetap berjalan mulus meski migrasi SQL
     * manual belum dijalankan.
     */
    public void ensureProfileColumns() throws SQLException {
        Set<String> existing = new HashSet<String>();
        String checkSql = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users'";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(checkSql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                existing.add(rs.getString("COLUMN_NAME").toLowerCase());
            }
            if (existing.isEmpty()) {
                return;
            }
            try (Statement st = conn.createStatement()) {
                if (!existing.contains("nama_lengkap")) {
                    st.executeUpdate("ALTER TABLE users ADD COLUMN nama_lengkap VARCHAR(100) DEFAULT NULL");
                }
                if (!existing.contains("email")) {
                    st.executeUpdate("ALTER TABLE users ADD COLUMN email VARCHAR(120) DEFAULT NULL");
                }
                if (!existing.contains("no_hp")) {
                    st.executeUpdate("ALTER TABLE users ADD COLUMN no_hp VARCHAR(25) DEFAULT NULL");
                }
                if (!existing.contains("foto_profil")) {
                    st.executeUpdate("ALTER TABLE users ADD COLUMN foto_profil VARCHAR(255) DEFAULT NULL");
                }
            }
        }
    }

    public User authenticate(String username, char[] password) throws SQLException {
        ensureProfileColumns();
        String sql = "SELECT id_user, username, password_hash, role, aktif, "
                + "nama_lengkap, email, no_hp, foto_profil "
                + "FROM users WHERE username=? AND aktif=1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public User findById(int idUser) throws SQLException {
        ensureProfileColumns();
        String sql = "SELECT id_user, username, role, aktif, "
                + "nama_lengkap, email, no_hp, foto_profil "
                + "FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public boolean updateProfile(int idUser, String namaLengkap, String email,
                                 String noHp, String fotoProfil) throws SQLException {
        ensureProfileColumns();
        String sql = "UPDATE users SET nama_lengkap=?, email=?, no_hp=?, foto_profil=? "
                + "WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emptyToNull(namaLengkap));
            ps.setString(2, emptyToNull(email));
            ps.setString(3, emptyToNull(noHp));
            ps.setString(4, emptyToNull(fotoProfil));
            ps.setInt(5, idUser);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean verifyPassword(int idUser, char[] plainPassword) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return PasswordUtil.verify(plainPassword, rs.getString("password_hash"));
                }
            }
        }
        return false;
    }

    public boolean updatePassword(int idUser, char[] newPassword) throws SQLException {
        String hashed = PasswordUtil.hash(newPassword);
        String sql = "UPDATE users SET password_hash=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashed);
            ps.setInt(2, idUser);
            return ps.executeUpdate() > 0;
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id_user"),
                rs.getString("username"),
                rs.getString("role"),
                rs.getBoolean("aktif"),
                rs.getString("nama_lengkap"),
                rs.getString("email"),
                rs.getString("no_hp"),
                rs.getString("foto_profil")
        );
    }

    private String emptyToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
