package model;

import java.sql.Date;
import java.util.Arrays;

/**
 * Model data kehadiran peserta pada satu pertemuan kelas (UAS III).
 * Satu baris = satu pendaftaran (peserta di kelas) pada satu pertemuan.
 */
public class Kehadiran {

    public static final String HADIR = "HADIR";
    public static final String IZIN = "IZIN";
    public static final String SAKIT = "SAKIT";
    public static final String ALPA = "ALPA";

    public static final String[] DAFTAR_STATUS = {HADIR, IZIN, SAKIT, ALPA};

    public static final int MAKS_KETERANGAN = 255;

    private int idKehadiran;
    private int idPendaftaran;
    private int pertemuan;
    private Date tanggal;
    private String status = HADIR;
    private String keterangan;

    public Kehadiran() {
        // Constructor kosong
    }

    public Kehadiran(int idKehadiran, int idPendaftaran, int pertemuan,
                     Date tanggal, String status, String keterangan) {
        this.idKehadiran = idKehadiran;
        setIdPendaftaran(idPendaftaran);
        setPertemuan(pertemuan);
        setTanggal(tanggal);
        setStatus(status);
        setKeterangan(keterangan);
    }

    public Kehadiran(int idPendaftaran, int pertemuan,
                     Date tanggal, String status, String keterangan) {
        this(0, idPendaftaran, pertemuan, tanggal, status, keterangan);
    }

    public int getIdKehadiran() {
        return idKehadiran;
    }

    public void setIdKehadiran(int idKehadiran) {
        this.idKehadiran = idKehadiran;
    }

    public int getIdPendaftaran() {
        return idPendaftaran;
    }

    public void setIdPendaftaran(int idPendaftaran) {
        if (idPendaftaran <= 0) {
            throw new IllegalArgumentException("Pendaftaran peserta harus dipilih.");
        }
        this.idPendaftaran = idPendaftaran;
    }

    public int getPertemuan() {
        return pertemuan;
    }

    public void setPertemuan(int pertemuan) {
        if (pertemuan < 1) {
            throw new IllegalArgumentException("Pertemuan ke- minimal 1.");
        }
        this.pertemuan = pertemuan;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || !Arrays.asList(DAFTAR_STATUS).contains(status)) {
            throw new IllegalArgumentException(
                    "Status harus salah satu dari: HADIR, IZIN, SAKIT, ALPA.");
        }
        this.status = status;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        String bersih = keterangan == null ? null : keterangan.trim();
        if (bersih != null && bersih.isEmpty()) {
            bersih = null;
        }
        if (bersih != null && bersih.length() > MAKS_KETERANGAN) {
            throw new IllegalArgumentException(
                    "Keterangan maksimal " + MAKS_KETERANGAN + " karakter.");
        }
        this.keterangan = bersih;
    }
}
