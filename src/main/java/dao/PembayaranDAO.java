package dao;

import config.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO relasional untuk tabel pembayaran (JOIN pendaftaran, peserta, kelas, kursus).
 */
public class PembayaranDAO {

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

    private static final String BASE_JOIN_SQL =
            "SELECT "
            + "pb.id_pembayaran, "
            + "pb.tanggal_bayar, "
            + "ps.nim, "
            + "ps.nama AS nama_peserta, "
            + "kls.nama_kelas, "
            + "krs.nama_kursus, "
            + "pb.nominal, "
            + "pb.metode, "
            + "pb.status AS status_pembayaran "
            + "FROM pembayaran pb "
            + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
            + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus ";

    public List<Object[]> findAllJoined() throws SQLException {
        List<Object[]> rows = new ArrayList<Object[]>();
        String sql = BASE_JOIN_SQL + "ORDER BY pb.tanggal_bayar, pb.id_pembayaran";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(mapRow(rs));
            }
        }
        return rows;
    }

    public List<Object[]> findByDateRange(Date tanggalAwal, Date tanggalAkhir) throws SQLException {
        List<Object[]> rows = new ArrayList<Object[]>();
        String sql = BASE_JOIN_SQL
                + "WHERE pb.tanggal_bayar BETWEEN ? AND ? "
                + "ORDER BY pb.tanggal_bayar, pb.id_pembayaran";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, tanggalAwal);
            ps.setDate(2, tanggalAkhir);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapRow(rs));
                }
            }
        }
        return rows;
    }

    private Object[] mapRow(ResultSet rs) throws SQLException {
        return new Object[]{
            rs.getInt("id_pembayaran"),
            rs.getDate("tanggal_bayar"),
            rs.getString("nim"),
            rs.getString("nama_peserta"),
            rs.getString("nama_kelas"),
            rs.getString("nama_kursus"),
            rs.getBigDecimal("nominal"),
            rs.getString("metode"),
            rs.getString("status_pembayaran")
        };
    }

    public List<ComboItem> findPendaftaranOptions() throws SQLException {
        List<ComboItem> list = new ArrayList<ComboItem>();
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama, kls.nama_kelas "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "ORDER BY p.id_pendaftaran ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_pendaftaran");
                String label = "ID #" + id + " - " + rs.getString("nim")
                        + " " + rs.getString("nama") + " (" + rs.getString("nama_kelas") + ")";
                list.add(new ComboItem(id, label));
            }
        }
        return list;
    }

    public boolean insert(int idPendaftaran, Date tanggalBayar, BigDecimal nominal, String metode, String status)
            throws SQLException {
        String sql = "INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, tanggalBayar);
            ps.setBigDecimal(3, nominal);
            ps.setString(4, metode);
            ps.setString(5, status);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int idPembayaran, String status) throws SQLException {
        String sql = "UPDATE pembayaran SET status = ? WHERE id_pembayaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPembayaran) throws SQLException {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }
}
