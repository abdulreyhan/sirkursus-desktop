package dao;

import config.Database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO relasional untuk tabel pendaftaran (JOIN peserta, kelas, kursus, instruktur).
 */
public class PendaftaranDAO {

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

    /**
     * Mengambil semua data pendaftaran hasil JOIN 5 tabel.
     * Urutan kolom: [0] id_pendaftaran, [1] nim, [2] nama_peserta,
     * [3] nama_kelas, [4] tanggal_daftar, [5] status_pendaftaran,
     * [6] nama_kursus, [7] nama_instruktur.
     */
    public List<Object[]> findAllJoined() throws SQLException {
        List<Object[]> rows = new ArrayList<Object[]>();
        String sql = "SELECT "
                + "p.id_pendaftaran, "
                + "ps.nim, "
                + "ps.nama AS nama_peserta, "
                + "kls.nama_kelas, "
                + "p.tanggal_daftar, "
                + "p.status AS status_pendaftaran, "
                + "krs.nama_kursus, "
                + "ins.nama AS nama_instruktur "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "INNER JOIN instruktur ins ON kls.id_instruktur = ins.id_instruktur "
                + "ORDER BY p.id_pendaftaran ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getInt("id_pendaftaran"),
                    rs.getString("nim"),
                    rs.getString("nama_peserta"),
                    rs.getString("nama_kelas"),
                    rs.getDate("tanggal_daftar"),
                    rs.getString("status_pendaftaran"),
                    rs.getString("nama_kursus"),
                    rs.getString("nama_instruktur")
                });
            }
        }
        return rows;
    }

    public List<ComboItem> findPesertaOptions() throws SQLException {
        List<ComboItem> list = new ArrayList<ComboItem>();
        String sql = "SELECT id_peserta, nim, nama FROM peserta ORDER BY nama ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_peserta");
                String label = rs.getString("nim") + " - " + rs.getString("nama");
                list.add(new ComboItem(id, label));
            }
        }
        return list;
    }

    public List<ComboItem> findKelasOptions() throws SQLException {
        List<ComboItem> list = new ArrayList<ComboItem>();
        String sql = "SELECT kls.id_kelas, kls.nama_kelas, krs.nama_kursus "
                + "FROM kelas kls "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "ORDER BY kls.nama_kelas ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_kelas");
                String label = rs.getString("nama_kelas") + " (" + rs.getString("nama_kursus") + ")";
                list.add(new ComboItem(id, label));
            }
        }
        return list;
    }

    public boolean insert(int idPeserta, int idKelas, Date tanggalDaftar, String status) throws SQLException {
        String sql = "INSERT INTO pendaftaran (id_peserta, id_kelas, tanggal_daftar, status) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeserta);
            ps.setInt(2, idKelas);
            ps.setDate(3, tanggalDaftar);
            ps.setString(4, status);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int idPendaftaran, String status) throws SQLException {
        String sql = "UPDATE pendaftaran SET status = ? WHERE id_pendaftaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, idPendaftaran);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPendaftaran) throws SQLException {
        String sql = "DELETE FROM pendaftaran WHERE id_pendaftaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            return ps.executeUpdate() > 0;
        }
    }
}
