package org.udesc.fittrack.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.udesc.fittrack.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class TreinoDto {

    private TreinoDto() { }

    public record ItemRequest(
            @NotNull(message = "Informe o exercício.") Integer exercicioId,
            @NotNull(message = "Informe a ordem.") @Min(value = 1, message = "A ordem começa em 1.") @Max(value = 100) Integer ordem,
            @Min(value = 1, message = "Informe ao menos 1 série.") @Max(value = 100, message = "Máximo de 100 séries.") Integer series,
            @Min(value = 1, message = "Informe ao menos 1 repetição.") @Max(value = 1000, message = "Máximo de 1000 repetições.") Integer repeticoes,
            @DecimalMin(value = "0.0", message = "A carga não pode ser negativa.") @DecimalMax(value = "9999.99", message = "Carga acima do limite.") BigDecimal cargaKg,
            @DecimalMin(value = "0.0", message = "A distância não pode ser negativa.") @DecimalMax(value = "9999.99", message = "Distância acima do limite.") BigDecimal distanciaKm,
            @Min(value = 0, message = "O tempo não pode ser negativo.") @Max(value = 86400, message = "Tempo acima de 24 h.") Integer tempoSeg) { }

    public record TreinoRequest(
            @NotBlank(message = "Informe o título.") @Size(max = 100, message = "Use no máximo 100 caracteres.") String titulo,
            @NotNull(message = "Informe a data.") LocalDate data,
            @NotNull(message = "Escolha a modalidade.") Integer modalidadeId,
            @NotNull(message = "Informe a duração.") @Min(value = 1, message = "A duração deve ser maior que zero.") @Max(value = 1440, message = "A duração máxima é 1440 min.") Integer duracaoMin,
            @NotNull(message = "Escolha a intensidade.") Intensidade intensidade,
            @Size(max = 1000, message = "Use no máximo 1000 caracteres.") String observacoes,
            @NotEmpty(message = "Inclua ao menos um exercício.") @Valid List<ItemRequest> exercicios) { }

    public record SituacaoRequest(@NotNull(message = "Informe a situação.") StatusTreino status) { }

    public record ModalidadeResumo(Integer id, String nome) {
        public static ModalidadeResumo de(Modalidade m) {
            return new ModalidadeResumo(m.getId(), m.getNome());
        }
    }

    public record ExercicioResumo(Integer id, String nome, String grupoMuscular) { }

    public record ItemResposta(
            Integer ordem, ExercicioResumo exercicio, Integer series, Integer repeticoes,
            BigDecimal cargaKg, BigDecimal distanciaKm, Integer tempoSeg) {
        public static ItemResposta de(TreinoExercicio i) {
            Exercicio e = i.getExercicio();
            return new ItemResposta(i.getOrdem(), new ExercicioResumo(e.getId(), e.getNome(), e.getGrupoMuscular()),
                    i.getSeries(), i.getRepeticoes(), i.getCargaKg(), i.getDistanciaKm(), i.getTempoSeg());
        }
    }

    public record TreinoResumo(
            Integer id, String titulo, LocalDate data, ModalidadeResumo modalidade, Integer duracaoMin,
            Intensidade intensidade, StatusTreino status) {
        public static TreinoResumo de(Treino t) {
            return new TreinoResumo(t.getId(), t.getTitulo(), t.getData(), ModalidadeResumo.de(t.getModalidade()),
                    t.getDuracaoMin(), t.getIntensidade(), t.getStatus());
        }
    }

    public record TreinoResposta(
            Integer id, String titulo, LocalDate data, ModalidadeResumo modalidade, Integer duracaoMin,
            Intensidade intensidade, StatusTreino status, String observacoes, List<ItemResposta> exercicios) {
        public static TreinoResposta de(Treino t) {
            return new TreinoResposta(t.getId(), t.getTitulo(), t.getData(), ModalidadeResumo.de(t.getModalidade()),
                    t.getDuracaoMin(), t.getIntensidade(), t.getStatus(), t.getObservacoes(),
                    t.getExercicios().stream().map(ItemResposta::de).toList());
        }
    }
}
