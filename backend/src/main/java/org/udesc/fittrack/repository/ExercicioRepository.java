package org.udesc.fittrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.udesc.fittrack.domain.Exercicio;

import java.util.List;

public interface ExercicioRepository extends JpaRepository<Exercicio, Integer> {

    List<Exercicio> findByModalidadeIdOrderByNome(Integer idModalidade);
}
