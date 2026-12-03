package beasiswa;

import beasiswa.model.DokumenBerkas;
import beasiswa.model.Mahasiswa;
import beasiswa.model.PengajuanBeasiswa;
import beasiswa.model.StatusPengajuan;
import beasiswa.repository.InMemoryPengajuanRepository;
import beasiswa.repository.PengajuanRepository;
import beasiswa.service.PengajuanBeasiswaService;
import beasiswa.service.ValidasiPengajuanException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Unit test untuk {@link PengajuanBeasiswaService} menggunakan pola Arrange - Act - Assert
 * dan {@code assert} bawaan Java (jalankan dengan flag {@code -ea}).
 */
public class PengajuanBeasiswaServiceTest {
    private static final LocalDateTime DEADLINE = LocalDateTime.of(2026, 12, 10, 23, 59);
    private static final LocalDateTime WAKTU_VALID = LocalDateTime.of(2026, 12, 3, 14, 0);

    public static void main(String[] args) {
        pastikanAssertionAktif();

        testPengajuanValid_HappyPath();
        testTolakDoubleFunding_BR01();
        testTolakBerkasMelebihi2MB_FRBEA03();
        testTolakMelewatiDeadline_BR03();
        testTolakMahasiswaTidakAktif_BR02();
        testTolakNimTidakValid_BR04();
        testTolakIpkKurangDariMinimal_FRBEA04();
        testTolakEkstensiBerkasTidakDidukung_FRBEA03();

        System.out.println("SEMUA 8 UNIT TEST LULUS (0 gagal).");
    }

    private static void pastikanAssertionAktif() {
        boolean assertionsEnabled = false;
        assert assertionsEnabled = true;
        if (!assertionsEnabled) {
            throw new IllegalStateException(
                    "Assertions harus aktif. Jalankan dengan: java -ea -cp out beasiswa.PengajuanBeasiswaServiceTest");
        }
    }

    // Kasus Uji 1: Happy path pengajuan valid -> nomor registrasi terbit dan status DIAJUKAN
    private static void testPengajuanValid_HappyPath() {
        // Arrange
        PengajuanRepository repository = new InMemoryPengajuanRepository();
        PengajuanBeasiswaService service = new PengajuanBeasiswaService(repository, DEADLINE);
        Mahasiswa mahasiswa = new Mahasiswa("2541070601", "Bima Ardian", 3.80, true, false);
        DokumenBerkas berkas = new DokumenBerkas(
                "transkrip.pdf", "PDF", PengajuanBeasiswaService.MAX_UKURAN_BERKAS_BYTES);

        // Act
        PengajuanBeasiswa hasil = service.submitPengajuan(
                mahasiswa, "Beasiswa Unggulan", berkas, "Berkas lengkap", WAKTU_VALID);
        List<PengajuanBeasiswa> daftarDiajukan = service.listPengajuan(StatusPengajuan.DIAJUKAN);

        // Assert
        assert hasil != null : "Hasil pengajuan tidak boleh null";
        assert "BEA-2026-00001".equals(hasil.getNomorRegistrasi())
                : "Nomor registrasi tidak sesuai format: " + hasil.getNomorRegistrasi();
        assert hasil.getStatus() == StatusPengajuan.DIAJUKAN
                : "Status awal wajib DIAJUKAN";
        assert daftarDiajukan.size() == 1 : "Jumlah pengajuan DIAJUKAN harus 1";
        assert "2541070601".equals(daftarDiajukan.get(0).getNim())
                : "NIM tersimpan harus sesuai";
    }

