package beasiswa.model;

/**
 * Entitas data akademik mahasiswa yang mengajukan beasiswa.
 */
public class Mahasiswa {
    private final String nim;
    private final String nama;
    private final double ipk;
    private final boolean aktifKuliah;
    private final boolean punyaBeasiswaAktif;

    public Mahasiswa(
            String nim,
            String nama,
            double ipk,
            boolean aktifKuliah,
            boolean punyaBeasiswaAktif) {
        this.nim = nim;
        this.nama = nama;
        this.ipk = ipk;
        this.aktifKuliah = aktifKuliah;
        this.punyaBeasiswaAktif = punyaBeasiswaAktif;
    }

    public String getNim() {
        return nim;
    }

    public String getNama() {
        return nama;
    }

    public double getIpk() {
        return ipk;
    }

    public boolean isAktifKuliah() {
        return aktifKuliah;
    }

    public boolean isPunyaBeasiswaAktif() {
        return punyaBeasiswaAktif;
    }

    @Override
    public String toString() {
        return "Mahasiswa{nim='" + nim + "', nama='" + nama + "', ipk=" + ipk
                + ", aktifKuliah=" + aktifKuliah
                + ", punyaBeasiswaAktif=" + punyaBeasiswaAktif + "}";
    }
}
