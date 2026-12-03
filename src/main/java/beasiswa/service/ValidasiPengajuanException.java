package beasiswa.service;

/**
 * Exception bisnis yang merepresentasikan pelanggaran aturan validasi SRS
 * (BR-01 s.d. BR-04 dan FR-BEA-03 s.d. FR-BEA-04).
 */
public class ValidasiPengajuanException extends IllegalArgumentException {
    private final String kodeAturan;

    public ValidasiPengajuanException(String kodeAturan, String message) {
        super("[" + kodeAturan + "] " + message);
        this.kodeAturan = kodeAturan;
    }

    public String getKodeAturan() {
        return kodeAturan;
    }
}
