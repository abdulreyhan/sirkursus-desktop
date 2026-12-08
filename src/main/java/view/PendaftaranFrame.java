package view;

import dao.PendaftaranDAO;
import dao.PendaftaranDAO.ComboItem;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
 * Form Transaksi Pendaftaran Kursus & Cetak Laporan Terpilih (Pertemuan 13).
 * Kolom 0 JTable memuat id_pendaftaran yang dikirim ke JasperReports melalui Map parameter.
 */
public class PendaftaranFrame extends JFrame {

    private final PendaftaranDAO dao = new PendaftaranDAO();

    private JTable tblPendaftaran;
    private DefaultTableModel tableModel;

    private JComboBox<ComboItem> cbPeserta;
    private JComboBox<ComboItem> cbKelas;
    private JTextField txtTanggalDaftar;
    private JComboBox<String> cbStatus;

    private JButton btnSimpan;
    private JButton btnUbahStatus;
    private JButton btnHapus;
    private JButton btnRefresh;
    private JButton btnCetakTerpilih;
    private JButton btnUjiIdManual;

    private final Color accentColor = new Color(224, 93, 56);
    private final Color tealColor = new Color(13, 148, 136);
    private final Color bgColor = new Color(248, 250, 252);
    private final Color textDark = new Color(30, 41, 59);

