package org.udesc.fittrack.dto;

import java.time.LocalDate;
import java.util.List;

public final class PainelDto {

    private PainelDto() { }

    public record SemanaResposta(LocalDate inicio, LocalDate fim) { }

    public record PainelResposta(
            SemanaResposta semana, int treinosNaSemana, int minutosAtivos, int metaOmsMinutos,
            List<MetaDto.MetaResposta> metas, List<TreinoDto.TreinoResumo> ultimosTreinos,
            List<TreinoDto.TreinoResumo> proximosTreinos) { }
}
