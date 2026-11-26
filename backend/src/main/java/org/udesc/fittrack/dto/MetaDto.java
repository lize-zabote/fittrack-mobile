package org.udesc.fittrack.dto;

import jakarta.validation.constraints.*;
import org.udesc.fittrack.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class MetaDto {

    private MetaDto() { }

    public record MetaRequest(
            @NotBlank(message = "Informe o título.") @Size(max = 100, message = "Use no máximo 100 caracteres.") String titulo,
            @NotNull(message = "Escolha o tipo da meta.") TipoMeta tipo,
            @NotNull(message = "Informe o valor inicial.") @DecimalMin(value = "0.0", message = "O valor não pode ser negativo.") @DecimalMax(value = "999999.99", message = "Valor acima do limite.") BigDecimal valorInicial,
            @NotNull(message = "Informe o valor-alvo.") @DecimalMin(value = "0.0", message = "O valor não pode ser negativo.") @DecimalMax(value = "999999.99", message = "Valor acima do limite.") BigDecimal valorAlvo,
            @NotBlank(message = "Informe a unidade.") @Size(max = 20, message = "Use no máximo 20 caracteres.") String unidade,
            LocalDate dataInicio,
            @NotNull(message = "Informe o prazo.") LocalDate dataLimite) { }

    public record SituacaoRequest(@NotNull(message = "Informe a situação.") StatusMeta status) { }

    public record ProgressoRequest(
            @NotNull(message = "Informe a data.") LocalDate data,
            @NotNull(message = "Informe o valor.") @DecimalMin(value = "0.0", message = "O valor não pode ser negativo.") @DecimalMax(value = "999999.99", message = "Valor acima do limite.") BigDecimal valor,
            @Size(max = 200, message = "Use no máximo 200 caracteres.") String observacao) { }

    public record MetaResposta(
            Integer id, String titulo, TipoMeta tipo, BigDecimal valorInicial, BigDecimal valorAlvo, String unidade,
            LocalDate dataInicio, LocalDate dataLimite, StatusMeta status, BigDecimal valorAtual,
            BigDecimal percentualConcluido, boolean vencida) { }

    public record ProgressoItem(Integer id, LocalDate data, BigDecimal valor, String observacao) {
        public static ProgressoItem de(ProgressoMeta p) {
            return new ProgressoItem(p.getId(), p.getData(), p.getValor(), p.getObservacao());
        }
    }

    public record ProgressoResposta(Integer id, LocalDate data, BigDecimal valor, String observacao, MetaResposta meta) { }
}