    public PendaftaranFrame() {
        setTitle("SIKURSUS Desktop - Pendaftaran Kursus");
        setSize(980, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        loadOptions();
        loadTable();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(bgColor);
        root.setBorder(new EmptyBorder(16, 20, 16, 20));

        // 1. Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel lblTitle = new JLabel("Transaksi Pendaftaran Kursus");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(textDark);

        JLabel lblSub = new JLabel("Pilih satu baris pendaftaran pada tabel lalu klik Cetak Terpilih untuk membuka laporan berparameter.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(100, 116, 139));

        JPanel titleBox = new JPanel(new BorderLayout(0, 4));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle, BorderLayout.NORTH);
        titleBox.add(lblSub, BorderLayout.SOUTH);
        header.add(titleBox, BorderLayout.WEST);

        // 2. Form input CRUD ringkas
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(14, 16, 14, 16)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 6, 5, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        cbPeserta = new JComboBox<ComboItem>();
        cbKelas = new JComboBox<ComboItem>();
        txtTanggalDaftar = new JTextField(LocalDate.now().toString(), 12);
        cbStatus = new JComboBox<String>(new String[]{"DAFTAR", "AKTIF", "SELESAI", "BATAL"});

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        formPanel.add(new JLabel("Peserta:"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        formPanel.add(cbPeserta, gc);

        gc.gridx = 2; gc.weightx = 0;
        formPanel.add(new JLabel("Kelas:"), gc);
        gc.gridx = 3; gc.weightx = 1.0;
        formPanel.add(cbKelas, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        formPanel.add(new JLabel("Tanggal (yyyy-MM-dd):"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        formPanel.add(txtTanggalDaftar, gc);

        gc.gridx = 2; gc.weightx = 0;
        formPanel.add(new JLabel("Status:"), gc);
        gc.gridx = 3; gc.weightx = 1.0;
        formPanel.add(cbStatus, gc);

        // Tombol aksi
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionBar.setOpaque(false);

        btnSimpan = createButton("Simpan Baru", accentColor, Color.WHITE);
        btnUbahStatus = createButton("Ubah Status", new Color(59, 130, 246), Color.WHITE);
        btnHapus = createButton("Hapus", new Color(220, 38, 38), Color.WHITE);
        btnRefresh = createButton("Refresh", new Color(100, 116, 139), Color.WHITE);
        btnCetakTerpilih = createButton("Cetak Terpilih", tealColor, Color.WHITE);
        btnUjiIdManual = createButton("Uji ID Manual", new Color(241, 245, 249), textDark);

        actionBar.add(btnSimpan);
        actionBar.add(btnUbahStatus);
        actionBar.add(btnHapus);
        actionBar.add(btnRefresh);
        actionBar.add(btnCetakTerpilih);
        actionBar.add(btnUjiIdManual);

        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 4; gc.weightx = 1.0;
        formPanel.add(actionBar, gc);

        // 3. Tabel Pendaftaran (Kolom 0 = ID Pendaftaran)
        tableModel = new DefaultTableModel(
                new Object[]{"ID Pendaftaran", "NIM", "Nama Peserta", "Kelas", "Tanggal Daftar", "Status", "Kursus", "Instruktur"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPendaftaran = new JTable(tableModel);
        tblPendaftaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPendaftaran.setRowHeight(26);
        tblPendaftaran.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblPendaftaran.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblPendaftaran.getColumnModel().getColumn(0).setPreferredWidth(95);

        JScrollPane scrollPane = new JScrollPane(tblPendaftaran);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
        setContentPane(root);

        // Listeners
        btnSimpan.addActionListener(e -> simpanPendaftaran());
        btnUbahStatus.addActionListener(e -> ubahStatusTerpilih());
        btnHapus.addActionListener(e -> hapusTerpilih());
        btnRefresh.addActionListener(e -> {
            loadOptions();
            loadTable();
        });
        btnCetakTerpilih.addActionListener(this::btnCetakTerpilihActionPerformed);
        btnUjiIdManual.addActionListener(e -> ujiIdManual());
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 14, 32));
        return btn;
    }

    private void loadOptions() {
        try {
            cbPeserta.removeAllItems();
            for (ComboItem item : dao.findPesertaOptions()) {
                cbPeserta.addItem(item);
            }
            cbKelas.removeAllItems();
            for (ComboItem item : dao.findKelasOptions()) {
                cbKelas.addItem(item);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat pilihan peserta/kelas: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTable() {
        try {
            tableModel.setRowCount(0);
            List<Object[]> rows = dao.findAllJoined();
            for (Object[] row : rows) {
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data pendaftaran: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanPendaftaran() {
        ComboItem peserta = (ComboItem) cbPeserta.getSelectedItem();
        ComboItem kelas = (ComboItem) cbKelas.getSelectedItem();
        String tglText = txtTanggalDaftar.getText().trim();
        String status = (String) cbStatus.getSelectedItem();

        if (peserta == null || kelas == null) {
            JOptionPane.showMessageDialog(this, "Data peserta dan kelas harus tersedia terlebih dahulu.");
            return;
        }
        if (tglText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal daftar tidak boleh kosong (format yyyy-MM-dd).");
            return;
        }
        Date tanggalDaftar;
        try {
            tanggalDaftar = Date.valueOf(tglText);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus yyyy-MM-dd, contoh: 2026-11-01.");
            return;
        }

        try {
            if (dao.insert(peserta.getId(), kelas.getId(), tanggalDaftar, status)) {
                JOptionPane.showMessageDialog(this, "Pendaftaran berhasil disimpan.");
                loadTable();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan pendaftaran: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahStatusTerpilih() {
        int row = tblPendaftaran.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih satu data pendaftaran terlebih dahulu.");
            return;
        }
        int idPendaftaran = Integer.parseInt(tblPendaftaran.getValueAt(row, 0).toString());
        String statusBaru = (String) cbStatus.getSelectedItem();
        try {
            if (dao.updateStatus(idPendaftaran, statusBaru)) {
                JOptionPane.showMessageDialog(this, "Status pendaftaran ID " + idPendaftaran + " diubah menjadi " + statusBaru + ".");
                loadTable();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengubah status: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusTerpilih() {
        int row = tblPendaftaran.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih satu data pendaftaran terlebih dahulu.");
            return;
        }
        int idPendaftaran = Integer.parseInt(tblPendaftaran.getValueAt(row, 0).toString());
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus data pendaftaran ID " + idPendaftaran + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(idPendaftaran)) {
                JOptionPane.showMessageDialog(this, "Data pendaftaran berhasil dihapus.");
                loadTable();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat menghapus (kemungkinan masih direferensikan pembayaran): " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Event tombol Cetak Terpilih (Panduan Pertemuan 13 Tahap 6B & 7C).
     */
    private void btnCetakTerpilihActionPerformed(java.awt.event.ActionEvent evt) {
        int row = tblPendaftaran.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu data pendaftaran terlebih dahulu.");
            return;
        }

        int idPendaftaran = Integer.parseInt(
                tblPendaftaran.getValueAt(row, 0).toString()
        );

        System.out.println("ID terpilih: " + idPendaftaran);
        ReportService.cetakPendaftaran(this, idPendaftaran);
    }

    /**
     * Membantu pengujian Skenario 5 (parameter ID yang tidak ada di database).
     */
    private void ujiIdManual() {
        String input = JOptionPane.showInputDialog(this,
                "Masukkan ID Pendaftaran untuk pengujian (misal 999 untuk uji data kosong):",
                "Uji Parameter ID", JOptionPane.QUESTION_MESSAGE);
        if (input == null) {
            return;
        }
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID tidak boleh kosong.");
            return;
        }
        try {
            int id = Integer.parseInt(trimmed);
            System.out.println("ID uji manual: " + id);
            ReportService.cetakPendaftaran(this, id);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID harus berupa angka bulat.");
        }
    }
}
