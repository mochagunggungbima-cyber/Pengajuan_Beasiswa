# Modul Pengajuan Beasiswa Mahasiswa (UC-03)

Implementasi 1 fitur dari dokumen **Software Requirements Specification (SRS) Modul Pengajuan Beasiswa Mahasiswa (Acuan IEEE 29148)** menggunakan bahasa **Java (JDK LTS)** dengan arsitektur bersih (`Model - Repository - Service - Controller`), unit testing, GitFlow, dokumentasi kontrak API, dan pipeline CI GitHub Actions.

---

## 1. Identitas & Konteks Tugas

- **Mata Kuliah**: Rekayasa Perangkat Lunak (RPL) — Pertemuan 14 (Implementasi)
- **Institusi**: Jurusan Teknologi Informasi — Politeknik Negeri Malang
- **Fitur yang Diimplementasikan**: **UC-03: Pengajuan Beasiswa**
- **Referensi SRS**: `FR-BEA-03`, `FR-BEA-04`, `BR-01`, `BR-02`, `BR-03`, `BR-04`

---

## 2. Requirements Traceability Matrix (SRS -> Implementasi -> Pengujian)

| ID SRS | Deskripsi Kebutuhan / Aturan Bisnis | Komponen Java | Unit Test Terkait |
| :--- | :--- | :--- | :--- |
| **UC-03** | Pengajuan Beasiswa (aliran utama pendaftaran hingga terbit nomor registrasi `BEA-YYYY-00001` berstatus `DIAJUKAN`) | `PengajuanController`, `PengajuanBeasiswaService`, `PengajuanBeasiswa`, `InMemoryPengajuanRepository` | `testSubmitPengajuanValid` |
| **BR-01** | Mahasiswa yang sedang menerima beasiswa aktif lain ditolak (pencegahan *double funding*) | `PengajuanBeasiswaService.submitPengajuan`, `Mahasiswa.isPunyaBeasiswaAktif()` | `testTolakDoubleFunding_BR01` |
| **BR-02** | Status kemahasiswaan harus aktif kuliah pada semester berjalan (`aktifKuliah == true`) | `PengajuanBeasiswaService.submitPengajuan`, `Mahasiswa.isAktifKuliah()` | `testTolakMahasiswaTidakAktif_BR02` |
| **BR-03** | Pendaftaran yang melewati batas waktu (`deadlinePendaftaran`) otomatis ditolak | `PengajuanBeasiswaService.submitPengajuan` | `testTolakMelewatiDeadline_BR03` |
| **BR-04** | Format NIM wajib 8–10 digit numerik (`\d{8,10}`) | `PengajuanBeasiswaService.submitPengajuan`, `Mahasiswa.getNim()` | `testTolakNimTidakValid_BR04` |
| **FR-BEA-03** | Validasi dokumen pendukung wajib berformat `PDF`, `JPG`, atau `JPEG` dengan ukuran `> 0` dan `<= 2 MB` (`2_097_152` bytes) | `PengajuanBeasiswaService.submitPengajuan`, `DokumenBerkas` | `testTolakBerkasMelebihi2MB_FRBEA03` |
| **FR-BEA-04** | Verifikasi kriteria akademik otomatis: IPK minimal `3.00` | `PengajuanBeasiswaService.submitPengajuan`, `Mahasiswa.getIpk()` | `testTolakIpkKurangDariMinimal_FRBEA04` |

---

## 3. Struktur Folder Proyek

