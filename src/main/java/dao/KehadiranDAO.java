package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;

/**
 * DAO untuk tabel kehadiran (UAS III).
 * Data ditampilkan lewat JOIN ke pendaftaran, peserta, kelas, dan kursus.
 */
public class KehadiranDAO {

    public static class ComboItem {
        private final int id;
        private final String label;

        public ComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final String DDL =
            "CREATE TABLE IF NOT EXISTS kehadiran ("
            + "id_kehadiran INT(11) NOT NULL AUTO_INCREMENT, "
            + "id_pendaftaran INT(11) NOT NULL, "
            + "pertemuan INT(11) NOT NULL, "
            + "tanggal DATE NOT NULL, "
            + "status ENUM('HADIR','IZIN','SAKIT','ALPA') NOT NULL DEFAULT 'HADIR', "
            + "keterangan VARCHAR(255) DEFAULT NULL, "
            + "PRIMARY KEY (id_kehadiran), "
            + "UNIQUE KEY uk_kehadiran_pertemuan (id_pendaftaran, pertemuan), "
            + "CONSTRAINT fk_kehadiran_pendaftaran FOREIGN KEY (id_pendaftaran) "
            + "REFERENCES pendaftaran (id_pendaftaran) ON DELETE CASCADE ON UPDATE CASCADE, "
            + "CONSTRAINT chk_kehadiran_pertemuan CHECK (pertemuan >= 1)"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";

    private static boolean tabelSiap = false;

    /**
     * Pengaman: membuat tabel kehadiran bila belum ada (cukup sekali per sesi aplikasi),
     * sehingga fitur tetap jalan walaupun skrip SQL belum sempat diimpor.
     */
    private static synchronized void pastikanTabel(Connection conn) throws SQLException {
        if (tabelSiap) {
            return;
        }
        try (Statement st = conn.createStatement()) {
            st.execute(DDL);
        }
        tabelSiap = true;
    }

    /**
     * Urutan kolom: [0] id_kehadiran, [1] id_pendaftaran, [2] nim, [3] nama_peserta,
     * [4] nama_kelas, [5] nama_kursus, [6] pertemuan, [7] tanggal, [8] status, [9] keterangan.
     */
    public List<Object[]> findAllJoined() throws SQLException {
        List<Object[]> rows = new ArrayList<Object[]>();
        String sql = "SELECT k.id_kehadiran, k.id_pendaftaran, ps.nim, "
                + "ps.nama AS nama_peserta, kls.nama_kelas, krs.nama_kursus, "
                + "k.pertemuan, k.tanggal, k.status, k.keterangan "
                + "FROM kehadiran k "
                + "INNER JOIN pendaftaran p ON k.id_pendaftaran = p.id_pendaftaran "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "ORDER BY kls.nama_kelas, k.pertemuan, ps.nama";
        try (Connection conn = Database.getConnection()) {
            pastikanTabel(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getInt("id_kehadiran"),
                        rs.getInt("id_pendaftaran"),
                        rs.getString("nim"),
                        rs.getString("nama_peserta"),
                        rs.getString("nama_kelas"),
                        rs.getString("nama_kursus"),
                        rs.getInt("pertemuan"),
                        rs.getDate("tanggal"),
                        rs.getString("status"),
                        rs.getString("keterangan")
                    });
                }
            }
        }
        return rows;
    }

    public List<ComboItem> findPendaftaranOptions() throws SQLException {
        List<ComboItem> list = new ArrayList<ComboItem>();
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama, kls.nama_kelas "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "ORDER BY kls.nama_kelas, ps.nama";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_pendaftaran");
                String label = rs.getString("nim") + " - " + rs.getString("nama")
                        + " (" + rs.getString("nama_kelas") + ") [#" + id + "]";
                list.add(new ComboItem(id, label));
            }
        }
        return list;
    }

    /**
     * Cek apakah pertemuan tersebut sudah tercatat untuk pendaftaran yang sama.
     * idKecuali dipakai saat Ubah agar baris yang sedang diedit tidak dianggap duplikat
     * (isi 0 untuk Simpan baru).
     */
    public boolean sudahAda(int idPendaftaran, int pertemuan, int idKecuali) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kehadiran "
                + "WHERE id_pendaftaran = ? AND pertemuan = ? AND id_kehadiran <> ?";
        try (Connection conn = Database.getConnection()) {
            pastikanTabel(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPendaftaran);
                ps.setInt(2, pertemuan);
                ps.setInt(3, idKecuali);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            }
        }
    }

    public boolean insert(Kehadiran k) throws SQLException {
        String sql = "INSERT INTO kehadiran (id_pendaftaran, pertemuan, tanggal, status, keterangan) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection()) {
            pastikanTabel(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, k.getIdPendaftaran());
                ps.setInt(2, k.getPertemuan());
                ps.setDate(3, k.getTanggal());
                ps.setString(4, k.getStatus());
                ps.setString(5, k.getKeterangan());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean update(Kehadiran k) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran = ?, pertemuan = ?, tanggal = ?, "
                + "status = ?, keterangan = ? WHERE id_kehadiran = ?";
        try (Connection conn = Database.getConnection()) {
            pastikanTabel(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, k.getIdPendaftaran());
                ps.setInt(2, k.getPertemuan());
                ps.setDate(3, k.getTanggal());
                ps.setString(4, k.getStatus());
                ps.setString(5, k.getKeterangan());
                ps.setInt(6, k.getIdKehadiran());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean delete(int idKehadiran) throws SQLException {
        String sql = "DELETE FROM kehadiran WHERE id_kehadiran = ?";
        try (Connection conn = Database.getConnection()) {
            pastikanTabel(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idKehadiran);
                return ps.executeUpdate() > 0;
            }
        }
    }
}
