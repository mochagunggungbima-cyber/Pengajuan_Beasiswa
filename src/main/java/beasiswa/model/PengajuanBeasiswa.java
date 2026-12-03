package beasiswa.model;

import java.time.LocalDateTime;

/**
 * Entitas transaksi pengajuan beasiswa mahasiswa (UC-03).
 */
public class PengajuanBeasiswa {
    private final String nomorRegistrasi;
    private final String nim;
    private final String namaMahasiswa;
    private final String programBeasiswa;
    private final String namaBerkas;
    private StatusPengajuan status;
    private String catatan;
    private final LocalDateTime waktuPengajuan;

    public PengajuanBeasiswa(
            String nomorRegistrasi,
            String nim,
            String namaMahasiswa,
            String programBeasiswa,
            String namaBerkas,
            StatusPengajuan status,
            String catatan,
            LocalDateTime waktuPengajuan) {
        this.nomorRegistrasi = nomorRegistrasi;
        this.nim = nim;
        this.namaMahasiswa = namaMahasiswa;
        this.programBeasiswa = programBeasiswa;
        this.namaBerkas = namaBerkas;
        this.status = status;
        this.catatan = catatan;
        this.waktuPengajuan = waktuPengajuan;
    }

    public String getNomorRegistrasi() {
        return nomorRegistrasi;
    }

    public String getNim() {
        return nim;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public String getProgramBeasiswa() {
        return programBeasiswa;
    }

    public String getNamaBerkas() {
        return namaBerkas;
    }

    public StatusPengajuan getStatus() {
        return status;
    }

    public void setStatus(StatusPengajuan status) {
        this.status = status;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public LocalDateTime getWaktuPengajuan() {
        return waktuPengajuan;
    }

    @Override
    public String toString() {
        return "PengajuanBeasiswa{"
                + "nomorRegistrasi='" + nomorRegistrasi + '\''
                + ", nim='" + nim + '\''
                + ", namaMahasiswa='" + namaMahasiswa + '\''
                + ", programBeasiswa='" + programBeasiswa + '\''
                + ", namaBerkas='" + namaBerkas + '\''
                + ", status=" + status
                + ", catatan='" + catatan + '\''
                + ", waktuPengajuan=" + waktuPengajuan
                + '}';
    }
}
