package beasiswa.controller;

import beasiswa.model.DokumenBerkas;
import beasiswa.model.Mahasiswa;
import beasiswa.model.PengajuanBeasiswa;
import beasiswa.model.StatusPengajuan;
import beasiswa.service.PengajuanBeasiswaService;
import beasiswa.service.ValidasiPengajuanException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Controller layer yang memetakan pemanggilan {@link PengajuanBeasiswaService}
 * menjadi format respons menyerupai protokol HTTP.
 */
public class PengajuanController {
    private final PengajuanBeasiswaService service;

    public PengajuanController(PengajuanBeasiswaService service) {
        this.service = Objects.requireNonNull(service, "Service tidak boleh null");
    }

    /**
     * Menangani submit pengajuan beasiswa (ekuivalen POST /api/v1/pengajuan).
     */
    public String submitPengajuan(
            Mahasiswa mahasiswa,
            String programBeasiswa,
            DokumenBerkas berkas,
            String catatan,
            LocalDateTime waktuPengajuan) {
        try {
            PengajuanBeasiswa hasil = service.submitPengajuan(
                    mahasiswa, programBeasiswa, berkas, catatan, waktuPengajuan);
            return String.join(
                    System.lineSeparator(),
                    "[201 CREATED] Pengajuan beasiswa berhasil dikirim.",
                    "  No. Registrasi : " + hasil.getNomorRegistrasi(),
                    "  NIM / Nama     : " + hasil.getNim() + " / " + hasil.getNamaMahasiswa(),
                    "  Program        : " + hasil.getProgramBeasiswa(),
                    "  Berkas         : " + hasil.getNamaBerkas(),
                    "  Status         : " + hasil.getStatus(),
                    "  Catatan        : " + hasil.getCatatan(),
                    "  Waktu          : " + hasil.getWaktuPengajuan());
        } catch (ValidasiPengajuanException ex) {
            return "[400 BAD_REQUEST] Pengajuan ditolak " + ex.getMessage();
        }
    }

    /**
     * Menampilkan daftar pengajuan berdasarkan status
     * (ekuivalen GET /api/v1/pengajuan?status=...).
     */
    public String listPengajuan(StatusPengajuan status) {
        List<PengajuanBeasiswa> daftar = service.listPengajuan(status);
        String labelStatus = (status == null) ? "SEMUA" : status.name();
        StringBuilder sb = new StringBuilder();
        sb.append("[200 OK] Daftar Pengajuan (status=")
                .append(labelStatus)
                .append(", total=")
                .append(daftar.size())
                .append(")");

        if (daftar.isEmpty()) {
            sb.append(System.lineSeparator()).append("  (tidak ada data)");
            return sb.toString();
        }

        for (PengajuanBeasiswa item : daftar) {
            sb.append(System.lineSeparator())
                    .append("  - ")
                    .append(item.getNomorRegistrasi())
                    .append(" | NIM: ").append(item.getNim())
                    .append(" | Nama: ").append(item.getNamaMahasiswa())
                    .append(" | Program: ").append(item.getProgramBeasiswa())
                    .append(" | Berkas: ").append(item.getNamaBerkas())
                    .append(" | Status: ").append(item.getStatus());
        }
        return sb.toString();
    }
}
