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

## 5. Panduan & Rundown Presentasi 5 Menit

### A. Persiapan Sebelum Maju
Siapkan **2 jendela** saja agar demo cepat dan tidak bingung pindah layar:
1. **VS Code** (buka folder `Pengajuan_Beasiswa`) dengan tab siap pakai:
   - `README.md`
   - `src/main/java/beasiswa/service/PengajuanBeasiswaService.java`
   - `src/main/java/beasiswa/Main.java`
   - `src/test/java/beasiswa/PengajuanBeasiswaServiceTest.java`
   - `docs/api-contract.md` dan `.github/workflows/ci.yml`
2. **Browser**: Halaman GitHub repository (`Code`, `Commits` / `Network`, dan tab `Actions`).

---

### B. Alur Data, Cara Mengisi Input, dan Proses Validasi (UC-03)

Saat menjelaskan cara kerja aplikasi di `Main.java` / `PengajuanBeasiswaService.java`, alurnya adalah:

1. **Inisialisasi Layanan**:
   - Buat repository (`InMemoryPengajuanRepository`), tentukan batas waktu (`LocalDateTime deadline`), lalu inisialisasi `PengajuanBeasiswaService(repository, deadline)` dan `PengajuanController(service)`.
2. **Pengisian Data Mahasiswa (`Mahasiswa`)**:
   ```java
   Mahasiswa mhs = new Mahasiswa(
       "2541070601",               // nim: 8-10 digit angka (BR-04)
       "Moch. Agung Bima Ardian",  // nama: tidak boleh kosong
       3.78,                       // ipk: rentang 3.00 - 4.00 (FR-BEA-04)
       true,                       // aktifKuliah: wajib true (BR-02)
       false                       // punyaBeasiswaAktif: wajib false (BR-01)
   );
   ```
3. **Pengisian Data Berkas (`DokumenBerkas`)**:
   ```java
   DokumenBerkas berkas = new DokumenBerkas(
       "berkas_beasiswa_bima.pdf", // namaFile: tidak boleh kosong
       "PDF",                      // ekstensi: wajib PDF, JPG, atau JPEG (FR-BEA-03)
       1_250_000L                  // ukuranBytes: > 0 dan <= 2_097_152 (2 MB)
   );
   ```
4. **Pengiriman & Proses Validasi (`controller.submitPengajuan(...)`)**:
   - Input `programBeasiswa`, `catatan`, dan `waktuPengajuan` dikirim ke `PengajuanController` -> diteruskan ke `PengajuanBeasiswaService.submitPengajuan(...)`.
   - Service memvalidasi secara berurutan:
     1. Kelengkapan input dasar (tidak null/kosong)
     2. `BR-03`: `waktuPengajuan` tidak melewati `deadlinePendaftaran`
     3. `BR-04`: `nim` sesuai regex `\d{8,10}`
     4. `BR-02`: `aktifKuliah == true`
     5. `BR-01`: `punyaBeasiswaAktif == false` (cegah *double funding*)
     6. `FR-BEA-04`: `3.00 <= ipk <= 4.00`
     7. `FR-BEA-03`: berkas berformat `PDF`/`JPG`/`JPEG` dan ukuran `1` s.d. `2_097_152` bytes
   - **Jika gagal**: melempar `ValidasiPengajuanException` -> controller mengembalikan `[400 BAD_REQUEST]` beserta kode aturan (`BR-01`, `FR-BEA-03`, dll.) dan data **tidak disimpan**.
   - **Jika lolos**: generate nomor registrasi unik `BEA-YYYY-00001`, set status `DIAJUKAN`, simpan ke `PengajuanRepository`, lalu controller mengembalikan `[201 CREATED]`.
5. **Rekap Data (`controller.listPengajuan(StatusPengajuan.DIAJUKAN)`)**:
   - Mengambil daftar pengajuan berdasarkan status dan mengembalikan `[200 OK]` beserta total dan rincian pendaftar.

---

### C. Rundown Menit demi Menit (Total 5 Menit)

| Waktu | Fokus & File Dibuka | Aksi & Poin Presentasi |
| :---: | :--- | :--- |
| **0:00 – 0:45** | `README.md` | Perkenalan singkat. Tunjukkan **Traceability Matrix** (`UC-03`, `FR-BEA-03`, `FR-BEA-04`, `BR-01`–`BR-04` -> class Java -> unit test) dan struktur 4 layer (`model`, `repository`, `service`, `controller`). |
| **0:45 – 2:00** | `PengajuanBeasiswaService.java` & `docs/api-contract.md` | Jelaskan alur pengisian data (`Mahasiswa`, `DokumenBerkas`) dan urutan validasi di `submitPengajuan` hingga terbit nomor registrasi `BEA-YYYY-00001`. Tunjukkan pemetaan kontrak ke REST `POST /api/v1/pengajuan` dan `GET /api/v1/pengajuan?status=...`. |
| **2:00 – 3:00** | `PengajuanBeasiswaServiceTest.java` | Tunjukkan struktur **Arrange – Act – Assert**, klik **Run**, dan perlihatkan output `SEMUA 8 UNIT TEST LULUS (0 gagal)` dengan `-ea`. |
| **3:00 – 4:00** | `Main.java` | Tunjukkan contoh pengisian NIM/Nama/IPK/berkas pada 3 skenario di `Main.java`, klik **Run**, lalu tunjukkan output `[201 CREATED]`, `[400 BAD_REQUEST]` (`BR-01` & `FR-BEA-03`), dan `[200 OK]` rekap `DIAJUKAN`. |
| **4:00 – 5:00** | Terminal (`git log`) & GitHub (`Actions`) | Jalankan `git log --graph --oneline --all` untuk memperlihatkan branch `feature/pengajuan-beasiswa` (4 commit bertahap) yang di-merge `--no-ff` ke `main`. Buka tab **Actions** di GitHub untuk menunjukkan pipeline CI: **Lint -> Test -> Build & Package JAR**. |

---

### D. Antisipasi Pertanyaan Dosen (Q&A)

- **Kenapa memakai `InMemoryPengajuanRepository`, bukan database langsung?**
  > Karena menggunakan *Repository Pattern* (interface `PengajuanRepository`), layer bisnis di `PengajuanBeasiswaService` terpisah dari mekanisme penyimpanan. Saat bermigrasi ke JDBC/ORM, cukup buat implementasi repository baru tanpa mengubah logika validasi.
- **Kenapa unit test memakai `assert` bawaan Java (`-ea`)?**
  > Agar ringan tanpa dependensi eksternal, bisa langsung dijalankan dengan JDK LTS di terminal maupun di GitHub Actions, namun tetap menerapkan pola standar *Arrange – Act – Assert*.
- **Di mana enum `StatusPengajuan.DITOLAK` digunakan?**
  > Pengajuan yang gagal aturan awal ditolak langsung sebelum masuk daftar antrean (`[400 BAD_REQUEST]`). Status `DITOLAK` tetap tersedia di model dan filter `listPengajuan` untuk mendukung tahap verifikasi admin (`FR-BEA-05`).
