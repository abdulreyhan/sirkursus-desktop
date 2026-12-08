package view;

import dao.PembayaranDAO;
import dao.PembayaranDAO.ComboItem;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import report.ReportService;

/**
 * Form Transaksi Pembayaran & Cetak Laporan Rentang Tanggal (Pertemuan 13 - Tahap 8).
 */
public class PembayaranFrame extends JFrame {

    private final PembayaranDAO dao = new PembayaranDAO();

    private JTable tblPembayaran;
    private DefaultTableModel tableModel;

    // Input filter laporan rentang tanggal
    private JTextField txtTanggalAwal;
    private JTextField txtTanggalAkhir;
    private JButton btnFilter;
    private JButton btnResetFilter;
    private JButton btnCetakLaporan;

    // Input CRUD pembayaran
    private JComboBox<ComboItem> cbPendaftaran;
    private JTextField txtTanggalBayar;
    private JTextField txtNominal;
    private JComboBox<String> cbMetode;
    private JComboBox<String> cbStatus;
    private JButton btnSimpan;
    private JButton btnUbahStatus;
    private JButton btnHapus;
    private JButton btnCetakKuitansi;

    private final Color accentColor = new Color(224, 93, 56);
    private final Color tealColor = new Color(13, 148, 136);
    private final Color bgColor = new Color(248, 250, 252);
    private final Color textDark = new Color(30, 41, 59);

