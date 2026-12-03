package beasiswa;

import beasiswa.controller.PengajuanController;
import beasiswa.model.DokumenBerkas;
import beasiswa.model.Mahasiswa;
import beasiswa.model.StatusPengajuan;
import beasiswa.repository.InMemoryPengajuanRepository;
import beasiswa.repository.PengajuanRepository;
import beasiswa.service.PengajuanBeasiswaService;
import java.time.LocalDateTime;

/**
 * Entry point demo CLI untuk UC-03: Pengajuan Beasiswa.
 */
public class Main {
    public static void main(String[] args) {
        LocalDateTime deadline = LocalDateTime.of(2026, 12, 10, 23, 59);
        PengajuanRepository repository = new InMemoryPengajuanRepository();
        PengajuanBeasiswaService service = new PengajuanBeasiswaService(repository, deadline);
        PengajuanController controller = new PengajuanController(service);

        System.out.println("=== DEMO FITUR UC-03: PENGAJUAN BEASISWA MAHASISWA ===");
        System.out.println("Batas Waktu Pendaftaran: " + deadline);
        System.out.println();

        // Skenario 1: Happy path (semua validasi lulus -> 201 CREATED)
        System.out.println("--- Skenario 1: Pengajuan Valid ---");
        Mahasiswa mhsValid = new Mahasiswa(
                "2541070601",
                "Moch. Agung Bima Ardian",
                3.78,
                true,
                false);
        DokumenBerkas berkasValid = new DokumenBerkas(
                "berkas_beasiswa_bima.pdf",
                "PDF",
                1_250_000L);
        System.out.println(controller.submitPengajuan(
                mhsValid,
                "Beasiswa Prestasi Akademik Polinema",
                berkasValid,
                "Lampiran transkrip dan KTM terverifikasi",
                LocalDateTime.of(2026, 12, 3, 20, 0)));
        System.out.println();

        // Skenario 2: Gagal validasi BR-01 (double funding -> 400 BAD_REQUEST)
        System.out.println("--- Skenario 2: Gagal Validasi BR-01 (Double Funding) ---");
        Mahasiswa mhsDoubleFunding = new Mahasiswa(
                "2541070602",
                "Siti Rahmawati",
                3.85,
                true,
                true);
        DokumenBerkas berkasSiti = new DokumenBerkas(
                "transkrip_siti.pdf",
                "PDF",
                850_000L);
        System.out.println(controller.submitPengajuan(
                mhsDoubleFunding,
                "Beasiswa Prestasi Akademik Polinema",
                berkasSiti,
                null,
                LocalDateTime.of(2026, 12, 3, 20, 5)));
        System.out.println();

        // Skenario 3: Gagal validasi FR-BEA-03 (ukuran berkas > 2 MB -> 400 BAD_REQUEST)
        System.out.println("--- Skenario 3: Gagal Validasi FR-BEA-03 (Berkas > 2 MB) ---");
        Mahasiswa mhsBerkasBesar = new Mahasiswa(
                "2541070603",
                "Andi Pratama",
                3.55,
                true,
                false);
        DokumenBerkas berkasTerlaluBesar = new DokumenBerkas(
                "portofolio_andi.pdf",
                "PDF",
                3_145_728L);
        System.out.println(controller.submitPengajuan(
                mhsBerkasBesar,
                "Beasiswa Prestasi Akademik Polinema",
                berkasTerlaluBesar,
                null,
                LocalDateTime.of(2026, 12, 3, 20, 10)));
        System.out.println();

        // Rekap daftar pengajuan dengan status DIAJUKAN
        System.out.println("--- Rekap Pengajuan Status DIAJUKAN ---");
        System.out.println(controller.listPengajuan(StatusPengajuan.DIAJUKAN));
    }
}