```text
Pengajuan_Beasiswa/
├── .github/
│   └── workflows/
│       └── ci.yml                                    # Pipeline CI (Lint, Test, Build & Package)
├── docs/
│   └── api-contract.md                               # Kontrak layanan & rancangan REST API
├── src/
│   ├── main/
│   │   └── java/
│   │       └── beasiswa/
│   │           ├── Main.java                         # Demo CLI skenario sukses, gagal validasi, & rekap
│   │           ├── controller/
│   │           │   └── PengajuanController.java      # Adapter input/output bergaya respons HTTP
│   │           ├── model/
│   │           │   ├── DokumenBerkas.java            # Entitas berkas unggahan
│   │           │   ├── Mahasiswa.java                # Entitas data akademik mahasiswa
│   │           │   ├── PengajuanBeasiswa.java        # Entitas hasil pengajuan beasiswa
│   │           │   └── StatusPengajuan.java          # Enum status (DIAJUKAN, DITOLAK)
│   │           ├── repository/
│   │           │   ├── InMemoryPengajuanRepository.java
│   │           │   └── PengajuanRepository.java      # Abstraksi penyimpanan data
│   │           └── service/
│   │               ├── PengajuanBeasiswaService.java # Logika bisnis & validasi BR-01..04, FR-BEA-03..04
│   │               └── ValidasiPengajuanException.java
│   └── test/
│       └── java/
│           └── beasiswa/
│               └── PengajuanBeasiswaServiceTest.java # Unit test pola Arrange - Act - Assert
├── .gitignore
└── README.md
```

---

## 4. Cara Compile, Menjalankan Unit Test, dan Menjalankan Aplikasi

Pastikan **JDK LTS** (misalnya JDK 17 atau JDK 21+) sudah terpasang di sistem Anda.

### A. Compile Seluruh Kode Sumber & Unit Test
```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java src/test/java -name "*.java")
```

### B. Menjalankan Unit Test (dengan `-ea` / Enable Assertions)
```bash
java -ea -cp out beasiswa.PengajuanBeasiswaServiceTest
```

### C. Menjalankan Program Demo Utama (`Main`)
```bash
java -cp out beasiswa.Main
```

### D. Membuat Paket Artefak `.jar` (`dist/`)
```bash
mkdir -p dist
jar --create --file dist/pengajuan-beasiswa.jar --main-class beasiswa.Main -C out beasiswa/Main.class -C out beasiswa/model -C out beasiswa/repository -C out beasiswa/service -C out beasiswa/controller
java -jar dist/pengajuan-beasiswa.jar
```

---

## 5. Panduan Singkat Skenario Demo 5 Menit

1. **Menit 0:00 – 1:00 (Konteks & Traceability SRS)**:
   - Tunjukkan dokumen SRS (`UC-03`, `FR-BEA-03`, `FR-BEA-04`, `BR-01`–`BR-04`) dan tabel *Traceability Matrix* pada `README.md`.
   - Jelaskan struktur arsitektur berlapis (`model`, `repository`, `service`, `controller`) dan pemisahan tanggung jawab.
2. **Menit 1:00 – 2:30 (Walkthrough Kode & Kontrak API)**:
   - Buka `PengajuanBeasiswaService.java` untuk memperlihatkan urutan validasi `BR-03` -> `BR-04` -> `BR-02` -> `BR-01` -> `FR-BEA-04` -> `FR-BEA-03` dan pembuatan nomor registrasi `BEA-YYYY-00001`.
   - Tunjukkan `docs/api-contract.md` sebagai pemetaan ke endpoint REST `POST /api/v1/pengajuan` dan `GET /api/v1/pengajuan?status=...`.
3. **Menit 2:30 – 4:00 (Eksekusi Live Unit Test & Demo Program)**:
   - Jalankan `javac` dan `java -ea -cp out beasiswa.PengajuanBeasiswaServiceTest` di terminal untuk membuktikan seluruh skenario pengujian lulus.
   - Jalankan `java -cp out beasiswa.Main` untuk memperlihatkan output `[201 CREATED]`, `[400 BAD_REQUEST]` (gagal `BR-01` & `FR-BEA-03`), dan `[200 OK]` rekap pengajuan berstatus `DIAJUKAN`.
4. **Menit 4:00 – 5:00 (GitFlow & Pipeline CI)**:
   - Tunjukkan grafik branching `git log --graph --oneline --all` dari `feature/pengajuan-beasiswa` yang di-merge ke `main`.
   - Tunjukkan `.github/workflows/ci.yml` yang menjalankan tahapan **Lint -> Test -> Build & Package**.
