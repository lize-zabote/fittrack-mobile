package org.udesc.fittrack.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.udesc.fittrack.dto.CatalogoDto.ExercicioResposta;
import org.udesc.fittrack.dto.CatalogoDto.ModalidadeResposta;
import org.udesc.fittrack.exception.NegocioException;
import org.udesc.fittrack.repository.ExercicioRepository;
import org.udesc.fittrack.repository.ModalidadeRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private final ModalidadeRepository modalidades;
    private final ExercicioRepository exercicios;

    public CatalogoService(ModalidadeRepository modalidades, ExercicioRepository exercicios) {
        this.modalidades = modalidades;
        this.exercicios = exercicios;
    }

    public List<ModalidadeResposta> modalidades() {
        return modalidades.findAllByOrderByNome().stream().map(ModalidadeResposta::de).toList();
    }

    public List<ExercicioResposta> exercicios(Integer idModalidade) {
        if (!modalidades.existsById(idModalidade)) {
            throw NegocioException.naoEncontrado("Modalidade não encontrada.");
        }
        return exercicios.findByModalidadeIdOrderByNome(idModalidade).stream().map(ExercicioResposta::de).toList();
    }
}
