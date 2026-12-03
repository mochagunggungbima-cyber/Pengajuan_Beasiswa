package beasiswa.repository;

import beasiswa.model.PengajuanBeasiswa;
import beasiswa.model.StatusPengajuan;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementasi in-memory dari {@link PengajuanRepository} menggunakan LinkedHashMap
 * untuk menjaga urutan pendaftaran.
 */
public class InMemoryPengajuanRepository implements PengajuanRepository {
    private final Map<String, PengajuanBeasiswa> storage = new LinkedHashMap<>();
    private final AtomicLong sequenceGenerator = new AtomicLong(0L);

    @Override
    public PengajuanBeasiswa save(PengajuanBeasiswa pengajuan) {
        Objects.requireNonNull(pengajuan, "Pengajuan tidak boleh null");
        storage.put(pengajuan.getNomorRegistrasi(), pengajuan);
        return pengajuan;
    }

    @Override
    public Optional<PengajuanBeasiswa> findByNomorRegistrasi(String nomorRegistrasi) {
        if (nomorRegistrasi == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(nomorRegistrasi));
    }

    @Override
    public List<PengajuanBeasiswa> findByStatus(StatusPengajuan status) {
        if (status == null) {
            return findAll();
        }
        List<PengajuanBeasiswa> hasil = new ArrayList<>();
        for (PengajuanBeasiswa pengajuan : storage.values()) {
            if (pengajuan.getStatus() == status) {
                hasil.add(pengajuan);
            }
        }
        return Collections.unmodifiableList(hasil);
    }

    @Override
    public List<PengajuanBeasiswa> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(storage.values()));
    }

    @Override
    public long nextSequence() {
        return sequenceGenerator.incrementAndGet();
    }
}
