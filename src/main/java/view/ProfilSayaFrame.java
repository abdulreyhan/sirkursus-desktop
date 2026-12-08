package view;

import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import util.UserSession;

/**
 * Halaman Profil Saya (UAS I - Fitur User Profile).
 * Data profil diambil langsung dari session user yang sedang login.
 * Menyediakan Bagian A (Edit Profil + Foto Profil) dan Bagian B (Ganti Password).
 */
public class ProfilSayaFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();
    private final Runnable onProfileUpdated;

    private User activeUser;
    private String selectedPhotoPath = "";

    // Komponen Info Akun & Edit Profil (Bagian A)
    private JLabel lblAvatar;
    private JLabel lblPhotoStatus;
    private JButton btnPilihFoto;
    private JButton btnHapusFoto;

    private JTextField txtUsername;
    private JTextField txtRole;
    private JTextField txtStatusAkun;
    private JTextField txtNamaLengkap;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JButton btnSimpanProfil;

    // Komponen Ganti Password (Bagian B)
    private JPasswordField txtPasswordLama;
    private JPasswordField txtPasswordBaru;
    private JPasswordField txtKonfirmasiPassword;
    private JCheckBox chkTampilkanPassword;
    private JButton btnSimpanPassword;

    private final Color accentColor = new Color(224, 93, 56);
    private final Color tealColor = new Color(13, 148, 136);
    private final Color bgColor = new Color(248, 250, 252);
    private final Color textDark = new Color(30, 41, 59);
    private final Color textMuted = new Color(100, 116, 139);
    private final Color borderCol = new Color(226, 232, 240);

    public ProfilSayaFrame() {
        this(null);
    }

    public ProfilSayaFrame(Runnable onProfileUpdated) {
        this.onProfileUpdated = onProfileUpdated;
        setTitle("SIKURSUS Desktop - Profil Saya");
        setSize(900, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        loadSessionProfile();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(bgColor);
        root.setBorder(new EmptyBorder(16, 20, 16, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderCol),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel lblTitle = new JLabel("Profil Saya");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblTitle.setForeground(textDark);

        JLabel lblSub = new JLabel("Kelola informasi akun, foto profil, dan keamanan password akun yang sedang login.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(textMuted);

        JPanel titleBox = new JPanel(new BorderLayout(0, 4));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle, BorderLayout.NORTH);
        titleBox.add(lblSub, BorderLayout.SOUTH);
        header.add(titleBox, BorderLayout.WEST);

        // Konten 2 Kolom: Kiri = Bagian A (Edit Profil), Kanan = Bagian B (Ganti Password)
        JPanel contentGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        contentGrid.setOpaque(false);
        contentGrid.add(buildEditProfilCard());
        contentGrid.add(buildGantiPasswordCard());

        root.add(header, BorderLayout.NORTH);
        root.add(contentGrid, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildEditProfilCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderCol),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel lblSection = new JLabel("Bagian A - Edit Profil");
        lblSection.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblSection.setForeground(textDark);
        card.add(lblSection, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);

        // Baris Foto Profil
        JPanel photoPanel = new JPanel(new BorderLayout(14, 0));
        photoPanel.setOpaque(false);

        lblAvatar = new JLabel("U", SwingConstants.CENTER);
        lblAvatar.setPreferredSize(new Dimension(88, 88));
        lblAvatar.setOpaque(true);
        lblAvatar.setBackground(new Color(255, 241, 236));
        lblAvatar.setForeground(accentColor);
        lblAvatar.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblAvatar.setBorder(BorderFactory.createLineBorder(accentColor, 1));

        JPanel photoActions = new JPanel(new BorderLayout(0, 6));
        photoActions.setOpaque(false);

        JLabel lblFotoTitle = new JLabel("Foto Profil");
        lblFotoTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblFotoTitle.setForeground(textDark);

        lblPhotoStatus = new JLabel("Belum ada foto dipilih");
        lblPhotoStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblPhotoStatus.setForeground(textMuted);

        JPanel photoBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        photoBtnRow.setOpaque(false);
        btnPilihFoto = createButton("Pilih Foto", new Color(59, 130, 246), Color.WHITE);
        btnHapusFoto = createButton("Hapus Foto", new Color(241, 245, 249), textDark);
        photoBtnRow.add(btnPilihFoto);
        photoBtnRow.add(btnHapusFoto);

        JPanel photoTop = new JPanel(new BorderLayout(0, 2));
        photoTop.setOpaque(false);
        photoTop.add(lblFotoTitle, BorderLayout.NORTH);
        photoTop.add(lblPhotoStatus, BorderLayout.SOUTH);

        photoActions.add(photoTop, BorderLayout.NORTH);
        photoActions.add(photoBtnRow, BorderLayout.SOUTH);

        photoPanel.add(lblAvatar, BorderLayout.WEST);
        photoPanel.add(photoActions, BorderLayout.CENTER);

        // Form Fields Profil
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 4, 5, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        txtUsername = createReadOnlyField();
        txtRole = createReadOnlyField();
        txtStatusAkun = createReadOnlyField();
        txtNamaLengkap = new JTextField(18);
        txtEmail = new JTextField(18);
        txtNoHp = new JTextField(18);

        addFormRow(form, gc, 0, "Username", txtUsername);
        addFormRow(form, gc, 1, "Role", txtRole);
        addFormRow(form, gc, 2, "Status Akun", txtStatusAkun);
        addFormRow(form, gc, 3, "Nama Lengkap", txtNamaLengkap);
        addFormRow(form, gc, 4, "Email", txtEmail);
        addFormRow(form, gc, 5, "Nomor HP", txtNoHp);

        body.add(photoPanel, BorderLayout.NORTH);
        body.add(form, BorderLayout.CENTER);
        card.add(body, BorderLayout.CENTER);

        // Footer Tombol Simpan Perubahan
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        btnSimpanProfil = createButton("Simpan Perubahan", accentColor, Color.WHITE);
        btnSimpanProfil.setPreferredSize(new Dimension(170, 34));
        footer.add(btnSimpanProfil);
        card.add(footer, BorderLayout.SOUTH);

        // Listeners
        btnPilihFoto.addActionListener(e -> pilihFotoProfil());
        btnHapusFoto.addActionListener(e -> {
            selectedPhotoPath = "";
            updateAvatarPreview();
        });
        btnSimpanProfil.addActionListener(e -> simpanPerubahanProfil());

        return card;
    }

    private JPanel buildGantiPasswordCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderCol),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setOpaque(false);
        JLabel lblSection = new JLabel("Bagian B - Ganti Password");
        lblSection.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblSection.setForeground(textDark);

        JLabel lblHint = new JLabel("Password baru otomatis di-hash dengan PBKDF2 sebelum disimpan.");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHint.setForeground(textMuted);

        top.add(lblSection, BorderLayout.NORTH);
        top.add(lblHint, BorderLayout.SOUTH);
        card.add(top, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 4, 7, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        txtPasswordLama = new JPasswordField(18);
        txtPasswordBaru = new JPasswordField(18);
        txtKonfirmasiPassword = new JPasswordField(18);
        chkTampilkanPassword = new JCheckBox("Tampilkan password");
        chkTampilkanPassword.setOpaque(false);
        chkTampilkanPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkTampilkanPassword.setForeground(textMuted);

        addFormRow(form, gc, 0, "Password Lama", txtPasswordLama);
        addFormRow(form, gc, 1, "Password Baru", txtPasswordBaru);
        addFormRow(form, gc, 2, "Konfirmasi Password Baru", txtKonfirmasiPassword);

        gc.gridx = 1;
        gc.gridy = 3;
        gc.weightx = 1.0;
        form.add(chkTampilkanPassword, gc);

        // Info aturan validasi
        JLabel lblRules = new JLabel("<html><div style='color:#64748b;font-size:10px;'>"
                + "Validasi aktif:<br>"
                + "&bull; Password lama harus sesuai dengan database<br>"
                + "&bull; Password baru tidak boleh kosong<br>"
                + "&bull; Konfirmasi password harus sama dengan password baru<br>"
                + "&bull; Password baru tidak boleh sama dengan password lama"
                + "</div></html>");
        gc.gridx = 0;
        gc.gridy = 4;
        gc.gridwidth = 2;
        gc.insets = new Insets(14, 4, 4, 4);
        form.add(lblRules, gc);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(form, BorderLayout.NORTH);
        card.add(centerWrap, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        btnSimpanPassword = createButton("Ganti Password", tealColor, Color.WHITE);
        btnSimpanPassword.setPreferredSize(new Dimension(170, 34));
        footer.add(btnSimpanPassword);
        card.add(footer, BorderLayout.SOUTH);

        final char defaultEcho = txtPasswordLama.getEchoChar();
        chkTampilkanPassword.addActionListener(e -> {
            char echo = chkTampilkanPassword.isSelected() ? (char) 0 : defaultEcho;
            txtPasswordLama.setEchoChar(echo);
            txtPasswordBaru.setEchoChar(echo);
            txtKonfirmasiPassword.setEchoChar(echo);
        });
        btnSimpanPassword.addActionListener(e -> prosesGantiPassword());

        return card;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gc, int row, String labelText, javax.swing.JComponent field) {
        gc.gridwidth = 1;
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 0;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(textDark);
        panel.add(lbl, gc);

        gc.gridx = 1;
        gc.weightx = 1.0;
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(field, gc);
    }

    private JTextField createReadOnlyField() {
        JTextField tf = new JTextField(18);
        tf.setEditable(false);
        tf.setBackground(new Color(241, 245, 249));
        tf.setForeground(textDark);
        return tf;
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Memuat data profil user yang sedang login langsung dari UserSession
     * lalu menyegarkannya dari database melalui UserDAO.
     */
    private void loadSessionProfile() {
        User sessionUser = UserSession.getCurrentUser();
        if (sessionUser == null) {
            JOptionPane.showMessageDialog(this,
                    "Session login tidak ditemukan. Silakan login terlebih dahulu.",
                    "Session Tidak Tersedia", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }

        try {
            User fresh = userDAO.findById(sessionUser.getIdUser());
            activeUser = fresh != null ? fresh : sessionUser;
            UserSession.setCurrentUser(activeUser);
        } catch (SQLException ex) {
            activeUser = sessionUser;
            JOptionPane.showMessageDialog(this,
                    "Gagal menyegarkan data profil dari database: " + ex.getMessage(),
                    "Database Warning", JOptionPane.WARNING_MESSAGE);
        }

        txtUsername.setText(activeUser.getUsername());
        txtRole.setText(activeUser.getRole().toUpperCase());
        txtStatusAkun.setText(activeUser.isAktif() ? "AKTIF" : "NONAKTIF");
        txtNamaLengkap.setText(activeUser.getNamaLengkap());
        txtEmail.setText(activeUser.getEmail());
        txtNoHp.setText(activeUser.getNoHp());
        selectedPhotoPath = activeUser.getFotoProfil();
        updateAvatarPreview();
    }

    private void pilihFotoProfil() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Profil");
        chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (PNG, JPG, JPEG)", "png", "jpg", "jpeg"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (file != null && file.exists()) {
                try {
                    // Salin ke folder user_photos di direktori kerja agar path stabil
                    Path targetDir = Paths.get("user_photos");
                    Files.createDirectories(targetDir);
                    String name = file.getName();
                    String ext = ".png";
                    int dot = name.lastIndexOf('.');
                    if (dot > 0) {
                        ext = name.substring(dot).toLowerCase();
                    }
                    Path dest = targetDir.resolve("user_" + activeUser.getIdUser() + "_" + System.currentTimeMillis() + ext);
                    Files.copy(file.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
                    selectedPhotoPath = dest.toAbsolutePath().toString();
                } catch (IOException ex) {
                    // Fallback pakai path asli jika gagal menyalin
                    selectedPhotoPath = file.getAbsolutePath();
                }
                updateAvatarPreview();
            }
        }
    }

    private void updateAvatarPreview() {
        if (selectedPhotoPath != null && !selectedPhotoPath.trim().isEmpty()) {
            File file = new File(selectedPhotoPath);
            if (file.exists() && file.isFile()) {
                ImageIcon raw = new ImageIcon(selectedPhotoPath);
                Image scaled = raw.getImage().getScaledInstance(84, 84, Image.SCALE_SMOOTH);
                lblAvatar.setIcon(new ImageIcon(scaled));
                lblAvatar.setText("");
                lblPhotoStatus.setText(file.getName());
                return;
            }
        }
        lblAvatar.setIcon(null);
        String sourceName = activeUser != null ? activeUser.getUsername() : "U";
        String initial = sourceName != null && !sourceName.trim().isEmpty()
                ? sourceName.trim().substring(0, 1).toUpperCase()
                : "U";
        lblAvatar.setText(initial);
        lblPhotoStatus.setText("Belum ada foto dipilih");
    }

    private void simpanPerubahanProfil() {
        if (activeUser == null) {
            return;
        }
        String nama = txtNamaLengkap.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (!email.isEmpty() && (!email.contains("@") || !email.contains("."))) {
            JOptionPane.showMessageDialog(this,
                    "Format email tidak valid. Contoh: operator@gmail.com",
                    "Validasi Profil", JOptionPane.WARNING_MESSAGE);
            txtEmail.requestFocus();
            return;
        }

        try {
            boolean ok = userDAO.updateProfile(
                    activeUser.getIdUser(), nama, email, noHp, selectedPhotoPath);
            if (ok) {
                activeUser.setNamaLengkap(nama);
                activeUser.setEmail(email);
                activeUser.setNoHp(noHp);
                activeUser.setFotoProfil(selectedPhotoPath);
                UserSession.setCurrentUser(activeUser);
                if (onProfileUpdated != null) {
                    onProfileUpdated.run();
                }
                JOptionPane.showMessageDialog(this,
                        "Perubahan profil berhasil disimpan ke database.",
                        "Profil Diperbarui", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Data profil tidak ditemukan untuk diperbarui.",
                        "Gagal Menyimpan", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan perubahan profil: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesGantiPassword() {
        if (activeUser == null) {
            return;
        }
        char[] pwLama = txtPasswordLama.getPassword();
        char[] pwBaru = txtPasswordBaru.getPassword();
        char[] pwKonfirmasi = txtKonfirmasiPassword.getPassword();

        try {
            if (pwLama.length == 0) {
                JOptionPane.showMessageDialog(this,
                        "Password lama wajib diisi.",
                        "Validasi Password", JOptionPane.WARNING_MESSAGE);
                txtPasswordLama.requestFocus();
                return;
            }
            if (new String(pwBaru).trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Password baru tidak boleh kosong.",
                        "Validasi Password", JOptionPane.WARNING_MESSAGE);
                txtPasswordBaru.requestFocus();
                return;
            }
            if (!Arrays.equals(pwBaru, pwKonfirmasi)) {
                JOptionPane.showMessageDialog(this,
                        "Konfirmasi password baru tidak sama dengan password baru.",
                        "Validasi Password", JOptionPane.WARNING_MESSAGE);
                txtKonfirmasiPassword.requestFocus();
                return;
            }
            if (Arrays.equals(pwBaru, pwLama)) {
                JOptionPane.showMessageDialog(this,
                        "Password baru tidak boleh sama dengan password lama.",
                        "Validasi Password", JOptionPane.WARNING_MESSAGE);
                txtPasswordBaru.requestFocus();
                return;
            }

            // Periksa password lama terhadap hash di database
            if (!userDAO.verifyPassword(activeUser.getIdUser(), pwLama)) {
                JOptionPane.showMessageDialog(this,
                        "Password lama salah. Perubahan password dibatalkan.",
                        "Validasi Password", JOptionPane.ERROR_MESSAGE);
                txtPasswordLama.setText("");
                txtPasswordLama.requestFocus();
                return;
            }

            // Hash password baru dengan PasswordUtil dan simpan ke database
            boolean updated = userDAO.updatePassword(activeUser.getIdUser(), pwBaru);
            if (updated) {
                txtPasswordLama.setText("");
                txtPasswordBaru.setText("");
                txtKonfirmasiPassword.setText("");
                JOptionPane.showMessageDialog(this,
                        "Password berhasil diubah dan disimpan dalam bentuk hash.\n"
                        + "Silakan logout lalu login kembali menggunakan password baru.",
                        "Password Diperbarui", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal memperbarui password di database.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Terjadi kesalahan database saat mengganti password: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(pwLama, '\0');
            Arrays.fill(pwBaru, '\0');
            Arrays.fill(pwKonfirmasi, '\0');
        }
    }
}
