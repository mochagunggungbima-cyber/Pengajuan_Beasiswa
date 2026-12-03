package beasiswa.service;

import beasiswa.model.DokumenBerkas;
import beasiswa.model.Mahasiswa;
import beasiswa.model.PengajuanBeasiswa;
import beasiswa.model.StatusPengajuan;
import beasiswa.repository.PengajuanRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Service inti untuk UC-03: Pengajuan Beasiswa.
 * Mengimplementasikan validasi aturan bisnis (BR-01 s.d. BR-04)
 * dan kebutuhan fungsional (FR-BEA-03 dan FR-BEA-04).
 */
public class PengajuanBeasiswaService {
    public static final double IPK_MINIMAL = 3.00;
    public static final double IPK_MAKSIMAL = 4.00;
    public static final long MAX_UKURAN_BERKAS_BYTES = 2_097_152L; // 2 MB
    private static final Pattern NIM_PATTERN = Pattern.compile("\\d{8,10}");
    private static final Set<String> EKSTENSI_DIIZINKAN = Set.of("PDF", "JPG", "JPEG");

    private final PengajuanRepository repository;
    private final LocalDateTime deadlinePendaftaran;

    public PengajuanBeasiswaService(
            PengajuanRepository repository,
            LocalDateTime deadlinePendaftaran) {
        this.repository = Objects.requireNonNull(repository, "Repository tidak boleh null");
        this.deadlinePendaftaran = Objects.requireNonNull(
                deadlinePendaftaran, "Deadline pendaftaran tidak boleh null");
    }

    /**
     * Memproses pengajuan beasiswa baru dengan urutan validasi sesuai SRS.
     */
    public PengajuanBeasiswa submitPengajuan(
            Mahasiswa mahasiswa,
            String programBeasiswa,
            DokumenBerkas berkas,
            String catatan,
            LocalDateTime waktuPengajuan) {
        validasiInputDasar(mahasiswa, programBeasiswa, berkas, waktuPengajuan);
        validasiDeadline(waktuPengajuan);
        validasiNim(mahasiswa.getNim());
        validasiStatusAktif(mahasiswa);
        validasiBebasBeasiswaAktif(mahasiswa);
        validasiIpk(mahasiswa.getIpk());
        validasiBerkas(berkas);

        String nomorRegistrasi = buatNomorRegistrasi(waktuPengajuan.getYear());
        String catatanTersimpan = (catatan == null || catatan.isBlank())
                ? "Menunggu verifikasi berkas oleh Admin Jurusan"
                : catatan.trim();

        PengajuanBeasiswa pengajuan = new PengajuanBeasiswa(
                nomorRegistrasi,
                mahasiswa.getNim(),
                mahasiswa.getNama(),
                programBeasiswa.trim(),
                berkas.getNamaFile().trim(),
                StatusPengajuan.DIAJUKAN,
                catatanTersimpan,
                waktuPengajuan);

        return repository.save(pengajuan);
    }

    /**
     * Overload tanpa parameter catatan eksplisit.
     */
    public PengajuanBeasiswa submitPengajuan(
            Mahasiswa mahasiswa,
            String programBeasiswa,
            DokumenBerkas berkas,
            LocalDateTime waktuPengajuan) {
        return submitPengajuan(mahasiswa, programBeasiswa, berkas, null, waktuPengajuan);
    }

    /**
     * Mengambil daftar pengajuan berdasarkan filter status (null = semua data).
     */
    public List<PengajuanBeasiswa> listPengajuan(StatusPengajuan status) {
        return repository.findByStatus(status);
    }

