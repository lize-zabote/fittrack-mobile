package org.udesc.fittrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.udesc.fittrack.domain.Modalidade;

import java.util.List;

public interface ModalidadeRepository extends JpaRepository<Modalidade, Integer> {

    List<Modalidade> findAllByOrderByNome();
}