    // Kasus Uji 2: Gagal validasi BR-01 -> mahasiswa penerima beasiswa aktif ditolak
    private static void testTolakDoubleFunding_BR01() {
        // Arrange
        PengajuanRepository repository = new InMemoryPengajuanRepository();
        PengajuanBeasiswaService service = new PengajuanBeasiswaService(repository, DEADLINE);
        Mahasiswa mahasiswa = new Mahasiswa("2541070602", "Siti Rahma", 3.90, true, true);
        DokumenBerkas berkas = new DokumenBerkas("syarat.jpg", "JPG", 500_000L);
        ValidasiPengajuanException exceptionTertangkap = null;

        // Act
        try {
            service.submitPengajuan(mahasiswa, "Beasiswa Prestasi", berkas, WAKTU_VALID);
        } catch (ValidasiPengajuanException ex) {
            exceptionTertangkap = ex;
        }

        // Assert
        assert exceptionTertangkap != null : "Seharusnya melempar ValidasiPengajuanException untuk BR-01";
        assert "BR-01".equals(exceptionTertangkap.getKodeAturan())
                : "Kode aturan harus BR-01, aktual: " + exceptionTertangkap.getKodeAturan();
        assert repository.findAll().isEmpty() : "Data ditolak tidak boleh tersimpan";
    }

    // Kasus Uji 3: Gagal validasi FR-BEA-03 -> berkas > 2 MB ditolak
    private static void testTolakBerkasMelebihi2MB_FRBEA03() {
        // Arrange
        PengajuanRepository repository = new InMemoryPengajuanRepository();
        PengajuanBeasiswaService service = new PengajuanBeasiswaService(repository, DEADLINE);
        Mahasiswa mahasiswa = new Mahasiswa("2541070603", "Andi Pratama", 3.50, true, false);
        DokumenBerkas berkasTerlaluBesar = new DokumenBerkas(
                "portofolio.pdf", "pdf", PengajuanBeasiswaService.MAX_UKURAN_BERKAS_BYTES + 1L);
        ValidasiPengajuanException exceptionTertangkap = null;

        // Act
        try {
            service.submitPengajuan(
                    mahasiswa, "Beasiswa Prestasi", berkasTerlaluBesar, WAKTU_VALID);
        } catch (ValidasiPengajuanException ex) {
            exceptionTertangkap = ex;
        }

        // Assert
        assert exceptionTertangkap != null : "Seharusnya melempar ValidasiPengajuanException untuk FR-BEA-03";
        assert "FR-BEA-03".equals(exceptionTertangkap.getKodeAturan())
                : "Kode aturan harus FR-BEA-03, aktual: " + exceptionTertangkap.getKodeAturan();
        assert repository.findAll().isEmpty() : "Data ditolak tidak boleh tersimpan";
    }

    // Kasus Uji 4: Gagal validasi BR-03 -> pengajuan melewati deadline ditolak
    private static void testTolakMelewatiDeadline_BR03() {
        // Arrange
        PengajuanRepository repository = new InMemoryPengajuanRepository();
        PengajuanBeasiswaService service = new PengajuanBeasiswaService(repository, DEADLINE);
        Mahasiswa mahasiswa = new Mahasiswa("2541070604", "Dewi Lestari", 3.70, true, false);
        DokumenBerkas berkas = new DokumenBerkas("dokumen.jpeg", "JPEG", 1_024_000L);
        LocalDateTime setelahDeadline = DEADLINE.plusMinutes(1);
        ValidasiPengajuanException exceptionTertangkap = null;

        // Act
        try {
            service.submitPengajuan(mahasiswa, "Beasiswa Prestasi", berkas, setelahDeadline);
        } catch (ValidasiPengajuanException ex) {
            exceptionTertangkap = ex;
        }

        // Assert
        assert exceptionTertangkap != null : "Seharusnya melempar ValidasiPengajuanException untuk BR-03";
        assert "BR-03".equals(exceptionTertangkap.getKodeAturan())
                : "Kode aturan harus BR-03, aktual: " + exceptionTertangkap.getKodeAturan();
        assert repository.findAll().isEmpty() : "Data ditolak tidak boleh tersimpan";
    }

    // Kasus Uji Tambahan: BR-02 mahasiswa tidak aktif kuliah ditolak
    private static void testTolakMahasiswaTidakAktif_BR02() {
        // Arrange
        PengajuanRepository repository = new InMemoryPengajuanRepository();
        PengajuanBeasiswaService service = new PengajuanBeasiswaService(repository, DEADLINE);
        Mahasiswa mahasiswaCuti = new Mahasiswa("2541070605", "Rudi Hartono", 3.60, false, false);
        DokumenBerkas berkas = new DokumenBerkas("berkas.pdf", "PDF", 200_000L);
        ValidasiPengajuanException exceptionTertangkap = null;

        // Act
        try {
            service.submitPengajuan(mahasiswaCuti, "Beasiswa Prestasi", berkas, WAKTU_VALID);
        } catch (ValidasiPengajuanException ex) {
            exceptionTertangkap = ex;
        }

        // Assert
        assert exceptionTertangkap != null : "Seharusnya melempar ValidasiPengajuanException untuk BR-02";
        assert "BR-02".equals(exceptionTertangkap.getKodeAturan())
                : "Kode aturan harus BR-02";
    }

