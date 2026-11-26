package org.udesc.fittrack.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.udesc.fittrack.domain.StatusMeta;
import org.udesc.fittrack.domain.StatusTreino;
import org.udesc.fittrack.domain.Treino;
import org.udesc.fittrack.domain.Usuario;
import org.udesc.fittrack.dto.PainelDto.PainelResposta;
import org.udesc.fittrack.dto.PainelDto.SemanaResposta;
import org.udesc.fittrack.dto.TreinoDto.TreinoResumo;
import org.udesc.fittrack.regra.Datas;
import org.udesc.fittrack.regra.Semana;
import org.udesc.fittrack.repository.MetaRepository;
import org.udesc.fittrack.repository.TreinoRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PainelService {

    private static final int META_OMS_MINUTOS = 150;

    private final TreinoRepository treinos;
    private final MetaRepository metas;
    private final MetaService metaService;

    public PainelService(TreinoRepository treinos, MetaRepository metas, MetaService metaService) {
        this.treinos = treinos;
        this.metas = metas;
        this.metaService = metaService;
    }

    public PainelResposta painel(Usuario logado) {
        Semana semana = Semana.de(Datas.hoje());
        List<Treino> realizados = treinos.findByUsuarioIdAndStatusAndDataBetween(logado.getId(),
                StatusTreino.REALIZADO, semana.inicio(), semana.fim());
        int minutos = 0;
        for (Treino t : realizados) {
            minutos += t.getDuracaoMin();
        }
        return new PainelResposta(
                new SemanaResposta(semana.inicio(), semana.fim()),
                realizados.size(),
                minutos,
                META_OMS_MINUTOS,
                metas.findByUsuarioIdAndStatusOrderByDataLimiteAscIdAsc(logado.getId(), StatusMeta.ATIVA)
                        .stream().map(metaService::paraResposta).toList(),
                treinos.findTop5ByUsuarioIdAndStatusOrderByDataDescIdDesc(logado.getId(), StatusTreino.REALIZADO)
                        .stream().map(TreinoResumo::de).toList(),
                treinos.findTop5ByUsuarioIdAndStatusOrderByDataAscIdAsc(logado.getId(), StatusTreino.PLANEJADO)
                        .stream().map(TreinoResumo::de).toList());
    }
}
