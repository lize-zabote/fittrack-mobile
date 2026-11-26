package org.udesc.fittrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.udesc.fittrack.domain.StatusTreino;
import org.udesc.fittrack.domain.Treino;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TreinoRepository extends JpaRepository<Treino, Integer> {

    Optional<Treino> findByIdAndUsuarioId(Integer id, Integer idUsuario);

    List<Treino> findByUsuarioIdOrderByDataDescIdDesc(Integer usuario);

    List<Treino> findByUsuarioIdAndStatusOrderByDataDescIdDesc(Integer usuario, StatusTreino status);

    List<Treino> findByUsuarioIdAndStatusAndDataBetween(Integer usuario, StatusTreino status,
                                                       LocalDate inicio, LocalDate fim);

    List<Treino> findTop5ByUsuarioIdAndStatusOrderByDataDescIdDesc(Integer usuario, StatusTreino status);

    List<Treino> findTop5ByUsuarioIdAndStatusOrderByDataAscIdAsc(Integer usuario, StatusTreino status);

}