    public PembayaranFrame() {
        setTitle("SIKURSUS Desktop - Pembayaran & Laporan Periode");
        setSize(1020, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        loadOptions();
        loadTableAll();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(bgColor);
        root.setBorder(new EmptyBorder(16, 20, 16, 20));

        // 1. Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel lblTitle = new JLabel("Transaksi Pembayaran & Laporan Rentang Tanggal");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(textDark);

        JLabel lblSub = new JLabel("Masukkan rentang tanggal (format yyyy-MM-dd) untuk memfilter atau mencetak laporan pembayaran.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(100, 116, 139));

        JPanel titleBox = new JPanel(new BorderLayout(0, 4));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle, BorderLayout.NORTH);
        titleBox.add(lblSub, BorderLayout.SOUTH);
        header.add(titleBox, BorderLayout.WEST);

        // 2. Panel Filter & Cetak Laporan Rentang Tanggal (Tahap 8E & 8F)
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterPanel.setBackground(new Color(240, 253, 250));
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(153, 246, 228)),
                new EmptyBorder(6, 10, 6, 10)
        ));

        txtTanggalAwal = new JTextField("2026-11-01", 10);
        txtTanggalAkhir = new JTextField("2026-11-30", 10);
        btnFilter = createButton("Filter Tabel", new Color(59, 130, 246), Color.WHITE);
        btnResetFilter = createButton("Tampilkan Semua", new Color(100, 116, 139), Color.WHITE);
        btnCetakLaporan = createButton("Cetak Laporan Pembayaran", tealColor, Color.WHITE);

        JLabel lblPeriode = new JLabel("Periode Laporan:");
        lblPeriode.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPeriode.setForeground(textDark);

        filterPanel.add(lblPeriode);
        filterPanel.add(new JLabel("Dari:"));
        filterPanel.add(txtTanggalAwal);
        filterPanel.add(new JLabel("Sampai:"));
        filterPanel.add(txtTanggalAkhir);
        filterPanel.add(btnFilter);
        filterPanel.add(btnResetFilter);
        filterPanel.add(btnCetakLaporan);

        // 3. Panel Form Input Pembayaran
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(12, 16, 12, 16)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        cbPendaftaran = new JComboBox<ComboItem>();
        txtTanggalBayar = new JTextField(LocalDate.now().toString(), 10);
        txtNominal = new JTextField("500000", 10);
        cbMetode = new JComboBox<String>(new String[]{"TRANSFER", "QRIS", "TUNAI"});
        cbStatus = new JComboBox<String>(new String[]{"LUNAS", "MENUNGGU", "BATAL"});

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        formPanel.add(new JLabel("Pendaftaran:"), gc);
        gc.gridx = 1; gc.gridwidth = 3; gc.weightx = 1.0;
        formPanel.add(cbPendaftaran, gc);

        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        formPanel.add(new JLabel("Tgl Bayar (yyyy-MM-dd):"), gc);
        gc.gridx = 1; gc.weightx = 0.5;
        formPanel.add(txtTanggalBayar, gc);

        gc.gridx = 2; gc.weightx = 0;
        formPanel.add(new JLabel("Nominal (Rp):"), gc);
        gc.gridx = 3; gc.weightx = 0.5;
        formPanel.add(txtNominal, gc);

        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0;
        formPanel.add(new JLabel("Metode:"), gc);
        gc.gridx = 1; gc.weightx = 0.5;
        formPanel.add(cbMetode, gc);

        gc.gridx = 2; gc.weightx = 0;
        formPanel.add(new JLabel("Status:"), gc);
        gc.gridx = 3; gc.weightx = 0.5;
        formPanel.add(cbStatus, gc);

        JPanel crudBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        crudBar.setOpaque(false);
        btnSimpan = createButton("Simpan Pembayaran", accentColor, Color.WHITE);
        btnUbahStatus = createButton("Ubah Status", new Color(59, 130, 246), Color.WHITE);
        btnHapus = createButton("Hapus", new Color(220, 38, 38), Color.WHITE);
        crudBar.add(btnSimpan);
        crudBar.add(btnUbahStatus);
        btnCetakKuitansi = createButton("Cetak Kuitansi", tealColor, Color.WHITE);
        crudBar.add(btnHapus);
        crudBar.add(btnCetakKuitansi);

        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 4; gc.weightx = 1.0;
        formPanel.add(crudBar, gc);

        // 4. Tabel Pembayaran
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Tanggal", "NIM", "Peserta", "Kelas", "Kursus", "Nominal", "Metode", "Status"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPembayaran = new JTable(tableModel);
        tblPembayaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPembayaran.setRowHeight(26);
        tblPembayaran.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblPembayaran.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblPembayaran.getColumnModel().getColumn(0).setPreferredWidth(45);

        JScrollPane scrollPane = new JScrollPane(tblPembayaran);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JPanel topControls = new JPanel(new BorderLayout(0, 10));
        topControls.setOpaque(false);
        topControls.add(filterPanel, BorderLayout.NORTH);
        topControls.add(formPanel, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(topControls, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
        setContentPane(root);

        // Listeners
        btnFilter.addActionListener(e -> filterTabel());
        btnResetFilter.addActionListener(e -> loadTableAll());
        btnCetakLaporan.addActionListener(e -> cetakLaporanPeriode());
        btnSimpan.addActionListener(e -> simpanPembayaran());
        btnUbahStatus.addActionListener(e -> ubahStatusTerpilih());
        btnHapus.addActionListener(e -> hapusTerpilih());
        btnCetakKuitansi.addActionListener(e -> cetakKuitansiTerpilih());
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 14, 30));
        return btn;
    }

    private void loadOptions() {
        try {
            cbPendaftaran.removeAllItems();
            for (ComboItem item : dao.findPendaftaranOptions()) {
                cbPendaftaran.addItem(item);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat daftar pendaftaran: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillTable(List<Object[]> rows) {
        tableModel.setRowCount(0);
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
    }

    private void loadTableAll() {
        try {
            fillTable(dao.findAllJoined());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data pembayaran: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Validasi rentang tanggal sesuai Panduan Pertemuan 13 Tahap 8F.
     * Mengembalikan array [tanggalAwal, tanggalAkhir] atau null jika tidak valid.
     */
    private Date[] parseDanValidasiRentangTanggal() {
        String awalStr = txtTanggalAwal.getText().trim();
        String akhirStr = txtTanggalAkhir.getText().trim();

        if (awalStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal awal tidak boleh kosong.");
            txtTanggalAwal.requestFocus();
            return null;
        }
        if (akhirStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal akhir tidak boleh kosong.");
            txtTanggalAkhir.requestFocus();
            return null;
        }

        Date tanggalAwal;
        Date tanggalAkhir;
        try {
            tanggalAwal = Date.valueOf(awalStr);
            tanggalAkhir = Date.valueOf(akhirStr);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal tidak valid. Gunakan format yyyy-MM-dd (contoh: 2026-11-01).");
            return null;
        }

        if (tanggalAwal.after(tanggalAkhir)) {
            JOptionPane.showMessageDialog(this,
                    "Tanggal awal tidak boleh setelah tanggal akhir.");
            return null;
        }

        return new Date[]{tanggalAwal, tanggalAkhir};
    }

    private void filterTabel() {
        Date[] rentang = parseDanValidasiRentangTanggal();
        if (rentang == null) {
            return;
        }
        try {
            List<Object[]> rows = dao.findByDateRange(rentang[0], rentang[1]);
            fillTable(rows);
            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Tidak ada transaksi pembayaran pada rentang "
                        + rentang[0] + " s.d. " + rentang[1] + ".");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memfilter data pembayaran: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetakLaporanPeriode() {
        Date[] rentang = parseDanValidasiRentangTanggal();
        if (rentang == null) {
            return;
        }
        ReportService.cetakPembayaran(this, rentang[0], rentang[1]);
    }

    /** UAS II: cetak kuitansi hanya untuk satu pembayaran yang dipilih di JTable. */
    private void cetakKuitansiTerpilih() {
        int row = tblPembayaran.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu pembayaran pada tabel terlebih dahulu.",
                    "Cetak Kuitansi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int idPembayaran = Integer.parseInt(
                tblPembayaran.getValueAt(row, 0).toString());
        ReportService.cetakKuitansi(this, idPembayaran);
    }

    private void simpanPembayaran() {
        ComboItem pendaftaran = (ComboItem) cbPendaftaran.getSelectedItem();
        if (pendaftaran == null) {
            JOptionPane.showMessageDialog(this, "Data pendaftaran harus tersedia terlebih dahulu.");
            return;
        }
        Date tglBayar;
        try {
            tglBayar = Date.valueOf(txtTanggalBayar.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal bayar harus yyyy-MM-dd.");
            return;
        }
        BigDecimal nominal;
        try {
            nominal = new BigDecimal(txtNominal.getText().trim());
            if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Nominal harus lebih besar dari 0.");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nominal harus berupa angka yang valid.");
            return;
        }

        try {
            if (dao.insert(
                    pendaftaran.getId(),
                    tglBayar,
                    nominal,
                    (String) cbMetode.getSelectedItem(),
                    (String) cbStatus.getSelectedItem())) {
                JOptionPane.showMessageDialog(this, "Pembayaran berhasil disimpan.");
                loadTableAll();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan pembayaran: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahStatusTerpilih() {
        int row = tblPembayaran.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih satu data pembayaran terlebih dahulu.");
            return;
        }
        int idPembayaran = Integer.parseInt(tblPembayaran.getValueAt(row, 0).toString());
        String statusBaru = (String) cbStatus.getSelectedItem();
        try {
            if (dao.updateStatus(idPembayaran, statusBaru)) {
                JOptionPane.showMessageDialog(this, "Status pembayaran ID " + idPembayaran + " diubah menjadi " + statusBaru + ".");
                loadTableAll();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengubah status pembayaran: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusTerpilih() {
        int row = tblPembayaran.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih satu data pembayaran terlebih dahulu.");
            return;
        }
        int idPembayaran = Integer.parseInt(tblPembayaran.getValueAt(row, 0).toString());
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus data pembayaran ID " + idPembayaran + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(idPembayaran)) {
                JOptionPane.showMessageDialog(this, "Data pembayaran berhasil dihapus.");
                loadTableAll();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menghapus pembayaran: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
