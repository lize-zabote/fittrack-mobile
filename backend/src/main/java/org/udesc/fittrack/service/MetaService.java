package org.udesc.fittrack.service;

import org.udesc.fittrack.regra.Datas;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.udesc.fittrack.domain.*;
import org.udesc.fittrack.dto.MetaDto.*;
import org.udesc.fittrack.exception.NegocioException;
import org.udesc.fittrack.regra.CalculoMeta;
import org.udesc.fittrack.repository.MetaRepository;
import org.udesc.fittrack.repository.ProgressoMetaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class MetaService {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    private final MetaRepository metas;
    private final ProgressoMetaRepository progressos;

    public MetaService(MetaRepository metas, ProgressoMetaRepository progressos) {
        this.metas = metas;
        this.progressos = progressos;
    }

    @Transactional(readOnly = true)
    public List<MetaResposta> listar(Usuario logado, StatusMeta status) {
        List<Meta> lista = status == null
                ? metas.findByUsuarioIdOrderByDataLimiteAscIdAsc(logado.getId())
                : metas.findByUsuarioIdAndStatusOrderByDataLimiteAscIdAsc(logado.getId(), status);
        return lista.stream().map(this::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public MetaResposta buscar(Usuario logado, Integer id) {
        return paraResposta(carregar(logado, id));
    }

    public MetaResposta criar(Usuario logado, MetaRequest r) {
        Meta m = new Meta();
        m.setUsuario(logado);
        m.setStatus(StatusMeta.ATIVA);
        LocalDate inicio = r.dataInicio() != null ? r.dataInicio() : Datas.hoje();
        if (r.dataLimite().isBefore(Datas.hoje())) {
            throw NegocioException.validacao("dataLimite", "O prazo não pode estar no passado.");
        }
        preencher(m, r, inicio);
        return paraResposta(metas.save(m));
    }

    public MetaResposta atualizar(Usuario logado, Integer id, MetaRequest r) {
        Meta m = carregar(logado, id);
        preencher(m, r, r.dataInicio() != null ? r.dataInicio() : m.getDataInicio());
        concluirSeAtingida(m);
        return paraResposta(m);
    }

    public void excluir(Usuario logado, Integer id) {
        metas.delete(carregar(logado, id));
    }

    public MetaResposta alterarSituacao(Usuario logado, Integer id, SituacaoRequest r) {
        Meta m = carregar(logado, id);
        if (r.status() != StatusMeta.CANCELADA) {
            throw NegocioException.validacao("status", "Só é possível cancelar a meta; a conclusão é automática.");
        }
        if (m.getStatus() == StatusMeta.CONCLUIDA) {
            throw metaEncerrada();
        }
        m.setStatus(StatusMeta.CANCELADA);
        return paraResposta(m);
    }

    @Transactional(readOnly = true)
    public List<ProgressoItem> historico(Usuario logado, Integer id) {
        Meta m = carregar(logado, id);
        return progressos.findByMetaIdOrderByDataAscIdAsc(m.getId()).stream().map(ProgressoItem::de).toList();
    }

    public ProgressoResposta registrarProgresso(Usuario logado, Integer id, ProgressoRequest r) {
        Meta m = carregar(logado, id);
        if (m.getStatus() != StatusMeta.ATIVA) {
            throw metaEncerrada();
        }
        if (r.data().isAfter(Datas.hoje())) {
            throw NegocioException.validacao("data", "A data do progresso não pode ser futura.");
        }
        ProgressoMeta p = new ProgressoMeta();
        p.setMeta(m);
        p.setData(r.data());
        p.setValor(r.valor());
        p.setObservacao(r.observacao());
        progressos.saveAndFlush(p);
        concluirSeAtingida(m);
        return new ProgressoResposta(p.getId(), p.getData(), p.getValor(), p.getObservacao(), paraResposta(m));
    }

    public MetaResposta paraResposta(Meta m) {
        BigDecimal atual = valorAtual(m);
        BigDecimal percentual = CalculoMeta.percentual(m.getValorInicial(), m.getValorAlvo(), atual);
        boolean vencida = m.getStatus() == StatusMeta.ATIVA && m.getDataLimite().isBefore(Datas.hoje());
        return new MetaResposta(m.getId(), m.getTitulo(), m.getTipo(), m.getValorInicial(), m.getValorAlvo(),
                m.getUnidade(), m.getDataInicio(), m.getDataLimite(), m.getStatus(), atual, percentual, vencida);
    }

    private Meta carregar(Usuario logado, Integer id) {
        return metas.findByIdAndUsuarioId(id, logado.getId())
                .orElseThrow(() -> NegocioException.naoEncontrado("Meta não encontrada."));
    }

    private void preencher(Meta m, MetaRequest r, LocalDate inicio) {
        if (r.valorAlvo().compareTo(r.valorInicial()) == 0) {
            throw NegocioException.validacao("valorAlvo", "O valor-alvo deve ser diferente do valor inicial.");
        }
        if (!r.dataLimite().isAfter(inicio)) {
            throw NegocioException.validacao("dataLimite", "O prazo deve ser posterior à data de início.");
        }
        m.setTitulo(r.titulo().trim());
        m.setTipo(r.tipo());
        m.setValorInicial(r.valorInicial());
        m.setValorAlvo(r.valorAlvo());
        m.setUnidade(r.unidade().trim());
        m.setDataInicio(inicio);
        m.setDataLimite(r.dataLimite());
    }

    private BigDecimal valorAtual(Meta m) {
        if (m.getId() == null) {
            return m.getValorInicial();
        }
        return progressos.findFirstByMetaIdOrderByDataDescIdDesc(m.getId())
                .map(ProgressoMeta::getValor).orElse(m.getValorInicial());
    }

    private void concluirSeAtingida(Meta m) {
        if (m.getStatus() == StatusMeta.ATIVA
                && CalculoMeta.percentual(m.getValorInicial(), m.getValorAlvo(), valorAtual(m)).compareTo(CEM) >= 0) {
            m.setStatus(StatusMeta.CONCLUIDA);
        }
    }

    private NegocioException metaEncerrada() {
        return new NegocioException(HttpStatus.CONFLICT, "META_ENCERRADA", "A meta já foi concluída ou cancelada.");
    }
}
