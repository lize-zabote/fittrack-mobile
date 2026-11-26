package org.udesc.fittrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.udesc.fittrack.domain.Meta;
import org.udesc.fittrack.domain.StatusMeta;

import java.util.List;
import java.util.Optional;

public interface MetaRepository extends JpaRepository<Meta, Integer> {

    Optional<Meta> findByIdAndUsuarioId(Integer id, Integer idUsuario);

    List<Meta> findByUsuarioIdOrderByDataLimiteAscIdAsc(Integer usuario);

    List<Meta> findByUsuarioIdAndStatusOrderByDataLimiteAscIdAsc(Integer usuario, StatusMeta status);
}
