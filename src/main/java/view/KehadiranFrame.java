package view;

import dao.KehadiranDAO;
import dao.KehadiranDAO.ComboItem;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Date;
import java.sql.SQLException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;

/**
 * Form Modul Kehadiran (UAS III): mencatat kehadiran peserta pada setiap pertemuan kelas.
 * Semua akses database melalui KehadiranDAO.
 */
public class KehadiranFrame extends JFrame {

    // Indeks kolom pada model tabel
    private static final int COL_ID = 0;
    private static final int COL_ID_PENDAFTARAN = 1;
    private static final int COL_PERTEMUAN = 6;
    private static final int COL_TANGGAL = 7;
    private static final int COL_STATUS = 8;
    private static final int COL_KETERANGAN = 9;

    private final KehadiranDAO dao = new KehadiranDAO();

    private JTable tblKehadiran;
    private DefaultTableModel tableModel;

    private JComboBox<ComboItem> cbPendaftaran;
    private JSpinner spnPertemuan;
    private JTextField txtTanggal;
    private JComboBox<String> cbStatus;
    private JTextField txtKeterangan;

    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;

    private final Color accentColor = new Color(224, 93, 56);
    private final Color bgColor = new Color(248, 250, 252);
    private final Color textDark = new Color(30, 41, 59);