    private void validasiInputDasar(
            Mahasiswa mahasiswa,
            String programBeasiswa,
            DokumenBerkas berkas,
            LocalDateTime waktuPengajuan) {
        if (mahasiswa == null) {
            throw new ValidasiPengajuanException("INPUT", "Data mahasiswa wajib diisi.");
        }
        if (mahasiswa.getNama() == null || mahasiswa.getNama().isBlank()) {
            throw new ValidasiPengajuanException("INPUT", "Nama mahasiswa wajib diisi.");
        }
        if (programBeasiswa == null || programBeasiswa.isBlank()) {
            throw new ValidasiPengajuanException("INPUT", "Nama program beasiswa wajib diisi.");
        }
        if (berkas == null) {
            throw new ValidasiPengajuanException("INPUT", "Dokumen berkas wajib diunggah.");
        }
        if (waktuPengajuan == null) {
            throw new ValidasiPengajuanException("INPUT", "Waktu pengajuan wajib diisi.");
        }
    }

    private void validasiDeadline(LocalDateTime waktuPengajuan) {
        if (waktuPengajuan.isAfter(deadlinePendaftaran)) {
            throw new ValidasiPengajuanException(
                    "BR-03",
                    "Pendaftaran ditolak karena melewati batas waktu ("
                            + deadlinePendaftaran + ").");
        }
    }

    private void validasiNim(String nim) {
        if (nim == null || !NIM_PATTERN.matcher(nim).matches()) {
            throw new ValidasiPengajuanException(
                    "BR-04",
                    "Format NIM tidak valid. NIM wajib terdiri dari 8 hingga 10 digit numerik.");
        }
    }

    private void validasiStatusAktif(Mahasiswa mahasiswa) {
        if (!mahasiswa.isAktifKuliah()) {
            throw new ValidasiPengajuanException(
                    "BR-02",
                    "Mahasiswa tidak berstatus aktif kuliah pada semester berjalan.");
        }
    }

    private void validasiBebasBeasiswaAktif(Mahasiswa mahasiswa) {
        if (mahasiswa.isPunyaBeasiswaAktif()) {
            throw new ValidasiPengajuanException(
                    "BR-01",
                    "Mahasiswa sedang menerima beasiswa aktif lain (pencegahan double funding).");
        }
    }

    private void validasiIpk(double ipk) {
        if (Double.isNaN(ipk) || ipk < IPK_MINIMAL || ipk > IPK_MAKSIMAL) {
            throw new ValidasiPengajuanException(
                    "FR-BEA-04",
                    String.format(
                            Locale.ROOT,
                            "IPK %.2f tidak memenuhi syarat minimal %.2f (rentang valid %.2f-%.2f).",
                            ipk,
                            IPK_MINIMAL,
                            IPK_MINIMAL,
                            IPK_MAKSIMAL));
        }
    }

    private void validasiBerkas(DokumenBerkas berkas) {
        if (berkas.getNamaFile() == null || berkas.getNamaFile().isBlank()) {
            throw new ValidasiPengajuanException(
                    "FR-BEA-03",
                    "Nama file berkas tidak boleh kosong.");
        }

        String ekstensiNormal = normalisasiEkstensi(berkas.getEkstensi());
        if (!EKSTENSI_DIIZINKAN.contains(ekstensiNormal)) {
            throw new ValidasiPengajuanException(
                    "FR-BEA-03",
                    "Format berkas '" + berkas.getEkstensi()
                            + "' tidak didukung. Wajib PDF, JPG, atau JPEG.");
        }

        long ukuran = berkas.getUkuranBytes();
        if (ukuran <= 0 || ukuran > MAX_UKURAN_BERKAS_BYTES) {
            throw new ValidasiPengajuanException(
                    "FR-BEA-03",
                    "Ukuran berkas (" + ukuran + " bytes) harus > 0 dan <= 2 MB ("
                            + MAX_UKURAN_BERKAS_BYTES + " bytes).");
        }
    }

    private String normalisasiEkstensi(String ekstensi) {
        if (ekstensi == null) {
            return "";
        }
        String bersih = ekstensi.trim().toUpperCase(Locale.ROOT);
        return bersih.startsWith(".") ? bersih.substring(1) : bersih;
    }

    private String buatNomorRegistrasi(int tahun) {
        long nomorUrut = repository.nextSequence();
        return String.format(Locale.ROOT, "BEA-%04d-%05d", tahun, nomorUrut);
    }
}
