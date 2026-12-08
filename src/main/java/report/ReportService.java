package report;

import config.Database;
import java.awt.Component;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Service terpusat untuk membuka laporan JasperReports SIKURSUS Desktop.
 * Urutan pemuatan: memakai file .jasper hasil compile Jaspersoft Studio jika ada,
 * dan otomatis fallback ke kompilasi .jrxml saat runtime bila .jasper belum tersedia.
 */
public final class ReportService {

    private static final String PESERTA_JASPER = "/report/laporan_peserta.jasper";
    private static final String PESERTA_JRXML = "/report/laporan_peserta.jrxml";

    private static final String PENDAFTARAN_JASPER = "/report/laporan_pendaftaran.jasper";
    private static final String PENDAFTARAN_JRXML = "/report/laporan_pendaftaran.jrxml";

    private static final String PEMBAYARAN_JASPER = "/report/laporan_pembayaran.jasper";
    private static final String PEMBAYARAN_JRXML = "/report/laporan_pembayaran.jrxml";

    private static final String KUITANSI_JASPER = "/report/laporan_kuitansi.jasper";
    private static final String KUITANSI_JRXML = "/report/laporan_kuitansi.jrxml";

    private ReportService() {}

    // =========================================================================
    // 1. LAPORAN PESERTA (PERTEMUAN 12)
    // =========================================================================

    public static void tampilkanLaporanPeserta() {
        tampilkanLaporanPeserta(null);
    }

    public static void tampilkanLaporanPeserta(final Component parent) {
        tampilkanReportAsync(
                parent,
                PESERTA_JASPER,
                PESERTA_JRXML,
                new HashMap<String, Object>(),
                "Laporan Peserta",
                "Data peserta tidak ditemukan."
        );
    }

    public static JasperPrint buatLaporanPeserta() throws Exception {
        return fillReport(PESERTA_JASPER, PESERTA_JRXML, new HashMap<String, Object>());
    }

    // =========================================================================
    // 2. LAPORAN PENDAFTARAN BERPARAMETER ID (PERTEMUAN 13 - TAHAP 7)
    // =========================================================================

    public static void cetakPendaftaran(int idPendaftaran) {
        cetakPendaftaran(null, idPendaftaran);
    }

    public static void cetakPendaftaran(final Component parent, final int idPendaftaran) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("P_ID_PENDAFTARAN", Integer.valueOf(idPendaftaran));
        tampilkanReportAsync(
                parent,
                PENDAFTARAN_JASPER,
                PENDAFTARAN_JRXML,
                params,
                "Laporan Pendaftaran",
                "Data laporan tidak ditemukan untuk ID Pendaftaran: " + idPendaftaran
        );
    }

    // =========================================================================
    // 3. LAPORAN PEMBAYARAN RENTANG TANGGAL (PERTEMUAN 13 - TAHAP 8)
    // =========================================================================

    public static void cetakPembayaran(Date tanggalAwal, Date tanggalAkhir) {
        cetakPembayaran(null, tanggalAwal, tanggalAkhir);
    }

    public static void cetakPembayaran(final Component parent, final Date tanggalAwal, final Date tanggalAkhir) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("P_TANGGAL_AWAL", tanggalAwal);
        params.put("P_TANGGAL_AKHIR", tanggalAkhir);
        tampilkanReportAsync(
                parent,
                PEMBAYARAN_JASPER,
                PEMBAYARAN_JRXML,
                params,
                "Laporan Pembayaran",
                "Tidak ada transaksi pembayaran pada rentang tanggal "
                        + tanggalAwal + " s.d. " + tanggalAkhir + "."
        );
    }

    // =========================================================================
    // 4. KUITANSI SATU PEMBAYARAN (UAS II)
    // =========================================================================

    public static void cetakKuitansi(int idPembayaran) {
        cetakKuitansi(null, idPembayaran);
    }

    public static void cetakKuitansi(final Component parent, final int idPembayaran) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("P_ID_PEMBAYARAN", Integer.valueOf(idPembayaran));
        tampilkanReportAsync(
                parent,
                KUITANSI_JASPER,
                KUITANSI_JRXML,
                params,
                "Kuitansi Pembayaran",
                "Data kuitansi tidak ditemukan untuk ID Pembayaran: " + idPembayaran
        );
    }

    // =========================================================================
    // HELPER INTERNAL
    // =========================================================================

    private static void tampilkanReportAsync(
            final Component parent,
            final String jasperPath,
            final String jrxmlPath,
            final Map<String, Object> params,
            final String dialogTitle,
            final String emptyMessage) {
        new SwingWorker<JasperPrint, Void>() {
            @Override
            protected JasperPrint doInBackground() throws Exception {
                return fillReport(jasperPath, jrxmlPath, params);
            }

            @Override
            protected void done() {
                try {
                    JasperPrint print = get();
                    if (print == null || print.getPages().isEmpty()) {
                        JOptionPane.showMessageDialog(
                                parent,
                                emptyMessage,
                                dialogTitle,
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        return;
                    }
                    JasperViewer.viewReport(print, false); // false = jangan matikan aplikasi
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable sebab = ex.getCause() != null ? ex.getCause() : ex;
                    sebab.printStackTrace();
                    JOptionPane.showMessageDialog(
                            parent,
                            "Gagal mencetak laporan: " + sebab.getMessage(),
                            dialogTitle,
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private static JasperPrint fillReport(
            String jasperPath,
            String jrxmlPath,
            Map<String, Object> params) throws Exception {
        JasperReport report = muatReport(jasperPath, jrxmlPath);
        try (Connection conn = Database.getConnection()) {
            return JasperFillManager.fillReport(report, params, conn);
        }
    }

    private static JasperReport muatReport(String jasperPath, String jrxmlPath) throws JRException {
        // 1) Coba file .jasper hasil compile Jaspersoft Studio
        try (InputStream in = ReportService.class.getResourceAsStream(jasperPath)) {
            if (in != null) {
                return (JasperReport) JRLoader.loadObject(in);
            }
        } catch (IOException | JRException | RuntimeException ex) {
            System.err.println("File " + jasperPath + " tidak dapat dipakai, fallback ke .jrxml: "
                    + ex.getMessage());
        }
        // 2) Cadangan: kompilasi .jrxml saat runtime
        try (InputStream in = ReportService.class.getResourceAsStream(jrxmlPath)) {
            if (in == null) {
                throw new IllegalStateException(
                        "File report tidak ditemukan di src/main/resources" + jasperPath
                        + " maupun " + jrxmlPath);
            }
            return JasperCompileManager.compileReport(in);
        } catch (IOException ex) {
            throw new IllegalStateException("Gagal membaca laporan: " + ex.getMessage(), ex);
        }
    }
}
