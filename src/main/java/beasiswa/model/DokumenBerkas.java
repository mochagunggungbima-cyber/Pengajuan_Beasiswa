package beasiswa.model;

/**
 * Representasi metadata berkas persyaratan yang diunggah mahasiswa (FR-BEA-03).
 */
public class DokumenBerkas {
    private final String namaFile;
    private final String ekstensi;
    private final long ukuranBytes;

    public DokumenBerkas(String namaFile, String ekstensi, long ukuranBytes) {
        this.namaFile = namaFile;
        this.ekstensi = ekstensi;
        this.ukuranBytes = ukuranBytes;
    }

    public String getNamaFile() {
        return namaFile;
    }

    public String getEkstensi() {
        return ekstensi;
    }

    public long getUkuranBytes() {
        return ukuranBytes;
    }

    @Override
    public String toString() {
        return "DokumenBerkas{namaFile='" + namaFile + "', ekstensi='" + ekstensi
                + "', ukuranBytes=" + ukuranBytes + "}";
    }
}
