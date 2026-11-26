package org.udesc.fittrack.service;

import org.udesc.fittrack.regra.Datas;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.udesc.fittrack.domain.*;
import org.udesc.fittrack.dto.TreinoDto.*;
import org.udesc.fittrack.exception.CampoErro;
import org.udesc.fittrack.exception.NegocioException;
import org.udesc.fittrack.repository.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class TreinoService {

    private final TreinoRepository treinos;
    private final ModalidadeRepository modalidades;
    private final ExercicioRepository exercicios;

    public TreinoService(TreinoRepository treinos, ModalidadeRepository modalidades, ExercicioRepository exercicios) {
        this.treinos = treinos;
        this.modalidades = modalidades;
        this.exercicios = exercicios;
    }

    @Transactional(readOnly = true)
    public List<TreinoResumo> listar(Usuario logado, StatusTreino status) {
        List<Treino> lista = status == null
                ? treinos.findByUsuarioIdOrderByDataDescIdDesc(logado.getId())
                : treinos.findByUsuarioIdAndStatusOrderByDataDescIdDesc(logado.getId(), status);
        return lista.stream().map(TreinoResumo::de).toList();
    }

    @Transactional(readOnly = true)
    public TreinoResposta buscar(Usuario logado, Integer id) {
        return TreinoResposta.de(carregar(logado, id));
    }

    public TreinoResposta criar(Usuario logado, TreinoRequest r) {
        Treino t = new Treino();
        t.setUsuario(logado);
        // treino com data futura fica planejado; com data de hoje ou passada, realizado
        t.setStatus(r.data().isAfter(Datas.hoje()) ? StatusTreino.PLANEJADO : StatusTreino.REALIZADO);
        preencher(t, r);
        return TreinoResposta.de(treinos.save(t));
    }

    public TreinoResposta atualizar(Usuario logado, Integer id, TreinoRequest r) {
        Treino t = carregar(logado, id);
        // apaga os exercícios antigos antes de gravar os novos
        t.getExercicios().clear();
        treinos.saveAndFlush(t);
        if (r.data().isAfter(Datas.hoje())) {
            t.setStatus(StatusTreino.PLANEJADO);
        }
        preencher(t, r);
        return TreinoResposta.de(treinos.save(t));
    }

    public void excluir(Usuario logado, Integer id) {
        treinos.delete(carregar(logado, id));
    }

    public TreinoResposta alterarSituacao(Usuario logado, Integer id, SituacaoRequest r) {
        Treino t = carregar(logado, id);
        if (r.status() == StatusTreino.REALIZADO && t.getData().isAfter(Datas.hoje())) {
            throw NegocioException.validacao("status", "Um treino com data futura não pode ser marcado como realizado.");
        }
        t.setStatus(r.status());
        return TreinoResposta.de(t);
    }

    private Treino carregar(Usuario logado, Integer id) {
        return treinos.findByIdAndUsuarioId(id, logado.getId())
                .orElseThrow(() -> NegocioException.naoEncontrado("Treino não encontrado."));
    }

    private void preencher(Treino t, TreinoRequest r) {
        Modalidade modalidade = modalidades.findById(r.modalidadeId())
                .orElseThrow(() -> NegocioException.validacao("modalidadeId", "Modalidade inexistente."));
        t.setTitulo(r.titulo().trim());
        t.setData(r.data());
        t.setModalidade(modalidade);
        t.setDuracaoMin(r.duracaoMin());
        t.setIntensidade(r.intensidade());
        t.setObservacoes(r.observacoes());

        List<CampoErro> erros = new ArrayList<>();
        Set<Integer> ordens = new HashSet<>();
        for (int i = 0; i < r.exercicios().size(); i++) {
            ItemRequest item = r.exercicios().get(i);
            String campo = "exercicios[" + i + "]";
            if (!ordens.add(item.ordem())) {
                erros.add(new CampoErro(campo + ".ordem", "A ordem não pode se repetir."));
            }
            boolean forca = item.series() != null && item.repeticoes() != null;
            boolean aerobico = item.distanciaKm() != null || item.tempoSeg() != null;
            if (!forca && !aerobico) {
                erros.add(new CampoErro(campo, "Informe séries e repetições, ou distância ou tempo."));
            }
            if (!exercicios.existsById(item.exercicioId())) {
                erros.add(new CampoErro(campo + ".exercicioId", "Exercício inexistente."));
            }
        }
        if (!erros.isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "VALIDACAO", "Dados inválidos.", erros);
        }
        for (ItemRequest item : r.exercicios()) {
            TreinoExercicio novo = new TreinoExercicio();
            novo.setExercicio(exercicios.getReferenceById(item.exercicioId()));
            novo.setOrdem(item.ordem());
            novo.setSeries(item.series());
            novo.setRepeticoes(item.repeticoes());
            novo.setCargaKg(item.cargaKg());
            novo.setDistanciaKm(item.distanciaKm());
            novo.setTempoSeg(item.tempoSeg());
            t.adicionarExercicio(novo);
        }
    }
}
