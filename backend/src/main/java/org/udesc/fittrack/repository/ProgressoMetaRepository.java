package org.udesc.fittrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.udesc.fittrack.domain.ProgressoMeta;

import java.util.List;
import java.util.Optional;

public interface ProgressoMetaRepository extends JpaRepository<ProgressoMeta, Integer> {

    List<ProgressoMeta> findByMetaIdOrderByDataAscIdAsc(Integer idMeta);

    Optional<ProgressoMeta> findFirstByMetaIdOrderByDataDescIdDesc(Integer idMeta);
}