    public KehadiranFrame() {
        setTitle("SIKURSUS Desktop - Kehadiran Peserta");
        setSize(1020, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        loadOptions();
        loadTable();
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
        JLabel lblTitle = new JLabel("Kehadiran Peserta per Pertemuan");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(textDark);
        JLabel lblSub = new JLabel("Catat kehadiran peserta pada setiap pertemuan kelas. "
                + "Klik baris tabel untuk mengubah atau menghapus data.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(100, 116, 139));
        JPanel titleBox = new JPanel(new BorderLayout(0, 4));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle, BorderLayout.NORTH);
        titleBox.add(lblSub, BorderLayout.SOUTH);
        header.add(titleBox, BorderLayout.WEST);

        // 2. Form input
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
        spnPertemuan = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        txtTanggal = new JTextField(LocalDate.now().toString(), 10);
        cbStatus = new JComboBox<String>(Kehadiran.DAFTAR_STATUS);
        txtKeterangan = new JTextField(30);

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        formPanel.add(new JLabel("Peserta / Pendaftaran:"), gc);
        gc.gridx = 1; gc.gridwidth = 3; gc.weightx = 1.0;
        formPanel.add(cbPendaftaran, gc);

        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        formPanel.add(new JLabel("Pertemuan ke-:"), gc);
        gc.gridx = 1; gc.weightx = 0.5;
        formPanel.add(spnPertemuan, gc);
        gc.gridx = 2; gc.weightx = 0;
        formPanel.add(new JLabel("Tanggal (yyyy-MM-dd):"), gc);
        gc.gridx = 3; gc.weightx = 0.5;
        formPanel.add(txtTanggal, gc);

        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0;
        formPanel.add(new JLabel("Status:"), gc);
        gc.gridx = 1; gc.weightx = 0.5;
        formPanel.add(cbStatus, gc);
        gc.gridx = 2; gc.weightx = 0;
        formPanel.add(new JLabel("Keterangan:"), gc);
        gc.gridx = 3; gc.weightx = 0.5;
        formPanel.add(txtKeterangan, gc);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttonBar.setOpaque(false);
        btnSimpan = createButton("Simpan", accentColor, Color.WHITE);
        btnUbah = createButton("Ubah", new Color(59, 130, 246), Color.WHITE);
        btnHapus = createButton("Hapus", new Color(220, 38, 38), Color.WHITE);
        btnReset = createButton("Reset", new Color(100, 116, 139), Color.WHITE);
        buttonBar.add(btnSimpan);
        buttonBar.add(btnUbah);
        buttonBar.add(btnHapus);
        buttonBar.add(btnReset);

        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 4; gc.weightx = 1.0;
        formPanel.add(buttonBar, gc);

        // 3. Tabel
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "ID Pendaftaran", "NIM", "Peserta", "Kelas", "Kursus",
                    "Pertemuan", "Tanggal", "Status", "Keterangan"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblKehadiran = new JTable(tableModel);
        tblKehadiran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKehadiran.setRowHeight(26);
        tblKehadiran.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblKehadiran.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblKehadiran.getColumnModel().getColumn(COL_ID).setPreferredWidth(45);
        tblKehadiran.getColumnModel().getColumn(COL_PERTEMUAN).setPreferredWidth(80);
        tblKehadiran.getColumnModel().getColumn(COL_STATUS)
                .setCellRenderer(new StatusRenderer());
        // ID Pendaftaran disembunyikan dari tampilan, tetapi tetap ada di model untuk mengisi form
        tblKehadiran.removeColumn(tblKehadiran.getColumnModel().getColumn(COL_ID_PENDAFTARAN));

        JScrollPane scrollPane = new JScrollPane(tblKehadiran);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
        setContentPane(root);

        // Listeners
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> reset());
        tblKehadiran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 20, 30));
        return btn;
    }

    // ------------------------------------------------------------------
    // Memuat data
    // ------------------------------------------------------------------

    private void loadOptions() {
        try {
            cbPendaftaran.removeAllItems();
            for (ComboItem item : dao.findPendaftaranOptions()) {
                cbPendaftaran.addItem(item);
            }
        } catch (SQLException ex) {
            tampilkanErrorDb("Gagal memuat daftar peserta/pendaftaran", ex);
        }
    }

    private void loadTable() {
        try {
            List<Object[]> rows = dao.findAllJoined();
            tableModel.setRowCount(0);
            for (Object[] row : rows) {
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            tampilkanErrorDb("Gagal memuat data kehadiran", ex);
        }
    }

    private void isiFormDariTabel() {
        int viewRow = tblKehadiran.getSelectedRow();
        if (viewRow == -1) {
            return;
        }
        int row = tblKehadiran.convertRowIndexToModel(viewRow);

        int idPendaftaran = ((Number) tableModel.getValueAt(row, COL_ID_PENDAFTARAN)).intValue();
        for (int i = 0; i < cbPendaftaran.getItemCount(); i++) {
            if (cbPendaftaran.getItemAt(i).getId() == idPendaftaran) {
                cbPendaftaran.setSelectedIndex(i);
                break;
            }
        }
        spnPertemuan.setValue(((Number) tableModel.getValueAt(row, COL_PERTEMUAN)).intValue());
        txtTanggal.setText(String.valueOf(tableModel.getValueAt(row, COL_TANGGAL)));
        cbStatus.setSelectedItem(tableModel.getValueAt(row, COL_STATUS));
        Object ket = tableModel.getValueAt(row, COL_KETERANGAN);
        txtKeterangan.setText(ket == null ? "" : ket.toString());
    }

    // ------------------------------------------------------------------
    // Aksi tombol
    // ------------------------------------------------------------------

    private void simpan() {
        Kehadiran k = bacaForm(0);
        if (k == null) {
            return;
        }
        try {
            if (dao.sudahAda(k.getIdPendaftaran(), k.getPertemuan(), 0)) {
                pesanDuplikat();
                return;
            }
            if (dao.insert(k)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil disimpan.");
                reset();
            }
        } catch (SQLException ex) {
            tampilkanErrorDb("Gagal menyimpan data kehadiran", ex);
        }
    }

    private void ubah() {
        int id = idTerpilih();
        if (id == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu data kehadiran pada tabel yang akan diubah.");
            return;
        }
        Kehadiran k = bacaForm(id);
        if (k == null) {
            return;
        }
        try {
            if (dao.sudahAda(k.getIdPendaftaran(), k.getPertemuan(), id)) {
                pesanDuplikat();
                return;
            }
            if (dao.update(k)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil diubah.");
                reset();
            }
        } catch (SQLException ex) {
            tampilkanErrorDb("Gagal mengubah data kehadiran", ex);
        }
    }

    private void hapus() {
        int id = idTerpilih();
        if (id == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu data kehadiran pada tabel yang akan dihapus.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus data kehadiran ID " + id + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(id)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil dihapus.");
                reset();
            }
        } catch (SQLException ex) {
            tampilkanErrorDb("Gagal menghapus data kehadiran", ex);
        }
    }

    /** Mengosongkan form ke nilai awal, melepas pilihan tabel, dan memuat ulang data. */
    private void reset() {
        tblKehadiran.clearSelection();
        if (cbPendaftaran.getItemCount() > 0) {
            cbPendaftaran.setSelectedIndex(0);
        }
        spnPertemuan.setValue(1);
        txtTanggal.setText(LocalDate.now().toString());
        cbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
        loadTable();
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    /** Mengembalikan id_kehadiran baris terpilih, atau -1 bila belum ada yang dipilih. */
    private int idTerpilih() {
        int viewRow = tblKehadiran.getSelectedRow();
        if (viewRow == -1) {
            return -1;
        }
        int row = tblKehadiran.convertRowIndexToModel(viewRow);
        return ((Number) tableModel.getValueAt(row, COL_ID)).intValue();
    }

    /**
     * Membaca dan memvalidasi isi form. Mengembalikan null (setelah menampilkan pesan)
     * bila ada isian yang tidak valid.
     */
    private Kehadiran bacaForm(int idKehadiran) {
        ComboItem pendaftaran = (ComboItem) cbPendaftaran.getSelectedItem();
        if (pendaftaran == null) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada data pendaftaran. Daftarkan peserta ke kelas terlebih dahulu.");
            return null;
        }

        try {
            spnPertemuan.commitEdit();
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Pertemuan harus berupa angka bulat.");
            spnPertemuan.requestFocus();
            return null;
        }
        int pertemuan = ((Number) spnPertemuan.getValue()).intValue();

        Date tanggal;
        try {
            tanggal = Date.valueOf(LocalDate.parse(txtTanggal.getText().trim()));
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal tidak valid. Gunakan yyyy-MM-dd (contoh: 2026-11-02).");
            txtTanggal.requestFocus();
            return null;
        }

        try {
            return new Kehadiran(idKehadiran, pendaftaran.getId(), pertemuan, tanggal,
                    (String) cbStatus.getSelectedItem(), txtKeterangan.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return null;
        }
    }

    private void pesanDuplikat() {
        JOptionPane.showMessageDialog(this,
                "Kehadiran untuk peserta dan pertemuan tersebut sudah tercatat.\n"
                + "Pilih barisnya pada tabel lalu gunakan tombol Ubah.",
                "Data Ganda", JOptionPane.WARNING_MESSAGE);
    }

    private void tampilkanErrorDb(String judul, SQLException ex) {
        JOptionPane.showMessageDialog(this,
                judul + ": " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Memberi warna pada kolom status agar mudah dibaca. */
    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                String s = value == null ? "" : value.toString();
                if (Kehadiran.HADIR.equals(s)) {
                    c.setForeground(new Color(22, 163, 74));
                } else if (Kehadiran.IZIN.equals(s)) {
                    c.setForeground(new Color(37, 99, 235));
                } else if (Kehadiran.SAKIT.equals(s)) {
                    c.setForeground(new Color(202, 138, 4));
                } else if (Kehadiran.ALPA.equals(s)) {
                    c.setForeground(new Color(220, 38, 38));
                } else {
                    c.setForeground(table.getForeground());
                }
            }
            return c;
        }
    }
}
