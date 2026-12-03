package beasiswa.repository;

import beasiswa.model.PengajuanBeasiswa;
import beasiswa.model.StatusPengajuan;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak abstraksi akses data pengajuan beasiswa (Repository Pattern).
 */
public interface PengajuanRepository {
    PengajuanBeasiswa save(PengajuanBeasiswa pengajuan);

    Optional<PengajuanBeasiswa> findByNomorRegistrasi(String nomorRegistrasi);

    List<PengajuanBeasiswa> findByStatus(StatusPengajuan status);

    List<PengajuanBeasiswa> findAll();

    long nextSequence();
}