    // Kasus Uji Tambahan: BR-04 format NIM bukan 8-10 digit numerik ditolak
    private static void testTolakNimTidakValid_BR04() {
        // Arrange
        PengajuanRepository repository = new InMemoryPengajuanRepository();
        PengajuanBeasiswaService service = new PengajuanBeasiswaService(repository, DEADLINE);
        Mahasiswa mahasiswaNimSalah = new Mahasiswa("2541ABC", "Fajar Nugroho", 3.60, true, false);
        DokumenBerkas berkas = new DokumenBerkas("berkas.pdf", "PDF", 200_000L);
        ValidasiPengajuanException exceptionTertangkap = null;

        // Act
        try {
            service.submitPengajuan(mahasiswaNimSalah, "Beasiswa Prestasi", berkas, WAKTU_VALID);
        } catch (ValidasiPengajuanException ex) {
            exceptionTertangkap = ex;
        }

        // Assert
        assert exceptionTertangkap != null : "Seharusnya melempar ValidasiPengajuanException untuk BR-04";
        assert "BR-04".equals(exceptionTertangkap.getKodeAturan())
                : "Kode aturan harus BR-04";
    }

    // Kasus Uji Tambahan: FR-BEA-04 IPK < 3.00 ditolak
    private static void testTolakIpkKurangDariMinimal_FRBEA04() {
        // Arrange
        PengajuanRepository repository = new InMemoryPengajuanRepository();
        PengajuanBeasiswaService service = new PengajuanBeasiswaService(repository, DEADLINE);
        Mahasiswa mahasiswaIpkRendah = new Mahasiswa("2541070606", "Nadia Putri", 2.99, true, false);
        DokumenBerkas berkas = new DokumenBerkas("berkas.pdf", "PDF", 200_000L);
        ValidasiPengajuanException exceptionTertangkap = null;

        // Act
        try {
            service.submitPengajuan(mahasiswaIpkRendah, "Beasiswa Prestasi", berkas, WAKTU_VALID);
        } catch (ValidasiPengajuanException ex) {
            exceptionTertangkap = ex;
        }

        // Assert
        assert exceptionTertangkap != null : "Seharusnya melempar ValidasiPengajuanException untuk FR-BEA-04";
        assert "FR-BEA-04".equals(exceptionTertangkap.getKodeAturan())
                : "Kode aturan harus FR-BEA-04";
    }

    // Kasus Uji Tambahan: FR-BEA-03 ekstensi selain PDF/JPG/JPEG ditolak
    private static void testTolakEkstensiBerkasTidakDidukung_FRBEA03() {
        // Arrange
        PengajuanRepository repository = new InMemoryPengajuanRepository();
        PengajuanBeasiswaService service = new PengajuanBeasiswaService(repository, DEADLINE);
        Mahasiswa mahasiswa = new Mahasiswa("2541070607", "Bagas Saputra", 3.45, true, false);
        DokumenBerkas berkasDocx = new DokumenBerkas("berkas.docx", "DOCX", 200_000L);
        ValidasiPengajuanException exceptionTertangkap = null;

        // Act
        try {
            service.submitPengajuan(mahasiswa, "Beasiswa Prestasi", berkasDocx, WAKTU_VALID);
        } catch (ValidasiPengajuanException ex) {
            exceptionTertangkap = ex;
        }

        // Assert
        assert exceptionTertangkap != null : "Seharusnya melempar ValidasiPengajuanException untuk FR-BEA-03";
        assert "FR-BEA-03".equals(exceptionTertangkap.getKodeAturan())
                : "Kode aturan harus FR-BEA-03";
    }
}
