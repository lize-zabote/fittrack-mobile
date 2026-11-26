package org.udesc.fittrack.dto;

import org.udesc.fittrack.domain.Exercicio;
import org.udesc.fittrack.domain.Modalidade;

public final class CatalogoDto {

    private CatalogoDto() { }

    public record ModalidadeResposta(Integer id, String nome) {
        public static ModalidadeResposta de(Modalidade m) {
            return new ModalidadeResposta(m.getId(), m.getNome());
        }
    }

    public record ExercicioResposta(Integer id, String nome, String grupoMuscular, String descricao) {
        public static ExercicioResposta de(Exercicio e) {
            return new ExercicioResposta(e.getId(), e.getNome(), e.getGrupoMuscular(), e.getDescricao());
        }
    }
}
