# Kontrak Layanan & Rancangan REST API — Modul Pengajuan Beasiswa (UC-03)

Dokumen ini mendefinisikan kontrak input/output untuk lapisan service (`PengajuanBeasiswaService`), adapter controller (`PengajuanController`), aturan validasi dari SRS, serta pemetaannya ke rancangan endpoint REST API.

---

## 1. Pemetaan Layanan ke Endpoint REST

| Operasi Service (`PengajuanBeasiswaService`) | Metode Controller (`PengajuanController`) | Rancangan Endpoint REST | Deskripsi |
| :--- | :--- | :--- | :--- |
| `submitPengajuan(mahasiswa, programBeasiswa, berkas, catatan, waktuPengajuan)` | `submitPengajuan(...)` | `POST /api/v1/pengajuan` | Mengirimkan pengajuan beasiswa baru beserta validasi aturan bisnis dan penerbitan nomor registrasi |
| `listPengajuan(status)` | `listPengajuan(status)` | `GET /api/v1/pengajuan?status={STATUS}` | Mengambil daftar pengajuan beasiswa dengan filter opsional `DIAJUKAN` atau `DITOLAK` |

---

## 2. Kontrak Operasi 1: Submit Pengajuan (`submitPengajuan`)

### Pemetaan REST
- **Method & Path**: `POST /api/v1/pengajuan`
- **Content-Type**: `application/json` (atau `multipart/form-data` saat unggah berkas fisik pada implementasi web)

### Parameter Input Java
1. `mahasiswa` (`beasiswa.model.Mahasiswa`):
   - `nim` (`String`, wajib): Nomor Induk Mahasiswa, 8–10 digit numerik.
   - `nama` (`String`, wajib): Nama lengkap mahasiswa.
   - `ipk` (`double`, wajib): Indeks Prestasi Kumulatif (`3.00` s.d. `4.00`).
   - `aktifKuliah` (`boolean`, wajib): Status keaktifan pada semester berjalan.
   - `punyaBeasiswaAktif` (`boolean`, wajib): Penanda apakah sedang menerima beasiswa aktif lain.
2. `programBeasiswa` (`String`, wajib): Nama program beasiswa yang dilamar.
3. `berkas` (`beasiswa.model.DokumenBerkas`, wajib):
   - `namaFile` (`String`, wajib): Nama berkas yang diunggah.
   - `ekstensi` (`String`, wajib): `PDF`, `JPG`, atau `JPEG` (*case-insensitive*).
   - `ukuranBytes` (`long`, wajib): Ukuran berkas (`1` s.d. `2_097_152` bytes / maks 2 MB).
4. `catatan` (`String`, opsional): Catatan tambahan pendaftar.
5. `waktuPengajuan` (`java.time.LocalDateTime`, wajib): Stempel waktu pengiriman pengajuan.

### Contoh Request Payload (JSON)
```json
{
  "mahasiswa": {
    "nim": "2541070601",
    "nama": "Moch. Agung Bima Ardian",
    "ipk": 3.78,
    "aktifKuliah": true,
    "punyaBeasiswaAktif": false
  },
  "programBeasiswa": "Beasiswa Prestasi Akademik Polinema",
  "berkas": {
    "namaFile": "berkas_beasiswa_bima.pdf",
    "ekstensi": "PDF",
    "ukuranBytes": 1250000
  },
  "catatan": "Lampiran transkrip dan KTM terverifikasi",
  "waktuPengajuan": "2026-12-03T20:00:00"
}
```

### Respons Sukses (`201 Created`)
- **Output Java (`PengajuanBeasiswa`)**:
  - `nomorRegistrasi`: Format `BEA-YYYY-00001` (contoh: `BEA-2026-00001`)
  - `status`: `DIAJUKAN`
  - Tersimpan di `PengajuanRepository`
- **Output Controller**: Diawali `[201 CREATED]`
- **Contoh Payload JSON**:
```json
{
  "statusCode": 201,
  "message": "Pengajuan beasiswa berhasil dikirim.",
  "data": {
    "nomorRegistrasi": "BEA-2026-00001",
    "nim": "2541070601",
    "namaMahasiswa": "Moch. Agung Bima Ardian",
    "programBeasiswa": "Beasiswa Prestasi Akademik Polinema",
    "namaBerkas": "berkas_beasiswa_bima.pdf",
    "status": "DIAJUKAN",
    "catatan": "Lampiran transkrip dan KTM terverifikasi",
    "waktuPengajuan": "2026-12-03T20:00:00"
  }
}
```

### Respons Gagal Validasi (`400 Bad Request`)
- **Exception Java**: `ValidasiPengajuanException` (subclass `IllegalArgumentException`) dengan atribut `kodeAturan`.
- **Output Controller**: Diawali `[400 BAD_REQUEST]`
- **Contoh Payload JSON**:
```json
{
  "statusCode": 400,
  "errorCode": "BR-01",
  "message": "Mahasiswa sedang menerima beasiswa aktif lain (pencegahan double funding)."
}
```

---

## 3. Kontrak Operasi 2: Daftar Pengajuan (`listPengajuan`)

### Pemetaan REST
- **Method & Path**: `GET /api/v1/pengajuan?status={STATUS}`
- **Query Parameter**:
  - `status` (opsional): `DIAJUKAN` atau `DITOLAK`. Jika kosong/`null`, mengembalikan seluruh pengajuan.

### Respons Sukses (`200 OK`)
- **Output Java**: `List<PengajuanBeasiswa>`
- **Output Controller**: Diawali `[200 OK]`
- **Contoh Payload JSON**:
```json
{
  "statusCode": 200,
  "filterStatus": "DIAJUKAN",
  "total": 1,
  "data": [
    {
      "nomorRegistrasi": "BEA-2026-00001",
      "nim": "2541070601",
      "namaMahasiswa": "Moch. Agung Bima Ardian",
      "programBeasiswa": "Beasiswa Prestasi Akademik Polinema",
      "namaBerkas": "berkas_beasiswa_bima.pdf",
      "status": "DIAJUKAN",
      "waktuPengajuan": "2026-12-03T20:00:00"
    }
  ]
}
```

---

## 4. Matriks Aturan Validasi (Urutan Eksekusi Service)

Validasi pada `PengajuanBeasiswaService.submitPengajuan` dieksekusi secara deterministik sesuai urutan berikut:

| Urutan | Kode Aturan | Kondisi Penolakan | HTTP Status |
| :---: | :--- | :--- | :---: |
| 1 | `INPUT` | Objek `mahasiswa`, `berkas`, `waktuPengajuan` null, atau `nama`/`programBeasiswa` kosong | `400` |
| 2 | `BR-03` | `waktuPengajuan` melewati `deadlinePendaftaran` | `400` |
| 3 | `BR-04` | `nim` null atau tidak sesuai pola `\d{8,10}` (8–10 digit angka) | `400` |
| 4 | `BR-02` | `mahasiswa.isAktifKuliah() == false` | `400` |
| 5 | `BR-01` | `mahasiswa.isPunyaBeasiswaAktif() == true` (*double funding*) | `400` |
| 6 | `FR-BEA-04` | `ipk < 3.00` atau `ipk > 4.00` atau `NaN` | `400` |
| 7 | `FR-BEA-03` | `namaFile` kosong, ekstensi bukan `PDF`/`JPG`/`JPEG`, atau `ukuranBytes <= 0` / `> 2_097_152` | `400` |
